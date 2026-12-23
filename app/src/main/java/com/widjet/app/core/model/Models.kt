package com.widjet.app.core.model

import androidx.annotation.DrawableRes
import com.widjet.app.R

enum class WidgetType(
    val key: String,
    val title: String,
    val shortTitle: String,
    val description: String,
    val providerClassName: String,
) {
    WEATHER(
        key = "weather",
        title = "Météo animée",
        shortTitle = "Météo",
        description = "Conditions actuelles, prévisions horaires et ressenti, avec une météo animée.",
        providerClassName = "com.widjet.app.widgets.weather.WeatherWidgetReceiver",
    ),
    CALENDAR(
        key = "calendar",
        title = "Agenda intelligent",
        shortTitle = "Agenda",
        description = "Vos prochains rendez-vous, avec navigation jour par jour.",
        providerClassName = "com.widjet.app.widgets.calendar.CalendarWidgetReceiver",
    ),
    MUSIC(
        key = "music",
        title = "Lecteur de musique",
        shortTitle = "Musique",
        description = "Pochette, titre et commandes de lecture pour votre musique en cours.",
        providerClassName = "com.widjet.app.widgets.music.MusicWidgetReceiver",
    ),
    SHORTCUTS(
        key = "shortcuts",
        title = "Raccourcis personnalisables",
        shortTitle = "Raccourcis",
        description = "Quatre accès directs vers vos applications et actions préférées.",
        providerClassName = "com.widjet.app.widgets.shortcuts.ShortcutsWidgetReceiver",
    ),
    BATTERY(
        key = "battery",
        title = "Batterie",
        shortTitle = "Batterie",
        description = "Le niveau de votre batterie et son état de charge, en un coup d'œil.",
        providerClassName = "com.widjet.app.widgets.extra.BatteryWidgetReceiver",
    ),
    SYSTEM(
        key = "system",
        title = "État du système",
        shortTitle = "Système",
        description = "Batterie, stockage et mémoire libre de votre téléphone.",
        providerClassName = "com.widjet.app.widgets.extra.SystemWidgetReceiver",
    ),
    HYDRATION(
        key = "hydration",
        title = "Hydratation",
        shortTitle = "Hydratation",
        description = "Suivez vos verres d'eau du jour avec deux boutons simples.",
        providerClassName = "com.widjet.app.widgets.extra.HydrationWidgetReceiver",
    ),
    QUOTE(
        key = "quote",
        title = "Citation du jour",
        shortTitle = "Citation",
        description = "Une citation inspirante à changer d'un simple toucher.",
        providerClassName = "com.widjet.app.widgets.extra.QuoteWidgetReceiver",
    ),
    NOTE(
        key = "note",
        title = "Bloc-notes",
        shortTitle = "Note",
        description = "Gardez une pensée ou une liste sous les yeux sur votre écran d'accueil.",
        providerClassName = "com.widjet.app.widgets.extra.NoteWidgetReceiver",
    ),
    PHOTO(
        key = "photo",
        title = "Cadre photo",
        shortTitle = "Photo",
        description = "Affichez votre photo préférée avec une légende personnalisée.",
        providerClassName = "com.widjet.app.widgets.extra.PhotoWidgetReceiver",
    ),
    SEARCH(
        key = "search",
        title = "Recherche rapide",
        shortTitle = "Recherche",
        description = "Un raccourci de recherche vers Google, Wikipédia, YouTube ou Maps.",
        providerClassName = "com.widjet.app.widgets.extra.SearchWidgetReceiver",
    ),
    MONTH(
        key = "month",
        title = "Calendrier du mois",
        shortTitle = "Mois",
        description = "Le mois en cours en un coup d'œil, avec le jour d'aujourd'hui mis en avant.",
        providerClassName = "com.widjet.app.widgets.extra.MonthWidgetReceiver",
    ),
    DICE(
        key = "dice",
        title = "Dé à jouer",
        shortTitle = "Dé",
        description = "Un dé interactif : touchez-le pour lancer un nouveau chiffre de 1 à 6.",
        providerClassName = "com.widjet.app.widgets.extra.DiceWidgetReceiver",
    ),
    WORLD_CLOCK(
        key = "world_clock",
        title = "Horloge mondiale",
        shortTitle = "Horloge mondiale",
        description = "Trois villes, trois fuseaux horaires, l'heure de chacun en direct.",
        providerClassName = "com.widjet.app.widgets.catalog.Kad101Receiver",
    ),
    PEDOMETER(
        key = "pedometer",
        title = "Podomètre",
        shortTitle = "Podomètre",
        description = "Votre objectif de pas et votre activité du jour.",
        providerClassName = "com.widjet.app.widgets.catalog.Kad276Receiver",
    ),
    COUNTER(
        key = "counter",
        title = "Compteur d'événements",
        shortTitle = "Compteur",
        description = "Le compteur d'événements et son nom personnalisé.",
        providerClassName = "com.widjet.app.widgets.catalog.Kad136Receiver",
    );

    companion object {
        fun fromKey(key: String?): WidgetType? = entries.firstOrNull { it.key == key }
    }
}

/** Rayons de la galerie : chaque catégorie regroupe ses widgets. */
enum class WidgetCategory(
    val key: String,
    val number: String,
    val title: String,
    val subtitle: String,
    val widgets: List<WidgetType>,
) {
    WEATHER("weather", "01", "Météo", "Le temps qu'il fait, en un regard.", listOf(WidgetType.WEATHER)),
    AGENDA("agenda", "02", "Agenda & mois", "Vos rendez-vous et le calendrier.", listOf(WidgetType.CALENDAR, WidgetType.MONTH)),
    MUSIC("music", "03", "Musique", "Ce que vous écoutez, en direct.", listOf(WidgetType.MUSIC)),
    ESSENTIALS("essentials", "04", "Essentiels", "Raccourcis, recherche et état du téléphone.", listOf(WidgetType.SHORTCUTS, WidgetType.SEARCH, WidgetType.BATTERY, WidgetType.SYSTEM)),
    PERSONAL("personal", "05", "Personnel", "Bien-être, notes, souvenirs et jeu.", listOf(WidgetType.HYDRATION, WidgetType.QUOTE, WidgetType.NOTE, WidgetType.PHOTO, WidgetType.DICE));

    companion object {
        fun fromKey(key: String?): WidgetCategory? = entries.firstOrNull { it.key == key }
        fun of(type: WidgetType): WidgetCategory = entries.first { type in it.widgets }
    }
}

enum class AppLanguage(val key: String, val label: String, val nativeLabel: String) {
    FR("fr", "Français", "Français"),
    EN("en", "Anglais", "English");

    companion object {
        fun fromKey(key: String?): AppLanguage = entries.firstOrNull { it.key == key } ?: FR
    }
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "Système"),
    LIGHT("light", "Clair"),
    DARK("dark", "Sombre");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class Palette(val key: String, val label: String) {
    OCEAN("ocean", "Océan"),
    FOREST("forest", "Forêt"),
    SUNSET("sunset", "Corail"),
    BERRY("berry", "Baies"),
    VIOLET("violet", "Violet"),
    GRAPHITE("graphite", "Graphite");

    companion object {
        fun fromKey(key: String?): Palette = entries.firstOrNull { it.key == key } ?: OCEAN
    }
}

enum class TemperatureUnit(val key: String, val label: String, val symbol: String) {
    CELSIUS("c", "Celsius", "°C"),
    FAHRENHEIT("f", "Fahrenheit", "°F");

    companion object {
        fun fromKey(key: String?): TemperatureUnit = entries.firstOrNull { it.key == key } ?: CELSIUS
    }
}

data class City(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val admin1: String = "",
) {
    val fullLabel: String
        get() = listOf(admin1, country).filter { it.isNotBlank() }.joinToString(", ").ifBlank { country }

    companion object {
        val Paris = City("paris", "Paris", "France", 48.8566, 2.3522, "Île-de-France")
    }
}

object CityCatalog {
    val popular: List<City> = listOf(
        City.Paris,
        City("lyon", "Lyon", "France", 45.7640, 4.8357, "Auvergne-Rhône-Alpes"),
        City("marseille", "Marseille", "France", 43.2965, 5.3698, "Provence-Alpes-Côte d'Azur"),
        City("bordeaux", "Bordeaux", "France", 44.8378, -0.5792, "Nouvelle-Aquitaine"),
        City("toulouse", "Toulouse", "France", 43.6047, 1.4442, "Occitanie"),
        City("lille", "Lille", "France", 50.6292, 3.0573, "Hauts-de-France"),
        City("nantes", "Nantes", "France", 47.2184, -1.5536, "Pays de la Loire"),
        City("strasbourg", "Strasbourg", "France", 48.5734, 7.7521, "Grand Est"),
        City("nice", "Nice", "France", 43.7102, 7.2620, "Provence-Alpes-Côte d'Azur"),
        City("rennes", "Rennes", "France", 48.1173, -1.6778, "Bretagne"),
        City("bruxelles", "Bruxelles", "Belgique", 50.8503, 4.3517, "Bruxelles-Capitale"),
        City("geneve", "Genève", "Suisse", 46.2044, 6.1432, "Genève"),
        City("montreal", "Montréal", "Canada", 45.5019, -73.5674, "Québec"),
        City("dakar", "Dakar", "Sénégal", 14.7167, -17.4677, "Dakar"),
        City("abidjan", "Abidjan", "Côte d'Ivoire", 5.3600, -4.0083, "Lagunes"),
        City("casablanca", "Casablanca", "Maroc", 33.5731, -7.5898, "Casablanca-Settat"),
    )
}

data class WorldClockCity(
    val id: String,
    val nameFr: String,
    val nameEn: String,
    val countryFr: String,
    val countryEn: String,
    val zone: String,
) {
    fun name(fr: Boolean) = if (fr) nameFr else nameEn
    fun country(fr: Boolean) = if (fr) countryFr else countryEn
}

/** Villes proposées pour les widgets Horloge mondiale (60 villes, 54 fuseaux). */
object WorldClockCatalog {
    val defaults: List<String> = listOf("paris", "new_york", "tokyo")

    val cities: List<WorldClockCity> = listOf(
        // Europe
        WorldClockCity("paris", "Paris", "Paris", "France", "France", "Europe/Paris"),
        WorldClockCity("londres", "Londres", "London", "Royaume-Uni", "United Kingdom", "Europe/London"),
        WorldClockCity("lisbonne", "Lisbonne", "Lisbon", "Portugal", "Portugal", "Europe/Lisbon"),
        WorldClockCity("madrid", "Madrid", "Madrid", "Espagne", "Spain", "Europe/Madrid"),
        WorldClockCity("barcelone", "Barcelone", "Barcelona", "Espagne", "Spain", "Europe/Madrid"),
        WorldClockCity("berlin", "Berlin", "Berlin", "Allemagne", "Germany", "Europe/Berlin"),
        WorldClockCity("rome", "Rome", "Rome", "Italie", "Italy", "Europe/Rome"),
        WorldClockCity("amsterdam", "Amsterdam", "Amsterdam", "Pays-Bas", "Netherlands", "Europe/Amsterdam"),
        WorldClockCity("bruxelles", "Bruxelles", "Brussels", "Belgique", "Belgium", "Europe/Brussels"),
        WorldClockCity("geneve", "Genève", "Geneva", "Suisse", "Switzerland", "Europe/Zurich"),
        WorldClockCity("vienne", "Vienne", "Vienna", "Autriche", "Austria", "Europe/Vienna"),
        WorldClockCity("stockholm", "Stockholm", "Stockholm", "Suède", "Sweden", "Europe/Stockholm"),
        WorldClockCity("oslo", "Oslo", "Oslo", "Norvège", "Norway", "Europe/Oslo"),
        WorldClockCity("copenhague", "Copenhague", "Copenhagen", "Danemark", "Denmark", "Europe/Copenhagen"),
        WorldClockCity("helsinki", "Helsinki", "Helsinki", "Finlande", "Finland", "Europe/Helsinki"),
        WorldClockCity("athenes", "Athènes", "Athens", "Grèce", "Greece", "Europe/Athens"),
        WorldClockCity("dublin", "Dublin", "Dublin", "Irlande", "Ireland", "Europe/Dublin"),
        WorldClockCity("varsovie", "Varsovie", "Warsaw", "Pologne", "Poland", "Europe/Warsaw"),
        WorldClockCity("prague", "Prague", "Prague", "Tchéquie", "Czechia", "Europe/Prague"),
        WorldClockCity("moscou", "Moscou", "Moscow", "Russie", "Russia", "Europe/Moscow"),
        WorldClockCity("istanbul", "Istanbul", "Istanbul", "Turquie", "Türkiye", "Europe/Istanbul"),
        WorldClockCity("reykjavik", "Reykjavik", "Reykjavik", "Islande", "Iceland", "Atlantic/Reykjavik"),
        // Amériques
        WorldClockCity("new_york", "New York", "New York", "États-Unis", "United States", "America/New_York"),
        WorldClockCity("montreal", "Montréal", "Montreal", "Canada", "Canada", "America/Toronto"),
        WorldClockCity("toronto", "Toronto", "Toronto", "Canada", "Canada", "America/Toronto"),
        WorldClockCity("chicago", "Chicago", "Chicago", "États-Unis", "United States", "America/Chicago"),
        WorldClockCity("los_angeles", "Los Angeles", "Los Angeles", "États-Unis", "United States", "America/Los_Angeles"),
        WorldClockCity("san_francisco", "San Francisco", "San Francisco", "États-Unis", "United States", "America/Los_Angeles"),
        WorldClockCity("miami", "Miami", "Miami", "États-Unis", "United States", "America/New_York"),
        WorldClockCity("mexico", "Mexico", "Mexico City", "Mexique", "Mexico", "America/Mexico_City"),
        WorldClockCity("sao_paulo", "São Paulo", "São Paulo", "Brésil", "Brazil", "America/Sao_Paulo"),
        WorldClockCity("buenos_aires", "Buenos Aires", "Buenos Aires", "Argentine", "Argentina", "America/Argentina/Buenos_Aires"),
        WorldClockCity("lima", "Lima", "Lima", "Pérou", "Peru", "America/Lima"),
        WorldClockCity("bogota", "Bogota", "Bogotá", "Colombie", "Colombia", "America/Bogota"),
        WorldClockCity("santiago", "Santiago", "Santiago", "Chili", "Chile", "America/Santiago"),
        WorldClockCity("honolulu", "Honolulu", "Honolulu", "États-Unis", "United States", "Pacific/Honolulu"),
        // Afrique et Moyen-Orient
        WorldClockCity("dakar", "Dakar", "Dakar", "Sénégal", "Senegal", "Africa/Dakar"),
        WorldClockCity("abidjan", "Abidjan", "Abidjan", "Côte d'Ivoire", "Ivory Coast", "Africa/Abidjan"),
        WorldClockCity("casablanca", "Casablanca", "Casablanca", "Maroc", "Morocco", "Africa/Casablanca"),
        WorldClockCity("le_caire", "Le Caire", "Cairo", "Égypte", "Egypt", "Africa/Cairo"),
        WorldClockCity("lagos", "Lagos", "Lagos", "Nigéria", "Nigeria", "Africa/Lagos"),
        WorldClockCity("nairobi", "Nairobi", "Nairobi", "Kenya", "Kenya", "Africa/Nairobi"),
        WorldClockCity("johannesburg", "Johannesburg", "Johannesburg", "Afrique du Sud", "South Africa", "Africa/Johannesburg"),
        WorldClockCity("dubai", "Dubaï", "Dubai", "Émirats arabes unis", "United Arab Emirates", "Asia/Dubai"),
        WorldClockCity("riyad", "Riyad", "Riyadh", "Arabie saoudite", "Saudi Arabia", "Asia/Riyadh"),
        WorldClockCity("tel_aviv", "Tel-Aviv", "Tel Aviv", "Israël", "Israel", "Asia/Jerusalem"),
        WorldClockCity("beyrouth", "Beyrouth", "Beirut", "Liban", "Lebanon", "Asia/Beirut"),
        // Asie et Océanie
        WorldClockCity("tokyo", "Tokyo", "Tokyo", "Japon", "Japan", "Asia/Tokyo"),
        WorldClockCity("seoul", "Séoul", "Seoul", "Corée du Sud", "South Korea", "Asia/Seoul"),
        WorldClockCity("pekin", "Pékin", "Beijing", "Chine", "China", "Asia/Shanghai"),
        WorldClockCity("shanghai", "Shanghai", "Shanghai", "Chine", "China", "Asia/Shanghai"),
        WorldClockCity("hong_kong", "Hong Kong", "Hong Kong", "Hong Kong", "Hong Kong", "Asia/Hong_Kong"),
        WorldClockCity("singapour", "Singapour", "Singapore", "Singapour", "Singapore", "Asia/Singapore"),
        WorldClockCity("bangkok", "Bangkok", "Bangkok", "Thaïlande", "Thailand", "Asia/Bangkok"),
        WorldClockCity("jakarta", "Jakarta", "Jakarta", "Indonésie", "Indonesia", "Asia/Jakarta"),
        WorldClockCity("mumbai", "Mumbai", "Mumbai", "Inde", "India", "Asia/Kolkata"),
        WorldClockCity("new_delhi", "New Delhi", "New Delhi", "Inde", "India", "Asia/Kolkata"),
        WorldClockCity("sydney", "Sydney", "Sydney", "Australie", "Australia", "Australia/Sydney"),
        WorldClockCity("melbourne", "Melbourne", "Melbourne", "Australie", "Australia", "Australia/Melbourne"),
        WorldClockCity("auckland", "Auckland", "Auckland", "Nouvelle-Zélande", "New Zealand", "Pacific/Auckland"),
    )

    private val byId: Map<String, WorldClockCity> = cities.associateBy { it.id }

    fun city(id: String): WorldClockCity? = byId[id]

    fun search(query: String, fr: Boolean): List<WorldClockCity> {
        val q = fold(query)
        if (q.isBlank()) return cities
        return cities.filter { fold(it.name(fr)).contains(q) || fold(it.country(fr)).contains(q) || fold(it.id).contains(q) }
    }

    /** Trois identifiants valides et distincts, complétés par les villes par défaut. */
    fun normalizeIds(ids: List<String>): List<String> {
        val out = mutableListOf<String>()
        ids.forEach { id ->
            val city = byId[id] ?: return@forEach
            if (city.id !in out && out.size < 3) out += city.id
        }
        defaults.forEach { id -> if (out.size < 3 && id !in out) out += id }
        return out.take(3)
    }

    private fun fold(text: String): String =
        java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .lowercase()
            .replace('_', ' ')
            .trim()
}

data class WorldClockConfig(val cityIds: List<String> = WorldClockCatalog.defaults) {
    fun resolved(): List<WorldClockCity> = WorldClockCatalog.normalizeIds(cityIds).mapNotNull { WorldClockCatalog.city(it) }
}

data class ThemeSettings(
    val useDynamicColor: Boolean = true,
    val palette: Palette = Palette.OCEAN,
    val mode: ThemeMode = ThemeMode.SYSTEM,
)

data class WeatherConfig(
    val city: City = City.Paris,
    val unit: TemperatureUnit = TemperatureUnit.CELSIUS,
)

data class CalendarConfig(
    val title: String = "Mon agenda",
    val daysAhead: Int = 7,
    val showAllDay: Boolean = true,
)

data class MusicConfig(
    val title: String = "À l'écoute",
    val showAlbumArt: Boolean = true,
)

enum class ShortcutType { ACTION, APP }

data class QuickAction(
    val key: String,
    val defaultLabel: String,
    @DrawableRes val iconRes: Int,
) {
    companion object {
        val Phone = QuickAction("phone", "Téléphone", R.drawable.ic_shortcut_phone)
        val Messages = QuickAction("messages", "Messages", R.drawable.ic_shortcut_messages)
        val Camera = QuickAction("camera", "Caméra", R.drawable.ic_shortcut_camera)
        val Browser = QuickAction("browser", "Internet", R.drawable.ic_shortcut_browser)
        val Clock = QuickAction("clock", "Horloge", R.drawable.ic_shortcut_clock)
        val Calculator = QuickAction("calculator", "Calculatrice", R.drawable.ic_shortcut_calculator)
        val Email = QuickAction("email", "E-mail", R.drawable.ic_shortcut_email)
        val Settings = QuickAction("settings", "Réglages", R.drawable.ic_shortcut_settings)

        val all: List<QuickAction> = listOf(Phone, Messages, Camera, Browser, Clock, Calculator, Email, Settings)

        fun fromKey(key: String?): QuickAction? = all.firstOrNull { it.key == key }
    }
}

data class ShortcutSlot(
    val label: String,
    val type: ShortcutType = ShortcutType.ACTION,
    val key: String = QuickAction.Phone.key,
    val className: String = "",
)

data class ShortcutsConfig(
    val title: String = "Accès rapides",
    val slots: List<ShortcutSlot> = DEFAULT_SLOTS,
) {
    companion object {
        val DEFAULT_SLOTS = listOf(
            ShortcutSlot("Téléphone", ShortcutType.ACTION, QuickAction.Phone.key),
            ShortcutSlot("Messages", ShortcutType.ACTION, QuickAction.Messages.key),
            ShortcutSlot("Caméra", ShortcutType.ACTION, QuickAction.Camera.key),
            ShortcutSlot("Internet", ShortcutType.ACTION, QuickAction.Browser.key),
        )
    }
}

data class HydrationConfig(
    val goalGlasses: Int = 8,
    val count: Int = 0,
    val date: String = "",
)

data class QuoteConfig(
    val index: Int = 0,
    val showAuthor: Boolean = true,
)

data class NoteConfig(
    val title: String = "Ma note",
    val text: String = "Touchez pour écrire votre première note.",
    val listTitle: String = "",
    val listItems: List<String> = emptyList(),
)

object SuiviLimits {
    const val PEDOMETER_GOAL_MIN = 1000
    const val PEDOMETER_GOAL_MAX = 50000
    const val PEDOMETER_GOAL_STEP = 500
    const val PEDOMETER_GOAL_DEFAULT = 8000
    const val COUNTER_LABEL_MAX = 24
    fun clampGoal(steps: Int): Int = steps.coerceIn(PEDOMETER_GOAL_MIN, PEDOMETER_GOAL_MAX)
}

/** Groupe les milliers par une espace : 12000 devient « 12 000 ». */
fun groupDigits(n: Int): String {
    val s = n.toString()
    val out = StringBuilder()
    for ((i, ch) in s.withIndex()) {
        if (i > 0 && (s.length - i) % 3 == 0) out.append(' ')
        out.append(ch)
    }
    return out.toString()
}

data class PedometerConfig(
    val goalSteps: Int = SuiviLimits.PEDOMETER_GOAL_DEFAULT,
)

data class CounterConfig(
    val label: String = "",
)

data class PhotoConfig(
    val uri: String = "",
    val caption: String = "",
)

enum class SearchEngine(
    val key: String,
    val label: String,
    val homeUrl: String,
) {
    GOOGLE("google", "Google", "https://www.google.com"),
    WIKIPEDIA("wikipedia", "Wikipédia", "https://fr.wikipedia.org"),
    YOUTUBE("youtube", "YouTube", "https://www.youtube.com"),
    MAPS("maps", "Maps", "https://www.google.com/maps");

    companion object {
        fun fromKey(key: String?): SearchEngine = entries.firstOrNull { it.key == key } ?: GOOGLE
    }
}

data class SearchConfig(
    val title: String = "Rechercher",
    val engine: SearchEngine = SearchEngine.GOOGLE,
)

data class MonthConfig(
    val startMonday: Boolean = true,
)

data class DiceConfig(
    val value: Int = 5,
)

data class UserSettings(
    val language: AppLanguage = AppLanguage.FR,
    val theme: ThemeSettings = ThemeSettings(),
    val weather: WeatherConfig = WeatherConfig(),
    val worldClock: WorldClockConfig = WorldClockConfig(),
    val calendar: CalendarConfig = CalendarConfig(),
    val music: MusicConfig = MusicConfig(),
    val shortcuts: ShortcutsConfig = ShortcutsConfig(),
    val hydration: HydrationConfig = HydrationConfig(),
    val quote: QuoteConfig = QuoteConfig(),
    val note: NoteConfig = NoteConfig(),
    val photo: PhotoConfig = PhotoConfig(),
    val search: SearchConfig = SearchConfig(),
    val month: MonthConfig = MonthConfig(),
    val dice: DiceConfig = DiceConfig(),
    val pedometer: PedometerConfig = PedometerConfig(),
    val counter: CounterConfig = CounterConfig(),
)
