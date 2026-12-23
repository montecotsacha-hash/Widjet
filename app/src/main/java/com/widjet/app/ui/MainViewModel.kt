package com.widjet.app.ui

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.widjet.app.BuildConfig
import com.widjet.app.core.model.AppLanguage
import com.widjet.app.core.model.City
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.core.model.SearchEngine
import com.widjet.app.core.model.ShortcutSlot
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.core.model.WorldClockCatalog
import com.widjet.app.core.model.WorldClockConfig
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.media.MediaRepository
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.preferences.WidgetPreferences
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
import com.widjet.app.widgets.catalog.CatalogLive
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
    data object Settings : Screen
    data class Category(val key: String) : Screen
    data class Config(val type: WidgetType, val widgetKey: String? = null) : Screen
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

    private val _hasUsageAccess = MutableStateFlow(CatalogLive.hasUsageAccess(app))
    val hasUsageAccess: StateFlow<Boolean> = _hasUsageAccess.asStateFlow()

    private val _hasContactsPermission = MutableStateFlow(
        androidx.core.content.ContextCompat.checkSelfPermission(app, android.Manifest.permission.READ_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED,
    )
    val hasContactsPermission: StateFlow<Boolean> = _hasContactsPermission.asStateFlow()

    private val _hasActivityPermission = MutableStateFlow(
        Build.VERSION.SDK_INT < 29 || androidx.core.content.ContextCompat.checkSelfPermission(app, android.Manifest.permission.ACTIVITY_RECOGNITION) == android.content.pm.PackageManager.PERMISSION_GRANTED,
    )
    val hasActivityPermission: StateFlow<Boolean> = _hasActivityPermission.asStateFlow()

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
    fun openConfig(type: WidgetType, widgetKey: String? = null) {
        _screen.value = Screen.Config(type, widgetKey)
    }

    fun openConfigByKey(key: String?) {
        WidgetType.fromKey(key)?.let { openConfig(it) }
    }

    fun openCategory(key: String) {
        if (KadrelCatalog.category(key) != null) _screen.value = Screen.Category(key)
    }

    fun openCategoryByKey(key: String?) {
        if (key != null) openCategory(key)
    }

    fun selectTab(target: Screen) {
        if (target is Screen.Home || target is Screen.Settings) _screen.value = target
    }

    fun goHome() {
        _screen.value = Screen.Home
    }

    fun goBack() {
        _screen.value = when (val current = _screen.value) {
            is Screen.Config -> {
                val cat = KadrelCatalog.categories.firstOrNull { c -> c.widgets.any { it.configType == current.type } }
                if (cat != null) Screen.Category(cat.key) else Screen.Home
            }
            is Screen.Category -> Screen.Home
            is Screen.Settings -> Screen.Home
            Screen.Home -> Screen.Home
        }
    }

    // Apparence et langue
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefs.updateLanguage(language)
            WidgetUpdater.updateAll(app)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.updateTheme { it.copy(mode = mode) } }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefs.updateTheme { it.copy(useDynamicColor = enabled) } }
    }

    fun resetCounters() {
        viewModelScope.launch {
            prefs.resetAllCounters()
            WidgetUpdater.updateAll(app)
        }
    }

    // Météo
    fun setWeatherCity(city: City) {
        viewModelScope.launch {
            prefs.updateWeatherCity(city)
            _cityResults.value = emptyList()
            WidgetUpdater.refreshWeather(app)
            weatherRepository.refresh(force = true)
        }
    }

    fun setWeatherUnit(unit: TemperatureUnit) {
        viewModelScope.launch {
            prefs.updateWeatherUnit(unit)
            WidgetUpdater.updateWeather(app)
        }
    }

    /** Change la ville d'un emplacement d'horloge mondiale ; si la ville est déjà prise, les deux emplacements s'échangent. */
    fun setWorldClockCity(index: Int, cityId: String) {
        viewModelScope.launch {
            prefs.updateWorldClock { config ->
                val ids = WorldClockCatalog.normalizeIds(config.cityIds).toMutableList()
                if (index !in ids.indices) return@updateWorldClock WorldClockConfig(ids)
                val existing = ids.indexOf(cityId)
                when {
                    existing == index -> Unit
                    existing >= 0 -> {
                        val other = ids[index]
                        ids[index] = cityId
                        ids[existing] = other
                    }
                    else -> ids[index] = cityId
                }
                WorldClockConfig(ids)
            }
            WidgetUpdater.updateCategory(app, "world_clock")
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
            WidgetUpdater.updateCategory(app, "calendar")
        }
    }

    fun setCalendarDays(days: Int) {
        viewModelScope.launch {
            prefs.updateCalendar { it.copy(daysAhead = days.coerceIn(1, 14)) }
            WidgetUpdater.updateCategory(app, "calendar")
            reloadCalendarPreview()
        }
    }

    fun setCalendarShowAllDay(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateCalendar { it.copy(showAllDay = enabled) }
            WidgetUpdater.updateCategory(app, "calendar")
            reloadCalendarPreview()
        }
    }

    fun onCalendarPermissionResult(granted: Boolean) {
        _hasCalendarPermission.value = granted
        reloadCalendarPreview()
        viewModelScope.launch { WidgetUpdater.updateCategory(app, "calendar") }
    }

    // Musique
    fun setMusicTitle(title: String) {
        viewModelScope.launch {
            prefs.updateMusic { it.copy(title = title.take(24)) }
            WidgetUpdater.updateCategory(app, "music")
        }
    }

    fun setMusicShowAlbumArt(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateMusic { it.copy(showAlbumArt = enabled) }
            WidgetUpdater.updateCategory(app, "music")
        }
    }

    fun mediaAction(action: String) {
        viewModelScope.launch(Dispatchers.IO) {
            MediaRepository.control(app, action)
            WidgetUpdater.updateCategory(app, "music")
        }
    }

    // Raccourcis
    fun setShortcutsTitle(title: String) {
        viewModelScope.launch {
            prefs.updateShortcuts { it.copy(title = title.take(28)) }
            WidgetUpdater.updateCategory(app, "app")
            WidgetUpdater.updateCategory(app, "folders")
            WidgetUpdater.updateCategory(app, "custom_app")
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
            WidgetUpdater.updateCategory(app, "app")
            WidgetUpdater.updateCategory(app, "folders")
            WidgetUpdater.updateCategory(app, "custom_app")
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
        }
    }

    fun changeHydration(delta: Int) {
        viewModelScope.launch {
            val today = todayKey()
            prefs.updateHydration { config ->
                val base = if (config.date == today) config else config.copy(count = 0, date = today)
                base.copy(count = (base.count + delta).coerceIn(0, 99), date = today)
            }
        }
    }

    fun resetHydration() {
        viewModelScope.launch {
            val today = todayKey()
            prefs.updateHydration { it.copy(count = 0, date = today) }
        }
    }

    fun nextQuote() {
        viewModelScope.launch { prefs.updateQuote { it.copy(index = (it.index + 1) % 10) } }
    }

    fun setQuoteShowAuthor(enabled: Boolean) {
        viewModelScope.launch { prefs.updateQuote { it.copy(showAuthor = enabled) } }
    }

    fun setNoteTitle(title: String) {
        viewModelScope.launch {
            prefs.updateNote { it.copy(title = title.take(24)) }
            WidgetUpdater.updateCategory(app, "notes_lists")
        }
    }

    fun setNoteText(text: String) {
        viewModelScope.launch {
            prefs.updateNote { it.copy(text = text.take(220)) }
            WidgetUpdater.updateCategory(app, "notes_lists")
        }
    }

    fun setNoteListTitle(title: String) {
        viewModelScope.launch {
            prefs.updateNote { it.copy(listTitle = title.take(24)) }
            WidgetUpdater.updateCategory(app, "notes_lists")
        }
    }

    fun setNoteListItems(items: List<String>) {
        val clean = items.map { it.trim().take(32) }.filter { it.isNotEmpty() }.take(6)
        viewModelScope.launch {
            prefs.updateNote { it.copy(listItems = clean) }
            WidgetUpdater.updateCategory(app, "notes_lists")
        }
    }

    fun setPedometerGoal(steps: Int) {
        val goal = com.widjet.app.core.model.SuiviLimits.clampGoal(steps)
        viewModelScope.launch {
            prefs.updatePedometer { it.copy(goalSteps = goal) }
            WidgetUpdater.updateCategory(app, "pedometer")
        }
    }

    fun setCounterLabel(label: String) {
        viewModelScope.launch {
            prefs.updateCounter { it.copy(label = label.take(com.widjet.app.core.model.SuiviLimits.COUNTER_LABEL_MAX)) }
            WidgetUpdater.updateCategory(app, "event_counter")
        }
    }

    fun setPhotoUri(uri: String) {
        viewModelScope.launch {
            prefs.updatePhoto { it.copy(uri = uri) }
            WidgetUpdater.updateCategory(app, "photo")
        }
    }

    fun clearPhoto() {
        viewModelScope.launch {
            prefs.updatePhoto { it.copy(uri = "") }
            WidgetUpdater.updateCategory(app, "photo")
        }
    }

    fun setPhotoCaption(caption: String) {
        viewModelScope.launch {
            prefs.updatePhoto { it.copy(caption = caption.take(40)) }
            WidgetUpdater.updateCategory(app, "photo")
        }
    }

    fun setSearchEngine(engine: SearchEngine) {
        viewModelScope.launch {
            prefs.updateSearch { it.copy(engine = engine) }
            WidgetUpdater.updateCategory(app, "google_search")
        }
    }

    fun setSearchTitle(title: String) {
        viewModelScope.launch {
            prefs.updateSearch { it.copy(title = title.take(24)) }
            WidgetUpdater.updateCategory(app, "google_search")
        }
    }

    fun setMonthStartMonday(enabled: Boolean) {
        viewModelScope.launch {
            prefs.updateMonth { it.copy(startMonday = enabled) }
            WidgetUpdater.updateCategory(app, "calendar")
        }
    }

    fun rollDice() {
        viewModelScope.launch {
            prefs.updateDice { it.copy(value = Random.nextInt(1, 7)) }
            WidgetUpdater.updateCategory(app, "games")
        }
    }

    // Mises à jour
    fun showUpdateInstalled(version: String) {
        _updateState.value = UpdateUiState.Installed(version)
    }

    fun checkForUpdates(manual: Boolean = false) {
        val now = System.currentTimeMillis()
        val state = _updateState.value
        if (!manual) {
            if (now - lastUpdateCheckMs < 30 * 60 * 1000L) return
            if (state is UpdateUiState.Downloading || state is UpdateUiState.Installing || state is UpdateUiState.Checking ||
                state is UpdateUiState.Available || state is UpdateUiState.NeedsPermission || state is UpdateUiState.Failed ||
                state is UpdateUiState.Installed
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
        _hasUsageAccess.value = CatalogLive.hasUsageAccess(app)
        _hasContactsPermission.value = androidx.core.content.ContextCompat.checkSelfPermission(app, android.Manifest.permission.READ_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED
        _hasActivityPermission.value = Build.VERSION.SDK_INT < 29 || androidx.core.content.ContextCompat.checkSelfPermission(app, android.Manifest.permission.ACTIVITY_RECOGNITION) == android.content.pm.PackageManager.PERMISSION_GRANTED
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
