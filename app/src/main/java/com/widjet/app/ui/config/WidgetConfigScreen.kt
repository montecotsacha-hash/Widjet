package com.widjet.app.ui.config

import android.Manifest
import android.appwidget.AppWidgetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.widjet.app.R
import com.widjet.app.core.model.CalendarConfig
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.core.model.CityCatalog
import com.widjet.app.core.model.DiceConfig
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.MonthConfig
import com.widjet.app.core.model.MusicConfig
import com.widjet.app.core.model.NoteConfig
import com.widjet.app.core.model.PhotoConfig
import com.widjet.app.core.model.QuoteConfig
import com.widjet.app.core.model.QuickAction
import com.widjet.app.core.model.SearchConfig
import com.widjet.app.core.model.SearchEngine
import com.widjet.app.core.model.ShortcutSlot
import com.widjet.app.core.model.ShortcutType
import com.widjet.app.core.model.ShortcutsConfig
import com.widjet.app.core.model.TemperatureUnit
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.core.model.WorldClockCatalog
import com.widjet.app.core.model.WorldClockCity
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
import com.widjet.app.ui.components.HydrationWidgetPreview
import com.widjet.app.ui.components.MonthWidgetPreview
import com.widjet.app.ui.components.MusicWidgetPreview
import com.widjet.app.ui.components.NoteWidgetPreview
import com.widjet.app.ui.components.PhotoWidgetPreview
import com.widjet.app.ui.components.QuoteWidgetPreview
import com.widjet.app.ui.components.SearchWidgetPreview
import com.widjet.app.ui.components.ShortcutSlotIcon
import com.widjet.app.ui.components.ShortcutsWidgetPreview
import com.widjet.app.ui.components.SystemWidgetPreview
import com.widjet.app.ui.components.WeatherWidgetPreview
import com.widjet.app.ui.i18n.LocalStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetConfigScreen(
    viewModel: MainViewModel,
    settings: UserSettings,
    type: WidgetType,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val weather by viewModel.weather.collectAsState()
    val refreshing by viewModel.weatherRefreshing.collectAsState()
    val weatherError by viewModel.weatherError.collectAsState()
    val cityResults by viewModel.cityResults.collectAsState()
    val searchingCities by viewModel.isSearchingCities.collectAsState()
    val calendarEvents by viewModel.calendarPreview.collectAsState()
    val hasCalendarPermission by viewModel.hasCalendarPermission.collectAsState()
    val nowPlaying by viewModel.nowPlaying.collectAsState()
    val hasMediaAccess by viewModel.hasMediaAccess.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    val system by viewModel.systemStats.collectAsState()
    val hydrationToday = settings.hydration.let { config ->
        val today = LocalDate.now().toString()
        if (config.date == today) config else config.copy(count = 0, date = today)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshAccessStates()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val provider = remember(type) {
        val receiver = KadrelCatalog.allWidgets.firstOrNull { it.configType == type }?.fullReceiver ?: type.providerClassName
        ComponentName(context.packageName, receiver)
    }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.cfgConfiguring,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                            color = colors.primary,
                        )
                        Text(
                            text = if (type == WidgetType.WORLD_CLOCK) strings.cfgWorldClock else type.shortTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = viewModel::goBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back, tint = colors.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        bottomBar = {
            Surface(color = colors.background) {
                Column {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
                    Box(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Button(
                            onClick = {
                                val requested = runCatching {
                                    AppWidgetManager.getInstance(context)
                                        .requestPinAppWidget(provider, null, null)
                                }.getOrDefault(false)
                                val message = if (requested) {
                                    strings.cfgPinConfirm(type.shortTitle)
                                } else {
                                    strings.cfgPinFallback(type.title)
                                }
                                scope.launch { snackbarHostState.showSnackbar(message) }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp),
                        ) {
                            Icon(Icons.Rounded.Widgets, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.cfgAddToHome,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = strings.cfgLivePreview,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
            when (type) {
                WidgetType.WORLD_CLOCK -> WorldClockConfigSection(
                    viewModel = viewModel,
                    settings = settings,
                )
                WidgetType.WEATHER -> WeatherConfigSection(
                    viewModel = viewModel,
                    settings = settings,
                    weather = weather,
                    refreshing = refreshing,
                    error = weatherError,
                    cityResults = cityResults,
                    searchingCities = searchingCities,
                )
                WidgetType.CALENDAR -> CalendarConfigSection(
                    viewModel = viewModel,
                    settings = settings,
                    events = calendarEvents,
                    hasPermission = hasCalendarPermission,
                )
                WidgetType.MUSIC -> MusicConfigSection(
                    viewModel = viewModel,
                    settings = settings,
                    nowPlaying = nowPlaying,
                    hasAccess = hasMediaAccess,
                )
                WidgetType.SHORTCUTS -> ShortcutsConfigSection(
                    viewModel = viewModel,
                    settings = settings,
                    apps = installedApps,
                )
                WidgetType.BATTERY -> BatteryConfigSection(system = system)
                WidgetType.SYSTEM -> SystemConfigSection(system = system)
                WidgetType.HYDRATION -> HydrationConfigSection(
                    viewModel = viewModel,
                    config = hydrationToday,
                )
                WidgetType.QUOTE -> QuoteConfigSection(
                    viewModel = viewModel,
                    config = settings.quote,
                )
                WidgetType.NOTE -> NoteConfigSection(
                    viewModel = viewModel,
                    config = settings.note,
                )
                WidgetType.PHOTO -> PhotoConfigSection(
                    viewModel = viewModel,
                    config = settings.photo,
                )
                WidgetType.SEARCH -> SearchConfigSection(
                    viewModel = viewModel,
                    config = settings.search,
                )
                WidgetType.MONTH -> MonthConfigSection(
                    viewModel = viewModel,
                    config = settings.month,
                )
                WidgetType.DICE -> DiceConfigSection(
                    viewModel = viewModel,
                    config = settings.dice,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Météo
// ---------------------------------------------------------------------------------------------

@Composable
private fun WeatherConfigSection(
    viewModel: MainViewModel,
    settings: UserSettings,
    weather: WeatherSnapshot?,
    refreshing: Boolean,
    error: String?,
    cityResults: List<com.widjet.app.core.model.City>,
    searchingCities: Boolean,
) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val focusManager = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    val sample = remember(settings.weather.city.id) { WeatherSnapshot.sample(settings.weather.city) }
    val displayed = weather?.takeIf { it.city.id == settings.weather.city.id } ?: sample
    val isSample = weather?.city?.id != settings.weather.city.id

    PreviewFrame {
        WeatherWidgetPreview(
            weather = displayed,
            unit = settings.weather.unit,
            isSample = isSample,
            isRefreshing = refreshing,
            onRefresh = viewModel::refreshWeather,
        )
    }

    if (error != null) {
        InfoNote(icon = Icons.Rounded.Info, text = error)
    }

    SurfaceCard(
        title = strings.cfgCity,
        subtitle = strings.cfgCityDesc,
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { value ->
                query = value.take(40)
                if (query.trim().length >= 2) viewModel.searchCities(query) else viewModel.clearCitySearch()
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgSearchCity) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                when {
                    searchingCities -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    query.isNotEmpty() -> IconButton(onClick = {
                        query = ""
                        viewModel.clearCitySearch()
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.cfgClearSearch)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                viewModel.searchCities(query)
                focusManager.clearFocus()
            }),
        )

        if (cityResults.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    cityResults.forEachIndexed { index, city ->
                        if (index > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setWeatherCity(city)
                                    query = ""
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(city.name, style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                                if (city.fullLabel.isNotBlank()) {
                                    Text(
                                        text = city.fullLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (settings.weather.city.id == city.id) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = strings.cfgCitySelected,
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(CityCatalog.popular) { city ->
                val selected = settings.weather.city.id == city.id
                Surface(
                    onClick = { viewModel.setWeatherCity(city) },
                    shape = RoundedCornerShape(4.dp),
                    color = if (selected) colors.primary else colors.surfaceContainerHigh,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.45f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.onPrimary,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = city.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.onPrimary else colors.onSurface,
                        )
                    }
                }
            }
        }
    }

    SurfaceCard(
        title = strings.cfgTempUnit,
        subtitle = strings.cfgTempUnitDesc,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceContainerHigh)
                .padding(4.dp),
        ) {
            TemperatureUnit.entries.forEach { unit ->
                val selected = settings.weather.unit == unit
                Surface(
                    onClick = { viewModel.setWeatherUnit(unit) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) colors.primary else Color.Transparent,
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "${unit.label} · ${unit.symbol}",
                        color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                }
            }
        }
    }

    if (isSample) {
        InfoNote(
            icon = Icons.Rounded.Info,
            text = strings.cfgSampleWeather,
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Agenda
// ---------------------------------------------------------------------------------------------

@Composable
private fun CalendarConfigSection(
    viewModel: MainViewModel,
    settings: UserSettings,
    events: List<CalendarEvent>,
    hasPermission: Boolean,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val config = settings.calendar
    var title by rememberSaveable(config.title) { mutableStateOf(config.title) }
    var days by rememberSaveable(config.daysAhead) { mutableFloatStateOf(config.daysAhead.toFloat()) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onCalendarPermissionResult(granted)
    }
    val sample = remember { CalendarRepository.sampleEvents() }
    val useReal = hasPermission
    val shownEvents = (if (useReal) events else sample).filter { config.showAllDay || !it.allDay }

    PreviewFrame {
        CalendarWidgetPreview(
            events = shownEvents,
            title = title.ifBlank { strings.cfgAgendaDefault },
            isSample = !useReal,
        )
    }

    AccessCard(
        granted = hasPermission,
        icon = Icons.Rounded.CalendarMonth,
        grantedTitle = strings.cfgCalConnected,
        grantedText = strings.cfgCalConnectedText,
        missingTitle = strings.cfgCalMissingTitle,
        missingText = strings.cfgCalMissingText,
        actionLabel = strings.cfgCalAllow,
        onAction = { permissionLauncher.launch(Manifest.permission.READ_CALENDAR) },
        onOpenSettings = { openAppSettings(context) },
    )

    SurfaceCard(title = strings.cfgWidgetTitle, subtitle = strings.cfgCalTitleDesc) {
        OutlinedTextField(
            value = title,
            onValueChange = { value ->
                val limited = value.take(28)
                title = limited
                viewModel.setCalendarTitle(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgAgendaDefault) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
        )
    }

    SurfaceCard(
        title = strings.cfgCalWindow,
        subtitle = strings.cfgCalWindowDesc,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = strings.cfgDaysAhead,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Surface(shape = RoundedCornerShape(4.dp), color = colors.primaryContainer) {
                Text(
                    text = strings.cfgDays(days.roundToInt()),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Slider(
            value = days,
            onValueChange = { days = it },
            onValueChangeFinished = { viewModel.setCalendarDays(days.roundToInt()) },
            valueRange = 1f..14f,
            steps = 12,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.cfgOneDay, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Text(strings.cfg14Days, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }

    SwitchRow(
        title = strings.cfgAllDay,
        subtitle = strings.cfgAllDayDesc,
        checked = config.showAllDay,
        onCheckedChange = viewModel::setCalendarShowAllDay,
    )
}

// ---------------------------------------------------------------------------------------------
// Musique
// ---------------------------------------------------------------------------------------------

@Composable
private fun MusicConfigSection(
    viewModel: MainViewModel,
    settings: UserSettings,
    nowPlaying: NowPlaying?,
    hasAccess: Boolean,
) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    val config = settings.music
    var title by rememberSaveable(config.title) { mutableStateOf(config.title) }
    val displayed = nowPlaying ?: DemoNowPlaying
    val isSample = nowPlaying == null

    PreviewFrame {
        MusicWidgetPreview(
            nowPlaying = displayed,
            showAlbumArt = config.showAlbumArt,
            title = title.ifBlank { strings.cfgMusicDefault },
            isSample = isSample,
            onAction = viewModel::mediaAction,
        )
    }

    AccessCard(
        granted = hasAccess,
        icon = Icons.Rounded.Notifications,
        grantedTitle = strings.cfgMediaActive,
        grantedText = strings.cfgMediaActiveText,
        missingTitle = strings.cfgMediaMissingTitle,
        missingText = strings.cfgMediaMissingText,
        actionLabel = strings.cfgMediaAllow,
        onAction = { openNotificationAccessSettings(context) },
        onOpenSettings = { openAppSettings(context) },
    )

    SurfaceCard(title = strings.cfgWidgetTitle, subtitle = strings.cfgMusicTitleDesc) {
        OutlinedTextField(
            value = title,
            onValueChange = { value ->
                val limited = value.take(24)
                title = limited
                viewModel.setMusicTitle(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgMusicDefault) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
        )
    }

    SwitchRow(
        title = strings.cfgShowArt,
        subtitle = strings.cfgShowArtDesc,
        checked = config.showAlbumArt,
        onCheckedChange = viewModel::setMusicShowAlbumArt,
    )

    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgMusicNote,
    )
}

// ---------------------------------------------------------------------------------------------
// Raccourcis
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShortcutsConfigSection(
    viewModel: MainViewModel,
    settings: UserSettings,
    apps: List<InstalledApp>,
) {
    val config = settings.shortcuts
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    var title by rememberSaveable(config.title) { mutableStateOf(config.title) }
    var pickerIndex by remember { mutableStateOf<Int?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    PreviewFrame {
        ShortcutsWidgetPreview(
            config = config.copy(title = title.ifBlank { strings.cfgShortcutsDefault }),
            apps = apps,
            onSlotClick = { index -> pickerIndex = index },
        )
    }

    SurfaceCard(title = strings.cfgWidgetTitle, subtitle = strings.cfgShortcutsTitleDesc) {
        OutlinedTextField(
            value = title,
            onValueChange = { value ->
                val limited = value.take(28)
                title = limited
                viewModel.setShortcutsTitle(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgShortcutsDefault) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
        )
    }

    SurfaceCard(
        title = strings.cfgYourShortcuts,
        subtitle = strings.cfgYourShortcutsDesc,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(listOf(0, 1), listOf(2, 3)).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { index ->
                        val slot = config.slots.getOrNull(index) ?: ShortcutsConfig.DEFAULT_SLOTS[index]
                        ShortcutEditTile(
                            index = index,
                            slot = slot,
                            apps = apps,
                            onClick = { pickerIndex = index },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }

    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgShortcutsNote,
    )

    if (pickerIndex != null) {
        ModalBottomSheet(
            onDismissRequest = { pickerIndex = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            containerColor = colors.surfaceContainerLow,
        ) {
            ShortcutPickerSheet(
                apps = apps,
                onDismiss = { pickerIndex = null },
                onAction = { action ->
                    pickerIndex?.let { index ->
                        viewModel.setShortcut(
                            index,
                            ShortcutSlot(action.defaultLabel, ShortcutType.ACTION, action.key),
                        )
                    }
                    pickerIndex = null
                },
                onApp = { app ->
                    pickerIndex?.let { index ->
                        viewModel.setShortcut(
                            index,
                            ShortcutSlot(app.label.take(16), ShortcutType.APP, app.packageName, app.className),
                        )
                    }
                    pickerIndex = null
                },
            )
        }
    }
}

@Composable
private fun ShortcutEditTile(
    index: Int,
    slot: ShortcutSlot,
    apps: List<InstalledApp>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerHigh,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    ShortcutSlotIcon(slot = slot, apps = apps, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = strings.cfgEditShortcut(index + 1),
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.cfgShortcut(index + 1),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = slot.label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun ShortcutPickerSheet(
    apps: List<InstalledApp>,
    onDismiss: () -> Unit,
    onAction: (QuickAction) -> Unit,
    onApp: (InstalledApp) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    LazyColumn(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 10.dp, top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.cfgPickShortcut,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = colors.onSurface)
                }
            }
        }
        item {
            Text(
                text = strings.cfgQuickActions,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = colors.primary,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 6.dp),
            )
        }
        items(QuickAction.all) { action ->
            PickerRow(
                label = action.defaultLabel,
                subtitle = strings.cfgBuiltInAction,
                icon = {
                    Icon(
                        painter = painterResource(action.iconRes),
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(24.dp),
                    )
                },
                onClick = { onAction(action) },
            )
        }
        item {
            Text(
                text = strings.cfgInstalledApps,
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = colors.primary,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp),
            )
        }
        if (apps.isEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.cfgLoadingApps,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(apps.take(80)) { app ->
                val icon = app.icon
                PickerRow(
                    label = app.label,
                    subtitle = app.packageName,
                    icon = {
                        if (icon != null) {
                            Image(
                                bitmap = icon.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)),
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_shortcut_app),
                                contentDescription = null,
                                tint = colors.onPrimaryContainer,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    },
                    onClick = { onApp(app) },
                )
            }
        }
    }
}

@Composable
private fun PickerRow(
    label: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            icon()
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

// ---------------------------------------------------------------------------------------------
// Batterie, système, hydratation, citation, note, photo, recherche, mois, dé
// ---------------------------------------------------------------------------------------------

@Composable
private fun BatteryConfigSection(system: SystemSnapshot) {
    val strings = LocalStrings.current
    PreviewFrame {
        BatteryWidgetPreview(battery = system.battery)
    }
    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgBatteryInfo,
    )
}

@Composable
private fun SystemConfigSection(system: SystemSnapshot) {
    val strings = LocalStrings.current
    PreviewFrame {
        SystemWidgetPreview(snapshot = system)
    }
    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgSystemInfo,
    )
}

@Composable
private fun HydrationConfigSection(viewModel: MainViewModel, config: HydrationConfig) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    var goal by rememberSaveable(config.goalGlasses) { mutableFloatStateOf(config.goalGlasses.toFloat()) }

    PreviewFrame {
        HydrationWidgetPreview(config = config, onDelta = viewModel::changeHydration)
    }

    SurfaceCard(
        title = strings.cfgHydrationGoal,
        subtitle = strings.cfgHydrationGoalDesc,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = strings.cfgGlassesPerDay,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
            )
            Surface(shape = RoundedCornerShape(4.dp), color = colors.primaryContainer) {
                Text(
                    text = "${goal.roundToInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        Slider(
            value = goal,
            onValueChange = { goal = it },
            onValueChangeFinished = { viewModel.setHydrationGoal(goal.roundToInt()) },
            valueRange = 4f..16f,
            steps = 11,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(strings.cfg4Glasses, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            Text(strings.cfg16Glasses, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        TextButton(onClick = viewModel::resetHydration) {
            Text(strings.cfgResetDay)
        }
    }

    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgHydrationInfo,
    )
}

@Composable
private fun QuoteConfigSection(viewModel: MainViewModel, config: QuoteConfig) {
    val strings = LocalStrings.current
    PreviewFrame {
        QuoteWidgetPreview(config = config, onNext = viewModel::nextQuote)
    }
    SwitchRow(
        title = strings.cfgShowAuthor,
        subtitle = strings.cfgShowAuthorDesc,
        checked = config.showAuthor,
        onCheckedChange = viewModel::setQuoteShowAuthor,
    )
    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgQuoteInfo,
    )
}

@Composable
private fun NoteConfigSection(viewModel: MainViewModel, config: NoteConfig) {
    val strings = LocalStrings.current
    var title by rememberSaveable(config.title) { mutableStateOf(config.title) }
    var text by rememberSaveable(config.text) { mutableStateOf(config.text) }

    PreviewFrame {
        NoteWidgetPreview(config = config.copy(title = title, text = text))
    }

    SurfaceCard(title = strings.cfgNoteTitle, subtitle = strings.cfgNoteTitleDesc) {
        OutlinedTextField(
            value = title,
            onValueChange = { value ->
                val limited = value.take(24)
                title = limited
                viewModel.setNoteTitle(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgMyNote) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
        )
    }

    SurfaceCard(title = strings.cfgNoteText, subtitle = strings.cfgNoteTextDesc) {
        OutlinedTextField(
            value = text,
            onValueChange = { value ->
                val limited = value.take(220)
                text = limited
                viewModel.setNoteText(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgNotePlaceholder) },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(18.dp),
        )
    }

    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgNoteInfo,
    )
}

@Composable
private fun PhotoConfigSection(viewModel: MainViewModel, config: PhotoConfig) {
    val context = LocalContext.current
    val strings = LocalStrings.current
    var caption by rememberSaveable(config.caption) { mutableStateOf(config.caption) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            // Copie l'image dans le stockage privé de l'application pour qu'elle reste
            // toujours accessible, même après un redémarrage du téléphone.
            val saved = runCatching {
                val file = File(context.filesDir, "widget_photo.jpg")
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (bounds.outWidth / sample > 1080 || bounds.outHeight / sample > 1080) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                val bitmap = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
                if (bitmap != null) {
                    file.outputStream().use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out) }
                    bitmap.recycle()
                    android.net.Uri.fromFile(file).toString()
                } else {
                    null
                }
            }.getOrNull()
            if (saved != null) viewModel.setPhotoUri(saved)
        }
    }

    PreviewFrame {
        PhotoWidgetPreview(config = config.copy(caption = caption))
    }

    SurfaceCard(title = strings.cfgPhoto, subtitle = strings.cfgPhotoDesc) {
        FilledTonalButton(
            onClick = {
                runCatching {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.Rounded.Photo, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (config.uri.isBlank()) strings.cfgPickPhoto else strings.cfgChangePhoto,
                style = MaterialTheme.typography.titleSmall,
            )
        }
        if (config.uri.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = viewModel::clearPhoto) {
                    Text(strings.cfgRemovePhoto)
                }
            }
        }
    }

    SurfaceCard(title = strings.cfgCaption, subtitle = strings.cfgCaptionDesc) {
        OutlinedTextField(
            value = caption,
            onValueChange = { value ->
                val limited = value.take(40)
                caption = limited
                viewModel.setPhotoCaption(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgCaptionPlaceholder) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
        )
    }

    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgPhotoInfo,
    )
}

@Composable
private fun SearchConfigSection(viewModel: MainViewModel, config: SearchConfig) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    var title by rememberSaveable(config.title) { mutableStateOf(config.title) }

    PreviewFrame {
        SearchWidgetPreview(config = config.copy(title = title))
    }

    SurfaceCard(title = strings.cfgWidgetTitle, subtitle = strings.cfgSearchTitleDesc) {
        OutlinedTextField(
            value = title,
            onValueChange = { value ->
                val limited = value.take(24)
                title = limited
                viewModel.setSearchTitle(limited)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(strings.cfgSearchDefault) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
        )
    }

    SurfaceCard(title = strings.cfgSearchEngine, subtitle = strings.cfgSearchEngineDesc) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SearchEngine.entries.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { engine ->
                        val selected = config.engine == engine
                        Surface(
                            onClick = { viewModel.setSearchEngine(engine) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = colors.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    text = engine.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgSearchNote(config.engine.label),
    )
}

@Composable
private fun MonthConfigSection(viewModel: MainViewModel, config: MonthConfig) {
    val strings = LocalStrings.current
    PreviewFrame {
        MonthWidgetPreview(config = config)
    }
    SwitchRow(
        title = strings.cfgWeekMonday,
        subtitle = strings.cfgWeekMondayDesc,
        checked = config.startMonday,
        onCheckedChange = viewModel::setMonthStartMonday,
    )
    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgMonthInfo,
    )
}

@Composable
private fun DiceConfigSection(viewModel: MainViewModel, config: DiceConfig) {
    val strings = LocalStrings.current
    PreviewFrame {
        DiceWidgetPreview(config = config, onRoll = viewModel::rollDice)
    }
    InfoNote(
        icon = Icons.Rounded.Info,
        text = strings.cfgDiceInfo,
    )
}

// ---------------------------------------------------------------------------------------------
// Horloge mondiale
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorldClockConfigSection(viewModel: MainViewModel, settings: UserSettings) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val fr = strings.fr
    val loc = if (fr) Locale.FRENCH else Locale.ENGLISH
    val cities = settings.worldClock.resolved()
    var pickerSlot by remember { mutableStateOf<Int?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    PreviewFrame {
        Column(
            modifier = Modifier.fillMaxWidth().padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.cfgWorldClock.uppercase(loc),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                color = colors.primary,
            )
            cities.forEach { city ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(city.name(fr), style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                        Text(city.country(fr), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    Text(
                        text = zoneTime(city.zone, "HH:mm", now, loc),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                    )
                }
            }
        }
    }

    SurfaceCard(title = strings.cfgWorldClockIntro, subtitle = strings.cfgWorldClockDesc) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cities.forEachIndexed { index, city ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = strings.cfgCitySlot(index + 1).uppercase(loc),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                color = colors.primary,
                            )
                            Text(city.name(fr), style = MaterialTheme.typography.titleSmall, color = colors.onSurface)
                            Text(
                                text = "${city.country(fr)} · ${utcOffsetLabel(city.zone, now)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        TextButton(onClick = { pickerSlot = index }) { Text(strings.cfgChangeCity) }
                    }
                }
            }
        }
    }

    InfoNote(icon = Icons.Rounded.Info, text = strings.cfgWorldClockNote)

    if (pickerSlot != null) {
        ModalBottomSheet(
            onDismissRequest = { pickerSlot = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            containerColor = colors.surfaceContainerLow,
        ) {
            WorldClockPickerSheet(
                fr = fr,
                selectedIds = cities.map { it.id }.toSet(),
                onDismiss = { pickerSlot = null },
                onPick = { city ->
                    pickerSlot?.let { index -> viewModel.setWorldClockCity(index, city.id) }
                    pickerSlot = null
                },
            )
        }
    }
}

@Composable
private fun WorldClockPickerSheet(
    fr: Boolean,
    selectedIds: Set<String>,
    onDismiss: () -> Unit,
    onPick: (WorldClockCity) -> Unit,
) {
    val strings = LocalStrings.current
    val colors = MaterialTheme.colorScheme
    val loc = if (fr) Locale.FRENCH else Locale.ENGLISH
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query, fr) { WorldClockCatalog.search(query, fr) }
    val now = remember { System.currentTimeMillis() }
    LazyColumn(
        modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 10.dp, top = 2.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(strings.cfgPickCity, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                    Text(
                        text = strings.cfgWorldClockCount(WorldClockCatalog.cities.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = colors.onSurface)
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(40) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                placeholder = { Text(strings.cfgSearchCity) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cfgClearSearch)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
            )
        }
        if (results.isEmpty()) {
            item {
                Text(
                    text = strings.cfgNoCity,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                )
            }
        } else {
            items(results, key = { it.id }) { city ->
                val selected = city.id in selectedIds
                PickerRow(
                    label = city.name(fr),
                    subtitle = "${city.country(fr)} · ${utcOffsetLabel(city.zone, now)}" + if (selected) "  ✓" else "",
                    icon = {
                        Text(
                            text = city.name(fr).take(1).uppercase(loc),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onPrimaryContainer,
                        )
                    },
                    onClick = { onPick(city) },
                )
            }
        }
    }
}

private fun zoneTime(zoneId: String, pattern: String, now: Long, loc: Locale): String =
    SimpleDateFormat(pattern, loc).apply { timeZone = TimeZone.getTimeZone(zoneId) }.format(Date(now))

private fun utcOffsetLabel(zoneId: String, now: Long): String {
    val minutes = TimeZone.getTimeZone(zoneId).getOffset(now) / 60_000
    val sign = if (minutes < 0) "−" else "+"
    val abs = kotlin.math.abs(minutes)
    val h = abs / 60
    val m = abs % 60
    return if (m == 0) "UTC$sign$h" else "UTC$sign$h:${m.toString().padStart(2, '0')}"
}

// ---------------------------------------------------------------------------------------------
// Composants partagés
// ---------------------------------------------------------------------------------------------

@Composable
private fun PreviewFrame(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(34.dp),
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(Modifier.padding(10.dp)) { content() }
    }
}

@Composable
private fun SurfaceCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 3.dp, bottom = 14.dp),
                )
            } else {
                Spacer(Modifier.height(14.dp))
            }
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun InfoNote(icon: ImageVector, text: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.secondaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.onSecondaryContainer,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun AccessCard(
    granted: Boolean,
    icon: ImageVector,
    grantedTitle: String,
    grantedText: String,
    missingTitle: String,
    missingText: String,
    actionLabel: String,
    onAction: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val strings = LocalStrings.current
    val container = if (granted) colors.primaryContainer.copy(alpha = 0.65f) else colors.surfaceContainerLow
    val content = if (granted) colors.onPrimaryContainer else colors.onSurface
    val supporting = if (granted) colors.onPrimaryContainer.copy(alpha = 0.82f) else colors.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = container,
        border = BorderStroke(
            1.dp,
            if (granted) colors.primary.copy(alpha = 0.35f) else colors.outlineVariant.copy(alpha = 0.6f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (granted) colors.primary else colors.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
                        contentDescription = null,
                        tint = if (granted) colors.onPrimary else colors.onSecondaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (granted) grantedTitle else missingTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = content,
                    )
                    Text(
                        text = if (granted) grantedText else missingText,
                        style = MaterialTheme.typography.bodySmall,
                        color = supporting,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                }
            }
            if (!granted) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.width(6.dp))
                    TextButton(onClick = onOpenSettings) {
                        Text(strings.cfgSettings, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

private fun openNotificationAccessSettings(context: Context) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}
