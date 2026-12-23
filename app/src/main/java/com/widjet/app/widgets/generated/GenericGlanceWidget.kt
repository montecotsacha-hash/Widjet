package com.widjet.app.widgets.generated

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.widjet.app.R
import com.widjet.app.core.model.GeneratedWidgetSpec
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.NoteConfig
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.WidgetCategory
import com.widjet.app.core.model.WidgetPalette
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.media.MediaRepository
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.quotes.Quote
import com.widjet.app.data.quotes.QuoteCatalog
import com.widjet.app.data.system.BatteryInfo
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.data.system.SystemStats
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.data.weather.conditionLabel
import com.widjet.app.data.weather.formatTemperature
import com.widjet.app.data.weather.hourLabel
import com.widjet.app.data.weather.weatherIconRes
import com.widjet.app.widgets.WidgetUpdater
import com.widjet.app.widgets.openCategoryIntent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val GenericMediaActionParam = ActionParameters.Key<String>("gen_media_action")

/** Action des boutons lecture / pause des widgets Musique générés. */
class GenericMediaAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val action = parameters[GenericMediaActionParam] ?: return
        val controlled = MediaRepository.control(context, action)
        if (!controlled) runCatching { context.startActivity(openCategoryIntent(context, WidgetCategory.MUSIC.key)) }
        WidgetUpdater.updateGenerated(context)
    }
}

/** Widget universel : une mise en page, une taille et une palette choisies dans le catalogue. */
class GenericGlanceWidget(private val key: String) : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val spec = com.widjet.app.core.model.GeneratedWidgetCatalog.byKey(key) ?: return
        val prefs = WidgetPreferences(context)
        val settings = prefs.currentSettings()
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val start = today.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val repository = CalendarRepository(context)
        val hasCalendar = repository.hasPermission()
        val events = (if (hasCalendar) repository.getEventsBetween(start, end) else CalendarRepository.sampleEvents(today, zone))
            .filter { settings.calendar.showAllDay || !it.allDay }
        val cachedWeather = prefs.loadWeatherSnapshot()?.takeIf { it.city.id == settings.weather.city.id }
        val hydration = if (settings.hydration.date == today.toString()) {
            settings.hydration
        } else {
            settings.hydration.copy(count = 0, date = today.toString())
        }
        val data = GenericWidgetData(
            weather = cachedWeather ?: WeatherSnapshot.sample(settings.weather.city),
            weatherUnit = settings.weather.unit,
            events = events,
            nowPlaying = MediaRepository.readNowPlaying(context),
            battery = SystemStats.battery(context),
            system = SystemStats.read(context),
            hydration = hydration,
            quote = QuoteCatalog.at(settings.quote.index),
            note = settings.note,
            dice = settings.dice.value,
            monthStartMonday = settings.month.startMonday,
            searchEngine = settings.search.engine.label,
        )
        provideContent {
            GenericWidgetContent(context = context, spec = spec, data = data)
        }
    }
}

private data class GenericWidgetData(
    val weather: WeatherSnapshot,
    val weatherUnit: TemperatureUnit,
    val events: List<CalendarEvent>,
    val nowPlaying: NowPlaying?,
    val battery: BatteryInfo,
    val system: SystemSnapshot,
    val hydration: HydrationConfig,
    val quote: Quote,
    val note: NoteConfig,
    val dice: Int,
    val monthStartMonday: Boolean,
    val searchEngine: String,
)

private data class GenColors(
    val bg: ColorProvider,
    val fg: ColorProvider,
    val accent: ColorProvider,
    val onAccent: ColorProvider,
    val muted: ColorProvider,
    val soft: ColorProvider,
)

private fun colorsFor(palette: WidgetPalette): GenColors {
    val fg = Color(palette.fg)
    return GenColors(
        bg = ColorProvider(Color(palette.bg)),
        fg = ColorProvider(fg),
        accent = ColorProvider(Color(palette.accent)),
        onAccent = ColorProvider(Color(palette.onAccent)),
        muted = ColorProvider(Color(palette.muted)),
        soft = ColorProvider(fg.copy(alpha = 0.12f)),
    )
}

@Composable
private fun GText(
    text: String,
    color: ColorProvider,
    size: Int,
    weight: FontWeight = FontWeight.Medium,
    maxLines: Int = 1,
    modifier: GlanceModifier = GlanceModifier,
    align: TextAlign? = null,
) {
    Text(
        text = text,
        style = TextStyle(color = color, fontSize = size.sp, fontWeight = weight, textAlign = align),
        maxLines = maxLines,
        modifier = modifier,
    )
}

private fun baseModifier(spec: GeneratedWidgetSpec, c: GenColors, open: Action): GlanceModifier {
    val tiny = spec.layout.cellsW <= 1
    return GlanceModifier
        .fillMaxSize()
        .cornerRadius(if (tiny) 14.dp else 18.dp)
        .background(c.bg)
        .clickable(open)
        .padding(if (tiny) 8.dp else 12.dp)
}

@Composable
private fun GenericWidgetContent(context: Context, spec: GeneratedWidgetSpec, data: GenericWidgetData) {
    val c = colorsFor(spec.palette)
    when (spec.category) {
        WidgetCategory.WEATHER -> WeatherGenerated(context, spec, data, c)
        WidgetCategory.AGENDA -> AgendaGenerated(context, spec, data, c)
        WidgetCategory.MUSIC -> MusicGenerated(context, spec, data, c)
        WidgetCategory.ESSENTIALS -> EssentialsGenerated(context, spec, data, c)
        WidgetCategory.PERSONAL -> PersonalGenerated(context, spec, data, c)
    }
}

// ---------------------------------------------------------------------------------------------
// Météo
// ---------------------------------------------------------------------------------------------

@Composable
private fun WeatherGenerated(context: Context, spec: GeneratedWidgetSpec, data: GenericWidgetData, c: GenColors) {
    val w = data.weather
    val unit = data.weatherUnit
    val temp = formatTemperature(w.temperatureC, unit)
    val cond = conditionLabel(w.weatherCode, w.isDay)
    val city = w.city.name.uppercase(Locale.FRENCH)
    val open = actionStartActivity(openCategoryIntent(context, WidgetCategory.WEATHER.key))

    when (spec.layout.key) {
        "weather_pill" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GText(temp, c.fg, 22, FontWeight.Bold)
            GText(cond, c.muted, 8, FontWeight.Medium)
        }
        "weather_row" -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                provider = ImageProvider(weatherIconRes(w.weatherCode, w.isDay)),
                contentDescription = cond,
                modifier = GlanceModifier.size(34.dp),
            )
            Spacer(GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                GText(temp, c.fg, 22, FontWeight.Bold)
                GText("$city · $cond", c.muted, 9, FontWeight.Medium)
            }
        }
        "weather_square" -> Column(modifier = baseModifier(spec, c, open)) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GText(city, c.muted, 8, FontWeight.Bold, modifier = GlanceModifier.defaultWeight())
                Image(
                    provider = ImageProvider(weatherIconRes(w.weatherCode, w.isDay)),
                    contentDescription = cond,
                    modifier = GlanceModifier.size(26.dp),
                )
            }
            Spacer(GlanceModifier.height(6.dp))
            GText(temp, c.fg, 30, FontWeight.Bold)
            GText(cond, c.accent, 10, FontWeight.Bold)
        }
        "weather_hours" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GText(city, c.muted, 8, FontWeight.Bold, modifier = GlanceModifier.defaultWeight())
                GText("$temp · $cond", c.fg, 9, FontWeight.Bold)
            }
            Spacer(GlanceModifier.height(4.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                w.nextHours(4).forEach { hour ->
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GText(hourLabel(hour.time), c.muted, 9, FontWeight.Medium)
                        GText(formatTemperature(hour.tempC, unit), c.fg, 13, FontWeight.Bold)
                    }
                }
            }
        }
        "weather_classic" -> Column(modifier = baseModifier(spec, c, open)) {
            GText(city, c.muted, 8, FontWeight.Bold)
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    GText(temp, c.fg, 32, FontWeight.Bold)
                    GText(cond, c.accent, 10, FontWeight.Bold)
                }
                Image(
                    provider = ImageProvider(weatherIconRes(w.weatherCode, w.isDay)),
                    contentDescription = cond,
                    modifier = GlanceModifier.size(44.dp),
                )
            }
            Spacer(GlanceModifier.height(4.dp))
            GText(
                "Max ${formatTemperature(w.highC, unit)}  ·  Min ${formatTemperature(w.lowC, unit)}",
                c.muted,
                9,
                FontWeight.Medium,
            )
        }
        else -> Column(modifier = baseModifier(spec, c, open)) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    GText(city, c.muted, 8, FontWeight.Bold)
                    GText(temp, c.fg, 25, FontWeight.Bold)
                    GText(cond, c.accent, 9, FontWeight.Bold)
                }
                Image(
                    provider = ImageProvider(weatherIconRes(w.weatherCode, w.isDay)),
                    contentDescription = cond,
                    modifier = GlanceModifier.size(40.dp),
                )
            }
            Spacer(GlanceModifier.height(6.dp))
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(8.dp)
                    .background(c.soft)
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                w.nextHours(4).forEach { hour ->
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        GText(hourLabel(hour.time), c.muted, 8, FontWeight.Medium)
                        GText(formatTemperature(hour.tempC, unit), c.fg, 11, FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Agenda & mois
// ---------------------------------------------------------------------------------------------

private fun eventTimeLabel(event: CalendarEvent, zone: ZoneId): String =
    if (event.allDay) "Journée" else Instant.ofEpochMilli(event.begin).atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))

@Composable
private fun AgendaGenerated(context: Context, spec: GeneratedWidgetSpec, data: GenericWidgetData, c: GenColors) {
    val zone = ZoneId.systemDefault()
    val today = LocalDate.now(zone)
    val locale = Locale.FRENCH
    val weekday = today.format(DateTimeFormatter.ofPattern("EEE", locale)).uppercase(locale)
    val month = today.format(DateTimeFormatter.ofPattern("MMM", locale)).uppercase(locale)
    val open = actionStartActivity(openCategoryIntent(context, WidgetCategory.AGENDA.key))
    val first = data.events.firstOrNull()

    when (spec.layout.key) {
        "agenda_day" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GText(today.dayOfMonth.toString(), c.fg, 26, FontWeight.Bold)
            GText(weekday, c.accent, 8, FontWeight.Bold)
            GText(month, c.muted, 8, FontWeight.Medium)
        }
        "agenda_next" -> Column(modifier = baseModifier(spec, c, open)) {
            GText("PROCHAIN", c.accent, 8, FontWeight.Bold)
            Spacer(GlanceModifier.height(2.dp))
            GText(first?.title ?: "Journée libre", c.fg, 13, FontWeight.Bold)
            GText(
                if (first != null) "${eventTimeLabel(first, zone)} · ${data.events.size} événement${if (data.events.size > 1) "s" else ""}" else "Aucun événement prévu",
                c.muted,
                9,
                FontWeight.Medium,
            )
        }
        "agenda_today" -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = GlanceModifier
                    .width(54.dp)
                    .cornerRadius(10.dp)
                    .background(c.accent)
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GText(weekday, c.onAccent, 8, FontWeight.Bold)
                GText(today.dayOfMonth.toString(), c.onAccent, 22, FontWeight.Bold)
                GText(month, c.onAccent, 8, FontWeight.Bold)
            }
            Spacer(GlanceModifier.width(10.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                GText("Aujourd'hui", c.fg, 12, FontWeight.Bold)
                Spacer(GlanceModifier.height(2.dp))
                if (data.events.isEmpty()) {
                    GText("Journée libre", c.muted, 10, FontWeight.Medium)
                } else {
                    data.events.take(2).forEach { event ->
                        Row(
                            modifier = GlanceModifier.fillMaxWidth().padding(bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GText(eventTimeLabel(event, zone), c.accent, 9, FontWeight.Bold, modifier = GlanceModifier.width(38.dp))
                            GText(event.title, c.fg, 10, FontWeight.Medium, modifier = GlanceModifier.defaultWeight())
                        }
                    }
                }
            }
        }
        "agenda_strip" -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (0..4).forEach { offset ->
                val date = today.plusDays(offset.toLong())
                val label = if (offset == 0) "AUJ." else date.format(DateTimeFormatter.ofPattern("EEE", locale)).take(3).uppercase(locale)
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GText(label, if (offset == 0) c.accent else c.muted, 8, FontWeight.Bold)
                    GText(date.dayOfMonth.toString(), if (offset == 0) c.accent else c.fg, 15, FontWeight.Bold)
                }
            }
        }
        "agenda_month" -> {
            val monday = data.monthStartMonday
            val firstDay = today.withDayOfMonth(1)
            val offset = if (monday) firstDay.dayOfWeek.value - 1 else firstDay.dayOfWeek.value % 7
            val daysInMonth = today.lengthOfMonth()
            val cells = offset + daysInMonth
            val weeks = (0 until (cells + 6) / 7).map { week ->
                (0 until 7).map { col ->
                    val day = week * 7 + col - offset + 1
                    if (day in 1..daysInMonth) today.withDayOfMonth(day) else null
                }
            }
            val headers = if (monday) listOf("L", "M", "M", "J", "V", "S", "D") else listOf("D", "L", "M", "M", "J", "V", "S")
            Column(modifier = baseModifier(spec, c, open)) {
                GText(today.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)), c.accent, 9, FontWeight.Bold)
                Spacer(GlanceModifier.height(4.dp))
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    headers.forEach { letter ->
                        Box(modifier = GlanceModifier.defaultWeight(), contentAlignment = Alignment.Center) {
                            GText(letter, c.muted, 8, FontWeight.Bold)
                        }
                    }
                }
                Spacer(GlanceModifier.height(2.dp))
                weeks.forEach { week ->
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        week.forEach { date ->
                            Box(
                                modifier = GlanceModifier.defaultWeight().height(18.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (date != null) {
                                    if (date == today) {
                                        Box(
                                            modifier = GlanceModifier
                                                .size(17.dp)
                                                .cornerRadius(5.dp)
                                                .background(c.accent),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            GText(date.dayOfMonth.toString(), c.onAccent, 8, FontWeight.Bold)
                                        }
                                    } else {
                                        GText(date.dayOfMonth.toString(), c.fg, 8, FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        else -> Column(modifier = baseModifier(spec, c, open)) {
            GText("Aujourd'hui", c.accent, 9, FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                GText(today.dayOfMonth.toString(), c.fg, 24, FontWeight.Bold)
                Spacer(GlanceModifier.width(6.dp))
                Column {
                    GText(weekday, c.muted, 8, FontWeight.Bold)
                    GText(month, c.muted, 8, FontWeight.Medium)
                }
            }
            Spacer(GlanceModifier.height(4.dp))
            if (data.events.isEmpty()) {
                GText("Journée libre", c.fg, 11, FontWeight.Bold)
                GText("Aucun événement prévu.", c.muted, 9, FontWeight.Medium)
            } else {
                data.events.take(2).forEach { event ->
                    GText(event.title, c.fg, 10, FontWeight.Bold)
                    GText(eventTimeLabel(event, zone), c.accent, 8, FontWeight.Bold, modifier = GlanceModifier.padding(bottom = 2.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Musique
// ---------------------------------------------------------------------------------------------

@Composable
private fun MusicPlayButton(iconRes: Int, label: String, action: String, c: GenColors, size: Int = 30, padding: Int = 7) {
    Box(
        modifier = GlanceModifier
            .size(size.dp)
            .cornerRadius((size / 2).dp)
            .background(c.accent)
            .clickable(actionRunCallback<GenericMediaAction>(actionParametersOf(GenericMediaActionParam to action)))
            .padding(padding.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            provider = ImageProvider(iconRes),
            contentDescription = label,
            colorFilter = androidx.glance.ColorFilter.tint(c.onAccent),
            modifier = GlanceModifier.size((size - padding * 2).dp),
        )
    }
}

@Composable
private fun MusicGenerated(context: Context, spec: GeneratedWidgetSpec, data: GenericWidgetData, c: GenColors) {
    val now = data.nowPlaying
    val title = now?.title ?: "Aucune lecture"
    val artist = now?.artist ?: "Lancez votre musique"
    val playing = now?.isPlaying == true
    val open = actionStartActivity(openCategoryIntent(context, WidgetCategory.MUSIC.key))

    when (spec.layout.key) {
        "music_note" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MusicPlayButton(
                iconRes = if (playing) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
                label = if (playing) "Mettre en pause" else "Lire",
                action = "toggle",
                c = c,
                size = 32,
                padding = 8,
            )
            Spacer(GlanceModifier.height(4.dp))
            GText(
                now?.title ?: "Aucune lecture",
                c.fg,
                8,
                FontWeight.Bold,
                maxLines = 1,
                modifier = GlanceModifier.fillMaxWidth(),
                align = TextAlign.Center,
            )
        }
        "music_compact" -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_music),
                contentDescription = "Musique",
                colorFilter = androidx.glance.ColorFilter.tint(c.accent),
                modifier = GlanceModifier.size(24.dp),
            )
            Spacer(GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                GText(title, c.fg, 12, FontWeight.Bold)
                GText(artist, c.muted, 9, FontWeight.Medium)
            }
            if (playing) {
                Box(modifier = GlanceModifier.size(6.dp).cornerRadius(2.dp).background(c.accent)) {}
            }
        }
        "music_controls" -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(58.dp)
                    .cornerRadius(10.dp)
                    .background(imageProvider = ImageProvider(R.drawable.widget_bg_album)),
                contentAlignment = Alignment.Center,
            ) {
                val artwork = now?.artwork
                if (artwork != null) {
                    Image(
                        provider = ImageProvider(artwork),
                        contentDescription = "Pochette de $title",
                        contentScale = ContentScale.Crop,
                        modifier = GlanceModifier.size(58.dp).cornerRadius(10.dp),
                    )
                } else {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_music),
                        contentDescription = "Musique",
                        modifier = GlanceModifier.size(26.dp),
                    )
                }
            }
            Spacer(GlanceModifier.width(10.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                GText(title, c.fg, 12, FontWeight.Bold)
                GText(artist, c.muted, 9, FontWeight.Medium)
                Spacer(GlanceModifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_previous),
                        contentDescription = "Morceau précédent",
                        colorFilter = androidx.glance.ColorFilter.tint(c.fg),
                        modifier = GlanceModifier
                            .size(24.dp)
                            .clickable(actionRunCallback<GenericMediaAction>(actionParametersOf(GenericMediaActionParam to "previous")))
                            .padding(3.dp),
                    )
                    Spacer(GlanceModifier.width(8.dp))
                    MusicPlayButton(
                        iconRes = if (playing) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
                        label = if (playing) "Mettre en pause" else "Lire",
                        action = "toggle",
                        c = c,
                    )
                    Spacer(GlanceModifier.width(8.dp))
                    Image(
                        provider = ImageProvider(R.drawable.ic_widget_next),
                        contentDescription = "Morceau suivant",
                        colorFilter = androidx.glance.ColorFilter.tint(c.fg),
                        modifier = GlanceModifier
                            .size(24.dp)
                            .clickable(actionRunCallback<GenericMediaAction>(actionParametersOf(GenericMediaActionParam to "next")))
                            .padding(3.dp),
                    )
                }
            }
        }
        "music_band" -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(34.dp)
                    .cornerRadius(6.dp)
                    .background(c.soft),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_music),
                    contentDescription = "Musique",
                    colorFilter = androidx.glance.ColorFilter.tint(c.accent),
                    modifier = GlanceModifier.size(18.dp),
                )
            }
            Spacer(GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                GText(title, c.fg, 11, FontWeight.Bold)
                GText(artist, c.muted, 9, FontWeight.Medium)
            }
            MusicPlayButton(
                iconRes = if (playing) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
                label = if (playing) "Mettre en pause" else "Lire",
                action = "toggle",
                c = c,
                size = 28,
                padding = 6,
            )
        }
        "music_square" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                provider = ImageProvider(R.drawable.ic_widget_music),
                contentDescription = "Musique",
                colorFilter = androidx.glance.ColorFilter.tint(c.accent),
                modifier = GlanceModifier.size(28.dp),
            )
            Spacer(GlanceModifier.height(5.dp))
            GText(title, c.fg, 11, FontWeight.Bold, align = TextAlign.Center)
            GText(artist, c.muted, 9, FontWeight.Medium, align = TextAlign.Center)
            Spacer(GlanceModifier.height(3.dp))
            GText(if (playing) "EN LECTURE" else "EN PAUSE", c.accent, 8, FontWeight.Bold)
        }
        else -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GText(
                when {
                    now == null -> "AUCUNE LECTURE"
                    playing -> "EN LECTURE"
                    else -> "EN PAUSE"
                },
                c.accent,
                8,
                FontWeight.Bold,
            )
            Spacer(GlanceModifier.height(2.dp))
            GText(title, c.fg, 13, FontWeight.Bold)
            GText(artist, c.muted, 10, FontWeight.Medium)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Essentiels
// ---------------------------------------------------------------------------------------------

@Composable
private fun GenStatBar(label: String, value: String, fraction: Float, c: GenColors) {
    Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 5.dp)) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GText(label, c.muted, 9, FontWeight.Medium, modifier = GlanceModifier.defaultWeight())
            GText(value, c.fg, 9, FontWeight.Bold)
        }
        Spacer(GlanceModifier.height(2.dp))
        LinearProgressIndicator(
            progress = fraction.coerceIn(0.04f, 0.96f),
            modifier = GlanceModifier.fillMaxWidth().height(5.dp).cornerRadius(2.dp),
            color = c.accent,
            backgroundColor = c.muted,
        )
    }
}

@Composable
private fun GenGauge(label: String, value: String, fraction: Float, c: GenColors, modifier: GlanceModifier) {
    Column(modifier = modifier) {
        GText(label.uppercase(Locale.FRENCH), c.muted, 8, FontWeight.Bold)
        Spacer(GlanceModifier.height(2.dp))
        GText(value, c.fg, 13, FontWeight.Bold)
        Spacer(GlanceModifier.height(4.dp))
        LinearProgressIndicator(
            progress = fraction.coerceIn(0.04f, 0.96f),
            modifier = GlanceModifier.fillMaxWidth().height(6.dp).cornerRadius(2.dp),
            color = c.accent,
            backgroundColor = c.muted,
        )
    }
}

@Composable
private fun EssentialsGenerated(context: Context, spec: GeneratedWidgetSpec, data: GenericWidgetData, c: GenColors) {
    val battery = data.battery
    val system = data.system
    val open = actionStartActivity(openCategoryIntent(context, WidgetCategory.ESSENTIALS.key))
    val locale = Locale.FRENCH

    when (spec.layout.key) {
        "essentials_battery" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GText("${battery.level}%", c.fg, 22, FontWeight.Bold)
            Spacer(GlanceModifier.height(4.dp))
            LinearProgressIndicator(
                progress = (battery.level / 100f).coerceIn(0.04f, 0.96f),
                modifier = GlanceModifier.width(36.dp).height(4.dp).cornerRadius(2.dp),
                color = c.accent,
                backgroundColor = c.muted,
            )
            Spacer(GlanceModifier.height(4.dp))
            GText("BATTERIE", c.muted, 7, FontWeight.Bold)
        }
        "essentials_charge" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GText("${battery.level}%", c.fg, 22, FontWeight.Bold, modifier = GlanceModifier.defaultWeight())
                GText(if (battery.isCharging) "EN CHARGE" else "SUR BATTERIE", c.accent, 8, FontWeight.Bold)
            }
            Spacer(GlanceModifier.height(6.dp))
            LinearProgressIndicator(
                progress = (battery.level / 100f).coerceIn(0.04f, 0.96f),
                modifier = GlanceModifier.fillMaxWidth().height(8.dp).cornerRadius(2.dp),
                color = c.accent,
                backgroundColor = c.muted,
            )
        }
        "essentials_stats" -> Column(modifier = baseModifier(spec, c, open)) {
            GText("SYSTÈME", c.accent, 8, FontWeight.Bold)
            Spacer(GlanceModifier.height(5.dp))
            GenStatBar("Batterie", "${battery.level} %", battery.level / 100f, c)
            GenStatBar("Stockage", String.format(locale, "%.1f Go", system.storage.freeGb), system.storage.usedFraction, c)
            GenStatBar("Mémoire", String.format(locale, "%.1f Go", system.memory.freeGb), system.memory.usedFraction, c)
        }
        "essentials_systemwide" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GText("ÉTAT DU TÉLÉPHONE", c.accent, 8, FontWeight.Bold)
            Spacer(GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GenGauge("Batterie", "${battery.level} %", battery.level / 100f, c, GlanceModifier.defaultWeight())
                Spacer(GlanceModifier.width(10.dp))
                GenGauge("Stockage", String.format(locale, "%.1f Go", system.storage.freeGb), system.storage.usedFraction, c, GlanceModifier.defaultWeight())
                Spacer(GlanceModifier.width(10.dp))
                GenGauge("Mémoire", String.format(locale, "%.1f Go", system.memory.freeGb), system.memory.usedFraction, c, GlanceModifier.defaultWeight())
            }
        }
        "essentials_shortcuts" -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                R.drawable.ic_shortcut_phone to "Téléphone",
                R.drawable.ic_shortcut_messages to "Messages",
                R.drawable.ic_shortcut_camera to "Caméra",
                R.drawable.ic_shortcut_browser to "Internet",
            ).forEach { (icon, label) ->
                Column(
                    modifier = GlanceModifier.defaultWeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = GlanceModifier
                            .size(32.dp)
                            .cornerRadius(6.dp)
                            .background(c.soft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            provider = ImageProvider(icon),
                            contentDescription = label,
                            colorFilter = androidx.glance.ColorFilter.tint(c.accent),
                            modifier = GlanceModifier.size(18.dp),
                        )
                    }
                    Spacer(GlanceModifier.height(3.dp))
                    GText(label, c.fg, 8, FontWeight.Bold)
                }
            }
        }
        else -> Row(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .cornerRadius(18.dp)
                    .background(c.soft)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    provider = ImageProvider(R.drawable.ic_widget_search),
                    contentDescription = "Rechercher",
                    colorFilter = androidx.glance.ColorFilter.tint(c.accent),
                    modifier = GlanceModifier.size(18.dp),
                )
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    GText("RECHERCHER", c.accent, 8, FontWeight.Bold)
                    GText(data.searchEngine, c.fg, 11, FontWeight.Bold)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Personnel
// ---------------------------------------------------------------------------------------------

@Composable
private fun PersonalGenerated(context: Context, spec: GeneratedWidgetSpec, data: GenericWidgetData, c: GenColors) {
    val hydration = data.hydration
    val goal = hydration.goalGlasses.coerceIn(4, 16)
    val count = hydration.count.coerceIn(0, 99)
    val quote = data.quote
    val note = data.note
    val open = actionStartActivity(openCategoryIntent(context, WidgetCategory.PERSONAL.key))

    when (spec.layout.key) {
        "personal_water" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GText("$count/$goal", c.fg, 20, FontWeight.Bold)
            Spacer(GlanceModifier.height(4.dp))
            LinearProgressIndicator(
                progress = (count.toFloat() / goal.toFloat()).coerceIn(0.04f, 0.96f),
                modifier = GlanceModifier.width(36.dp).height(4.dp).cornerRadius(2.dp),
                color = c.accent,
                backgroundColor = c.muted,
            )
            Spacer(GlanceModifier.height(4.dp))
            GText("VERRES", c.muted, 7, FontWeight.Bold)
        }
        "personal_hydration" -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GText("HYDRATATION", c.accent, 8, FontWeight.Bold, modifier = GlanceModifier.defaultWeight())
                GText("$count / $goal verres", c.fg, 10, FontWeight.Bold)
            }
            Spacer(GlanceModifier.height(6.dp))
            LinearProgressIndicator(
                progress = (count.toFloat() / goal.toFloat()).coerceIn(0.04f, 0.96f),
                modifier = GlanceModifier.fillMaxWidth().height(8.dp).cornerRadius(2.dp),
                color = c.accent,
                backgroundColor = c.muted,
            )
        }
        "personal_quote" -> Column(modifier = baseModifier(spec, c, open)) {
            GText("CITATION", c.accent, 8, FontWeight.Bold)
            Spacer(GlanceModifier.height(4.dp))
            GText("« ${quote.text} »", c.fg, 11, FontWeight.Medium, maxLines = 4)
            Spacer(GlanceModifier.height(4.dp))
            GText("— ${quote.author}", c.muted, 9, FontWeight.Medium)
        }
        "personal_thought" -> Column(modifier = baseModifier(spec, c, open)) {
            GText("“", c.accent, 24, FontWeight.Bold)
            GText(quote.text, c.fg, 10, FontWeight.Medium, maxLines = 3)
            Spacer(GlanceModifier.height(4.dp))
            GText("— ${quote.author}", c.muted, 8, FontWeight.Medium)
        }
        "personal_note" -> Column(modifier = baseModifier(spec, c, open)) {
            GText(note.title.uppercase(Locale.FRENCH), c.accent, 8, FontWeight.Bold)
            Spacer(GlanceModifier.height(4.dp))
            GText(note.text, c.fg, 11, FontWeight.Medium, maxLines = 4)
        }
        else -> Column(
            modifier = baseModifier(spec, c, open),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = GlanceModifier
                    .size(44.dp)
                    .cornerRadius(8.dp)
                    .background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                GText(data.dice.toString(), c.onAccent, 24, FontWeight.Bold)
            }
            Spacer(GlanceModifier.height(6.dp))
            GText("DÉ", c.muted, 8, FontWeight.Bold)
        }
    }
}
