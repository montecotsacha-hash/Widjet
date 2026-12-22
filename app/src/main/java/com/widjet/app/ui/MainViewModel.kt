package com.widjet.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.widjet.app.core.model.City
import com.widjet.app.core.model.Palette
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
import com.widjet.app.data.shortcuts.InstalledApp
import com.widjet.app.data.shortcuts.ShortcutsRepository
import com.widjet.app.data.weather.WeatherRepository
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.widgets.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    init {
        viewModelScope.launch {
            weatherRepository.loadCached()
            weatherRepository.refresh(force = false)
        }
        viewModelScope.launch(Dispatchers.IO) {
            _installedApps.value = ShortcutsRepository.loadInstalledApps(app)
        }
        reloadCalendarPreview()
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
