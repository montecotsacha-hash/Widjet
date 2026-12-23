package com.widjet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.R
import com.widjet.app.core.model.QuickAction
import com.widjet.app.core.model.ShortcutSlot
import com.widjet.app.core.model.ShortcutType
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.calendar.eventsForDay
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.shortcuts.InstalledApp
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.data.weather.conditionLabel
import com.widjet.app.data.weather.formatTemperature
import com.widjet.app.data.weather.hourLabel
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val DemoNowPlaying = NowPlaying(
    title = "Aube dorée",
    artist = "Lumen · Démo",
    isPlaying = false,
    artwork = null,
    isDemo = true,
)

@Composable
fun SampleBadge(
    text: String = "APERÇU",
    modifier: Modifier = Modifier,
    contentColor: Color = Color.White,
    backgroundColor: Color = Color.White.copy(alpha = 0.2f),
) {
    Surface(color = backgroundColor, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun WeatherWidgetPreview(
    weather: WeatherSnapshot,
    unit: TemperatureUnit,
    isSample: Boolean,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    onRefresh: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(228.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1D1B3A), Color(0xFF2A2350), Color(0xFF7A2E1A)),
                )
            ),
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.95f, size.height * 0.05f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.width * 0.30f,
                center = Offset(size.width * 0.05f, size.height * 1.05f),
            )
        }
        Column(Modifier.fillMaxSize().padding(18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = weather.city.name.uppercase(Locale.FRENCH),
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                if (isSample) SampleBadge()
                if (onRefresh != null) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = onRefresh,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Actualiser la météo",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = formatTemperature(weather.temperatureC, unit),
                        color = Color.White,
                        fontSize = 50.sp,
                        lineHeight = 54.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-2).sp,
                    )
                    Text(
                        text = conditionLabel(weather.weatherCode, weather.isDay),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                    Text(
                        text = "Ressenti ${formatTemperature(weather.feelsLikeC, unit)} · Humidité ${weather.humidity} %",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                AnimatedWeatherArt(
                    code = weather.weatherCode,
                    isDay = weather.isDay,
                    modifier = Modifier.size(98.dp),
                )
            }

            if (weather.hourly.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    weather.nextHours(4).forEach { hour ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = hourLabel(hour.time),
                                color = Color.White.copy(alpha = 0.75f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Text(
                                text = formatTemperature(hour.tempC, unit),
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarWidgetPreview(
    events: List<CalendarEvent>,
    title: String,
    modifier: Modifier = Modifier,
    isSample: Boolean = false,
    date: LocalDate = LocalDate.now(),
) {
    val colors = MaterialTheme.colorScheme
    val zone = remember { ZoneId.systemDefault() }
    val locale = Locale.FRENCH
    val allEvents = remember(events, date, zone) { eventsForDay(events, date, zone) }
    val shown = allEvents.take(3)
    val weekday = remember(date) { date.format(DateTimeFormatter.ofPattern("EEE", locale)).uppercase(locale) }
    val month = remember(date) { date.format(DateTimeFormatter.ofPattern("MMM", locale)).uppercase(locale) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(
                modifier = Modifier
                    .width(62.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary)))
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = weekday,
                    color = colors.onPrimary,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                    maxLines = 1,
                )
                Text(
                    text = date.dayOfMonth.toString(),
                    color = colors.onPrimary,
                    fontSize = 26.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = month,
                    color = colors.onPrimary,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp),
                    maxLines = 1,
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${allEvents.size} événement${if (allEvents.size > 1) "s" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    if (isSample) {
                        SampleBadge(
                            contentColor = colors.primary,
                            backgroundColor = colors.primaryContainer,
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                if (shown.isEmpty()) {
                    Text(
                        text = "Journée libre",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Aucun événement prévu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                } else {
                    shown.forEach { event ->
                        val time = if (event.allDay) {
                            "Journée"
                        } else {
                            java.time.Instant.ofEpochMilli(event.begin).atZone(zone)
                                .format(DateTimeFormatter.ofPattern("HH:mm"))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = time,
                                color = colors.primary,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp),
                                modifier = Modifier.width(46.dp).padding(top = 3.dp),
                                maxLines = 1,
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (event.location.isNotBlank()) {
                                    Text(
                                        text = event.location,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MusicWidgetPreview(
    nowPlaying: NowPlaying,
    showAlbumArt: Boolean,
    title: String,
    modifier: Modifier = Modifier,
    isSample: Boolean = false,
    onAction: ((String) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val enabled = !isSample && onAction != null
    val ratio = if (nowPlaying.durationMs > 0) {
        (nowPlaying.positionMs.toFloat() / nowPlaying.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showAlbumArt) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFF6B35), Color(0xFF17B8A6), Color(0xFF1D1B3A))
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val artwork = nowPlaying.artwork
                    if (artwork != null) {
                        Image(
                            bitmap = artwork.asImageBitmap(),
                            contentDescription = "Pochette de ${nowPlaying.title}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp)),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp),
                        )
                        if (isSample) {
                            SampleBadge(modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp))
                        }
                    }
                }
                Spacer(Modifier.width(14.dp))
            }

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title.uppercase(Locale.FRENCH),
                        color = colors.primary,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                    )
                    if (isSample && !showAlbumArt) {
                        SampleBadge(
                            contentColor = colors.primary,
                            backgroundColor = colors.primaryContainer,
                        )
                    }
                }
                Text(
                    text = nowPlaying.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Text(
                    text = nowPlaying.artist,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (enabled) onAction?.invoke("previous") },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Morceau précédent",
                            tint = colors.onSurface,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colors.primary)
                            .clickable(enabled = enabled) { onAction?.invoke("toggle") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (nowPlaying.isPlaying) "Mettre en pause" else "Lire",
                            tint = colors.onPrimary,
                            modifier = Modifier.size(25.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = { if (enabled) onAction?.invoke("next") },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Morceau suivant",
                            tint = colors.onSurface,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (isSample) {
                        Text(
                            text = "Démo",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                if (nowPlaying.durationMs > 0) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
                        color = colors.primary,
                        trackColor = colors.surfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun ShortcutsWidgetPreview(
    config: ShortcutsConfig,
    apps: List<InstalledApp>,
    modifier: Modifier = Modifier,
    onSlotClick: ((Int) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = config.title.uppercase(Locale.FRENCH),
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                if (onSlotClick != null) {
                    Text(
                        text = "Touchez pour modifier",
                        color = colors.primary,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (index in 0 until 4) {
                    val slot = config.slots.getOrNull(index) ?: ShortcutsConfig.DEFAULT_SLOTS[index]
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .then(
                                if (onSlotClick != null) {
                                    Modifier.clickable { onSlotClick(index) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(colors.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            ShortcutSlotIcon(slot = slot, apps = apps, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = slot.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium, fontSize = 10.sp),
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShortcutSlotIcon(
    slot: ShortcutSlot,
    apps: List<InstalledApp>,
    modifier: Modifier = Modifier,
) {
    val tint = MaterialTheme.colorScheme.onPrimaryContainer
    when (slot.type) {
        ShortcutType.ACTION -> {
            val action = QuickAction.fromKey(slot.key) ?: QuickAction.Browser
            Icon(
                painter = painterResource(action.iconRes),
                contentDescription = slot.label,
                tint = tint,
                modifier = modifier,
            )
        }
        ShortcutType.APP -> {
            val app = apps.firstOrNull { it.packageName == slot.key }
            val icon = app?.icon
            if (icon != null) {
                Image(
                    bitmap = icon.asImageBitmap(),
                    contentDescription = slot.label,
                    contentScale = ContentScale.Fit,
                    modifier = modifier.clip(RoundedCornerShape(8.dp)),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_shortcut_app),
                    contentDescription = slot.label,
                    tint = tint,
                    modifier = modifier,
                )
            }
        }
    }
}
