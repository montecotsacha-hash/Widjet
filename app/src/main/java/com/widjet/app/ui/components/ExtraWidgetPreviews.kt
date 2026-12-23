package com.widjet.app.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.core.model.DiceConfig
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.MonthConfig
import com.widjet.app.core.model.NoteConfig
import com.widjet.app.core.model.PhotoConfig
import com.widjet.app.core.model.QuoteConfig
import com.widjet.app.core.model.SearchConfig
import com.widjet.app.data.quotes.QuoteCatalog
import com.widjet.app.data.system.BatteryInfo
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.ui.i18n.LocalStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
private fun ExtraSurface(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    showBorder: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(10.dp)
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = color,
            border = if (showBorder) BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)) else null,
            modifier = modifier.fillMaxWidth(),
        ) { content() }
    } else {
        Surface(
            shape = shape,
            color = color,
            border = if (showBorder) BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)) else null,
            modifier = modifier.fillMaxWidth(),
        ) { content() }
    }
}

@Composable
private fun MiniBar(fraction: Float, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    LinearProgressIndicator(
        progress = { fraction.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(2.dp)),
        color = colors.primary,
        trackColor = colors.surfaceVariant,
    )
}

@Composable
fun BatteryWidgetPreview(
    battery: BatteryInfo,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    ExtraSurface(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "BATTERIE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp, fontSize = 10.sp),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${battery.level}%",
                fontSize = 34.sp,
                lineHeight = 37.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface,
                maxLines = 1,
                softWrap = false,
            )
            Spacer(Modifier.height(10.dp))
            MiniBar(battery.level / 100f)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (battery.isCharging) "En charge" else "Batterie",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.primary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f),
                )
                val temp = battery.temperatureC
                if (temp != null) {
                    Text(
                        text = String.format(Locale.FRENCH, "%.1f °C", temp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
fun SystemWidgetPreview(
    snapshot: SystemSnapshot,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    ExtraSurface(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "SYSTÈME",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 10.sp),
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            PreviewStatRow("Batterie", "${snapshot.battery.level}%", snapshot.battery.level / 100f)
            PreviewStatRow(
                "Stockage",
                String.format(Locale.FRENCH, "%.1f Go", snapshot.storage.freeGb),
                snapshot.storage.usedFraction,
            )
            PreviewStatRow(
                "Mémoire",
                String.format(Locale.FRENCH, "%.1f Go", snapshot.memory.freeGb),
                snapshot.memory.usedFraction,
                last = true,
            )
        }
    }
}

@Composable
private fun PreviewStatRow(label: String, value: String, fraction: Float, last: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.padding(bottom = if (last) 0.dp else 7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                maxLines = 1,
                softWrap = false,
            )
        }
        Spacer(Modifier.height(3.dp))
        MiniBar(fraction, Modifier.height(5.dp))
    }
}

@Composable
fun HydrationWidgetPreview(
    config: HydrationConfig,
    modifier: Modifier = Modifier,
    onDelta: ((Int) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val goal = config.goalGlasses.coerceIn(4, 16)
    val count = config.count.coerceIn(0, 99)
    ExtraSurface(modifier = modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = "HYDRATATION",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontSize = 10.sp),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
            )
            Text(
                text = "$count / $goal verres",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(top = 2.dp),
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                for (index in 0 until goal) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index < count) colors.primary else colors.surfaceVariant),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (count >= goal) "Objectif atteint !" else "Objectif : $goal verres",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceVariant,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .then(if (onDelta != null) Modifier.clickable { onDelta(-1) } else Modifier),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "−",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = colors.primary,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .then(if (onDelta != null) Modifier.clickable { onDelta(1) } else Modifier),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteWidgetPreview(
    config: QuoteConfig,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val quote = remember(config.index) { QuoteCatalog.at(config.index) }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.primaryContainer,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(if (onNext != null) Modifier.clickable(onClick = onNext) else Modifier),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "CITATION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.3.sp, fontSize = 9.sp),
                    color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = colors.onPrimaryContainer.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = "Autre",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = colors.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "« ${quote.text} »",
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp, lineHeight = 18.sp),
                color = colors.onPrimaryContainer,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            if (config.showAuthor) {
                Text(
                    text = "— ${quote.author}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                    color = colors.onPrimaryContainer.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
fun NoteWidgetPreview(
    config: NoteConfig,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val shownTitle = if (config.title.isBlank() || config.title == "Ma note") strings.cfgMyNote else config.title
    val shownText = if (config.text.isBlank() || config.text == "Touchez pour écrire votre première note.") strings.cfgNotePreviewEmpty else config.text
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.primaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = shownTitle.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 10.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = shownText,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onPrimaryContainer,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.cfgNoteEdit,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.65f),
            )
        }
    }
}

@Composable
fun NoteListPreview(
    title: String,
    items: List<String>,
    footer: String = "",
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.primaryContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(
                text = title.ifBlank { strings.cfgListDefaultTitle("list_shop") }.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 10.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            items.take(6).forEach { raw ->
                val label = raw.take(32)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(colors.onPrimaryContainer.copy(alpha = 0.16f)),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = colors.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (footer.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = footer,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = colors.onPrimaryContainer.copy(alpha = 0.75f),
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.cfgNoteEdit,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.65f),
            )
        }
    }
}

@Composable
fun PhotoWidgetPreview(
    config: PhotoConfig,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, config.uri) {
        value = if (config.uri.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(Uri.parse(config.uri))
                        ?.use { BitmapFactory.decodeStream(it) }
                        ?.asImageBitmap()
                }.getOrNull()
            }
        }
    }
    val caption = config.caption.trim()
    ExtraSurface(modifier = modifier) {
        Column(Modifier.padding(if (caption.isBlank() && bitmap != null) 0.dp else 10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(if (caption.isBlank() && bitmap != null) 28.dp else 20.dp))
                    .background(
                        if (bitmap == null) {
                            Brush.linearGradient(listOf(colors.surfaceVariant, colors.surfaceVariant))
                        } else {
                            Brush.linearGradient(listOf(Color(0xFF2B3BFF), Color(0xFF101012)))
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                val bmp = bitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Photo,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Choisissez une photo",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (caption.isNotBlank()) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 7.dp, start = 4.dp, end = 4.dp),
                )
            }
        }
    }
}

@Composable
fun SearchWidgetPreview(
    config: SearchConfig,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    ExtraSurface(modifier = modifier) {
        BoxWithConstraints {
            val compact = maxWidth < 190.dp
            Row(
                modifier = Modifier.padding(
                    horizontal = if (compact) 10.dp else 12.dp,
                    vertical = if (compact) 9.dp else 10.dp,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 30.dp else 36.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(if (compact) 16.dp else 18.dp),
                    )
                }
                Spacer(Modifier.width(if (compact) 8.dp else 10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = config.title.ifBlank { "Rechercher" },
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = if (compact) 11.sp else 13.5.sp, fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!compact) {
                        Text(
                            text = "Rechercher sur ${config.engine.label}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (!compact) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun MonthWidgetPreview(
    config: MonthConfig,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val locale = Locale.FRENCH
    val today = remember { LocalDate.now() }
    val grid = remember(config.startMonday, today) {
        val first = today.withDayOfMonth(1)
        val leading = if (config.startMonday) {
            (first.dayOfWeek.value - DayOfWeek.MONDAY.value + 7) % 7
        } else {
            first.dayOfWeek.value % 7
        }
        val cells = mutableListOf<Int?>()
        repeat(leading) { cells += null }
        for (day in 1..today.lengthOfMonth()) cells += day
        while (cells.size % 7 != 0) cells += null
        val labels = if (config.startMonday) {
            listOf("L", "M", "M", "J", "V", "S", "D")
        } else {
            listOf("D", "L", "M", "M", "J", "V", "S")
        }
        val title = first.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale))
            .replaceFirstChar { it.uppercase(locale) }
        Triple(title, labels, cells.chunked(7))
    }
    ExtraSurface(modifier = modifier) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = grid.first.uppercase(locale),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth()) {
                grid.second.forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            grid.third.forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        val isToday = day == today.dayOfMonth
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(21.dp)
                                .clip(CircleShape)
                                .background(if (isToday) colors.primary else Color.Transparent),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (day != null) {
                                Text(
                                    text = day.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (isToday) colors.onPrimary else colors.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiceWidgetPreview(
    config: DiceConfig,
    modifier: Modifier = Modifier,
    onRoll: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.primaryContainer,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(if (onRoll != null) Modifier.clickable(onClick = onRoll) else Modifier),
    ) {
        BoxWithConstraints {
            val compact = maxWidth < 190.dp
            Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "DÉ À JOUER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp, fontSize = 9.5.sp),
                    color = colors.onPrimaryContainer,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f),
                )
                if (!compact) {
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = colors.surfaceVariant,
                ) {
                    Text(
                        text = "Régler",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = colors.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = config.value.coerceIn(1, 6).toString(),
                fontSize = 48.sp,
                lineHeight = 52.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onPrimaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Touchez pour relancer",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = colors.onPrimaryContainer.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            }
        }
    }
}
