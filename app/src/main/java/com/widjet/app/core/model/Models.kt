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
)
