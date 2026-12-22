package com.widjet.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.widjet.app.core.model.CalendarConfig
import com.widjet.app.core.model.City
import com.widjet.app.core.model.MusicConfig
import com.widjet.app.core.model.Palette
import com.widjet.app.core.model.ShortcutSlot
import com.widjet.app.core.model.ShortcutType
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.ThemeSettings
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WeatherConfig
import com.widjet.app.data.weather.WeatherSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.widjetDataStore: DataStore<Preferences> by preferencesDataStore(name = "widjet_preferences")

class WidgetPreferences(private val context: Context) {

    private val dataStore = context.applicationContext.widjetDataStore

    val settings: Flow<UserSettings> = dataStore.data
        .map { it.toUserSettings() }
        .distinctUntilChanged()

    suspend fun currentSettings(): UserSettings = dataStore.data.first().toUserSettings()

    suspend fun updateTheme(block: (ThemeSettings) -> ThemeSettings) {
        dataStore.edit { prefs -> prefs.writeTheme(block(prefs.toTheme())) }
    }

    suspend fun updateWeatherCity(city: City) {
        dataStore.edit { prefs ->
            prefs[KeyCityId] = city.id
            prefs[KeyCityName] = city.name
            prefs[KeyCityCountry] = city.country
            prefs[KeyCityAdmin1] = city.admin1
            prefs[KeyCityLat] = city.latitude
            prefs[KeyCityLon] = city.longitude
        }
    }

    suspend fun updateWeatherUnit(unit: TemperatureUnit) {
        dataStore.edit { it[KeyWeatherUnit] = unit.key }
    }

    suspend fun updateCalendar(block: (CalendarConfig) -> CalendarConfig) {
        dataStore.edit { prefs -> prefs.writeCalendar(block(prefs.toCalendar())) }
    }

    suspend fun updateMusic(block: (MusicConfig) -> MusicConfig) {
        dataStore.edit { prefs -> prefs.writeMusic(block(prefs.toMusic())) }
    }

    suspend fun updateShortcuts(block: (ShortcutsConfig) -> ShortcutsConfig) {
        dataStore.edit { prefs -> prefs[KeyShortcuts] = encodeShortcuts(block(prefs.toShortcuts())) }
    }

    suspend fun saveWeatherSnapshot(snapshot: WeatherSnapshot) {
        dataStore.edit { prefs ->
            prefs[KeyWeatherCache] = snapshot.toJson()
            prefs[KeyWeatherCacheTime] = snapshot.updatedAt
        }
    }

    suspend fun loadWeatherSnapshot(): WeatherSnapshot? {
        val prefs = dataStore.data.first()
        return WeatherSnapshot.fromJson(prefs[KeyWeatherCache])
    }

    private fun Preferences.toTheme(): ThemeSettings = ThemeSettings(
        useDynamicColor = this[KeyDynamicColor] ?: true,
        palette = Palette.fromKey(this[KeyPalette]),
        mode = ThemeMode.fromKey(this[KeyThemeMode]),
    )

    private fun MutablePreferences.writeTheme(theme: ThemeSettings) {
        this[KeyDynamicColor] = theme.useDynamicColor
        this[KeyPalette] = theme.palette.key
        this[KeyThemeMode] = theme.mode.key
    }

    private fun Preferences.toCalendar(): CalendarConfig = CalendarConfig(
        title = this[KeyCalendarTitle] ?: "Mon agenda",
        daysAhead = (this[KeyCalendarDays] ?: 7).coerceIn(1, 14),
        showAllDay = this[KeyCalendarAllDay] ?: true,
    )

    private fun MutablePreferences.writeCalendar(config: CalendarConfig) {
        this[KeyCalendarTitle] = config.title
        this[KeyCalendarDays] = config.daysAhead.coerceIn(1, 14)
        this[KeyCalendarAllDay] = config.showAllDay
    }

    private fun Preferences.toMusic(): MusicConfig = MusicConfig(
        title = this[KeyMusicTitle] ?: "À l'écoute",
        showAlbumArt = this[KeyMusicArt] ?: true,
    )

    private fun MutablePreferences.writeMusic(config: MusicConfig) {
        this[KeyMusicTitle] = config.title
        this[KeyMusicArt] = config.showAlbumArt
    }

    private fun Preferences.toCity(): City {
        val saved = this[KeyCityId]
        if (saved == null) return City.Paris
        return City(
            id = saved,
            name = this[KeyCityName] ?: "Paris",
            country = this[KeyCityCountry] ?: "France",
            latitude = this[KeyCityLat] ?: City.Paris.latitude,
            longitude = this[KeyCityLon] ?: City.Paris.longitude,
            admin1 = this[KeyCityAdmin1] ?: "",
        )
    }

    private fun Preferences.toShortcuts(): ShortcutsConfig {
        val raw = this[KeyShortcuts] ?: return ShortcutsConfig()
        return runCatching {
            val root = JSONObject(raw)
            val array = root.optJSONArray("slots") ?: JSONArray()
            val slots = mutableListOf<ShortcutSlot>()
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                slots += ShortcutSlot(
                    label = item.optString("label"),
                    type = if (item.optString("type") == ShortcutType.APP.name) ShortcutType.APP else ShortcutType.ACTION,
                    key = item.optString("key"),
                    className = item.optString("className"),
                )
            }
            val normalized = normalizeSlots(slots)
            ShortcutsConfig(
                title = root.optString("title").ifBlank { "Accès rapides" },
                slots = normalized,
            )
        }.getOrDefault(ShortcutsConfig())
    }

    private fun encodeShortcuts(config: ShortcutsConfig): String = JSONObject().apply {
        put("title", config.title)
        put("slots", JSONArray().apply {
            normalizeSlots(config.slots).forEach { slot ->
                put(JSONObject().apply {
                    put("label", slot.label)
                    put("type", slot.type.name)
                    put("key", slot.key)
                    put("className", slot.className)
                })
            }
        })
    }.toString()

    private fun normalizeSlots(slots: List<ShortcutSlot>): List<ShortcutSlot> {
        val defaults = ShortcutsConfig.DEFAULT_SLOTS
        return List(4) { index -> slots.getOrElse(index) { defaults[index] } }
    }

    private fun Preferences.toUserSettings(): UserSettings = UserSettings(
        theme = toTheme(),
        weather = WeatherConfig(city = toCity(), unit = TemperatureUnit.fromKey(this[KeyWeatherUnit])),
        calendar = toCalendar(),
        music = toMusic(),
        shortcuts = toShortcuts(),
    )

    private companion object {
        val KeyDynamicColor = booleanPreferencesKey("theme_dynamic")
        val KeyPalette = stringPreferencesKey("theme_palette")
        val KeyThemeMode = stringPreferencesKey("theme_mode")

        val KeyCityId = stringPreferencesKey("weather_city_id")
        val KeyCityName = stringPreferencesKey("weather_city_name")
        val KeyCityCountry = stringPreferencesKey("weather_city_country")
        val KeyCityAdmin1 = stringPreferencesKey("weather_city_admin1")
        val KeyCityLat = doublePreferencesKey("weather_city_lat")
        val KeyCityLon = doublePreferencesKey("weather_city_lon")
        val KeyWeatherUnit = stringPreferencesKey("weather_unit")

        val KeyCalendarTitle = stringPreferencesKey("calendar_title")
        val KeyCalendarDays = intPreferencesKey("calendar_days")
        val KeyCalendarAllDay = booleanPreferencesKey("calendar_all_day")

        val KeyMusicTitle = stringPreferencesKey("music_title")
        val KeyMusicArt = booleanPreferencesKey("music_art")

        val KeyShortcuts = stringPreferencesKey("shortcuts_json")

        val KeyWeatherCache = stringPreferencesKey("weather_cache_json")
        val KeyWeatherCacheTime = longPreferencesKey("weather_cache_time")
    }
}
