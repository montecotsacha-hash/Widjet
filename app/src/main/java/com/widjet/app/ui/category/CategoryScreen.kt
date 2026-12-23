package com.widjet.app.ui.category

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.core.model.GeneratedWidgetCatalog
import com.widjet.app.core.model.GeneratedWidgetSpec
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetCategory
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.calendar.CalendarEvent
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.shortcuts.InstalledApp
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.BatteryWidgetPreview
import com.widjet.app.ui.components.CalendarWidgetPreview
import com.widjet.app.ui.components.DemoNowPlaying
import com.widjet.app.ui.components.DiceWidgetPreview
import com.widjet.app.ui.components.Eyebrow
import com.widjet.app.ui.components.GeneratedWidgetPreview
import com.widjet.app.ui.components.Hairline
import com.widjet.app.ui.components.HydrationWidgetPreview
import com.widjet.app.ui.components.MonthWidgetPreview
import com.widjet.app.ui.components.MusicWidgetPreview
import com.widjet.app.ui.components.NoteWidgetPreview
import com.widjet.app.ui.components.PhotoWidgetPreview
import com.widjet.app.ui.components.PreviewPayload
import com.widjet.app.ui.components.QuoteWidgetPreview
import com.widjet.app.ui.components.Reveal
import com.widjet.app.ui.components.SearchWidgetPreview
import com.widjet.app.ui.components.ShortcutsWidgetPreview
import com.widjet.app.ui.components.SystemWidgetPreview
import com.widjet.app.ui.components.WeatherWidgetPreview
import com.widjet.app.ui.components.Wordmark
import com.widjet.app.ui.components.rememberPreviewPayload
import com.widjet.app.ui.theme.Barlow
import com.widjet.app.ui.theme.InstrumentSerif
import com.widjet.app.ui.theme.WidjetMono
import com.widjet.app.ui.theme.WidjetShapes
import java.time.LocalDate
import java.util.Locale

@Composable
fun CategoryScreen(viewModel: MainViewModel, settings: UserSettings, category: WidgetCategory) {
    val colors = MaterialTheme.colorScheme

    val weather by viewModel.weather.collectAsState()
    val calendarEvents by viewModel.calendarPreview.collectAsState()
    val hasCalendarPermission by viewModel.hasCalendarPermission.collectAsState()
    val nowPlaying by viewModel.nowPlaying.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val system by viewModel.systemStats.collectAsState()

    val hydrationToday = remember(settings.hydration) {
        val today = LocalDate.now().toString()
        if (settings.hydration.date == today) settings.hydration else HydrationConfig(date = today)
    }
    val sampleWeather = remember(settings.weather.city.id) { WeatherSnapshot.sample(settings.weather.city) }
    val shownWeather = weather?.takeIf { it.city.id == settings.weather.city.id } ?: sampleWeather
    val isSampleWeather = weather?.city?.id != settings.weather.city.id

    val sourceEvents = calendarEvents
    val isSampleCalendar = !hasCalendarPermission
    val calendarTitle = settings.calendar.title.ifBlank { "Mon agenda" }

    val payload = rememberPreviewPayload(
        settings = settings,
        weather = weather,
        events = calendarEvents,
        hasCalendarPermission = hasCalendarPermission,
        nowPlaying = nowPlaying,
        system = system,
        hydrationToday = hydrationToday,
    )
    val generated = remember(category) { GeneratedWidgetCatalog.forCategory(category) }
    val context = LocalContext.current
    val listState = remember(category) { LazyListState() }
    val collapsed by remember(category) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 170
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 112.dp),
        ) {
            item(key = "header") {
                CategoryHeader(category = category, onBack = viewModel::goBack)
            }
            item(key = "essentials-label") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Eyebrow("Les essentiels", color = colors.onSurface)
                    Eyebrow("${category.widgets.size.toString().padStart(2, '0')} / configurable")
                }
            }
            itemsIndexed(
                items = category.widgets,
                key = { _, type -> type.key },
            ) { index, type ->
                Reveal(index = index.coerceAtMost(4)) {
                    WidgetCard(
                        type = type,
                        index = index + 1,
                        settings = settings,
                        weather = shownWeather,
                        isSampleWeather = isSampleWeather,
                        events = sourceEvents,
                        isSampleCalendar = isSampleCalendar,
                        calendarTitle = calendarTitle,
                        nowPlaying = nowPlaying,
                        apps = installedApps,
                        system = system,
                        hydration = hydrationToday,
                        onConfigure = { viewModel.openConfig(type) },
                        modifier = Modifier.padding(bottom = 14.dp),
                    )
                }
            }
            item(key = "variants-header") {
                VariantsHeader(count = generated.size)
            }
            itemsIndexed(
                items = generated,
                key = { _, spec -> spec.key },
            ) { index, spec ->
                Reveal(index = index.coerceAtMost(5)) {
                    VariantRow(
                        spec = spec,
                        payload = payload,
                        onAdd = { addGeneratedWidget(context, spec) },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = collapsed,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it / 2 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(180)) { -it / 2 },
        ) {
            CompactCategoryBar(title = category.title, onBack = viewModel::goBack)
        }
    }
}

@Composable
private fun CategoryHeader(category: WidgetCategory, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val total = GeneratedWidgetCatalog.totalCount(category)
    val variants = GeneratedWidgetCatalog.forCategory(category).size
    Column(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.clickable(onClick = onBack).padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Retour",
                    tint = colors.onSurface,
                    modifier = Modifier.size(19.dp),
                )
                Spacer(Modifier.width(6.dp))
                Eyebrow("Catalogue", color = colors.onSurface)
            }
            Eyebrow("${category.number} / 05")
        }
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = category.number,
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
                modifier = Modifier.padding(bottom = 9.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = category.title,
                fontFamily = InstrumentSerif,
                fontSize = 42.sp,
                lineHeight = 43.sp,
                letterSpacing = (-0.3).sp,
                color = colors.onSurface,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = category.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        val essentialsLabel = if (category.widgets.size > 1) "essentiels" else "essentiel"
        Text(
            text = "$total widgets · $variants variantes + ${category.widgets.size} $essentialsLabel",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        Hairline(color = colors.onSurface)
    }
}

@Composable
private fun VariantsHeader(count: Int) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Hairline(color = colors.onSurface)
        Spacer(Modifier.height(22.dp))
        Eyebrow("Variantes", color = colors.primary)
        Spacer(Modifier.height(5.dp))
        Text(
            text = "$count variantes · 6 mises en page × 5 palettes",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Chaque aperçu est le widget réel, avec ses données. Touchez-en un pour l'épingler sur l'écran d'accueil.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
    }
}

private fun addGeneratedWidget(context: Context, spec: GeneratedWidgetSpec) {
    val requested = runCatching {
        val component = ComponentName(context.packageName, spec.receiverClass)
        AppWidgetManager.getInstance(context).requestPinAppWidget(component, null, null)
    }.getOrDefault(false)
    val message = if (requested) {
        "Confirmez l'ajout de « ${spec.layout.label} » sur votre écran d'accueil."
    } else {
        "Votre lanceur ne propose pas l'ajout direct. Ajoutez « ${spec.label} » depuis le sélecteur de widgets."
    }
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

@Composable
private fun CompactCategoryBar(title: String, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxWidth().background(colors.background),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Retour",
                tint = colors.onSurface,
                modifier = Modifier.size(19.dp).clickable(onClick = onBack),
            )
            Spacer(Modifier.width(10.dp))
            Wordmark(markSize = 18, fontSize = 18)
            Spacer(Modifier.weight(1f))
            Eyebrow(title)
        }
        Hairline()
    }
}

@Composable
private fun VariantRow(
    spec: GeneratedWidgetSpec,
    payload: PreviewPayload,
    onAdd: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val previewWidth = when {
            spec.layout.cellsW <= 1 -> 108.dp
            spec.layout.cellsW == 2 -> 152.dp
            spec.layout.cellsW == 3 -> 190.dp
            else -> maxWidth
        }.coerceAtMost(maxWidth)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onAdd)
                .padding(vertical = 16.dp),
        ) {
            GeneratedWidgetPreview(
                spec = spec,
                data = payload,
                width = previewWidth,
                modifier = Modifier.border(1.dp, colors.outlineVariant, RoundedCornerShape(14.dp)),
            )
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.layout.label,
                        fontFamily = Barlow,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 21.sp,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(spec.palette.bg))
                                .border(1.dp, colors.outline, RoundedCornerShape(2.dp)),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${spec.sizeLabel} · ${spec.palette.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary,
                            maxLines = 1,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = onAdd,
                    shape = RoundedCornerShape(4.dp),
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Ajouter",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.NorthEast,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = spec.layout.description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            Hairline()
        }
    }
}

@Composable
private fun WidgetCard(
    type: WidgetType,
    index: Int,
    settings: UserSettings,
    weather: WeatherSnapshot,
    isSampleWeather: Boolean,
    events: List<CalendarEvent>,
    isSampleCalendar: Boolean,
    calendarTitle: String,
    nowPlaying: NowPlaying?,
    apps: List<InstalledApp>,
    system: SystemSnapshot,
    hydration: HydrationConfig,
    onConfigure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shape = WidjetShapes.Card
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                fontFamily = WidjetMono,
                fontSize = 11.sp,
                color = colors.primary,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Eyebrow(type.shortTitle)
                Text(
                    text = type.title,
                    fontFamily = InstrumentSerif,
                    fontSize = 25.sp,
                    lineHeight = 28.sp,
                    color = colors.onSurface,
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        when (type) {
            WidgetType.WEATHER -> WeatherWidgetPreview(
                weather = weather,
                unit = settings.weather.unit,
                isSample = isSampleWeather,
            )
            WidgetType.CALENDAR -> CalendarWidgetPreview(
                events = events,
                title = calendarTitle,
                isSample = isSampleCalendar,
            )
            WidgetType.MUSIC -> MusicWidgetPreview(
                nowPlaying = nowPlaying ?: DemoNowPlaying,
                showAlbumArt = settings.music.showAlbumArt,
                title = settings.music.title.ifBlank { "À l'écoute" },
                isSample = nowPlaying == null,
            )
            WidgetType.SHORTCUTS -> ShortcutsWidgetPreview(
                config = settings.shortcuts,
                apps = apps,
            )
            WidgetType.BATTERY -> BatteryWidgetPreview(battery = system.battery)
            WidgetType.SYSTEM -> SystemWidgetPreview(snapshot = system)
            WidgetType.HYDRATION -> HydrationWidgetPreview(config = hydration)
            WidgetType.QUOTE -> QuoteWidgetPreview(config = settings.quote)
            WidgetType.NOTE -> NoteWidgetPreview(config = settings.note)
            WidgetType.PHOTO -> PhotoWidgetPreview(config = settings.photo)
            WidgetType.SEARCH -> SearchWidgetPreview(config = settings.search)
            WidgetType.MONTH -> MonthWidgetPreview(config = settings.month)
            WidgetType.DICE -> DiceWidgetPreview(config = settings.dice)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = type.description,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        Surface(
            onClick = onConfigure,
            shape = RoundedCornerShape(4.dp),
            color = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier.fillMaxWidth().height(46.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Configurer",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
