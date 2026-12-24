package com.widjet.app.widgets.catalog

import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.util.DisplayMetrics
import com.widjet.app.core.model.AppLanguage
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.SuiviLimits
import com.widjet.app.core.model.groupDigits
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.media.MediaRepository
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.shortcuts.InstalledApp
import com.widjet.app.data.shortcuts.ShortcutsRepository
import com.widjet.app.data.system.SystemStats
import com.widjet.app.data.weather.DailyForecast
import com.widjet.app.data.weather.HourlyForecast
import com.widjet.app.data.weather.WeatherCondition
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.data.weather.conditionFor
import com.widjet.app.data.weather.convertTemperature
import com.widjet.app.data.weather.hourLabel
import com.widjet.app.widgets.openAppIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Contenu des widgets système, calendrier, météo, réglages et services. */
object CatalogDataB {

    private fun loc(fr: Boolean) = if (fr) Locale.FRENCH else Locale.ENGLISH

    private fun fmtGb(v: Float): String = String.format(Locale.US, "%.1f", v).replace('.', ',')
    private fun fmtGbEn(v: Float): String = String.format(Locale.US, "%.1f", v)

    private fun timeFmt(fr: Boolean) = SimpleDateFormat("HH:mm", loc(fr))

    // ------------------------------------------------------------------ Calendrier
    suspend fun calendar(context: Context, widget: KadWidget, settings: UserSettings, fr: Boolean): WidgetContent = withContext(Dispatchers.IO) {
        val c = WidgetContent()
        val repo = CalendarRepository(context)
        val events = if (repo.hasPermission()) repo.upcomingPreview(7) else CalendarRepository.sampleEvents()
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        val dayFmt = SimpleDateFormat(if (fr) "EEEE d MMMM" else "EEEE d MMMM", loc(fr))
        val dayShort = SimpleDateFormat(if (fr) "EEE d MMM" else "EEE d MMM", loc(fr))
        val monthFmt = SimpleDateFormat("MMMM yyyy", loc(fr))
        val todayStart = (cal.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
        val todayEnd = todayStart + 24 * 3600 * 1000L
        val todayEvents = events.filter { it.begin in todayStart until todayEnd }.sortedBy { it.begin }
        val next = events.filter { it.begin >= now }.minByOrNull { it.begin } ?: events.firstOrNull()
        fun eventTime(e: CalendarEvent) = timeFmt(fr).format(Date(e.begin))
        fun dayLabel(e: CalendarEvent): String {
            val d = e.begin
            return when {
                d in todayStart until todayEnd -> if (fr) "Aujourd'hui" else "Today"
                d in todayEnd until todayEnd + 24 * 3600 * 1000L -> if (fr) "Demain" else "Tomorrow"
                else -> dayShort.format(Date(d))
            }
        }
        c.mainIntent = CatalogIntents.calendarApp()
        when (widget.layoutKey) {
            "cal_day" -> {
                c.value = cal.get(Calendar.DAY_OF_MONTH).toString()
                c.caption = SimpleDateFormat("EEE d", loc(fr)).format(cal.time).uppercase(loc(fr)).replace(".", "")
                c.mainIntent = next?.let { CatalogIntents.calendarEventAt(it.begin) } ?: CatalogIntents.calendarApp()
            }
            "cal_daywide" -> {
                c.value = cal.get(Calendar.DAY_OF_MONTH).toString()
                c.caption = dayFmt.format(cal.time).replaceFirstChar { it.uppercase(loc(fr)) }
                c.glyph = "calendar"
            }
            "cal_next", "cal_nextwide" -> {
                c.glyph = "calendar"
                if (next != null) {
                    c.title = next.title
                    c.caption = "${eventTime(next)} · ${dayLabel(next)}"
                    if (widget.layoutKey == "cal_nextwide") c.value = if (fr) "${events.size} événements" else "${events.size} events"
                    c.mainIntent = CatalogIntents.calendarEventAt(next.begin)
                } else {
                    c.title = if (fr) "Aucun événement" else "No event"
                    c.caption = if (fr) "Votre agenda est libre" else "Your calendar is free"
                }
            }
            "cal_today" -> {
                c.eyebrow = dayFmt.format(cal.time).uppercase(loc(fr))
                c.title = if (fr) "Aujourd'hui" else "Today"
                c.glyph = "calendar"
                c.lines = todayEvents.take(4).map { CLine(it.title, eventTime(it)) }
                c.footer = if (todayEvents.isEmpty()) (if (fr) "Aucun événement aujourd'hui" else "No event today")
                else (if (fr) "${todayEvents.size} événement${if (todayEvents.size > 1) "s" else ""}" else "${todayEvents.size} event${if (todayEvents.size > 1) "s" else ""}")
            }
            "cal_week" -> {
                val clone = (cal.clone() as Calendar).apply { set(Calendar.HOUR_OF_DAY, 12) }
                while (clone.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) clone.add(Calendar.DAY_OF_YEAR, -1)
                c.eyebrow = monthFmt.format(cal.time).uppercase(loc(fr))
                c.cols = (0 until 5).map { i ->
                    val day = (clone.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, i) }
                    CCol(SimpleDateFormat("E", loc(fr)).format(day.time).take(1).uppercase(loc(fr)), day.get(Calendar.DAY_OF_MONTH).toString())
                }
            }
            "cal_month" -> {
                val titleCal = cal.clone() as Calendar
                c.title = monthFmt.format(titleCal.time)
                c.variant = "month"
                c.cols = (0 until 7).map { i ->
                    val d = (cal.clone() as Calendar).apply {
                        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); add(Calendar.DAY_OF_YEAR, i)
                    }
                    CCol(SimpleDateFormat("EE", loc(fr)).format(d.time).take(1).uppercase(loc(fr)), "")
                }
                val first = (cal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 12)
                    while (get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) add(Calendar.DAY_OF_YEAR, -1)
                }
                val daysInMonth = (cal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }.getActualMaximum(Calendar.DAY_OF_MONTH)
                val monthIdx = cal.get(Calendar.MONTH)
                val todayDay = cal.get(Calendar.DAY_OF_MONTH)
                val weeks = mutableListOf<CLine>()
                var d: Calendar = first
                for (w in 0 until 6) {
                    val row = mutableListOf<String>()
                    for (i in 0 until 7) {
                        d = (first.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, w * 7 + i) }
                        row += if (d.get(Calendar.MONTH) == monthIdx) {
                            val day = d.get(Calendar.DAY_OF_MONTH)
                            if (day == todayDay) "[$day]" else day.toString()
                        } else ""
                    }
                    if (w == 5 && row.all { it.isBlank() || it.startsWith("[") } && row.none { it.startsWith("[") && daysInMonth == 0 }) {
                        // garde la ligne si elle contient aujourd'hui
                    }
                    weeks += CLine(row.joinToString("|"))
                    if (d.get(Calendar.MONTH) != monthIdx && w >= 4) break
                }
                c.items = weeks
                c.lines = emptyList()
            }
            "cal_agenda" -> {
                c.eyebrow = if (fr) "AUJOURD'HUI" else "TODAY"
                c.title = cal.get(Calendar.DAY_OF_MONTH).toString()
                c.caption = SimpleDateFormat("EEE d MMM", loc(fr)).format(cal.time).uppercase(loc(fr)).replace(".", "")
                c.lines = todayEvents.take(3).map { CLine("${eventTime(it)} ${it.title}") }
                c.footer = ""
                c.mainIntent = CatalogIntents.calendarApp()
            }
            "qv_agenda" -> {
                c.eyebrow = "AGENDA"
                val upcoming = todayEvents.filter { it.begin >= now }.ifEmpty { todayEvents }
                val firstEv = upcoming.firstOrNull() ?: next
                if (firstEv != null) {
                    c.title = eventTime(firstEv)
                    c.caption = firstEv.title
                    c.lines = todayEvents.filter { it.begin != firstEv.begin }.take(2).map { CLine("${eventTime(it)} ${it.title}") }
                } else {
                    c.title = if (fr) "Libre" else "Free"
                    c.caption = if (fr) "Aucun événement aujourd'hui" else "No event today"
                }
                c.mainIntent = CatalogIntents.calendarApp()
            }
            "cal_list" -> {
                c.eyebrow = if (fr) "AGENDA" else "AGENDA"
                c.title = if (fr) "Aujourd'hui" else "Today"
                c.lines = events.take(6).map { CLine("${eventTime(it)} · ${it.title}", dayLabel(it), false) }
                c.footer = if (events.size > 6) (if (fr) "${events.size - 6} autres événements" else "${events.size - 6} more events") else ""
            }
            "cal_mini" -> {
                c.eyebrow = SimpleDateFormat(if (fr) "EEE d MMM" else "EEE d MMM", loc(fr)).format(cal.time).uppercase(loc(fr)).replace(".", "")
                c.title = cal.get(Calendar.DAY_OF_MONTH).toString()
                c.caption = if (fr) "Aujourd'hui" else "Today"
                c.footer = next?.let { "${eventTime(it)} · ${it.title}" } ?: (if (fr) "Aucun événement" else "No event")
                c.glyph = "calendar"
            }
        }
        return@withContext c
    }

    // ------------------------------------------------------------------ Boussole
    suspend fun compass(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val az = CatalogLive.compassAzimuth(context) ?: 0f
        val idx = (((az + 22.5f) / 45f).toInt()) % 8
        val short = (if (fr) listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO") else listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW"))[idx]
        val full = (if (fr) listOf("Nord", "Nord-Est", "Est", "Sud-Est", "Sud", "Sud-Ouest", "Ouest", "Nord-Ouest")
        else listOf("North", "North-East", "East", "South-East", "South", "South-West", "West", "North-West"))[idx]
        val deg = az.toInt()
        c.dialAngle = az
        c.dialHeading = short
        c.caption = if (fr) "$deg° $full" else "$full · $deg°"
        c.glyph = "compass"
        if (widget.layoutKey == "compass_row") {
            c.title = full
            c.caption = if (fr) "Boussole" else "Compass"
            c.value = "$deg°"
        }
        if (widget.layoutKey == "compass_mini") c.caption = "$deg°"
        return c
    }

    // ------------------------------------------------------------------ Contact
    suspend fun contact(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val info = CatalogLive.contact(context) ?: ContactInfo(
            if (fr) "Camille Martin" else "Camille Martin",
            if (fr) "06 12 34 56 78" else "06 12 34 56 78",
            null,
        )
        c.photo = info.photo
        c.mainIntent = CatalogIntents.dial(info.number)
        c.glyph = "contact"
        val first = info.name.substringBefore(" ")
        val initials = CatalogLive.contactInitials(info.name)
        val avatar = if (info.photo == null) "initials:$initials" else "contact"
        when (widget.layoutKey) {
            "contact_badge" -> { c.label = first; c.sub = ""; c.iconBitmap = info.photo; if (info.photo == null) c.glyph = avatar }
            "contact_card" -> {
                c.eyebrow = "CONTACT"; c.title = info.name
                c.caption = if (info.number.isNotBlank()) info.number else (if (fr) "Appeler ou envoyer un message" else "Call or send a message")
                c.footer = if (fr) "Touchez pour appeler" else "Tap to call"
                c.iconBitmap = info.photo; c.bigIcon = true
                if (info.photo == null) c.glyph = avatar
            }
            "contact_row" -> { c.title = info.name; c.caption = info.number; c.value = if (fr) "Appeler" else "Call"; c.glyph = avatar }
            "contact_tile" -> { c.title = info.name; c.caption = if (fr) "Message" else "Message"; c.glyph = avatar }
            "contact_strip" -> {
                c.eyebrow = if (fr) "FAVORIS" else "FAVORITES"
                val ini = initials
                c.cols = listOf(
                    CCol(ini, first),
                    CCol("☎", if (fr) "Appeler" else "Call"),
                    CCol("✉", "SMS"),
                    CCol("★", if (fr) "Favori" else "Star"),
                )
            }
        }
        return c
    }

    // ------------------------------------------------------------------ Écouteurs
    suspend fun earbuds(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val info = CatalogLive.earbuds(context)
        val name = info.name.ifBlank { if (fr) "Écouteurs Bluetooth" else "Bluetooth earbuds" }
        val state = if (info.connected) (if (fr) "Connectés" else "Connected") else (if (fr) "Déconnectés" else "Disconnected")
        val lines = listOf(
            CLine(if (fr) "Oreillette gauche" else "Left earbud", "—"),
            CLine(if (fr) "Oreillette droite" else "Right earbud", "—"),
            CLine(if (fr) "Boîtier de charge" else "Charging case", "—"),
        )
        c.glyph = "buds"
        c.mainIntent = CatalogIntents.bluetoothPanel()
        when (widget.layoutKey) {
            "buds_both" -> { c.eyebrow = if (fr) "ÉCOUTEURS" else "EARBUDS"; c.value = state; c.caption = name; c.lines = lines; c.progress = if (info.connected) 1f else 0f }
            "buds_panel" -> { c.eyebrow = if (fr) "ÉCOUTEURS BLUETOOTH" else "BLUETOOTH EARBUDS"; c.value = state; c.caption = name; c.lines = lines; c.progress = if (info.connected) 1f else 0f }
            "buds_row" -> { c.title = if (fr) "Écouteurs" else "Earbuds"; c.caption = name; c.value = state; c.progress = if (info.connected) 1f else 0f }
            "buds_tile" -> { c.title = if (fr) "Écouteurs" else "Earbuds"; c.caption = state; c.value = name }
            "buds_mini" -> { c.label = name.take(12); c.sub = state }
        }
        return c
    }

    // ------------------------------------------------------------------ Coup d'œil
    suspend fun quickView(context: Context, widget: KadWidget, prefs: WidgetPreferences, settings: UserSettings, fr: Boolean): WidgetContent = withContext(Dispatchers.IO) {
        val c = WidgetContent()
        if (widget.layoutKey == "qv_agenda") return@withContext calendar(context, widget, settings, fr)
        val w = weatherInfo(prefs, settings, fr)
        val battery = CatalogLive.battery(context).level
        val cal = Calendar.getInstance()
        val dayFmt = SimpleDateFormat("EEEE d MMMM", loc(fr)).format(cal.time).uppercase(loc(fr))
        val repo = CalendarRepository(context)
        val events = if (repo.hasPermission()) repo.upcomingPreview(3) else CalendarRepository.sampleEvents()
        val next = events.firstOrNull { it.begin >= System.currentTimeMillis() } ?: events.firstOrNull()
        val nextTime = next?.let { timeFmt(fr).format(Date(it.begin)) } ?: "--:--"
        val nextTitle = next?.title ?: (if (fr) "Aucun événement" else "No event")
        val greeting = when (cal.get(Calendar.HOUR_OF_DAY)) {
            in 5..17 -> if (fr) "Bonjour" else "Good morning"
            in 18..21 -> if (fr) "Bonsoir" else "Good evening"
            else -> if (fr) "Bonne nuit" else "Good night"
        }
        c.variant = widget.layoutKey
        when (widget.layoutKey) {
            "qv_today" -> {
                c.eyebrow = dayFmt
                c.cols = listOf(
                    CCol("${w.temp}°", w.cond),
                    CCol(nextTime, nextTitle),
                    CCol("$battery %", if (fr) "Batterie" else "Battery"),
                )
                c.footer = greeting
            }
            "qv_weather" -> {
                c.eyebrow = w.city.uppercase(loc(fr)); c.title = "${w.temp}°"; c.caption = w.cond
                c.footer = if (fr) "Max ${w.high}° · Min ${w.low}°" else "High ${w.high}° · Low ${w.low}°"
                c.glyph = w.glyph; c.bigIcon = true
                c.mainIntent = openAppIntent(context, WidgetType.WEATHER.key)
            }
            "qv_strip" -> {
                c.cols = listOf(CCol("${w.temp}°", w.city), CCol(nextTime, nextTitle), CCol("$battery %", if (fr) "Batterie" else "Battery"))
            }
            "qv_panel" -> {
                c.eyebrow = if (fr) "EN UN COUP D'ŒIL" else "AT A GLANCE"
                c.value = "${w.temp}°"
                c.caption = "${w.cond} · ${w.city}"
                c.footer = "$nextTime $nextTitle · " + (if (fr) "Batterie $battery %" else "Battery $battery %")
                c.glyph = w.glyph
            }
        }
        return@withContext c
    }

    // ------------------------------------------------------------------ Système et services
    suspend fun system(context: Context, widget: KadWidget, prefs: WidgetPreferences, settings: UserSettings, fr: Boolean): WidgetContent {
        val layout = widget.layoutKey
        return when {
            layout.startsWith("device_") -> device(context, widget, fr)
            layout.startsWith("pedo_") -> pedometer(context, widget, prefs, settings, fr)
            layout.startsWith("qs_") -> quickSetting(context, widget, prefs, fr)
            layout.startsWith("sound_") -> sound(context, widget, fr)
            layout.startsWith("g_") -> google(context, widget, fr)
            layout.startsWith("screen_") -> screenTime(context, widget, fr)
            else -> weather(context, widget, prefs, settings, fr)
        }
    }

    private fun device(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val snap = SystemStats.read(context)
        val st = snap.storage
        val usedGb = st.totalGb - st.freeGb
        val stPct = (st.usedFraction * 100).toInt()
        val memUsed = (snap.memory.usedFraction * 100).toInt()
        val memUsedGo = snap.memory.totalGb - snap.memory.freeGb
        c.mainIntent = CatalogIntents.settings()
        fun f(v: Float) = if (fr) fmtGb(v) else fmtGbEn(v)
        when (widget.layoutKey) {
            "device_storage" -> {
                c.eyebrow = if (fr) "STOCKAGE" else "STORAGE"
                c.value = "${f(usedGb)}/${f(st.totalGb)} Go"
                c.caption = if (fr) "$stPct % utilisés" else "$stPct% used"
                c.progress = st.usedFraction; c.glyph = "storage"
                c.lines = listOf(CLine(if (fr) "Utilisé" else "Used", "${f(usedGb)} Go"), CLine(if (fr) "Libre" else "Free", "${f(st.freeGb)} Go"))
            }
            "device_ram" -> {
                c.eyebrow = if (fr) "MÉMOIRE VIVE" else "MEMORY"
                c.value = "${f(memUsedGo)}/${f(snap.memory.totalGb)} Go"
                c.caption = if (fr) "$memUsed % utilisés" else "$memUsed% used"
                c.progress = snap.memory.usedFraction; c.glyph = "storage"
                c.footer = if (fr) "Mémoire disponible : ${f(snap.memory.freeGb)} Go" else "Available memory: ${f(snap.memory.freeGb)} Go"
            }
            "device_model" -> {
                c.eyebrow = if (fr) "APPAREIL" else "DEVICE"
                c.glyph = "screen"
                c.title = deviceModelName(fr)
                val version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
                c.caption = if (version.isNotBlank()) "Android ${Build.VERSION.RELEASE} · Kadrel $version" else "Android ${Build.VERSION.RELEASE}"
                val dm = context.resources.displayMetrics
                val diag = if (dm.xdpi > 0f && dm.ydpi > 0f) {
                    val inches = kotlin.math.hypot((dm.widthPixels / dm.xdpi).toDouble(), (dm.heightPixels / dm.ydpi).toDouble())
                    String.format(if (fr) java.util.Locale.FRENCH else java.util.Locale.US, "%.1f po", inches)
                } else "—"
                c.lines = listOf(
                    CLine(if (fr) "Écran" else "Screen", diag, true),
                    CLine(if (fr) "Affichage" else "Display", "${dm.widthPixels}×${dm.heightPixels}"),
                )
                c.footer = ""
            }
            "device_bar" -> {
                c.glyph = "storage"; c.title = if (fr) "Stockage" else "Storage"
                c.caption = if (fr) "${f(usedGb)} Go utilisés sur ${f(st.totalGb)} Go" else "${f(usedGb)} GB used of ${f(st.totalGb)} GB"
                c.value = "$stPct %"; c.progress = st.usedFraction
            }
            "device_info" -> {
                val version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: ""
                c.eyebrow = if (fr) "APPAREIL" else "DEVICE"
                c.title = deviceModelName(fr)
                c.glyph = "screen"
                c.lines = listOf(
                    CLine("Android", "${Build.VERSION.RELEASE} · ${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }}"),
                    CLine(if (fr) "Processeur" else "Chipset", Build.HARDWARE.take(16)),
                    CLine(if (fr) "Mémoire" else "Memory", "${f(snap.memory.totalGb)} Go"),
                    CLine(if (fr) "Stockage" else "Storage", "${f(st.totalGb)} Go"),
                )
                c.footer = if (version.isNotBlank()) "Kadrel $version" else "Kadrel"
            }
        }
        return c
    }

    private suspend fun pedometer(context: Context, widget: KadWidget, prefs: WidgetPreferences, settings: UserSettings, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val rawSteps = CatalogLive.stepsToday(context, prefs)
        val available = rawSteps != null
        val steps = rawSteps ?: 0
        val goal = SuiviLimits.clampGoal(settings.pedometer.goalSteps)
        val goalText = groupDigits(goal)
        val pct = (steps.toFloat() / goal).coerceIn(0f, 1f)
        val stepsText = groupDigits(steps)
        val km = String.format(loc(fr), "%.1f", steps * 0.00075).replace('.', ',')
        val kcal = steps * 4 / 100
        val pctInt = (pct * 100).toInt()
        c.glyph = "steps"
        when (widget.layoutKey) {
            "pedo_gauge" -> {
                c.eyebrow = if (fr) "PAS" else "STEPS"; c.value = stepsText
                c.caption = if (fr) "sur $goalText pas" else "of $goalText steps"
                c.progress = pct
                c.footer = if (!available) (if (fr) "Capteur de pas indisponible" else "Step sensor unavailable") else (if (fr) "$pctInt % de l'objectif atteint" else "$pctInt% of goal reached")
            }
            "pedo_mini" -> { c.value = stepsText; c.caption = if (fr) "pas" else "steps"; c.progress = pct }
            "pedo_bar" -> { c.title = if (fr) "Activité" else "Activity"; c.caption = if (fr) "$stepsText pas sur $goalText" else "$stepsText steps of $goalText"; c.value = "$pctInt %"; c.progress = pct }
            "pedo_stats" -> {
                c.eyebrow = if (fr) "ACTIVITÉ" else "ACTIVITY"; c.title = if (fr) "Aujourd'hui" else "Today"
                c.lines = listOf(
                    CLine(if (fr) "Pas" else "Steps", stepsText, true),
                    CLine(if (fr) "Distance" else "Distance", "$km km"),
                    CLine(if (fr) "Calories" else "Calories", "$kcal kcal"),
                    CLine(if (fr) "Objectif" else "Goal", "$pctInt %"),
                )
                c.footer = if (!available) (if (fr) "Capteur de pas indisponible" else "Step sensor unavailable") else ""
            }
            "pedo_card" -> {
                c.eyebrow = if (fr) "PAS" else "STEPS"; c.title = stepsText; c.caption = if (fr) "pas aujourd'hui" else "steps today"
                c.footer = if (fr) "Objectif : $goalText pas · $pctInt %" else "Goal: $goalText steps · $pctInt%"; c.progress = pct
            }
        }
        return c
    }

    private suspend fun quickSetting(context: Context, widget: KadWidget, prefs: WidgetPreferences, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        c.variant = widget.layoutKey
        val onText = if (fr) "Activé" else "On"
        val offText = if (fr) "Désactivé" else "Off"
        when (widget.layoutKey.removePrefix("qs_")) {
            "wifi" -> {
                c.glyph = "wifi"; c.title = "Wi-Fi"; c.active = CatalogLive.wifiOn(context)
                c.caption = if (c.active) onText else offText; c.sub = c.caption
                c.mainIntent = CatalogIntents.wifiPanel()
            }
            "bluetooth" -> {
                c.glyph = "bluetooth"; c.title = "Bluetooth"; c.active = CatalogLive.bluetoothOn(context)
                c.caption = if (c.active) onText else offText; c.sub = c.caption
                c.mainIntent = CatalogIntents.bluetoothPanel()
            }
            "torch" -> {
                val on = prefs.boolFlag("torch_on")
                c.glyph = "torch"; c.title = if (fr) "Lampe torche" else "Flashlight"; c.active = on
                c.caption = if (on) onText else offText; c.sub = c.caption
                c.action = "toggle"
            }
            "dnd" -> {
                c.glyph = "moon"; c.title = if (fr) "Ne pas déranger" else "Do Not Disturb"; c.active = CatalogLive.dndOn(context)
                c.caption = if (c.active) onText else offText; c.sub = c.caption
                c.action = "toggle"
            }
            "airplane" -> {
                c.glyph = "plane"; c.title = if (fr) "Mode avion" else "Airplane mode"; c.active = CatalogLive.airplaneOn(context)
                c.caption = if (c.active) onText else offText; c.sub = c.caption
                c.mainIntent = CatalogIntents.airplanePanel()
            }
        }
        return c
    }

    private suspend fun sound(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val key = widget.layoutKey.substringAfterLast("_")
        val info = CatalogLive.streamInfo(context, key)
        c.glyph = info.glyph
        c.title = if (fr) info.labelFr else info.labelEn
        c.value = "${info.percent} %"
        c.progress = info.percent / 100f
        c.variant = "sound:${info.key}"
        c.action = "vol+"
        c.mainIntent = CatalogIntents.soundSettings()
        return c
    }

    private fun google(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        when (widget.layoutKey) {
            "g_search", "g_search_dark", "g_search_round" -> {
                c.title = "Google"
                c.caption = if (widget.layoutKey == "g_search_round") (if (fr) "Rechercher" else "Search") else (if (fr) "Rechercher sur Google" else "Search Google")
                c.variant = widget.layoutKey
                c.mainIntent = CatalogIntents.search()
            }
            "g_gemini" -> {
                c.eyebrow = "GOOGLE"; c.title = "Gemini"
                c.caption = if (fr) "Posez une question à Gemini" else "Ask Gemini a question"
                c.footer = if (fr) "Touchez pour ouvrir" else "Tap to open"
                c.glyph = "gemini"; c.bigIcon = true; c.mainIntent = CatalogIntents.gemini(context)
            }
            "g_youtube" -> { c.glyph = "youtube"; c.title = "YouTube"; c.caption = if (fr) "Regarder" else "Watch"; c.mainIntent = CatalogIntents.youtube(context) }
            "g_maps" -> { c.glyph = "maps"; c.title = "Maps"; c.caption = if (fr) "Itinéraire" else "Directions"; c.mainIntent = CatalogIntents.maps(context) }
            "g_gmail" -> { c.glyph = "gmail"; c.title = "Gmail"; c.caption = if (fr) "Boîte de réception" else "Inbox"; c.mainIntent = CatalogIntents.gmail(context) }
            "g_drive" -> { c.glyph = "drive"; c.title = "Google Drive"; c.caption = if (fr) "Mes fichiers" else "My files"; c.mainIntent = CatalogIntents.drive(context) }
            "g_photos" -> { c.glyph = "photos"; c.title = "Photos"; c.caption = if (fr) "Souvenirs" else "Memories"; c.mainIntent = CatalogIntents.photos(context) }
            "g_chrome" -> { c.glyph = "chrome"; c.title = "Chrome"; c.caption = if (fr) "Naviguer" else "Browse"; c.mainIntent = CatalogIntents.chrome(context) }
        }
        return c
    }

    private suspend fun screenTime(context: Context, widget: KadWidget, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val info = CatalogLive.screenTime(context)
        val ok = info != null
        val total = info?.totalMinutes ?: 0
        val goalMin = 360
        val pct = (total.toFloat() / goalMin).coerceIn(0f, 1f)
        val pctInt = (pct * 100).toInt()
        val label = formatMinutes(total, fr)
        c.glyph = "screen"
        c.variant = if (ok) "ok" else "noaccess"
        c.mainIntent = if (ok) openAppIntent(context, null) else CatalogIntents.usageAccess()
        when (widget.layoutKey) {
            "screen_gauge" -> {
                c.eyebrow = if (fr) "TEMPS D'ÉCRAN" else "SCREEN TIME"; c.value = label
                c.caption = if (fr) "aujourd'hui" else "today"
                c.progress = if (ok) pct else null
                c.footer = if (ok) (if (fr) "Objectif : 6 h" else "Goal: 6 h") else (if (fr) "Touchez pour autoriser l'accès" else "Tap to allow access")
            }
            "screen_bar" -> {
                c.title = if (fr) "Temps d'écran" else "Screen time"
                c.caption = if (ok) (if (fr) "Aujourd'hui · $label" else "Today · $label") else (if (fr) "Autorisation requise" else "Permission needed")
                c.value = if (ok) "$pctInt %" else "—"; c.progress = if (ok) pct else null
            }
            "screen_mini" -> { c.value = if (ok) label else "—"; c.caption = if (fr) "Écran" else "Screen"; c.progress = if (ok) pct else null }
            "screen_apps" -> {
                c.eyebrow = if (fr) "TEMPS D'ÉCRAN" else "SCREEN TIME"; c.title = if (fr) "Applications" else "Apps"
                val apps = info?.apps ?: emptyList()
                c.lines = if (apps.isEmpty()) listOf(CLine(if (fr) "Aucune donnée d'usage" else "No usage data", "—")) else apps.mapIndexed { i, (name, mins) -> CLine(name, formatMinutes(mins, fr), i < 2) }
                c.footer = if (!ok) (if (fr) "Touchez pour autoriser l'accès" else "Tap to allow access") else ""
            }
            "screen_week" -> {
                c.eyebrow = if (fr) "AUJOURD'HUI" else "TODAY"
                c.cols = listOf(
                    CCol(if (fr) "Écran" else "Screen", if (ok) label else "—"),
                    CCol(if (fr) "Objectif" else "Goal", "6 h"),
                    CCol(if (fr) "Restant" else "Left", if (ok) formatMinutes((goalMin - total).coerceAtLeast(0), fr) else "—"),
                )
                c.footer = if (ok) (if (fr) "Objectif quotidien : 6 h" else "Daily goal: 6 h") else (if (fr) "Touchez pour autoriser l'accès" else "Tap to allow access")
            }
        }
        return c
    }

    // ------------------------------------------------------------------ Météo
    private data class WInfo(val snap: WeatherSnapshot, val cond: String, val glyph: String, val temp: Int, val feels: Int, val high: Int, val low: Int, val city: String)

    private fun conditionText(code: Int, isDay: Boolean, fr: Boolean): String {
        val cond = conditionFor(code)
        if (fr) {
            if (!isDay && cond == WeatherCondition.CLEAR) return "Ciel dégagé"
            return when (cond) {
                WeatherCondition.CLEAR -> "Ensoleillé"
                WeatherCondition.PARTLY_CLOUDY -> "Partiellement nuageux"
                WeatherCondition.CLOUDY -> "Nuageux"
                WeatherCondition.FOG -> "Brouillard"
                WeatherCondition.RAIN -> "Pluie"
                WeatherCondition.SNOW -> "Neige"
                WeatherCondition.STORM -> "Orages"
            }
        }
        if (!isDay && cond == WeatherCondition.CLEAR) return "Clear sky"
        return when (cond) {
            WeatherCondition.CLEAR -> "Sunny"
            WeatherCondition.PARTLY_CLOUDY -> "Partly cloudy"
            WeatherCondition.CLOUDY -> "Cloudy"
            WeatherCondition.FOG -> "Fog"
            WeatherCondition.RAIN -> "Rain"
            WeatherCondition.SNOW -> "Snow"
            WeatherCondition.STORM -> "Thunderstorm"
        }
    }

    private fun glyphFor(code: Int, isDay: Boolean): String {
        val cond = conditionFor(code)
        if (!isDay && (cond == WeatherCondition.CLEAR || cond == WeatherCondition.PARTLY_CLOUDY)) return "moon"
        return when (cond) {
            WeatherCondition.CLEAR, WeatherCondition.PARTLY_CLOUDY -> "sun"
            else -> "cloud"
        }
    }

    private suspend fun weatherInfo(prefs: WidgetPreferences, settings: UserSettings, fr: Boolean): WInfo {
        val snap = runCatching { prefs.loadWeatherSnapshot() }.getOrNull() ?: WeatherSnapshot.sample(settings.weather.city)
        val unit = settings.weather.unit
        return WInfo(
            snap = snap,
            cond = conditionText(snap.weatherCode, snap.isDay, fr),
            glyph = glyphFor(snap.weatherCode, snap.isDay),
            temp = convertTemperature(snap.temperatureC, unit),
            feels = convertTemperature(snap.feelsLikeC, unit),
            high = convertTemperature(snap.highC, unit),
            low = convertTemperature(snap.lowC, unit),
            city = snap.city.name,
        )
    }

    private fun deviceModelName(fr: Boolean): String {
        val model = Build.MODEL ?: ""
        return if (model.startsWith("sdk_gphone", true) || model.startsWith("Android SDK", true) || model.startsWith("Emulator", true)) {
            if (fr) "Émulateur Android" else "Android emulator"
        } else model.replaceFirstChar { it.uppercase() }
    }

    private suspend fun weather(context: Context, widget: KadWidget, prefs: WidgetPreferences, settings: UserSettings, fr: Boolean): WidgetContent {
        val c = WidgetContent()
        val w = weatherInfo(prefs, settings, fr)
        val snap = w.snap
        c.glyph = w.glyph
        c.variant = widget.layoutKey
        c.mainIntent = openAppIntent(context, WidgetType.WEATHER.key)
        val dayShort = SimpleDateFormat("EEE", loc(fr))
        val hourFmt = SimpleDateFormat("HH", loc(fr))
        when (widget.layoutKey) {
            "weather_now", "weather_dark" -> {
                c.eyebrow = w.city.uppercase(loc(fr)); c.title = "${w.temp}°"; c.caption = w.cond
                c.footer = if (fr) "Max ${w.high}° · Min ${w.low}°" else "High ${w.high}° · Low ${w.low}°"
                c.bigIcon = true
            }
            "weather_mini", "weather_mini_dark" -> { c.value = "${w.temp}°"; c.caption = w.city }
            "weather_forecast" -> {
                c.eyebrow = (if (fr) "PRÉVISIONS" else "FORECAST") + " · ${w.city.uppercase(loc(fr))}"
                val today = CCol(if (fr) "Auj." else "Today", "${w.high}°")
                val days = snap.daily.take(3).map { d ->
                    val date = runCatching { SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(d.date) }.getOrNull()
                    val name = date?.let { dayShort.format(it).replaceFirstChar { ch -> ch.uppercase(loc(fr)) }.removeSuffix(".") } ?: "—"
                    CCol(name, "${convertTemperature(d.maxC, settings.weather.unit)}°")
                }
                c.cols = (listOf(today) + days).take(4)
                c.footer = if (fr) "Ressenti ${w.feels}° · Vent ${snap.windKmh.toInt()} km/h" else "Feels ${w.feels}° · Wind ${snap.windKmh.toInt()} km/h"
            }
            "weather_hourly" -> {
                c.eyebrow = "${w.city.uppercase(loc(fr))} · ${w.cond.uppercase(loc(fr))}"
                c.cols = snap.hourly.take(4).map { h ->
                    CCol(hourLabel(h.time), "${convertTemperature(h.tempC, settings.weather.unit)}°")
                }
            }
            "weather_bar" -> { c.title = w.city; c.caption = w.cond; c.value = "${w.temp}°" }
            "weather_detail" -> {
                c.eyebrow = (if (fr) "MÉTÉO" else "WEATHER") + " · ${w.city.uppercase(loc(fr))}"
                c.value = "${w.temp}°"
                c.caption = if (fr) "${w.cond} · Ressenti ${w.feels}°" else "${w.cond} · Feels ${w.feels}°"
                c.lines = listOf(
                    CLine(if (fr) "Vent" else "Wind", "${snap.windKmh.toInt()} km/h", true),
                    CLine(if (fr) "Humidité" else "Humidity", "${snap.humidity} %"),
                    CLine(if (fr) "Ciel" else "Sky", w.cond),
                )
                c.footer = if (fr) "Mis à jour à ${timeFmt(fr).format(Date(snap.updatedAt))}" else "Updated at ${timeFmt(fr).format(Date(snap.updatedAt))}"
            }
            "weather_sunset" -> {
                c.eyebrow = w.city.uppercase(loc(fr)); c.value = "${w.high}°"
                c.caption = if (fr) "Maximum aujourd'hui" else "Today's high"
                c.footer = if (fr) "Minimum ${w.low}° · ${w.city}" else "Low ${w.low}° · ${w.city}"
                c.glyph = "sun"
            }
            "weather_rain" -> {
                val risk = if (conditionFor(snap.weatherCode) == WeatherCondition.RAIN || conditionFor(snap.weatherCode) == WeatherCondition.STORM) 80 else 10
                c.eyebrow = if (fr) "PLUIE" else "RAIN"; c.value = "$risk %"
                c.caption = if (fr) "Risque de pluie" else "Chance of rain"
                c.progress = risk / 100f; c.glyph = "cloud"
                c.footer = if (risk >= 50) (if (fr) "Pluie probable à ${w.city}" else "Rain likely in ${w.city}") else (if (fr) "Aucune pluie prévue à ${w.city}" else "No rain expected in ${w.city}")
            }
        }
        return c
    }
}
