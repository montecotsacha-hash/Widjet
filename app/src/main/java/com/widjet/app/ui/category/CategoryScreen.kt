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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.shortcuts.InstalledApp
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.BatteryWidgetPreview
import com.widjet.app.ui.components.BrandMark
import com.widjet.app.ui.components.CalendarWidgetPreview
import com.widjet.app.ui.components.DemoNowPlaying
import com.widjet.app.ui.components.DiceWidgetPreview
import com.widjet.app.ui.components.HydrationWidgetPreview
import com.widjet.app.ui.components.MonthWidgetPreview
import com.widjet.app.ui.components.MusicWidgetPreview
import com.widjet.app.ui.components.NoteWidgetPreview
import com.widjet.app.ui.components.PhotoWidgetPreview
import com.widjet.app.ui.components.QuoteWidgetPreview
import com.widjet.app.ui.components.Reveal
import com.widjet.app.ui.components.SearchWidgetPreview
import com.widjet.app.ui.components.ShortcutsWidgetPreview
import com.widjet.app.ui.components.SystemWidgetPreview
import com.widjet.app.ui.components.TilePattern
import com.widjet.app.ui.components.WeatherWidgetPreview
import com.widjet.app.ui.theme.WidjetShapes
import kotlinx.coroutines.launch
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
        if (settings.hydration.date == today) settings.hydration else settings.hydration.copy(count = 0, date = today)
    }
    val sampleWeather = remember(settings.weather.city.id) { WeatherSnapshot.sample(settings.weather.city) }
    val shownWeather = weather?.takeIf { it.city.id == settings.weather.city.id } ?: sampleWeather
    val isSampleWeather = weather?.city?.id != settings.weather.city.id

    val sampleEvents = remember { CalendarRepository.sampleEvents() }
    val realCalendar = hasCalendarPermission
    val sourceEvents = (if (realCalendar) calendarEvents else sampleEvents)
        .filter { settings.calendar.showAllDay || !it.allDay }
    val isSampleCalendar = !realCalendar
    val calendarTitle = settings.calendar.title.ifBlank { "Mon agenda" }

    val generated = remember(category) { GeneratedWidgetCatalog.forCategory(category) }
    val context = LocalContext.current
    val listState = remember(category) { LazyListState() }
    val scope = rememberCoroutineScope()
    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 150
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        TilePattern(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(300.dp),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 56.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "header") {
                CategoryHeader(category = category, onBack = viewModel::goBack)
            }
            itemsIndexed(
                items = category.widgets,
                key = { _, type -> type.key },
            ) { index, type ->
                Reveal(index = index) {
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
                    GeneratedWidgetRow(
                        spec = spec,
                        onAdd = { addGeneratedWidget(context, spec) },
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = collapsed,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp),
            enter = fadeIn(tween(200)) + slideInVertically(tween(240)) { -it / 2 },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(200)) { -it / 2 },
        ) {
            CompactCategoryBar(title = category.title, onBack = viewModel::goBack)
        }
    }
}

@Composable
private fun CategoryHeader(category: WidgetCategory, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant),
            ) {
                Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Retour",
                        tint = colors.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(modifier = Modifier.size(11.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "WIDJET / ${category.number}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(
                    text = GeneratedWidgetCatalog.totalCount(category).toString().padStart(2, '0') + " WIDGETS",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = category.number,
                fontSize = 32.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp,
                color = colors.primary,
                modifier = Modifier.padding(bottom = 2.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = category.title.uppercase(Locale.FRENCH),
                fontSize = 34.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.1).sp,
                color = colors.onSurface,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = category.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${category.widgets.size} essentiel${if (category.widgets.size > 1) "s" else ""} + ${GeneratedWidgetCatalog.forCategory(category).size} variantes de tailles et de couleurs",
            style = MaterialTheme.typography.labelSmall,
            color = colors.primary,
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun CompactCategoryBar(title: String, onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onBack,
        shape = RoundedCornerShape(50),
        color = colors.surfaceContainerHigh,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Retour",
                tint = colors.onSurface,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title.uppercase(Locale.FRENCH),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
            )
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
) {
    val colors = MaterialTheme.colorScheme
    val shape = WidjetShapes.Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant, shape)
            .padding(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                fontSize = 16.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.4).sp,
                color = colors.primary,
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = type.shortTitle.uppercase(Locale.FRENCH),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = type.title,
                    style = MaterialTheme.typography.titleMedium,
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
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onConfigure,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.onSurface,
                contentColor = colors.background,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Configurer",
                style = MaterialTheme.typography.titleSmall,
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
private fun VariantsHeader(count: Int) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 18.dp, height = 3.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "VARIANTES",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = count.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Mêmes données, autres tailles et couleurs. Touchez une variante pour l'ajouter à l'écran d'accueil.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun GeneratedWidgetRow(spec: GeneratedWidgetSpec, onAdd: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val bg = Color(spec.palette.bg)
    val fg = Color(spec.palette.fg)
    val accent = Color(spec.palette.accent)
    Surface(
        onClick = onAdd,
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(colors.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                val previewW = (spec.layout.cellsW * 9).coerceIn(16, 46).dp
                val previewH = (spec.layout.cellsH * 9).coerceIn(16, 46).dp
                Row(
                    modifier = Modifier
                        .size(width = previewW, height = previewH)
                        .clip(RoundedCornerShape(5.dp))
                        .background(bg)
                        .padding(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(accent),
                    )
                    Spacer(Modifier.width(3.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier
                                .size(width = 10.dp, height = 3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(fg),
                        )
                        Box(
                            modifier = Modifier
                                .size(width = 7.dp, height = 3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(fg.copy(alpha = 0.55f)),
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spec.layout.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${spec.sizeLabel} · ${spec.palette.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                    modifier = Modifier.padding(top = 2.dp),
                )
                Text(
                    text = spec.layout.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = "Ajouter ${spec.label}",
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}
