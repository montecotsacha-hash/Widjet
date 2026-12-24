package com.widjet.app.widgets.catalog

import android.content.Context
import android.graphics.Bitmap
import androidx.core.content.ContextCompat
import com.widjet.app.core.model.AppLanguage
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.core.util.toAppIconBitmap
import com.widjet.app.data.media.MediaRepository
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.shortcuts.ResolvedShortcut
import com.widjet.app.data.shortcuts.ShortcutsRepository
import com.widjet.app.widgets.openAppIntent
import kotlin.random.Random

/** Construit le contenu réel et localisé d'un widget Glance du catalogue. */
object CatalogData {

    suspend fun build(context: Context, widget: KadWidget): WidgetContent {
        val prefs = WidgetPreferences(context)
        val settings = prefs.currentSettings()
        val fr = settings.language == AppLanguage.FR
        val layout = widget.layoutKey
        return when {
            layout.startsWith("app_") || layout.startsWith("custom_") || layout.startsWith("folder_") ->
                apps(context, widget, settings, fr)
            layout.startsWith("batt_") -> battery(context, widget, fr)
            layout.startsWith("counter_") -> eventCounter(widget, prefs, settings, fr)
            layout.startsWith("calc_") -> calculator(widget, fr)
            layout.startsWith("tap_") -> tapCounter(widget, prefs, fr)
            layout.startsWith("cal_") -> CatalogDataB.calendar(context, widget, settings, fr)
            layout.startsWith("compass_") -> CatalogDataB.compass(context, widget, fr)
            layout.startsWith("contact_") -> CatalogDataB.contact(context, widget, fr)
            layout.startsWith("buds_") -> CatalogDataB.earbuds(context, widget, fr)
            layout.startsWith("qv_") -> CatalogDataB.quickView(context, widget, prefs, settings, fr)
            layout.startsWith("game_") -> game(widget, prefs, fr)
            layout.startsWith("ai_") -> ai(context, widget, fr)
            layout.startsWith("music_") -> music(context, widget, fr)
            layout.startsWith("note_") || layout.startsWith("list_") -> notes(context, widget, settings, prefs, fr)
            layout.startsWith("photo_") -> photo(context, widget, settings, fr)
            layout.startsWith("device_") || layout.startsWith("pedo_") || layout.startsWith("qs_") ||
                layout.startsWith("sound_") || layout.startsWith("g_") || layout.startsWith("screen_") || layout.startsWith("weather_") ->
                CatalogDataB.system(context, widget, prefs, settings, fr)
            else -> WidgetContent(title = widget.label(fr))
        }
    }

    // ------------------------------------------------------------------ Applications
    private fun slotData(context: Context, settings: UserSettings): List<Pair<ResolvedShortcut, Bitmap?>> {
        return settings.shortcuts.slots.take(4).map { slot ->
            val resolved = ShortcutsRepository.resolve(context, slot)
            val bmp = resolved.appIcon ?: resolved.actionIconRes?.let { res ->
                runCatching { ContextCompat.getDrawable(context, res)?.toAppIconBitmap(128) }.getOrNull()
            }
            resolved to bmp
        }
    }

    private fun apps(context: Context, widget: KadWidget, settings: UserSettings, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val data = slotData(context, settings)
        val first = data.first()
        val layout = widget.layoutKey
        val open = if (fr) "Ouvrir" else "Open"
        when (layout) {
            "app_icon", "app_pastille", "custom_badge" -> {
                c.iconBitmap = first.second
                c.label = first.first.label
                c.sub = open
                c.mainIntent = first.first.intent
            }
            "app_tuile", "app_bandeau", "app_barre", "custom_tuile", "custom_bandeau" -> {
                c.title = first.first.label
                c.caption = if (fr) "Accès direct" else "Quick access"
                c.mainIntent = first.first.intent
            }
            "app_carte", "custom_carte" -> {
                c.eyebrow = if (layout == "custom_carte") (if (fr) "RACCOURCI" else "SHORTCUT") else (if (fr) "APPLICATION" else "APP")
                c.title = first.first.label
                c.caption = if (fr) "Touchez pour ouvrir" else "Tap to open"
                c.footer = ""
                c.iconBitmap = first.second
                c.bigIcon = true
                c.mainIntent = first.first.intent
            }
            "app_pile" -> {
                c.tiles = data.take(2).mapIndexed { i, (r, b) -> CTile(label = r.label, intent = r.intent, bitmap = b, action = "slot:$i") }
            }
            "app_grille" -> {
                c.tiles = data.take(4).mapIndexed { i, (r, b) -> CTile(label = r.label, intent = r.intent, bitmap = b, action = "slot:$i") }
            }
            "app_dock", "custom_dock" -> {
                c.horizontal = true
                c.tiles = data.take(4).mapIndexed { i, (r, b) -> CTile(label = r.label, intent = r.intent, bitmap = b, action = "slot:$i") }
            }
            "app_panneau" -> {
                c.horizontal = true
                c.tiles = (0 until 8).map { i -> val (r, b) = data[i % 4]; CTile(label = r.label, intent = r.intent, bitmap = b, action = "slot:${i % 4}") }
            }
            "folder_grid" -> {
                c.title = settings.shortcuts.title
                c.tiles = data.mapIndexed { i, (r, b) -> CTile(label = r.label, intent = r.intent, bitmap = b, action = "slot:$i") }
                c.footer = if (fr) "4 applications" else "4 apps"
            }
            "folder_mini", "folder_soft" -> {
                c.glyph = "folder"
                c.label = settings.shortcuts.title
                c.sub = if (fr) "4 apps" else "4 apps"
                c.mainIntent = openAppIntent(context, WidgetType.SHORTCUTS.key)
            }
            "folder_row" -> {
                c.glyph = "folder"
                c.title = settings.shortcuts.title
                c.caption = data.joinToString(" · ") { it.first.label }
                c.value = "4"
                c.mainIntent = openAppIntent(context, WidgetType.SHORTCUTS.key)
            }
            "folder_card" -> {
                c.title = settings.shortcuts.title
                c.horizontal = true
                c.tiles = (0 until 6).map { i -> val (r, b) = data[i % 4]; CTile(label = r.label, intent = r.intent, bitmap = b, action = "slot:${i % 4}") }
                c.footer = if (fr) "6 applications" else "6 apps"
            }
            else -> c.title = widget.label(fr)
        }
        return c
    }

    // ------------------------------------------------------------------ Batterie
    private fun battery(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val b = CatalogLive.battery(context)
        val level = b.level.coerceIn(0, 100)
        val pct = level / 100f
        val state = when {
            b.isCharging -> if (fr) "En charge" else "Charging"
            level >= 100 -> if (fr) "Batterie pleine" else "Battery full"
            else -> if (fr) "Sur batterie" else "On battery"
        }
        val stateShort = when {
            b.isCharging -> if (fr) "En charge" else "Charging"
            level >= 100 -> if (fr) "Pleine" else "Full"
            else -> if (fr) "Décharge" else "On battery"
        }
        val locale = if (fr) java.util.Locale.FRENCH else java.util.Locale.US
        val tempText = b.temperatureC?.let { String.format(locale, "%.1f °C", it) }
        val tempShort = b.temperatureC?.let { String.format(locale, "%.0f °C", it) }
        val voltageText = b.voltageV?.let { String.format(locale, "%.2f V", it) }
        val health = when (b.healthCode) {
            android.os.BatteryManager.BATTERY_HEALTH_GOOD -> if (fr) "Bonne" else "Good"
            android.os.BatteryManager.BATTERY_HEALTH_OVERHEAT -> if (fr) "Surchauffe" else "Overheat"
            android.os.BatteryManager.BATTERY_HEALTH_DEAD -> if (fr) "À remplacer" else "Replace"
            android.os.BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> if (fr) "Tension élevée" else "Over voltage"
            android.os.BatteryManager.BATTERY_HEALTH_COLD -> if (fr) "Trop froide" else "Too cold"
            android.os.BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> if (fr) "Anomalie" else "Failure"
            else -> "—"
        }
        c.glyph = "battery"
        c.mainIntent = CatalogIntents.battery()
        when (widget.layoutKey) {
            "batt_percent" -> {
                c.eyebrow = if (fr) "BATTERIE" else "BATTERY"
                c.value = "$level %"
                c.caption = stateShort
                c.progress = pct
            }
            "batt_bar" -> {
                c.title = if (fr) "Batterie" else "Battery"
                c.caption = state
                c.value = "$level %"
                c.progress = pct
            }
            "batt_gauge" -> {
                c.eyebrow = if (fr) "BATTERIE" else "BATTERY"
                c.value = "$level %"
                c.caption = if (tempShort != null) "$state · $tempShort" else state
                c.progress = pct
                c.footer = when {
                    b.isCharging -> if (fr) "Se charge rapidement" else "Charging quickly"
                    level <= 20 -> if (fr) "Batterie faible" else "Low battery"
                    level >= 100 -> if (fr) "Batterie pleine" else "Fully charged"
                    else -> if (fr) "Autonomie suffisante" else "Battery looks good"
                }
            }
            "batt_detail" -> {
                c.eyebrow = if (fr) "BATTERIE" else "BATTERY"
                c.title = if (fr) "État de la batterie" else "Battery status"
                c.lines = buildList {
                    add(CLine(if (fr) "Niveau" else "Level", "$level %", true))
                    add(CLine(if (fr) "Température" else "Temperature", tempText ?: "—"))
                    if (voltageText != null) add(CLine(if (fr) "Tension" else "Voltage", voltageText))
                    add(CLine(if (fr) "Santé" else "Health", health))
                    add(CLine(if (fr) "État" else "Status", state))
                }
                c.footer = if (fr) "Touchez pour ouvrir les réglages" else "Tap to open settings"
            }
            "batt_compact" -> {
                c.eyebrow = if (fr) "BATTERIE" else "BATTERY"
                c.value = "$level %"
                c.caption = if (tempShort != null) "$state · $tempShort" else state
                c.progress = pct
            }
        }
        return c
    }

    // ------------------------------------------------------------------ Compteurs
    private suspend fun eventCounter(widget: KadWidget, prefs: WidgetPreferences, settings: UserSettings, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val value = prefs.counter(widget.key)
        c.value = value.toString()
        c.buttons = true
        c.action = "counter+"
        val label = settings.counter.label.trim().ifBlank { if (fr) "Événements" else "Events" }
        c.title = label
        c.caption = when (widget.layoutKey) {
            "counter_bar" -> if (fr) "Ce mois" else "This month"
            "counter_mini" -> label
            "counter_panel" -> if (fr) "Aujourd'hui" else "Today"
            else -> if (fr) "Aujourd'hui" else "Today"
        }
        if (widget.layoutKey == "counter_split" || widget.layoutKey == "counter_bar") c.horizontal = true
        if (widget.layoutKey == "counter_panel") c.eyebrow = if (fr) "COMPTEUR D'ÉVÉNEMENTS" else "EVENT COUNTER"
        return c
    }

    private suspend fun tapCounter(widget: KadWidget, prefs: WidgetPreferences, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        c.value = prefs.counter(widget.key).toString()
        c.tap = true
        c.action = "counter+"
        c.title = if (fr) "Taps" else "Taps"
        c.caption = if (fr) "Touchez pour compter" else "Tap to count"
        if (widget.layoutKey == "tap_wide") { c.horizontal = true; c.title = if (fr) "Compteur de taps" else "Tap counter" }
        if (widget.layoutKey == "tap_panel") c.caption = if (fr) "Touchez pour ajouter un tap" else "Tap to add a tap"
        return c
    }

    private fun calculator(widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        c.mainIntent = CatalogIntents.calculatorApp()
        when (widget.layoutKey) {
            "calc_tile" -> { c.glyph = "calc"; c.label = if (fr) "Calc" else "Calc" }
            "calc_bar" -> { c.glyph = "calc"; c.title = if (fr) "Calculatrice" else "Calculator"; c.caption = if (fr) "Calcul rapide" else "Quick math"; c.value = "= 128" }
            else -> {
                c.title = if (fr) "Calculatrice" else "Calculator"
                c.caption = if (fr) "Touchez pour ouvrir" else "Tap to open"
                c.footer = if (fr) "Ouvrir la calculatrice" else "Open the calculator"
                c.keys = listOf(
                    listOf("7", "8", "9", "÷"),
                    listOf("4", "5", "6", "×"),
                    listOf("1", "2", "3", "−"),
                    listOf("0", ".", "=", "+"),
                )
                c.value = "128 × 4 = 512"
            }
        }
        return c
    }

    // ------------------------------------------------------------------ Jeux
    private suspend fun game(widget: KadWidget, prefs: WidgetPreferences, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val layout = widget.layoutKey
        val type = layout.removePrefix("game_")
        val stateKey = "game_${widget.key}"
        val saved = prefs.stringState(stateKey, "")
        c.action = "game"
        c.glyph = type
        when (type) {
            "dice" -> {
                c.title = if (fr) "Dé" else "Dice"
                c.eyebrow = if (fr) "LANCEZ LES DÉS" else "ROLL THE DICE"
                c.value = saved.ifBlank { if (fr) "4 + 3 = 7" else "4 + 3 = 7" }
                c.caption = if (fr) "Touchez pour relancer" else "Tap to roll again"
                c.sub = if (fr) "Relancer" else "Roll again"
            }
            "coin" -> {
                c.title = if (fr) "Pile ou face" else "Coin flip"
                c.eyebrow = if (fr) "PILE OU FACE" else "COIN FLIP"
                c.value = saved.ifBlank { if (fr) "FACE" else "HEADS" }
                c.caption = if (fr) "Touchez pour relancer" else "Tap to flip again"
                c.sub = if (fr) "Relancer" else "Flip again"
            }
            "rps" -> {
                c.title = if (fr) "Pierre-feuille-ciseaux" else "Rock paper scissors"
                c.eyebrow = if (fr) "CHOISISSEZ VOTRE COUP" else "PICK YOUR MOVE"
                c.value = saved.ifBlank { if (fr) "PIERRE" else "ROCK" }
                c.caption = if (fr) "Touchez pour jouer" else "Tap to play"
                c.sub = if (fr) "Jouer" else "Play"
            }
            "wheel" -> {
                c.title = if (fr) "Roue de la chance" else "Lucky wheel"
                c.eyebrow = if (fr) "ROUE DE LA CHANCE" else "LUCKY WHEEL"
                c.value = saved.ifBlank { if (fr) "CADEAU" else "GIFT" }
                c.caption = if (fr) "Touchez pour tourner" else "Tap to spin"
                c.sub = if (fr) "Tourner" else "Spin"
            }
            "lottery" -> {
                c.title = if (fr) "Loto" else "Lottery"
                c.eyebrow = if (fr) "TIRAGE DU JOUR" else "DAILY DRAW"
                c.value = saved.ifBlank { "4 · 12 · 23 · 38 · 45" }
                c.caption = if (fr) "Touchez pour tirer" else "Tap to draw"
                c.sub = if (fr) "Tirer" else "Draw"
                c.horizontal = true
            }
        }
        if (saved.isBlank()) prefs.setStringState(stateKey, c.value)
        return c
    }

    suspend fun playGame(context: Context, widget: KadWidget) {
        val prefs = WidgetPreferences(context)
        val fr = prefs.currentSettings().language == AppLanguage.FR
        val type = widget.layoutKey.removePrefix("game_")
        val value = when (type) {
            "dice" -> { val a = Random.nextInt(1, 7); val b = Random.nextInt(1, 7); "$a + $b = ${a + b}" }
            "coin" -> if (Random.nextBoolean()) (if (fr) "FACE" else "HEADS") else (if (fr) "PILE" else "TAILS")
            "rps" -> (if (fr) listOf("PIERRE", "FEUILLE", "CISEAUX") else listOf("ROCK", "PAPER", "SCISSORS")).random()
            "wheel" -> (if (fr) listOf("CADEAU", "CAFÉ", "BRAVO", "SURPRISE", "CHOCOLAT", "MUSIQUE") else listOf("GIFT", "COFFEE", "BRAVO", "SURPRISE", "CHOCOLATE", "MUSIC")).random()
            "lottery" -> (1..49).shuffled().take(5).sorted().joinToString(" · ")
            else -> ""
        }
        prefs.setStringState("game_${widget.key}", value)
    }

    // ------------------------------------------------------------------ IA et raccourcis
    private fun ai(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        when (widget.layoutKey) {
            "ai_gemini" -> { c.glyph = "gemini"; c.title = "Gemini"; c.caption = if (fr) "Demander à Gemini" else "Ask Gemini"; c.mainIntent = CatalogIntents.gemini(context) }
            "ai_lens" -> { c.glyph = "lens"; c.label = "Lens"; c.mainIntent = CatalogIntents.lens() }
            "ai_voice" -> { c.glyph = "mic"; c.label = if (fr) "Assistant" else "Assistant"; c.mainIntent = CatalogIntents.assistant() }
            "ai_assistant" -> {
                c.eyebrow = "IA"; c.title = if (fr) "Assistant" else "Assistant"
                c.caption = if (fr) "Posez une question, lancez une action" else "Ask a question, run an action"
                c.footer = if (fr) "Touchez pour parler" else "Tap to talk"
                c.glyph = "gemini"; c.bigIcon = true; c.mainIntent = CatalogIntents.assistant()
            }
            "ai_actions" -> {
                c.eyebrow = if (fr) "RACCOURCIS" else "SHORTCUTS"
                c.cols = if (fr) listOf(CCol("Traduire", "EN → FR"), CCol("Résumer", "Texte"), CCol("Rédiger", "E-mail"), CCol("Vocal", "Note"))
                else listOf(CCol("Translate", "EN → FR"), CCol("Summarize", "Text"), CCol("Draft", "Email"), CCol("Voice", "Note"))
                c.mainIntent = CatalogIntents.assistant()
            }
        }
        return c
    }

    // ------------------------------------------------------------------ Musique
    private fun music(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val np = runCatching { MediaRepository.readNowPlaying(context) }.getOrNull()
        val playing = np?.isPlaying == true
        val mini = widget.layoutKey == "music_mini"
        c.title = np?.title ?: if (mini) (if (fr) "Aucune" else "No") else (if (fr) "Aucune lecture" else "Nothing playing")
        c.caption = np?.artist ?: if (mini) (if (fr) "musique" else "music") else (if (fr) "Lancez votre lecteur" else "Start your player")
        c.photo = np?.artwork
        c.active = playing
        c.variant = if (playing) "playing" else "paused"
        c.progress = np?.let { if (it.durationMs > 0) (it.positionMs.toFloat() / it.durationMs).coerceIn(0f, 1f) else 0.42f } ?: 0f
        c.mainIntent = CatalogIntents.musicApp(context)
        when (widget.layoutKey) {
            "music_card" -> { c.eyebrow = if (fr) "LECTURE EN COURS" else "NOW PLAYING"; c.action = "music_toggle" }
            "music_mini" -> { c.horizontal = true }
            "music_wave" -> { }
            "music_row" -> { }
            "music_tile" -> { c.glyph = "music"; c.label = if (fr) "Musique" else "Music"; c.caption = if (playing) (if (fr) "Lecture" else "Playing") else ""; c.photo = null; c.mainIntent = CatalogIntents.musicApp(context) }
        }
        return c
    }

    // ------------------------------------------------------------------ Notes et listes
    private suspend fun notes(context: Context, widget: KadWidget, settings: UserSettings, prefs: WidgetPreferences, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val layout = widget.layoutKey
        c.mainIntent = openAppIntent(context, WidgetType.NOTE.key)
        val note = settings.note
        val customTitle = note.listTitle.trim()
        val customItems = note.listItems.map { it.trim() }.filter { it.isNotEmpty() }.take(6)
        when (layout) {
            "note_sticky" -> {
                // Pense-bête : la liste personnalisée si elle existe, sinon une petite liste de courses d'exemple.
                val memoTitle = customTitle.ifBlank { if (fr) "Courses" else "Shopping list" }
                val memoItems = customItems.ifEmpty {
                    if (fr) listOf("Lait", "Œufs", "Pain", "Café", "Pommes") else listOf("Milk", "Eggs", "Bread", "Coffee", "Apples")
                }
                c.eyebrow = if (fr) "PENSE-BÊTE" else "MEMO"
                c.title = memoTitle
                c.items = memoItems.take(6).map { CLine(it.take(28)) }
                c.footer = if (fr) "Touchez pour modifier" else "Tap to edit"
            }
            "note_plain", "note_mini", "note_dark", "note_free" -> {
                c.eyebrow = when (layout) {
                    "note_dark" -> if (fr) "NOTE RAPIDE" else "QUICK NOTE"
                    "note_free" -> if (fr) "NOTE LIBRE" else "FREE NOTE"
                    "note_mini" -> ""
                    else -> "NOTE"
                }
                c.title = if (!fr && note.title == "Ma note") "My note" else note.title
                c.text = if (!fr && note.text == "Touchez pour écrire votre première note.") "Tap to write your first note." else note.text
                c.footer = if (fr) "Touchez pour modifier" else "Tap to edit"
            }
            else -> {
                val (defaultTitle, defaultItems) = when (layout) {
                    "note_todo" -> (if (fr) "À faire" else "To-do") to listOf(
                        (if (fr) "Courses" else "Groceries") to true,
                        (if (fr) "Sport" else "Workout") to false,
                        (if (fr) "Appeler mamie" else "Call grandma") to false,
                    )
                    "list_shop" -> (if (fr) "Courses" else "Shopping list") to listOf(
                        (if (fr) "Lait" else "Milk") to true,
                        (if (fr) "Œufs" else "Eggs") to true,
                        (if (fr) "Pain" else "Bread") to false,
                        (if (fr) "Café" else "Coffee") to false,
                        (if (fr) "Pommes" else "Apples") to false,
                    )
                    "list_todo" -> (if (fr) "Tâches" else "Tasks") to listOf(
                        (if (fr) "Rendre le dossier" else "Hand in the file") to true,
                        (if (fr) "Répondre à Léo" else "Reply to Leo") to false,
                        (if (fr) "Payer le loyer" else "Pay the rent") to false,
                        (if (fr) "Réserver le resto" else "Book the restaurant") to false,
                    )
                    "list_plain" -> (if (fr) "À faire aujourd'hui" else "Today's to-do") to listOf(
                        (if (fr) "Appeler maman" else "Call mom") to true,
                        (if (fr) "Acheter du pain" else "Buy bread") to false,
                        (if (fr) "Sport à 18 h" else "Gym at 6 pm") to false,
                    )
                    else -> (if (fr) "Cette semaine" else "This week") to listOf(
                        (if (fr) "Lundi · Dossier" else "Monday · File") to true,
                        (if (fr) "Mardi · Sport" else "Tuesday · Gym") to true,
                        (if (fr) "Mercredi · Courses" else "Wednesday · Groceries") to false,
                        (if (fr) "Jeudi · Resto" else "Thursday · Dinner") to false,
                        (if (fr) "Vendredi · Cinéma" else "Friday · Cinema") to false,
                    )
                }
                val source: List<Pair<String, Boolean>> =
                    if (customItems.isNotEmpty()) customItems.map { it to false } else defaultItems
                val defaultMask = source.foldIndexed(0) { idx, acc, item -> if (item.second) acc or (1 shl idx) else acc }
                val signature = source.joinToString("\u0001") { it.first }
                val storedSignature = prefs.stringState("list_sig_${widget.key}", "")
                val signatureMatches = storedSignature == signature || (storedSignature.isEmpty() && customItems.isEmpty())
                var mask = if (signatureMatches) prefs.intState("check_${widget.key}", -1) else -1
                if (storedSignature != signature) prefs.setStringState("list_sig_${widget.key}", signature)
                if (mask == -1) { mask = defaultMask; prefs.setIntState("check_${widget.key}", mask) }
                c.title = customTitle.ifBlank { defaultTitle }
                val lines = source.mapIndexed { idx, (label, _) ->
                    val checked = (mask and (1 shl idx)) != 0
                    CLine(label.take(32), idx.toString(), checked)
                }
                val done = lines.count { it.active }
                c.items = if (layout == "list_plain") lines.take(3) else lines
                c.footer = if (fr) "$done sur ${lines.size} terminée${if (done != 1) "s" else ""}" else "$done of ${lines.size} done"
                if (layout == "list_plain") c.horizontal = true
                if (layout == "list_strip") c.eyebrow = if (fr) "LISTE DE TÂCHES" else "TO-DO LIST"
            }
        }
        return c
    }

    // ------------------------------------------------------------------ Photo
    private fun photo(context: Context, widget: KadWidget, settings: UserSettings, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        c.photo = CatalogLive.loadPhoto(context, settings.photo.uri)
        c.caption = settings.photo.caption.ifBlank { if (fr) "Ma photo" else "My photo" }
        c.sub = if (fr) "Touchez pour changer" else "Tap to change"
        if (widget.layoutKey == "photo_gallery") c.variant = "gallery"
        if (widget.layoutKey == "photo_polaroid") c.variant = "polaroid"
        c.mainIntent = openAppIntent(context, WidgetType.PHOTO.key)
        return c
    }
}
