package com.widjet.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WidgetCategory
import com.widjet.app.core.model.WidgetType
import com.widjet.app.ui.category.CategoryScreen
import com.widjet.app.ui.components.NavItem
import com.widjet.app.ui.components.WidjetNavBar
import com.widjet.app.ui.config.WidgetConfigScreen
import com.widjet.app.ui.home.HomeScreen
import com.widjet.app.ui.settings.SettingsScreen
import com.widjet.app.ui.update.UpdateDialogHost
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private data class TabSpec(val screen: Screen, val item: NavItem)

@Composable
fun WidjetApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    val screen by viewModel.screen.collectAsState()

    val tabs = remember {
        listOf(
            TabSpec(Screen.Home, NavItem("Widgets", Icons.Rounded.GridView)),
            TabSpec(Screen.Settings, NavItem("Paramètres", Icons.Rounded.Tune)),
        )
    }
    val activeTab = if (screen is Screen.Settings) 1 else 0

    // On garde le dernier écran plein écran le temps de son animation de sortie.
    var shownCategory by remember { mutableStateOf<WidgetCategory?>(null) }
    var shownConfig by remember { mutableStateOf<WidgetType?>(null) }
    (screen as? Screen.Category)?.let { shownCategory = it.category }
    (screen as? Screen.Config)?.let { shownConfig = it.type }

    BackHandler(enabled = screen !is Screen.Home) { viewModel.goBack() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize()) {
            MainTabs(
                viewModel = viewModel,
                settings = settings,
                tabs = tabs,
                selectedIndex = activeTab,
            )

            AnimatedVisibility(
                visible = screen is Screen.Category,
                enter = slideInHorizontally(tween(340)) { it } + fadeIn(tween(200)),
                exit = slideOutHorizontally(tween(280)) { it } + fadeOut(tween(200)),
            ) {
                shownCategory?.let { category ->
                    CategoryScreen(
                        viewModel = viewModel,
                        settings = settings,
                        category = category,
                    )
                }
            }

            AnimatedVisibility(
                visible = screen is Screen.Config,
                enter = slideInHorizontally(tween(340)) { it } + fadeIn(tween(200)),
                exit = slideOutHorizontally(tween(280)) { it } + fadeOut(tween(200)),
            ) {
                shownConfig?.let { type ->
                    WidgetConfigScreen(
                        viewModel = viewModel,
                        settings = settings,
                        type = type,
                    )
                }
            }

            UpdateDialogHost(viewModel = viewModel)
        }
    }
}

@Composable
private fun MainTabs(
    viewModel: MainViewModel,
    settings: UserSettings,
    tabs: List<TabSpec>,
    selectedIndex: Int,
) {
    val pagerState = rememberPagerState(initialPage = selectedIndex, pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    var navShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { navShown = true }

    LaunchedEffect(selectedIndex) {
        if (pagerState.currentPage != selectedIndex) {
            pagerState.animateScrollToPage(selectedIndex)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            val target = tabs.getOrNull(page)?.screen ?: return@collect
            if (viewModel.screen.value != target && viewModel.screen.value !is Screen.Category && viewModel.screen.value !is Screen.Config) {
                viewModel.selectTab(target)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            // Animation de changement d'onglet : la page glisse, s'estompe et se réduit un peu.
            val distance = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 1f - distance * 0.65f
                        val scale = 1f - distance * 0.07f
                        scaleX = scale
                        scaleY = scale
                        translationY = distance * 28.dp.toPx()
                    },
            ) {
                when (tabs[page].screen) {
                    Screen.Home -> HomeScreen(viewModel = viewModel, settings = settings)
                    Screen.Settings -> SettingsScreen(viewModel = viewModel, settings = settings)
                    else -> Unit
                }
            }
        }

        // Voile discret sous la barre flottante pour garder le contenu lisible.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(112.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            1f to MaterialTheme.colorScheme.background.copy(alpha = 0.86f),
                        )
                    )
                ),
        )

        AnimatedVisibility(
            visible = navShown,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(420)) { it } + fadeIn(tween(300)),
            exit = slideOutVertically(tween(250)) { it } + fadeOut(tween(200)),
        ) {
            WidjetNavBar(
                items = tabs.map { it.item },
                selectedIndex = selectedIndex,
                onSelect = { index ->
                    scope.launch { pagerState.animateScrollToPage(index) }
                },
            )
        }
    }
}
