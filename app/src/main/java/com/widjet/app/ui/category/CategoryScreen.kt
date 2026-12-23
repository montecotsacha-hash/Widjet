package com.widjet.app.ui.category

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.widjet.app.ui.components.CalendarWidgetPreview
import com.widjet.app.ui.components.DemoNowPlaying
import com.widjet.app.ui.components.DiceWidgetPreview
import com.widjet.app.ui.components.DotGrid
import com.widjet.app.ui.components.DotMatrixText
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
import com.widjet.app.ui.components.WeatherWidgetPreview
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

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 150
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        DotGrid(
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
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "WIDJET / ${category.number}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${category.widgets.size.toString().padStart(2, '0')} WIDGET${if (category.widgets.size > 1) "S" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            DotMatrixText(
                text = category.number,
                modifier = Modifier
                    .padding(bottom = 5.dp)
                    .height(22.dp)
                    .aspectRatio(11f / 7f),
                color = colors.primary,
            )
            Spacer(Modifier.width(10.dp))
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
    val shape = RoundedCornerShape(28.dp)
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
            DotMatrixText(
                text = index.toString().padStart(2, '0'),
                modifier = Modifier
                    .height(11.dp)
                    .aspectRatio(11f / 7f),
                color = colors.primary,
            )
            Spacer(Modifier.width(9.dp))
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
