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
import com.widjet.app.core.model.AppLanguage
import com.widjet.app.core.model.CalendarConfig
import com.widjet.app.core.model.City
import com.widjet.app.core.model.CounterConfig
import com.widjet.app.core.model.DiceConfig
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.MonthConfig
import com.widjet.app.core.model.MusicConfig
import com.widjet.app.core.model.NoteConfig
import com.widjet.app.core.model.PedometerConfig
import com.widjet.app.core.model.PhotoConfig
import com.widjet.app.core.model.QuoteConfig
import com.widjet.app.core.model.SearchConfig
import com.widjet.app.core.model.SearchEngine
import com.widjet.app.core.model.Palette
import com.widjet.app.core.model.ShortcutSlot
import com.widjet.app.core.model.ShortcutType
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.SuiviLimits
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.ThemeSettings
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WeatherConfig
import com.widjet.app.core.model.WorldClockConfig
import com.widjet.app.core.model.WorldClockCatalog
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

    suspend fun updateLanguage(language: AppLanguage) {
        dataStore.edit { it[KeyLanguage] = language.key }
    }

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

    suspend fun updateWorldClock(block: (WorldClockConfig) -> WorldClockConfig) {
        dataStore.edit { prefs -> prefs.writeWorldClock(block(prefs.toWorldClock())) }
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

    suspend fun updateHydration(block: (HydrationConfig) -> HydrationConfig) {
        dataStore.edit { prefs -> prefs.writeHydration(block(prefs.toHydration())) }
    }

    suspend fun updateQuote(block: (QuoteConfig) -> QuoteConfig) {
        dataStore.edit { prefs -> prefs.writeQuote(block(prefs.toQuote())) }
    }

    suspend fun updateNote(block: (NoteConfig) -> NoteConfig) {
        dataStore.edit { prefs -> prefs.writeNote(block(prefs.toNote())) }
    }

    suspend fun updatePedometer(block: (PedometerConfig) -> PedometerConfig) {
        dataStore.edit { prefs -> prefs.writePedometer(block(prefs.toPedometer())) }
    }

    suspend fun updateCounter(block: (CounterConfig) -> CounterConfig) {
        dataStore.edit { prefs -> prefs.writeCounter(block(prefs.toCounter())) }
    }

    suspend fun updatePhoto(block: (PhotoConfig) -> PhotoConfig) {
        dataStore.edit { prefs -> prefs.writePhoto(block(prefs.toPhoto())) }
    }

    suspend fun updateSearch(block: (SearchConfig) -> SearchConfig) {
        dataStore.edit { prefs -> prefs.writeSearch(block(prefs.toSearch())) }
    }

    suspend fun updateMonth(block: (MonthConfig) -> MonthConfig) {
        dataStore.edit { prefs -> prefs.writeMonth(block(prefs.toMonth())) }
    }

    suspend fun updateDice(block: (DiceConfig) -> DiceConfig) {
        dataStore.edit { prefs -> prefs.writeDice(block(prefs.toDice())) }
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

    private fun Preferences.toWorldClock(): WorldClockConfig {
        val raw = this[KeyWorldClock] ?: return WorldClockConfig()
        val ids = raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
        return WorldClockConfig(WorldClockCatalog.normalizeIds(ids))
    }

    private fun MutablePreferences.writeWorldClock(config: WorldClockConfig) {
        this[KeyWorldClock] = WorldClockCatalog.normalizeIds(config.cityIds).joinToString(",")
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

    private fun Preferences.toHydration(): HydrationConfig = HydrationConfig(
        goalGlasses = (this[KeyHydrationGoal] ?: 8).coerceIn(4, 16),
        count = (this[KeyHydrationCount] ?: 0).coerceIn(0, 99),
        date = this[KeyHydrationDate] ?: "",
    )

    private fun MutablePreferences.writeHydration(config: HydrationConfig) {
        this[KeyHydrationGoal] = config.goalGlasses.coerceIn(4, 16)
        this[KeyHydrationCount] = config.count.coerceIn(0, 99)
        this[KeyHydrationDate] = config.date
    }

    private fun Preferences.toQuote(): QuoteConfig = QuoteConfig(
        index = (this[KeyQuoteIndex] ?: 0).coerceAtLeast(0),
        showAuthor = this[KeyQuoteAuthor] ?: true,
    )

    private fun MutablePreferences.writeQuote(config: QuoteConfig) {
        this[KeyQuoteIndex] = config.index.coerceAtLeast(0)
        this[KeyQuoteAuthor] = config.showAuthor
    }

    private fun Preferences.toNote(): NoteConfig = NoteConfig(
        title = this[KeyNoteTitle] ?: "Ma note",
        text = this[KeyNoteText] ?: "Touchez pour écrire votre première note.",
        listTitle = this[KeyNoteListTitle] ?: "",
        listItems = (this[KeyNoteListItems] ?: "").split("\n").map { it.trim() }.filter { it.isNotEmpty() }.take(6),
    )

    private fun MutablePreferences.writeNote(config: NoteConfig) {
        this[KeyNoteTitle] = config.title
        this[KeyNoteText] = config.text
        this[KeyNoteListTitle] = config.listTitle
        this[KeyNoteListItems] = config.listItems.map { it.trim() }.filter { it.isNotEmpty() }.take(6).joinToString("\n")
    }

    private fun Preferences.toPedometer(): PedometerConfig = PedometerConfig(
        goalSteps = SuiviLimits.clampGoal(this[KeyPedometerGoal] ?: SuiviLimits.PEDOMETER_GOAL_DEFAULT),
    )

    private fun MutablePreferences.writePedometer(config: PedometerConfig) {
        this[KeyPedometerGoal] = SuiviLimits.clampGoal(config.goalSteps)
    }

    private fun Preferences.toCounter(): CounterConfig = CounterConfig(
        label = this[KeyCounterLabel] ?: "",
    )

    private fun MutablePreferences.writeCounter(config: CounterConfig) {
        this[KeyCounterLabel] = config.label.take(SuiviLimits.COUNTER_LABEL_MAX)
    }

    private fun Preferences.toPhoto(): PhotoConfig = PhotoConfig(
        uri = this[KeyPhotoUri] ?: "",
        caption = this[KeyPhotoCaption] ?: "",
    )

    private fun MutablePreferences.writePhoto(config: PhotoConfig) {
        this[KeyPhotoUri] = config.uri
        this[KeyPhotoCaption] = config.caption
    }

    private fun Preferences.toSearch(): SearchConfig = SearchConfig(
        title = this[KeySearchTitle] ?: "Rechercher",
        engine = SearchEngine.fromKey(this[KeySearchEngine]),
    )

    private fun MutablePreferences.writeSearch(config: SearchConfig) {
        this[KeySearchTitle] = config.title
        this[KeySearchEngine] = config.engine.key
    }

    private fun Preferences.toMonth(): MonthConfig = MonthConfig(
        startMonday = this[KeyMonthMonday] ?: true,
    )

    private fun MutablePreferences.writeMonth(config: MonthConfig) {
        this[KeyMonthMonday] = config.startMonday
    }

    private fun Preferences.toDice(): DiceConfig = DiceConfig(
        value = (this[KeyDiceValue] ?: 5).coerceIn(1, 6),
    )

    private fun MutablePreferences.writeDice(config: DiceConfig) {
        this[KeyDiceValue] = config.value.coerceIn(1, 6)
    }

    private fun Preferences.toUserSettings(): UserSettings = UserSettings(
        language = AppLanguage.fromKey(this[KeyLanguage]),
        theme = toTheme(),
        weather = WeatherConfig(city = toCity(), unit = TemperatureUnit.fromKey(this[KeyWeatherUnit])),
        worldClock = toWorldClock(),
        calendar = toCalendar(),
        music = toMusic(),
        shortcuts = toShortcuts(),
        hydration = toHydration(),
        quote = toQuote(),
        note = toNote(),
        photo = toPhoto(),
        search = toSearch(),
        month = toMonth(),
        dice = toDice(),
        pedometer = toPedometer(),
        counter = toCounter(),
    )

    // ---- État interactif des widgets Kadrel ----

    suspend fun counter(key: String): Int = dataStore.data.first()[intPreferencesKey("counter_$key")] ?: 0
    suspend fun allCounters(): Map<String, Int> = dataStore.data.first().asMap()
        .filterKeys { it.name.startsWith("counter_kad_") }
        .mapNotNull { (k, v) -> (v as? Int)?.let { k.name.removePrefix("counter_") to it } }
        .toMap()

    suspend fun changeCounter(key: String, delta: Int, reset: Boolean = false): Int {
        var result = 0
        dataStore.edit { prefs ->
            val k = intPreferencesKey("counter_$key")
            val value = if (reset) 0 else ((prefs[k] ?: 0) + delta).coerceIn(0, 99999)
            prefs[k] = value
            result = value
        }
        return result
    }

    suspend fun resetAllCounters() {
        dataStore.edit { prefs ->
            val keys = prefs.asMap().keys.filter { it.name.startsWith("counter_kad_") }
            keys.forEach { prefs.remove(it) }
        }
    }

    suspend fun intState(name: String, default: Int = 0): Int =
        dataStore.data.first()[intPreferencesKey("state_$name")] ?: default

    suspend fun setIntState(name: String, value: Int) {
        dataStore.edit { it[intPreferencesKey("state_$name")] = value }
    }

    suspend fun stringState(name: String, default: String = ""): String =
        dataStore.data.first()[stringPreferencesKey("state_$name")] ?: default

    suspend fun setStringState(name: String, value: String) {
        dataStore.edit { it[stringPreferencesKey("state_$name")] = value }
    }

    suspend fun allIntStates(prefix: String): Map<String, Int> = dataStore.data.first().asMap()
        .filterKeys { it.name.startsWith("state_$prefix") }
        .mapNotNull { (k, v) -> (v as? Int)?.let { k.name.removePrefix("state_$prefix") to it } }
        .toMap()

    suspend fun allStringStates(prefix: String): Map<String, String> = dataStore.data.first().asMap()
        .filterKeys { it.name.startsWith("state_$prefix") }
        .mapNotNull { (k, v) -> (v as? String)?.let { k.name.removePrefix("state_$prefix") to it } }
        .toMap()

    suspend fun boolFlag(name: String, default: Boolean = false): Boolean =
        dataStore.data.first()[booleanPreferencesKey("flag_$name")] ?: default

    suspend fun setBoolFlag(name: String, value: Boolean) {
        dataStore.edit { it[booleanPreferencesKey("flag_$name")] = value }
    }

    private companion object {
        val KeyLanguage = stringPreferencesKey("app_language")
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
        val KeyWorldClock = stringPreferencesKey("world_clock_ids")

        val KeyCalendarTitle = stringPreferencesKey("calendar_title")
        val KeyCalendarDays = intPreferencesKey("calendar_days")
        val KeyCalendarAllDay = booleanPreferencesKey("calendar_all_day")

        val KeyMusicTitle = stringPreferencesKey("music_title")
        val KeyMusicArt = booleanPreferencesKey("music_art")

        val KeyShortcuts = stringPreferencesKey("shortcuts_json")

        val KeyHydrationGoal = intPreferencesKey("hydration_goal")
        val KeyHydrationCount = intPreferencesKey("hydration_count")
        val KeyHydrationDate = stringPreferencesKey("hydration_date")
        val KeyQuoteIndex = intPreferencesKey("quote_index")
        val KeyQuoteAuthor = booleanPreferencesKey("quote_author")
        val KeyNoteTitle = stringPreferencesKey("note_title")
        val KeyNoteText = stringPreferencesKey("note_text")
        val KeyNoteListTitle = stringPreferencesKey("note_list_title")
        val KeyNoteListItems = stringPreferencesKey("note_list_items")
        val KeyPedometerGoal = intPreferencesKey("pedometer_goal")
        val KeyCounterLabel = stringPreferencesKey("counter_label")
        val KeyPhotoUri = stringPreferencesKey("photo_uri")
        val KeyPhotoCaption = stringPreferencesKey("photo_caption")
        val KeySearchTitle = stringPreferencesKey("search_title")
        val KeySearchEngine = stringPreferencesKey("search_engine")
        val KeyMonthMonday = booleanPreferencesKey("month_monday")
        val KeyDiceValue = intPreferencesKey("dice_value")

        val KeyWeatherCache = stringPreferencesKey("weather_cache_json")
        val KeyWeatherCacheTime = longPreferencesKey("weather_cache_time")
    }
}
