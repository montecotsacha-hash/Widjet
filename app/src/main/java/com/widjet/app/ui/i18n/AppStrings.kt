package com.widjet.app.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.widjet.app.core.model.AppLanguage

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.FR }
val LocalStrings = staticCompositionLocalOf { AppStrings(AppLanguage.FR) }

@Composable
fun rememberStrings(language: AppLanguage): AppStrings {
    val strings = androidx.compose.runtime.remember(language) { AppStrings(language) }
    return strings
}

/** Textes de l'interface, en français (défaut) et en anglais. */
class AppStrings(val language: AppLanguage) {
    val fr: Boolean = language == AppLanguage.FR
    private fun t(frText: String, enText: String) = if (fr) frText else enText

    val appName = "Kadrel"
    val tabWidgets = t("Widgets", "Widgets")
    val tabSettings = t("Paramètres", "Settings")

    // Accueil
    val hello = t("Bonjour", "Hello")
    val heroTitle = t("Tous vos widgets,\nen 29 univers.", "All your widgets,\nin 29 worlds.")
    val heroSubtitle = t("335 widgets prêts à épingler, chacun avec son propre style.", "335 widgets ready to pin, each with its own style.")
    val heroBadge = t("29 catégories · 335 widgets", "29 categories · 335 widgets")
    val searchPlaceholder = t("Rechercher un widget", "Search a widget")
    val categoriesTitle = t("Catégories", "Categories")
    val categoriesSubtitle = t("De App à Météo, dans l'ordre que vous avez choisi.", "From App to Weather, in the order you chose.")
    fun widgetCount(n: Int) = if (fr) (if (n == 1) "1 widget" else "$n widgets") else (if (n == 1) "1 widget" else "$n widgets")
    val noResultsTitle = t("Aucun widget trouvé", "No widget found")
    val noResultsSubtitle = t("Essayez un autre nom ou parcourez les catégories.", "Try another name or browse the categories.")

    // Catégorie
    val back = t("Retour", "Back")
    val categoryHint = t("Touchez un widget pour l'épingler à votre écran d'accueil.", "Tap a widget to pin it to your home screen.")
    val pinUnsupported = t("Ouvrez le sélecteur de widgets de votre écran d'accueil pour ajouter ce widget.", "Open your home screen widget picker to add this widget.")
    val configure = t("Configurer", "Configure")
    val clockLive = t("Heure en direct", "Live time")
    val resultsTitle = t("Résultats", "Results")

    // Paramètres
    val settingsTitle = t("Paramètres", "Settings")
    val settingsSubtitle = t("Personnalisez Kadrel et votre écran d'accueil.", "Customize Kadrel and your home screen.")
    val sectionLanguage = t("Langue", "Language")
    val languageLabel = t("Langue de l'application", "App language")
    val languageDesc = t("Toute l'application et les widgets suivent ce choix.", "The whole app and widgets follow this choice.")
    val sectionAppearance = t("Apparence Material You", "Material You appearance")
    val dynamicColor = t("Couleurs dynamiques", "Dynamic colors")
    val dynamicColorDesc = t("L'application reprend les couleurs de votre fond d'écran.", "The app uses the colors of your wallpaper.")
    val dynamicUnsupported = t("Android 12 ou plus est nécessaire pour les couleurs dynamiques.", "Android 12 or later is required for dynamic colors.")
    val themeMode = t("Thème", "Theme")
    val modeSystem = t("Système", "System")
    val modeLight = t("Clair", "Light")
    val modeDark = t("Sombre", "Dark")
    val sectionWidgets = t("Widgets", "Widgets")
    val resetCounters = t("Réinitialiser les compteurs", "Reset counters")
    val resetCountersDesc = t("Remet à zéro les compteurs d'événements et de taps.", "Resets event and tap counters to zero.")
    val resetDone = t("Compteurs réinitialisés", "Counters reset")
    val sectionPermissions = t("Autorisations", "Permissions")
    val permissionsDesc = t("Certains widgets utilisent les données de votre téléphone.", "Some widgets use your phone data.")
    val permCalendar = t("Calendrier", "Calendar")
    val permContacts = t("Contacts", "Contacts")
    val permUsage = t("Accès à l'utilisation", "Usage access")
    val permNotifications = t("Accès aux notifications", "Notification access")
    val permActivity = t("Activité physique", "Physical activity")
    val permGranted = t("Accordée", "Granted")
    val permMissing = t("Non accordée", "Not granted")
    val open = t("Ouvrir", "Open")
    val sectionUpdates = t("Mises à jour", "Updates")
    val checkUpdates = t("Rechercher une mise à jour", "Check for updates")
    val checkShort = t("Vérifier", "Check")
    val checking = t("Vérification…", "Checking…")
    val upToDate = t("Kadrel est à jour.", "Kadrel is up to date.")
    val sectionAbout = t("À propos", "About")
    val versionLabel = t("Version", "Version")
    val aboutText = t("Kadrel réunit 29 catégories et 335 widgets pour votre écran d'accueil, avec un style unique pour chacun.", "Kadrel brings together 29 categories and 335 widgets for your home screen, each with its own style.")

    // Mises à jour
    val updateAvailable = t("Mise à jour disponible", "Update available")
    fun updateAvailableBody(version: String, current: String) = t("Kadrel $version est disponible. Vous avez la version $current.", "Kadrel $version is available. You have version $current.")
    val updateNow = t("Mettre à jour", "Update now")
    val later = t("Plus tard", "Later")
    val downloading = t("Téléchargement…", "Downloading…")
    fun downloadingBody(version: String) = t("Kadrel $version est en cours de téléchargement. Restez dans l'application.", "Kadrel $version is downloading. Stay in the app.")
    val connecting = t("Connexion à GitHub…", "Connecting to GitHub…")
    val cancel = t("Annuler", "Cancel")
    val installing = t("Installation…", "Installing…")
    val installingBody = t("Confirmez l'installation dans la fenêtre de votre téléphone. Kadrel reste ouvert derrière.", "Confirm the installation in your phone window. Kadrel stays open behind.")
    val allowInstall = t("Autoriser l'installation", "Allow installation")
    val allowBody = t("Android demande votre accord pour installer les mises à jour de Kadrel. Touchez « Autoriser », activez l'option, puis revenez : la mise à jour reprend automatiquement.", "Android needs your approval to install Kadrel updates. Tap Allow, enable the option, then come back: the update resumes automatically.")
    val allow = t("Autoriser", "Allow")
    val updateFailed = t("Mise à jour impossible", "Update failed")
    val connectionHint = t("Vérifiez votre connexion puis réessayez.", "Check your connection and try again.")
    val internetHint = t("Vérifiez votre connexion Internet puis réessayez.", "Check your Internet connection and try again.")
    val retry = t("Réessayer", "Retry")
    val close = t("Fermer", "Close")
    val checkFailed = t("Vérification impossible", "Check failed")
    val updated = t("Mise à jour installée", "Update installed")
    fun updatedBody(version: String) = t("Kadrel $version est maintenant installée. Profitez des nouveautés !", "Kadrel $version is now installed. Enjoy what's new!")
    val great = t("Super", "Great")
    val english = t("English", "English")
    val french = t("Français", "Français")
    val languageName = t("Français", "English")
}
