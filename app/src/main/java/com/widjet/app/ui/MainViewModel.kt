package com.widjet.app.ui

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.widjet.app.BuildConfig
import com.widjet.app.core.model.City
import com.widjet.app.core.model.Palette
import com.widjet.app.core.model.SearchEngine
import com.widjet.app.core.model.ShortcutSlot
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.ThemeSettings
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.media.MediaRepository
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.quotes.QuoteCatalog
import com.widjet.app.data.shortcuts.InstalledApp
import com.widjet.app.data.shortcuts.ShortcutsRepository
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.data.system.SystemStats
import com.widjet.app.data.update.UpdateChecker
import com.widjet.app.data.update.UpdateInfo
import com.widjet.app.data.update.UpdateInstaller
import com.widjet.app.data.update.UpdateUiState
import com.widjet.app.data.weather.WeatherRepository
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.widgets.WidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

sealed interface Screen {
    data object Home : Screen
    data object Theme : Screen
    data object Guide : Screen
    data class Config(val type: WidgetType) : Screen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val prefs = WidgetPreferences(app)
    private val weatherRepository = WeatherRepository(app, prefs)
    private val calendarRepository = CalendarRepository(app)

    val settings: StateFlow<UserSettings> = prefs.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val weather: StateFlow<WeatherSnapshot?> = weatherRepository.weather
    val weatherRefreshing: StateFlow<Boolean> = weatherRepository.isRefreshing
    val weatherError: StateFlow<String?> = weatherRepository.error

    /** État de la batterie, du stockage et de la mémoire, rafraîchi tant que l'application vit. */
    val systemStats: StateFlow<SystemSnapshot> = flow {
        while (true) {
            emit(SystemStats.read(app))
            delay(4000)
        }
    }.flowOn(Dispatchers.IO).stateIn(viewModelScope, SharingStarted.Eagerly, SystemSnapshot.Empty)

    private val _screen = MutableStateFlow<Screen>(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _cityResults = MutableStateFlow<List<City>>(emptyList())
    val cityResults: StateFlow<List<City>> = _cityResults.asStateFlow()

    private val _isSearchingCities = MutableStateFlow(false)
    val isSearchingCities: StateFlow<Boolean> = _isSearchingCities.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _calendarPreview = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val calendarPreview: StateFlow<List<CalendarEvent>> = _calendarPreview.asStateFlow()

    private val _hasCalendarPermission = MutableStateFlow(calendarRepository.hasPermission())
    val hasCalendarPermission: StateFlow<Boolean> = _hasCalendarPermission.asStateFlow()

    private val _hasMediaAccess = MutableStateFlow(MediaRepository.hasAccess(app))
    val hasMediaAccess: StateFlow<Boolean> = _hasMediaAccess.asStateFlow()

    /** Interrogation légère de la session média active, uniquement tant que le ViewModel vit. */
    val nowPlaying: StateFlow<NowPlaying?> = flow {
        while (true) {
            emit(MediaRepository.readNowPlaying(app))
            delay(1500)
        }
    }.flowOn(Dispatchers.IO).stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Mises à jour

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()
    private var lastUpdateCheckMs = 0L
    private var updateJob: Job? = null
    private var pendingUpdate: UpdateInfo? = null
    private var dismissedVersion: String? = null

    init {
        viewModelScope.launch {
            weatherRepository.loadCached()
            weatherRepository.refresh(force = false)
        }
        viewModelScope.launch(Dispatchers.IO) {
            _installedApps.value = ShortcutsRepository.loadInstalledApps(app)
        }
        reloadCalendarPreview()
        viewModelScope.launch {
            UpdateInstaller.events.collect { event ->
                when (event) {
                    is UpdateInstaller.InstallEvent.Success ->
                        _updateState.value = UpdateUiState.Installed(event.versionName ?: BuildConfig.VERSION_NAME)
                    is UpdateInstaller.InstallEvent.Failed ->
                        _updateState.value = UpdateUiState.Failed(pendingUpdate, event.message)
                    UpdateInstaller.InstallEvent.NeedsPermission ->
                        pendingUpdate?.let { _updateState.value = UpdateUiState.NeedsPermission(it) }
                    UpdateInstaller.InstallEvent.None -> Unit
                }
                if (event != UpdateInstaller.InstallEvent.None) UpdateInstaller.reset()
            }
        }
        checkForUpdates()
    }

    // Navigation

    fun openConfig(type: WidgetType) {
        _screen.value = Screen.Config(type)
    }

    fun openConfigByKey(key: String?) {
        WidgetType.fromKey(key)?.let { openConfig(it) }
    }

    fun openTheme() {
        _screen.value = Screen.Theme
    }

    fun openGuide() {
        _screen.value = Screen.Guide
    }

    fun selectTab(target: Screen) {
        if (target is Screen.Home || target is Screen.Theme || target is Screen.Guide) {
            _screen.value = target
        }
    }

    fun goHome() {
        _screen.value = Screen.Home
    }

    fun goBack() {
        _screen.value = Screen.Home
    }

    // Apparence

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateTheme { it.copy(useDynamicColor = enabled) }
            WidgetUpdater.updateAll(app)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefs.updateTheme { it.copy(mode = mode) }
            WidgetUpdater.updateAll(app)
        }
    }

    fun setPalette(palette: Palette) {
        viewModelScope.launch {
            prefs.updateTheme { it.copy(palette = palette, useDynamicColor = false) }
            WidgetUpdater.updateAll(app)
        }
    }

    // Météo

    fun setWeatherCity(city: City) {
        viewModelScope.launch {
            prefs.updateWeatherCity(city)
            _cityResults.value = emptyList()
            WidgetUpdater.updateWeather(app)
            weatherRepository.refresh(force = true)
        }
    }

    fun setWeatherUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            prefs.updateWeatherUnit(unit)
            WidgetUpdater.updateWeather(app)
        }
    }

    fun refreshWeather() {
        viewModelScope.launch { weatherRepository.refresh(force = true) }
    }

    fun searchCities(query: String) {
        viewModelScope.launch {
            if (query.trim().length < 2) {
                _cityResults.value = emptyList()
                return@launch
            }
            _isSearchingCities.value = true
            _cityResults.value = runCatching { weatherRepository.searchCities(query) }.getOrDefault(emptyList())
            _isSearchingCities.value = false
        }
    }

    fun clearCitySearch() {
        _cityResults.value = emptyList()
        _isSearchingCities.value = false
    }

    // Agenda

    fun setCalendarTitle(title: String) {
        viewModelScope.launch {
            prefs.updateCalendar { it.copy(title = title.take(28)) }
            WidgetUpdater.updateCalendar(app)
        }
    }

    fun setCalendarDays(days: Int) {
        viewModelScope.launch {
            prefs.updateCalendar { it.copy(daysAhead = days.coerceIn(1, 14)) }
            WidgetUpdater.updateCalendar(app)
            reloadCalendarPreview()
        }
    }

    fun setCalendarShowAllDay(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateCalendar { it.copy(showAllDay = enabled) }
            WidgetUpdater.updateCalendar(app)
            reloadCalendarPreview()
        }
    }

    fun onCalendarPermissionResult(granted: Boolean) {
        _hasCalendarPermission.value = granted
        reloadCalendarPreview()
    }

    // Musique

    fun setMusicTitle(title: String) {
        viewModelScope.launch {
            prefs.updateMusic { it.copy(title = title.take(24)) }
            WidgetUpdater.updateMusic(app)
        }
    }

    fun setMusicShowAlbumArt(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateMusic { it.copy(showAlbumArt = enabled) }
            WidgetUpdater.updateMusic(app)
        }
    }

    fun mediaAction(action: String) {
        viewModelScope.launch(Dispatchers.IO) { MediaRepository.control(app, action) }
    }

    // Raccourcis

    fun setShortcutsTitle(title: String) {
        viewModelScope.launch {
            prefs.updateShortcuts { it.copy(title = title.take(28)) }
            WidgetUpdater.updateShortcuts(app)
        }
    }

    fun setShortcut(index: Int, slot: ShortcutSlot) {
        viewModelScope.launch {
            prefs.updateShortcuts { config ->
                val slots = config.slots.toMutableList()
                while (slots.size < 4) slots.add(ShortcutsConfig.DEFAULT_SLOTS[slots.size])
                if (index in 0..3) slots[index] = slot
                config.copy(slots = slots)
            }
            WidgetUpdater.updateShortcuts(app)
        }
    }

    // Widgets complémentaires

    private fun todayKey(): String = LocalDate.now().toString()

    fun setHydrationGoal(goal: Int) {
        viewModelScope.launch {
            val today = todayKey()
            prefs.updateHydration { config ->
                val base = if (config.date == today) config else config.copy(count = 0, date = today)
                base.copy(goalGlasses = goal.coerceIn(4, 16), date = today)
            }
            WidgetUpdater.updateHydration(app)
        }
    }

    fun changeHydration(delta: Int) {
        viewModelScope.launch {
            val today = todayKey()
            prefs.updateHydration { config ->
                val base = if (config.date == today) config else config.copy(count = 0, date = today)
                base.copy(count = (base.count + delta).coerceIn(0, 99), date = today)
            }
            WidgetUpdater.updateHydration(app)
        }
    }

    fun resetHydration() {
        viewModelScope.launch {
            val today = todayKey()
            prefs.updateHydration { it.copy(count = 0, date = today) }
            WidgetUpdater.updateHydration(app)
        }
    }

    fun nextQuote() {
        viewModelScope.launch {
            prefs.updateQuote { it.copy(index = (it.index + 1) % QuoteCatalog.all.size) }
            WidgetUpdater.updateQuote(app)
        }
    }

    fun setQuoteShowAuthor(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateQuote { it.copy(showAuthor = enabled) }
            WidgetUpdater.updateQuote(app)
        }
    }

    fun setNoteTitle(title: String) {
        viewModelScope.launch {
            prefs.updateNote { it.copy(title = title.take(24)) }
            WidgetUpdater.updateNote(app)
        }
    }

    fun setNoteText(text: String) {
        viewModelScope.launch {
            prefs.updateNote { it.copy(text = text.take(220)) }
            WidgetUpdater.updateNote(app)
        }
    }

    fun setPhotoUri(uri: String) {
        viewModelScope.launch {
            prefs.updatePhoto { it.copy(uri = uri) }
            WidgetUpdater.updatePhoto(app)
        }
    }

    fun clearPhoto() {
        viewModelScope.launch {
            prefs.updatePhoto { it.copy(uri = "") }
            WidgetUpdater.updatePhoto(app)
        }
    }

    fun setPhotoCaption(caption: String) {
        viewModelScope.launch {
            prefs.updatePhoto { it.copy(caption = caption.take(40)) }
            WidgetUpdater.updatePhoto(app)
        }
    }

    fun setSearchEngine(engine: SearchEngine) {
        viewModelScope.launch {
            prefs.updateSearch { it.copy(engine = engine) }
            WidgetUpdater.updateSearch(app)
        }
    }

    fun setSearchTitle(title: String) {
        viewModelScope.launch {
            prefs.updateSearch { it.copy(title = title.take(24)) }
            WidgetUpdater.updateSearch(app)
        }
    }

    fun setMonthStartMonday(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateMonth { it.copy(startMonday = enabled) }
            WidgetUpdater.updateMonth(app)
        }
    }

    fun rollDice() {
        viewModelScope.launch {
            prefs.updateDice { it.copy(value = Random.nextInt(1, 7)) }
            WidgetUpdater.updateDice(app)
        }
    }

    // Mises à jour

    /** Interroge la dernière release GitHub. En automatique, au maximum une fois toutes les 30 minutes. */
    fun checkForUpdates(manual: Boolean = false) {
        val now = System.currentTimeMillis()
        val state = _updateState.value
        if (!manual) {
            if (now - lastUpdateCheckMs < 30 * 60 * 1000L) return
            if (state is UpdateUiState.Downloading || state is UpdateUiState.Installing || state is UpdateUiState.Checking ||
                state is UpdateUiState.Available || state is UpdateUiState.NeedsPermission || state is UpdateUiState.Failed
            ) return
        } else if (state is UpdateUiState.Downloading || state is UpdateUiState.Installing || state is UpdateUiState.Checking) {
            return
        }
        lastUpdateCheckMs = now
        viewModelScope.launch {
            if (manual) _updateState.value = UpdateUiState.Checking
            val result = UpdateChecker.fetchLatest()
            result.onSuccess { info ->
                if (UpdateChecker.isNewer(info.versionName, BuildConfig.VERSION_NAME)) {
                    if (manual || dismissedVersion != info.versionName) {
                        pendingUpdate = info
                        _updateState.value = UpdateUiState.Available(info)
                    } else {
                        _updateState.value = UpdateUiState.Idle
                    }
                } else {
                    _updateState.value = if (manual) UpdateUiState.UpToDate else UpdateUiState.Idle
                }
            }.onFailure { error ->
                _updateState.value = if (manual) {
                    UpdateUiState.Error(error.message ?: "Vérification impossible.")
                } else {
                    UpdateUiState.Idle
                }
            }
        }
    }

    /** Télécharge l'APK de la release puis lance l'installation Android, sans quitter l'application. */
    fun startUpdate() {
        val state = _updateState.value
        val info = pendingUpdate
            ?: (state as? UpdateUiState.Available)?.info
            ?: (state as? UpdateUiState.NeedsPermission)?.info
            ?: (state as? UpdateUiState.Failed)?.info
            ?: return
        pendingUpdate = info
        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            if (Build.VERSION.SDK_INT < 37 && !app.packageManager.canRequestPackageInstalls()) {
                _updateState.value = UpdateUiState.NeedsPermission(info)
                return@launch
            }
            _updateState.value = UpdateUiState.Downloading(info, 0)
            val result = UpdateInstaller.download(app, info) { progress ->
                _updateState.value = UpdateUiState.Downloading(info, progress)
            }
            result.onSuccess { file ->
                _updateState.value = UpdateUiState.Installing(info)
                UpdateInstaller.install(app, file, info.versionName)
            }.onFailure { error ->
                if (error is CancellationException) return@onFailure
                _updateState.value = UpdateUiState.Failed(info, error.message ?: "Téléchargement impossible.")
            }
        }
    }

    fun cancelUpdate() {
        updateJob?.cancel()
        updateJob = null
        pendingUpdate = null
        _updateState.value = UpdateUiState.Idle
    }

    fun dismissUpdate() {
        val state = _updateState.value
        if (state is UpdateUiState.Downloading || state is UpdateUiState.Installing) return
        if (state is UpdateUiState.Available) dismissedVersion = state.info.versionName
        pendingUpdate = null
        _updateState.value = UpdateUiState.Idle
    }

    /** Appelé quand l'application revient au premier plan (démarrage, retour des réglages Android…). */
    fun onAppResume() {
        val state = _updateState.value
        if (state is UpdateUiState.NeedsPermission) {
            if (Build.VERSION.SDK_INT >= 37 || app.packageManager.canRequestPackageInstalls()) {
                pendingUpdate = state.info
                startUpdate()
            }
        } else {
            checkForUpdates(manual = false)
        }
    }

    // Autorisations et état système

    fun refreshAccessStates() {
        _hasMediaAccess.value = MediaRepository.hasAccess(app)
        val calendarGranted = calendarRepository.hasPermission()
        _hasCalendarPermission.value = calendarGranted
        if (calendarGranted) reloadCalendarPreview()
    }

    private fun reloadCalendarPreview() {
        viewModelScope.launch {
            val days = prefs.currentSettings().calendar.daysAhead
            _calendarPreview.value = calendarRepository.upcomingPreview(days)
        }
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(application) as T
    }
}
