package com.widjet.app.ui.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.core.model.Palette
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetType
import com.widjet.app.data.calendar.CalendarRepository
import com.widjet.app.data.weather.WeatherSnapshot
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.components.CalendarWidgetPreview
import com.widjet.app.ui.components.DemoNowPlaying
import com.widjet.app.ui.components.MusicWidgetPreview
import com.widjet.app.ui.components.ShortcutsWidgetPreview
import com.widjet.app.ui.components.WeatherWidgetPreview
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(viewModel: MainViewModel, settings: UserSettings) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    val weather by viewModel.weather.collectAsState()
    val weatherRefreshing by viewModel.weatherRefreshing.collectAsState()
    val weatherError by viewModel.weatherError.collectAsState()
    val nowPlaying by viewModel.nowPlaying.collectAsState()
    val calendarEvents by viewModel.calendarPreview.collectAsState()
    val hasCalendarPermission by viewModel.hasCalendarPermission.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()

    val sampleWeather = remember(settings.weather.city.id) { WeatherSnapshot.sample(settings.weather.city) }
    val shownWeather = weather?.takeIf { it.city.id == settings.weather.city.id } ?: sampleWeather
    val isSampleWeather = weather?.city?.id != settings.weather.city.id

    val sampleEvents = remember { CalendarRepository.sampleEvents() }
    val realCalendar = hasCalendarPermission
    val calendarTitle = settings.calendar.title.ifBlank { "Mon agenda" }
    val sourceEvents = (if (realCalendar) calendarEvents else sampleEvents)
        .filter { settings.calendar.showAllDay || !it.allDay }
    val isSampleCalendar = !realCalendar

    val musicSource = nowPlaying ?: DemoNowPlaying
    val isSampleMusic = nowPlaying == null

    val dateLabel = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH))
            .replaceFirstChar { it.uppercase(Locale.FRENCH) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(colors.background, colors.surfaceContainerLow, colors.surfaceContainer)
                )
            ),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                HomeHeader(onThemeClick = viewModel::openTheme)
            }
            item {
                HeroCard(
                    settings = settings,
                    dateLabel = dateLabel,
                    onThemeClick = viewModel::openTheme,
                )
            }
            item {
                Column(Modifier.padding(horizontal = 4.dp)) {
                    Text(
                        text = "Vos widgets",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Choisissez, personnalisez, puis ajoutez-les à votre écran d'accueil.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            item {
                WidgetShowcase(
                    title = WidgetType.WEATHER.shortTitle,
                    description = "Météo animée, ressenti et prévisions horaires en direct.",
                    icon = Icons.Rounded.WbSunny,
                    onConfigure = { viewModel.openConfig(WidgetType.WEATHER) },
                ) {
                    WeatherWidgetPreview(
                        weather = shownWeather,
                        unit = settings.weather.unit,
                        isSample = isSampleWeather,
                        isRefreshing = weatherRefreshing,
                        onRefresh = viewModel::refreshWeather,
                    )
                }
            }
            if (weatherError != null) {
                item {
                    InlineNote(text = weatherError.orEmpty())
                }
            }
            item {
                WidgetShowcase(
                    title = WidgetType.CALENDAR.shortTitle,
                    description = "Un aperçu clair de votre journée et des rendez-vous à venir.",
                    icon = Icons.Rounded.CalendarMonth,
                    onConfigure = { viewModel.openConfig(WidgetType.CALENDAR) },
                ) {
                    CalendarWidgetPreview(
                        events = sourceEvents,
                        title = calendarTitle,
                        isSample = isSampleCalendar,
                    )
                }
            }
            item {
                WidgetShowcase(
                    title = WidgetType.MUSIC.shortTitle,
                    description = "Pochette, titre et commandes de lecture, toujours à portée de main.",
                    icon = Icons.Rounded.GraphicEq,
                    onConfigure = { viewModel.openConfig(WidgetType.MUSIC) },
                ) {
                    MusicWidgetPreview(
                        nowPlaying = musicSource,
                        showAlbumArt = settings.music.showAlbumArt,
                        title = settings.music.title.ifBlank { "À l'écoute" },
                        isSample = isSampleMusic,
                        onAction = viewModel::mediaAction,
                    )
                }
            }
            item {
                WidgetShowcase(
                    title = WidgetType.SHORTCUTS.shortTitle,
                    description = "Quatre accès directs vers vos applications et actions préférées.",
                    icon = Icons.Rounded.Apps,
                    onConfigure = { viewModel.openConfig(WidgetType.SHORTCUTS) },
                ) {
                    ShortcutsWidgetPreview(
                        config = settings.shortcuts,
                        apps = installedApps,
                    )
                }
            }
            item {
                TipCard()
            }
        }
    }
}

@Composable
private fun HomeHeader(onThemeClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary))),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.size(24.dp)) {
                val radius = size.minDimension * 0.2f
                val offset = size.minDimension * 0.23f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(Color.White, radius, Offset(center.x - offset, center.y - offset))
                drawCircle(Color.White.copy(alpha = 0.7f), radius, Offset(center.x + offset, center.y - offset))
                drawCircle(Color.White.copy(alpha = 0.7f), radius, Offset(center.x - offset, center.y + offset))
                drawCircle(Color.White, radius, Offset(center.x + offset, center.y + offset))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = "Widjet",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface,
            )
            Text(
                text = "Votre écran, réinventé.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
        FilledTonalIconButton(
            onClick = onThemeClick,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.size(46.dp),
        ) {
            Icon(Icons.Rounded.Palette, contentDescription = "Apparence", tint = colors.onSecondaryContainer)
        }
    }
}

@Composable
private fun HeroCard(
    settings: UserSettings,
    dateLabel: String,
    onThemeClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dynamicActive = settings.theme.useDynamicColor
    val badge = if (dynamicActive) "MATERIAL YOU" else "PALETTE ${settings.theme.palette.label.uppercase(Locale.FRENCH)}"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(204.dp)
            .clip(RoundedCornerShape(34.dp))
            .background(Brush.linearGradient(listOf(colors.primary, colors.tertiary))),
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.10f),
                radius = size.width * 0.45f,
                center = Offset(size.width * 0.95f, size.height * 0.15f),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.12f, size.height),
            )
        }
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = colors.onPrimary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = badge,
                            color = colors.onPrimary,
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = dateLabel,
                    color = colors.onPrimary.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "Des widgets qui\nont du style.",
                style = MaterialTheme.typography.headlineMedium.copy(lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold),
                color = colors.onPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Météo, agenda, musique et raccourcis : tout est personnalisable.",
                    color = colors.onPrimary.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = onThemeClick,
                    shape = CircleShape,
                    color = colors.onPrimary.copy(alpha = 0.2f),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowForward,
                            contentDescription = "Ouvrir l'apparence",
                            tint = colors.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetShowcase(
    title: String,
    description: String,
    icon: ImageVector,
    onConfigure: () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = colors.onSecondaryContainer, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onConfigure,
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Configurer", style = MaterialTheme.typography.labelMedium)
            }
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = 54.dp, end = 8.dp, top = 3.dp),
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .clickable(onClick = onConfigure),
        ) {
            content()
        }
    }
}

@Composable
private fun InlineNote(text: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.errorContainer.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onErrorContainer,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
        )
    }
}

@Composable
private fun TipCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = colors.secondaryContainer.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = colors.onSecondaryContainer,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Ajouter un widget",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSecondaryContainer,
                )
                Text(
                    text = "Ouvrez « Configurer », ajustez le widget, puis touchez « Ajouter à l'écran d'accueil ». Confirmez l'ajout dans la fenêtre de votre téléphone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSecondaryContainer.copy(alpha = 0.85f),
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
    }
}
