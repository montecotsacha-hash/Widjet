package com.widjet.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.widjet.app.BuildConfig
import com.widjet.app.core.model.GeneratedWidgetCatalog
import com.widjet.app.core.model.GeneratedWidgetSpec
import com.widjet.app.core.model.HydrationConfig
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetCategory
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.Screen
import com.widjet.app.ui.components.Eyebrow
import com.widjet.app.ui.components.GeneratedWidgetPreview
import com.widjet.app.ui.components.Hairline
import com.widjet.app.ui.components.Reveal
import com.widjet.app.ui.components.Wordmark
import com.widjet.app.ui.components.rememberPreviewPayload
import com.widjet.app.ui.theme.InstrumentSerif
import kotlinx.coroutines.launch
import java.time.LocalDate

private fun previewSpecFor(category: WidgetCategory): GeneratedWidgetSpec? = GeneratedWidgetCatalog.byKey(
    when (category) {
        WidgetCategory.WEATHER -> "gen_weather_11"
        WidgetCategory.AGENDA -> "gen_agenda_27"
        WidgetCategory.MUSIC -> "gen_music_22"
        WidgetCategory.ESSENTIALS -> "gen_essentials_11"
        WidgetCategory.PERSONAL -> "gen_personal_14"
    }
)

@Composable
fun HomeScreen(viewModel: MainViewModel, settings: UserSettings) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val weather by viewModel.weather.collectAsState()
    val calendarEvents by viewModel.calendarPreview.collectAsState()
    val hasCalendarPermission by viewModel.hasCalendarPermission.collectAsState()
    val nowPlaying by viewModel.nowPlaying.collectAsState()
    val system by viewModel.systemStats.collectAsState()
    val today = remember { LocalDate.now().toString() }
    val hydrationToday = remember(settings.hydration) {
        if (settings.hydration.date == today) settings.hydration else HydrationConfig(date = today)
    }
    val payload = rememberPreviewPayload(
        settings = settings,
        weather = weather,
        events = calendarEvents,
        hasCalendarPermission = hasCalendarPermission,
        nowPlaying = nowPlaying,
        system = system,
        hydrationToday = hydrationToday,
    )

    val collapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 190
        }
    }

    val categories = WidgetCategory.entries
    val totalWidgets = remember { GeneratedWidgetCatalog.all.size + WidgetTypeCount }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 112.dp),
        ) {
            item(key = "header") {
                HomeHeader(totalWidgets = totalWidgets)
            }
            item(key = "section") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Eyebrow("Catégories", color = colors.onSurface)
                    Eyebrow("05 / $totalWidgets")
                }
                Hairline(color = colors.onSurface)
            }
            itemsIndexed(items = categories, key = { _, category -> category.key }) { index, category ->
                Reveal(index = index) {
                    CategoryRow(
                        index = index + 1,
                        category = category,
                        previewSpec = previewSpecFor(category),
                        payload = payload,
                        onClick = { viewModel.openCategory(category) },
                    )
                    Hairline()
                }
            }
            item(key = "footer") {
                Reveal(index = 6) {
                    FooterLink(
                        onClick = { viewModel.selectTab(Screen.Settings) },
                        modifier = Modifier.padding(top = 24.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = collapsed,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            enter = fadeIn(tween(200)) + slideInVertically(tween(240)) { -it / 2 },
            exit = fadeOut(tween(150)) + slideOutVertically(tween(200)) { -it / 2 },
        ) {
            CompactTopBar(onClick = { scope.launch { listState.animateScrollToItem(0) } })
        }
    }
}

private const val WidgetTypeCount = 13

@Composable
private fun HomeHeader(totalWidgets: Int) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Wordmark()
            Eyebrow("V${BuildConfig.VERSION_NAME}")
        }
        Spacer(Modifier.height(34.dp))
        Eyebrow("Catalogue · $totalWidgets widgets", color = colors.primary)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Widgets",
            style = MaterialTheme.typography.displayLarge,
            color = colors.onSurface,
        )
        Text(
            text = "faits pour rester.",
            fontFamily = InstrumentSerif,
            fontStyle = FontStyle.Italic,
            fontSize = 42.sp,
            lineHeight = 46.sp,
            letterSpacing = (-0.3).sp,
            color = colors.primary,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Météo, agenda, musique, essentiels et personnel. Choisissez une catégorie, puis un widget.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun CategoryRow(
    index: Int,
    category: WidgetCategory,
    previewSpec: GeneratedWidgetSpec?,
    payload: com.widjet.app.ui.components.PreviewPayload,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val total = GeneratedWidgetCatalog.totalCount(category)
    val variants = GeneratedWidgetCatalog.forCategory(category).size
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = index.toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelSmall,
            color = colors.primary,
            modifier = Modifier.width(24.dp).padding(top = 6.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.title,
                        fontFamily = InstrumentSerif,
                        fontSize = 30.sp,
                        lineHeight = 32.sp,
                        color = colors.onSurface,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = category.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                if (previewSpec != null) {
                    Spacer(Modifier.width(12.dp))
                    GeneratedWidgetPreview(
                        spec = previewSpec,
                        data = payload,
                        width = 78.dp,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$total widgets",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurface,
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.size(3.dp).background(colors.outline))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "dont $variants variantes",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Ouvrir ${category.title}",
                    tint = colors.onSurface,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun FooterLink(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Guide & mises à jour",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
            Text(
                text = "Tout se règle dans l'onglet Paramètres.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = colors.onSurface,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun CompactTopBar(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.background)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Wordmark(markSize = 18, fontSize = 18)
            Spacer(Modifier.weight(1f))
            Eyebrow("Catalogue", color = colors.onSurfaceVariant)
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.ArrowUpward,
                contentDescription = "Remonter en haut",
                tint = colors.onSurface,
                modifier = Modifier.size(15.dp),
            )
        }
        Hairline()
    }
}
