package com.widjet.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.R
import com.widjet.app.core.model.GeneratedWidgetSpec
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.NoteConfig
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.quotes.Quote
import com.widjet.app.data.system.BatteryInfo
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.data.weather.conditionLabel
import com.widjet.app.data.weather.formatTemperature
import com.widjet.app.data.weather.hourLabel
import com.widjet.app.ui.theme.Barlow
import com.widjet.app.ui.theme.WidjetMono
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class PreviewPayload(
    val weather: WeatherSnapshot,
    val unit: TemperatureUnit,
    val today: LocalDate,
    val events: List<CalendarEvent>,
    val nowPlaying: NowPlaying,
    val battery: BatteryInfo,
    val system: SystemSnapshot,
    val hydration: HydrationConfig,
    val quote: Quote,
    val note: NoteConfig,
    val dice: Int,
    val monthStartMonday: Boolean,
    val searchEngine: String,
)

private data class PreviewColors(
    val bg: Color,
    val fg: Color,
    val accent: Color,
    val onAccent: Color,
    val muted: Color,
    val soft: Color,
)

private fun colorsOf(spec: GeneratedWidgetSpec): PreviewColors {
    val fg = Color(spec.palette.fg)
    return PreviewColors(
        bg = Color(spec.palette.bg),
        fg = fg,
        accent = Color(spec.palette.accent),
        onAccent = Color(spec.palette.onAccent),
        muted = Color(spec.palette.muted),
        soft = fg.copy(alpha = 0.13f),
    )
}

/**
 * Aperçu réel d'un widget généré : même mise en page, mêmes données et mêmes couleurs que le widget
 * posé sur l'écran d'accueil. Le contenu est dessiné à taille fixe (une cellule = 76 dp) puis réduit
 * pour tenir dans [width].
 */
@Composable
fun GeneratedWidgetPreview(
    spec: GeneratedWidgetSpec,
    data: PreviewPayload,
    modifier: Modifier = Modifier,
    width: Dp = 148.dp,
) {
    val refW = 76.dp * spec.layout.cellsW
    val refH = 76.dp * spec.layout.cellsH
    val scale = width / refW
    val c = colorsOf(spec)
    val tiny = spec.layout.cellsW <= 1
    Layout(
        content = {
            Box(
                modifier = Modifier
                    .size(refW, refH)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0f)
                    }
                    .background(c.bg)
                    .padding(if (tiny) 9.dp else 12.dp),
            ) {
                when (spec.category) {
                    com.widjet.app.core.model.WidgetCategory.WEATHER -> WeatherPreviewLayout(spec.layout.key, data, c)
                    com.widjet.app.core.model.WidgetCategory.AGENDA -> AgendaPreviewLayout(spec.layout.key, data, c)
                    com.widjet.app.core.model.WidgetCategory.MUSIC -> MusicPreviewLayout(spec.layout.key, data, c)
                    com.widjet.app.core.model.WidgetCategory.ESSENTIALS -> EssentialsPreviewLayout(spec.layout.key, data, c)
                    com.widjet.app.core.model.WidgetCategory.PERSONAL -> PersonalPreviewLayout(spec.layout.key, data, c)
                }
            }
        },
        modifier = modifier
            .size(width, refH * scale)
            .clip(RoundedCornerShape(14.dp)),
    ) { measurables, constraints ->
        val placeable = measurables.first().measure(
            Constraints.fixed(refW.roundToPx(), refH.roundToPx()),
        )
        layout(constraints.maxWidth, constraints.maxHeight) {
            placeable.place(0, 0)
        }
    }
}

@Composable
private fun PText(
    text: String,
    color: Color,
    size: Number,
    weight: FontWeight = FontWeight.Medium,
    maxLines: Int = 1,
    modifier: Modifier = Modifier,
    font: FontFamily = Barlow,
    align: TextAlign? = null,
    letterSpacing: TextUnit = 0.sp,
) {
    Text(
        text = text,
        color = color,
        fontFamily = font,
        fontWeight = weight,
        fontSize = size.toFloat().sp,
        lineHeight = (size.toFloat() * 1.18f).sp,
        letterSpacing = letterSpacing,
        textAlign = align ?: TextAlign.Start,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
private fun PBar(fraction: Float, color: Color, track: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(track),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0.04f, 0.96f))
                .background(color),
        )
    }
}

private fun CalendarEvent.timeLabel(zone: ZoneId): String =
    if (allDay) "Journée" else Instant.ofEpochMilli(begin).atZone(zone).format(DateTimeFormatter.ofPattern("HH:mm"))

// ---------------------------------------------------------------------------------------------
// Météo
// ---------------------------------------------------------------------------------------------

@Composable
private fun WeatherPreviewLayout(key: String, data: PreviewPayload, c: PreviewColors) {
    val w = data.weather
    val unit = data.unit
    val temp = formatTemperature(w.temperatureC, unit)
    val cond = conditionLabel(w.weatherCode, w.isDay)
    val city = w.city.name.uppercase(Locale.FRENCH)

    when (key) {
        "weather_pill" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PText(temp, c.fg, 25, FontWeight.Bold)
            PText(cond, c.muted, 9.5f, FontWeight.Medium)
        }
        "weather_row" -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedWeatherArt(code = w.weatherCode, isDay = w.isDay, modifier = Modifier.size(38.dp))
            Spacer(Modifier.width(8.dp))
            Column {
                PText(temp, c.fg, 23, FontWeight.Bold)
                PText("$city · $cond", c.muted, 9.5f)
            }
        }
        "weather_square" -> Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PText(city, c.muted, 8.5f, FontWeight.Bold, modifier = Modifier.weight(1f), letterSpacing = 0.5.sp)
                AnimatedWeatherArt(code = w.weatherCode, isDay = w.isDay, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(4.dp))
            PText(temp, c.fg, 32, FontWeight.Bold)
            PText(cond, c.accent, 10.5f, FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            PText(
                "Max ${formatTemperature(w.highC, unit)} · Min ${formatTemperature(w.lowC, unit)}",
                c.muted,
                8.5f,
            )
        }
        "weather_hours" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PText(city, c.muted, 8.5f, FontWeight.Bold, modifier = Modifier.weight(1f), letterSpacing = 0.5.sp)
                PText("$temp · $cond", c.fg, 9.5f, FontWeight.Bold)
            }
            Spacer(Modifier.height(5.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                w.nextHours(4).forEach { hour ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        PText(hourLabel(hour.time), c.muted, 8.5f)
                        PText(formatTemperature(hour.tempC, unit), c.fg, 14, FontWeight.Bold)
                    }
                }
            }
        }
        "weather_classic" -> Column(modifier = Modifier.fillMaxSize()) {
            PText(city, c.muted, 8.5f, FontWeight.Bold, letterSpacing = 0.5.sp)
            Row(modifier = Modifier.fillMaxWidth().weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    PText(temp, c.fg, 36, FontWeight.Bold)
                    PText(cond, c.accent, 11, FontWeight.Bold)
                    PText(
                        "Ressenti ${formatTemperature(w.feelsLikeC, unit)} · Vent ${w.windKmh.toInt()} km/h",
                        c.muted,
                        8.5f,
                    )
                }
                AnimatedWeatherArt(code = w.weatherCode, isDay = w.isDay, modifier = Modifier.size(48.dp))
            }
            PText(
                "Max ${formatTemperature(w.highC, unit)} · Min ${formatTemperature(w.lowC, unit)}",
                c.muted,
                9,
            )
        }
        else -> Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    PText(city, c.muted, 8.5f, FontWeight.Bold, letterSpacing = 0.5.sp)
                    PText(temp, c.fg, 27, FontWeight.Bold)
                    PText("$cond · Ressenti ${formatTemperature(w.feelsLikeC, unit)}", c.accent, 9, FontWeight.Bold)
                }
                AnimatedWeatherArt(code = w.weatherCode, isDay = w.isDay, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.soft)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            ) {
                w.nextHours(4).forEach { hour ->
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        PText(hourLabel(hour.time), c.muted, 8, maxLines = 1)
                        PText(formatTemperature(hour.tempC, unit), c.fg, 12, FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Agenda
// ---------------------------------------------------------------------------------------------

@Composable
private fun AgendaPreviewLayout(key: String, data: PreviewPayload, c: PreviewColors) {
    val zone = ZoneId.systemDefault()
    val locale = Locale.FRENCH
    val today = data.today
    val weekday = today.format(DateTimeFormatter.ofPattern("EEE", locale)).uppercase(locale)
    val month = today.format(DateTimeFormatter.ofPattern("MMM", locale)).uppercase(locale)
    val first = data.events.firstOrNull()

    when (key) {
        "agenda_day" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PText(today.dayOfMonth.toString(), c.fg, 30, FontWeight.Bold)
            PText(weekday, c.accent, 9, FontWeight.Bold, letterSpacing = 0.4.sp)
            PText(month, c.muted, 8.5f)
        }
        "agenda_next" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            PText("PROCHAIN", c.accent, 8, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(2.dp))
            PText(first?.title ?: "Journée libre", c.fg, 13.5f, FontWeight.Bold)
            PText(
                if (first != null) "${first.timeLabel(zone)} · ${data.events.size} événement${if (data.events.size > 1) "s" else ""}" else "Aucun événement prévu",
                c.muted,
                9,
            )
        }
        "agenda_today" -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .width(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.accent)
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PText(weekday, c.onAccent, 8, FontWeight.Bold)
                PText(today.dayOfMonth.toString(), c.onAccent, 23, FontWeight.Bold)
                PText(month, c.onAccent, 8, FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                PText("Aujourd'hui", c.fg, 12, FontWeight.Bold)
                Spacer(Modifier.height(3.dp))
                if (data.events.isEmpty()) {
                    PText("Journée libre", c.muted, 10)
                } else {
                    data.events.take(2).forEach { event ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PText(event.timeLabel(zone), c.accent, 8.5f, FontWeight.Bold, modifier = Modifier.width(36.dp))
                            PText(event.title, c.fg, 10, FontWeight.Medium, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        "agenda_strip" -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (0..4).forEach { offset ->
                val date = today.plusDays(offset.toLong())
                val label = if (offset == 0) "AUJ." else date.format(DateTimeFormatter.ofPattern("EEE", locale)).take(3).uppercase(locale)
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    PText(label, if (offset == 0) c.accent else c.muted, 8, FontWeight.Bold)
                    PText(
                        date.dayOfMonth.toString(),
                        if (offset == 0) c.accent else c.fg,
                        16,
                        FontWeight.Bold,
                    )
                }
            }
        }
        "agenda_month" -> {
            val monday = data.monthStartMonday
            val firstDay = today.withDayOfMonth(1)
            val offset = if (monday) firstDay.dayOfWeek.value - 1 else firstDay.dayOfWeek.value % 7
            val daysInMonth = today.lengthOfMonth()
            val weeks = (0 until (offset + daysInMonth + 6) / 7).map { week ->
                (0 until 7).map { col ->
                    val day = week * 7 + col - offset + 1
                    if (day in 1..daysInMonth) today.withDayOfMonth(day) else null
                }
            }
            val headers = if (monday) listOf("L", "M", "M", "J", "V", "S", "D") else listOf("D", "L", "M", "M", "J", "V", "S")
            Column(modifier = Modifier.fillMaxSize()) {
                PText(
                    today.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)),
                    c.accent,
                    10,
                    FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                )
                Spacer(Modifier.height(5.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    headers.forEach { letter ->
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            PText(letter, c.muted, 8.5f, FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                weeks.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { date ->
                            Box(
                                modifier = Modifier.weight(1f).height(20.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (date != null) {
                                    if (date == today) {
                                        Box(
                                            modifier = Modifier.size(19.dp).clip(CircleShape).background(c.accent),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            PText(date.dayOfMonth.toString(), c.onAccent, 9, FontWeight.Bold)
                                        }
                                    } else {
                                        PText(date.dayOfMonth.toString(), c.fg, 9)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        else -> Column(modifier = Modifier.fillMaxSize()) {
            PText("Aujourd'hui", c.accent, 9, FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                PText(today.dayOfMonth.toString(), c.fg, 25, FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Column {
                    PText(weekday, c.muted, 8, FontWeight.Bold)
                    PText(month, c.muted, 8)
                }
            }
            Spacer(Modifier.height(5.dp))
            if (data.events.isEmpty()) {
                PText("Journée libre", c.fg, 11, FontWeight.Bold)
                PText("Aucun événement prévu.", c.muted, 9)
            } else {
                data.events.take(2).forEach { event ->
                    PText(event.title, c.fg, 10, FontWeight.Bold)
                    PText(event.timeLabel(zone), c.accent, 8.5f, FontWeight.Bold, modifier = Modifier.padding(bottom = 3.dp))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Musique
// ---------------------------------------------------------------------------------------------

@Composable
private fun MusicPreviewLayout(key: String, data: PreviewPayload, c: PreviewColors) {
    val now = data.nowPlaying
    val title = now.title
    val artist = now.artist
    val playing = now.isPlaying

    when (key) {
        "music_note" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(32.dp).clip(CircleShape).background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = c.onAccent,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.height(5.dp))
            PText(title, c.fg, 8.5f, FontWeight.Bold, maxLines = 1, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
        }
        "music_compact" -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)).background(c.soft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                PText(title, c.fg, 12, FontWeight.Bold)
                PText(artist, c.muted, 9.5f)
            }
            if (playing) {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(c.accent))
            }
        }
        "music_controls" -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.soft),
                contentAlignment = Alignment.Center,
            ) {
                val art = now.artwork
                if (art != null) {
                    Image(
                        bitmap = art.asImageBitmap(),
                        contentDescription = title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = c.accent, modifier = Modifier.size(30.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                PText(title, c.fg, 12, FontWeight.Bold)
                PText(artist, c.muted, 9.5f)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.ChevronLeft, null, tint = c.fg, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier.size(26.dp).clip(CircleShape).background(c.accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = c.onAccent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Rounded.ChevronRight, null, tint = c.fg, modifier = Modifier.size(20.dp))
                }
            }
        }
        "music_band" -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(6.dp)).background(c.soft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, null, tint = c.accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                PText(title, c.fg, 11.5f, FontWeight.Bold)
                PText(artist, c.muted, 9)
            }
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = c.onAccent,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
        "music_square" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = c.onAccent,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(Modifier.height(7.dp))
            PText(title, c.fg, 11.5f, FontWeight.Bold, maxLines = 1, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
            PText(artist, c.muted, 9, maxLines = 1, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            PText(if (playing) "EN LECTURE" else "EN PAUSE", c.accent, 8, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.4.sp)
        }
        else -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            PText(if (playing) "EN LECTURE" else "EN PAUSE", c.accent, 8, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.4.sp)
            Spacer(Modifier.height(2.dp))
            PText(title, c.fg, 13.5f, FontWeight.Bold)
            PText(artist, c.muted, 10, maxLines = 1)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Essentiels
// ---------------------------------------------------------------------------------------------

@Composable
private fun StatBarPreview(label: String, value: String, fraction: Float, c: PreviewColors) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            PText(label, c.muted, 9.5f, modifier = Modifier.weight(1f))
            PText(value, c.fg, 9.5f, FontWeight.Bold)
        }
        Spacer(Modifier.height(3.dp))
        PBar(fraction, c.accent, c.muted.copy(alpha = 0.35f), Modifier.height(5.dp))
    }
}

@Composable
private fun EssentialsPreviewLayout(key: String, data: PreviewPayload, c: PreviewColors) {
    val battery = data.battery
    val system = data.system
    val locale = Locale.FRENCH

    when (key) {
        "essentials_battery" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PText("${battery.level}%", c.fg, 25, FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            PBar(battery.level / 100f, c.accent, c.muted.copy(alpha = 0.35f), Modifier.width(38.dp).height(4.dp))
            Spacer(Modifier.height(4.dp))
            PText("BATTERIE", c.muted, 8, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.4.sp)
        }
        "essentials_charge" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PText("${battery.level}%", c.fg, 24, FontWeight.Bold, modifier = Modifier.weight(1f))
                PText(if (battery.isCharging) "EN CHARGE" else "SUR BATTERIE", c.accent, 8.5f, FontWeight.Bold, font = WidjetMono, letterSpacing = 0.4.sp)
            }
            Spacer(Modifier.height(7.dp))
            PBar(battery.level / 100f, c.accent, c.muted.copy(alpha = 0.35f), Modifier.height(8.dp))
        }
        "essentials_stats" -> Column(modifier = Modifier.fillMaxSize()) {
            PText("SYSTÈME", c.accent, 8.5f, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(7.dp))
            StatBarPreview("Batterie", "${battery.level} %", battery.level / 100f, c)
            StatBarPreview("Stockage", String.format(locale, "%.1f Go", system.storage.freeGb), system.storage.usedFraction, c)
            StatBarPreview("Mémoire", String.format(locale, "%.1f Go", system.memory.freeGb), system.memory.usedFraction, c)
        }
        "essentials_systemwide" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            PText("ÉTAT DU TÉLÉPHONE", c.accent, 8.5f, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                GaugePreview("Batterie", "${battery.level} %", battery.level / 100f, c, Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                GaugePreview("Stockage", String.format(locale, "%.1f Go", system.storage.freeGb), system.storage.usedFraction, c, Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                GaugePreview("Mémoire", String.format(locale, "%.1f Go", system.memory.freeGb), system.memory.usedFraction, c, Modifier.weight(1f))
            }
        }
        "essentials_shortcuts" -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(
                R.drawable.ic_shortcut_phone to "Téléphone",
                R.drawable.ic_shortcut_messages to "Messages",
                R.drawable.ic_shortcut_camera to "Caméra",
                R.drawable.ic_shortcut_browser to "Internet",
            ).forEach { (icon, label) ->
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).background(c.soft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(icon),
                            contentDescription = label,
                            colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(c.accent),
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    PText(label, c.fg, 8.5f, FontWeight.Bold)
                }
            }
        }
        else -> Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.soft)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_widget_search),
                    contentDescription = null,
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(c.accent),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    PText("RECHERCHER", c.accent, 8, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.4.sp)
                    PText(data.searchEngine, c.fg, 11.5f, FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GaugePreview(label: String, value: String, fraction: Float, c: PreviewColors, modifier: Modifier) {
    Column(modifier = modifier) {
        PText(label.uppercase(Locale.FRENCH), c.muted, 8, FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        PText(value, c.fg, 13, FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        PBar(fraction, c.accent, c.muted.copy(alpha = 0.35f), Modifier.height(5.dp))
    }
}

// ---------------------------------------------------------------------------------------------
// Personnel
// ---------------------------------------------------------------------------------------------

@Composable
private fun PersonalPreviewLayout(key: String, data: PreviewPayload, c: PreviewColors) {
    val hydration = data.hydration
    val goal = hydration.goalGlasses.coerceIn(4, 16)
    val count = hydration.count.coerceIn(0, 99)
    val quote = data.quote
    val note = data.note

    when (key) {
        "personal_water" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PText("$count/$goal", c.fg, 23, FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            PBar(count.toFloat() / goal.toFloat(), c.accent, c.muted.copy(alpha = 0.35f), Modifier.width(38.dp).height(4.dp))
            Spacer(Modifier.height(4.dp))
            PText("VERRES", c.muted, 8, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.4.sp)
        }
        "personal_hydration" -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                PText("HYDRATATION", c.accent, 8.5f, FontWeight.Medium, font = WidjetMono, modifier = Modifier.weight(1f), letterSpacing = 0.4.sp)
                PText("$count / $goal verres", c.fg, 10, FontWeight.Bold)
            }
            Spacer(Modifier.height(7.dp))
            PBar(count.toFloat() / goal.toFloat(), c.accent, c.muted.copy(alpha = 0.35f), Modifier.height(8.dp))
        }
        "personal_quote" -> Column(modifier = Modifier.fillMaxSize()) {
            PText("CITATION", c.accent, 8.5f, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(5.dp))
            PText("« ${quote.text} »", c.fg, 11, FontWeight.Medium, maxLines = 4)
            Spacer(Modifier.weight(1f))
            PText("— ${quote.author}", c.muted, 9)
        }
        "personal_thought" -> Column(modifier = Modifier.fillMaxSize()) {
            PText("“", c.accent, 28, FontWeight.Bold)
            PText(quote.text, c.fg, 10.5f, FontWeight.Medium, maxLines = 3)
            Spacer(Modifier.weight(1f))
            PText("— ${quote.author}", c.muted, 8.5f)
        }
        "personal_note" -> Column(modifier = Modifier.fillMaxSize()) {
            PText(note.title.uppercase(Locale.FRENCH), c.accent, 8.5f, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(5.dp))
            PText(note.text, c.fg, 11, FontWeight.Medium, maxLines = 4)
        }
        else -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).background(c.accent),
                contentAlignment = Alignment.Center,
            ) {
                PText(data.dice.toString(), c.onAccent, 26, FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            PText("DÉ", c.muted, 8, FontWeight.Medium, font = WidjetMono, letterSpacing = 0.4.sp)
        }
    }
}
