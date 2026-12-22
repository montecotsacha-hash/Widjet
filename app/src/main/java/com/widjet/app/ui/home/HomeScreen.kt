package com.widjet.app.ui.home

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarViewMonth
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.calendar.eventsForDay
import com.widjet.app.data.media.NowPlaying
import com.widjet.app.data.shortcuts.InstalledApp
import com.widjet.app.data.system.SystemSnapshot
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.data.weather.conditionLabel
import com.widjet.app.data.weather.formatTemperature
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.AnimatedWeatherArt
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
import com.widjet.app.ui.components.SampleBadge
import com.widjet.app.ui.components.SearchWidgetPreview
import com.widjet.app.ui.components.ShortcutSlotIcon
import com.widjet.app.ui.components.ShortcutsWidgetPreview
import com.widjet.app.ui.components.SystemWidgetPreview
import com.widjet.app.ui.components.WeatherWidgetPreview
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private data class GalleryFilter(
    val key: String?,
    val label: String,
    val icon: ImageVector,
)

private fun iconFor(type: WidgetType): ImageVector = when (type) {
    WidgetType.WEATHER -> Icons.Rounded.WbSunny
    WidgetType.CALENDAR -> Icons.Rounded.CalendarMonth
    WidgetType.MUSIC -> Icons.Rounded.GraphicEq
    WidgetType.SHORTCUTS -> Icons.Rounded.Apps
    WidgetType.BATTERY -> Icons.Rounded.BatteryFull
    WidgetType.SYSTEM -> Icons.Rounded.Memory
    WidgetType.HYDRATION -> Icons.Rounded.WaterDrop
    WidgetType.QUOTE -> Icons.Rounded.FormatQuote
    WidgetType.NOTE -> Icons.Rounded.StickyNote2
    WidgetType.PHOTO -> Icons.Rounded.Photo
    WidgetType.SEARCH -> Icons.Rounded.Search
    WidgetType.MONTH -> Icons.Rounded.CalendarViewMonth
    WidgetType.DICE -> Icons.Rounded.Casino
}

private val galleryFilters: List<GalleryFilter> =
    listOf(GalleryFilter(null, "Tous", Icons.Rounded.AutoAwesome)) +
        WidgetType.entries.map { GalleryFilter(it.key, it.shortTitle, iconFor(it)) }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(viewModel: MainViewModel, settings: UserSettings) {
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

    val dateLabel = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH))
            .replaceFirstChar { it.uppercase(Locale.FRENCH) }
    }
    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val themeLabel = if (settings.theme.useDynamicColor && dynamicAvailable) {
        "Material You"
    } else {
        "Palette ${settings.theme.palette.label}"
    }

    var filterKey by rememberSaveable { mutableStateOf<String?>(null) }
    val gridState = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    val collapsed by remember {
        derivedStateOf {
            val header = gridState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == 0 }
            header == null || header.offset.y + header.size.height <= 4
        }
    }

    LaunchedEffect(filterKey) {
        if (gridState.firstVisibleItemIndex != 0 || gridState.firstVisibleItemScrollOffset != 0) {
            gridState.animateScrollToItem(0)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 126.dp),
            verticalItemSpacing = 12.dp,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header", span = StaggeredGridItemSpan.FullLine) {
                GalleryHeader(
                    dateLabel = dateLabel,
                    themeLabel = themeLabel,
                    selectedKey = filterKey,
                    onFilter = { filterKey = it },
                    onThemeClick = viewModel::openTheme,
                )
            }

            if (filterKey == null) {
                items(WidgetType.entries, key = { it.key }) { type ->
                    GalleryTile(
                        type = type,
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
                        modifier = Modifier.fillMaxWidth().animateItem(),
                    )
                }
            } else {
                val type = WidgetType.fromKey(filterKey) ?: WidgetType.WEATHER
                item(key = "filter-${type.key}", span = StaggeredGridItemSpan.FullLine) {
                    FeaturedWidgetCard(
                        type = type,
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
                        modifier = Modifier.fillMaxWidth().animateItem(),
                    )
                }
            }

            item(key = "guide", span = StaggeredGridItemSpan.FullLine) {
                GuidePrompt(
                    onClick = viewModel::openGuide,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = collapsed,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 8.dp),
            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { -it / 2 },
            exit = fadeOut(tween(160)) + slideOutVertically(tween(220)) { -it / 2 },
        ) {
            CompactTopBar(onClick = {
                scope.launch { gridState.animateScrollToItem(0) }
            })
        }
    }
}

@Composable
private fun GalleryHeader(
    dateLabel: String,
    themeLabel: String,
    selectedKey: String?,
    onFilter: (String?) -> Unit,
    onThemeClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Surface(
                onClick = onThemeClick,
                shape = RoundedCornerShape(50),
                color = colors.surfaceContainerHigh,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = themeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "WIDJET",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 5.sp),
            color = colors.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Widgets",
            fontSize = 36.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-1).sp,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Choisissez. Personnalisez. Ajoutez.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(20.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
        ) {
            lazyRowItems(galleryFilters, key = { it.key ?: "all" }) { filter ->
                val selected = filter.key == selectedKey
                val circleColor by animateColorAsState(
                    targetValue = if (selected) colors.primary else colors.surfaceContainerHigh,
                    animationSpec = tween(220),
                    label = "filterCircle",
                )
                val iconColor by animateColorAsState(
                    targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                    animationSpec = tween(220),
                    label = "filterIcon",
                )
                Column(
                    modifier = Modifier
                        .width(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onFilter(filter.key) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(circleColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = filter.icon,
                            contentDescription = filter.label,
                            tint = iconColor,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (selected) colors.onSurface else colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun CompactTopBar(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = colors.surfaceContainerHigh,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BrandMark(modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Widgets",
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(colors.primary),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Widjet",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GalleryTile(
    type: WidgetType,
    settings: UserSettings,
    weather: WeatherSnapshot,
    isSampleWeather: Boolean,
    events: List<com.widjet.app.data.calendar.CalendarEvent>,
    isSampleCalendar: Boolean,
    calendarTitle: String,
    nowPlaying: NowPlaying?,
    apps: List<InstalledApp>,
    system: SystemSnapshot,
    hydration: HydrationConfig,
    onConfigure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (type) {
        WidgetType.WEATHER -> WeatherTile(
            weather = weather,
            unit = settings.weather.unit,
            isSample = isSampleWeather,
            onConfigure = onConfigure,
            modifier = modifier,
        )
        WidgetType.CALENDAR -> CalendarTile(
            events = events,
            title = calendarTitle,
            isSample = isSampleCalendar,
            onConfigure = onConfigure,
            modifier = modifier,
        )
        WidgetType.MUSIC -> MusicTile(
            nowPlaying = nowPlaying ?: DemoNowPlaying,
            isSample = nowPlaying == null,
            showAlbumArt = settings.music.showAlbumArt,
            title = settings.music.title.ifBlank { "À l'écoute" },
            onConfigure = onConfigure,
            modifier = modifier,
        )
        WidgetType.SHORTCUTS -> ShortcutsTile(
            config = settings.shortcuts,
            apps = apps,
            onConfigure = onConfigure,
            modifier = modifier,
        )
        WidgetType.BATTERY -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            BatteryWidgetPreview(battery = system.battery)
        }
        WidgetType.SYSTEM -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            SystemWidgetPreview(snapshot = system)
        }
        WidgetType.HYDRATION -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            HydrationWidgetPreview(config = hydration)
        }
        WidgetType.QUOTE -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            QuoteWidgetPreview(config = settings.quote)
        }
        WidgetType.NOTE -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            NoteWidgetPreview(config = settings.note)
        }
        WidgetType.PHOTO -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            PhotoWidgetPreview(config = settings.photo)
        }
        WidgetType.SEARCH -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            SearchWidgetPreview(config = settings.search)
        }
        WidgetType.MONTH -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            MonthWidgetPreview(config = settings.month)
        }
        WidgetType.DICE -> ExtraTile(onClick = onConfigure, modifier = modifier) {
            DiceWidgetPreview(config = settings.dice)
        }
    }
}

@Composable
private fun ExtraTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onClick),
    ) {
        content()
    }
}

@Composable
private fun FeaturedWidgetCard(
    type: WidgetType,
    settings: UserSettings,
    weather: WeatherSnapshot,
    isSampleWeather: Boolean,
    events: List<com.widjet.app.data.calendar.CalendarEvent>,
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
    val shape = RoundedCornerShape(30.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.surfaceContainerLow)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.45f), shape)
            .padding(10.dp),
    ) {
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
        Spacer(Modifier.height(10.dp))
        FilledTonalButton(
            onClick = onConfigure,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Configurer ${type.shortTitle}",
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}

@Composable
private fun TileFrame(
    modifier: Modifier,
    onClick: () -> Unit,
    background: Brush? = null,
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    showBorder: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(28.dp)
    var frame = modifier.clip(shape)
    frame = if (background != null) frame.background(background) else frame.background(color)
    if (showBorder) {
        frame = frame.border(1.dp, colors.outlineVariant.copy(alpha = 0.45f), shape)
    }
    frame = frame.clickable(onClick = onClick).padding(14.dp)
    Box(modifier = frame, content = content)
}

@Composable
private fun GalleryCta(
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    label: String = "Configurer",
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = container) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(12.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.1.sp),
                color = content,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WeatherTile(
    weather: WeatherSnapshot,
    unit: com.widjet.app.core.model.TemperatureUnit,
    isSample: Boolean,
    onConfigure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TileFrame(
        modifier = modifier.height(242.dp),
        background = Brush.linearGradient(listOf(Color(0xFF1746E0), Color(0xFF3B5BFF), Color(0xFF7A4BFF))),
        showBorder = false,
        onClick = onConfigure,
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.width * 0.62f,
                center = Offset(size.width * 1.02f, size.height * 0.02f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.0f, size.height * 1.02f),
            )
        }
        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = weather.city.name.uppercase(Locale.FRENCH),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 10.sp),
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (isSample) SampleBadge()
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = formatTemperature(weather.temperatureC, unit),
                color = Color.White,
                fontSize = 46.sp,
                lineHeight = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-2).sp,
                maxLines = 1,
            )
            Text(
                text = conditionLabel(weather.weatherCode, weather.isDay),
                color = Color.White,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium, fontSize = 12.5.sp, lineHeight = 16.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedWeatherArt(
                    code = weather.weatherCode,
                    isDay = weather.isDay,
                    modifier = Modifier.size(54.dp),
                )
                Spacer(Modifier.weight(1f))
                GalleryCta(container = Color.White.copy(alpha = 0.2f), content = Color.White)
            }
        }
    }
}

@Composable
private fun CalendarTile(
    events: List<com.widjet.app.data.calendar.CalendarEvent>,
    title: String,
    isSample: Boolean,
    onConfigure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val today = remember { LocalDate.now() }
    val zone = remember { ZoneId.systemDefault() }
    val todayEvents = remember(events, today, zone) { eventsForDay(events, today, zone) }
    val nextTitle = todayEvents.firstOrNull()?.title ?: events.firstOrNull()?.title ?: "Journée libre"
    val weekday = remember(today) { today.format(DateTimeFormatter.ofPattern("EEE", Locale.FRENCH)).uppercase(Locale.FRENCH) }
    val month = remember(today) { today.format(DateTimeFormatter.ofPattern("MMM", Locale.FRENCH)).uppercase(Locale.FRENCH) }
    val count = todayEvents.size

    TileFrame(
        modifier = modifier.height(222.dp),
        color = colors.primaryContainer,
        showBorder = false,
        onClick = onConfigure,
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title.uppercase(Locale.FRENCH),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp, fontSize = 10.sp),
                    color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (isSample) {
                    SampleBadge(
                        contentColor = colors.onPrimaryContainer,
                        backgroundColor = colors.onPrimaryContainer.copy(alpha = 0.13f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = today.dayOfMonth.toString(),
                    fontSize = 42.sp,
                    lineHeight = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1.5).sp,
                    color = colors.onPrimaryContainer,
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = weekday,
                        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.sp),
                        color = colors.onPrimaryContainer,
                    )
                    Text(
                        text = month,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = colors.onPrimaryContainer.copy(alpha = 0.72f),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = nextTitle,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onPrimaryContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$count événement${if (count > 1) "s" else ""}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onPrimaryContainer.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                GalleryCta(
                    container = colors.onPrimaryContainer.copy(alpha = 0.12f),
                    content = colors.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun MusicTile(
    nowPlaying: NowPlaying,
    isSample: Boolean,
    showAlbumArt: Boolean,
    title: String,
    onConfigure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    TileFrame(
        modifier = modifier.height(236.dp),
        color = colors.surfaceContainerHigh,
        onClick = onConfigure,
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFFF8A5B), Color(0xFFC44DFF), Color(0xFF3B4DFF))
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    val artwork = nowPlaying.artwork
                    if (showAlbumArt && artwork != null) {
                        Image(
                            bitmap = artwork.asImageBitmap(),
                            contentDescription = "Pochette de ${nowPlaying.title}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title.uppercase(Locale.FRENCH),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontSize = 9.sp),
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = nowPlaying.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = nowPlaying.artist,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.5.sp, lineHeight = 14.sp),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (nowPlaying.isPlaying) colors.primary else colors.outline),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when {
                        isSample -> "Démo"
                        nowPlaying.isPlaying -> "En lecture"
                        else -> "En pause"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                GalleryCta(container = colors.primaryContainer, content = colors.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun ShortcutsTile(
    config: ShortcutsConfig,
    apps: List<InstalledApp>,
    onConfigure: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    TileFrame(
        modifier = modifier.height(226.dp),
        color = colors.surfaceContainerHigh,
        onClick = onConfigure,
    ) {
        Column(Modifier.fillMaxSize()) {
            Text(
                text = config.title.uppercase(Locale.FRENCH),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp, fontSize = 10.sp),
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(10.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(listOf(0, 1), listOf(2, 3)).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        row.forEach { index ->
                            val slot = config.slots.getOrNull(index) ?: ShortcutsConfig.DEFAULT_SLOTS[index]
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(colors.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    ShortcutSlotIcon(slot = slot, apps = apps, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = slot.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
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
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                GalleryCta(container = colors.primaryContainer, content = colors.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun GuidePrompt(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = colors.secondaryContainer.copy(alpha = 0.6f),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(colors.surfaceContainerHigh.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lightbulb,
                    contentDescription = null,
                    tint = colors.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Besoin d'un coup de main ?",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSecondaryContainer,
                )
                Text(
                    text = "Ajoutez un widget en 3 étapes simples.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSecondaryContainer.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = colors.onSecondaryContainer,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
