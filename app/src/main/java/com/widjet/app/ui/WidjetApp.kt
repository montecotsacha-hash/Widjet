package com.widjet.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.widjet.app.core.model.UserSettings
import com.widjet.app.ui.components.NavItem
import com.widjet.app.ui.components.WidjetNavBar
import com.widjet.app.ui.config.WidgetConfigScreen
import com.widjet.app.ui.guide.GuideScreen
import com.widjet.app.ui.home.HomeScreen
import com.widjet.app.ui.theme.ThemeScreen
import com.widjet.app.ui.update.UpdateDialogHost
import kotlinx.coroutines.launch

private data class TabSpec(val screen: Screen, val item: NavItem)

@Composable
fun WidjetApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    val screen by viewModel.screen.collectAsState()

    val tabs = remember {
        listOf(
            TabSpec(Screen.Home, NavItem("Widgets", Icons.Rounded.GridView)),
            TabSpec(Screen.Theme, NavItem("Apparence", Icons.Rounded.Palette)),
            TabSpec(Screen.Guide, NavItem("Guide", Icons.Rounded.Lightbulb)),
        )
    }
    val tabIndex = tabs.indexOfFirst { it.screen == screen }.coerceAtLeast(0)

    BackHandler(enabled = screen != Screen.Home) { viewModel.goBack() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Crossfade(
            targetState = screen is Screen.Config,
            animationSpec = tween(durationMillis = 280),
            label = "plein-ecran",
        ) { isConfig ->
            if (isConfig) {
                val config = screen as? Screen.Config
                if (config != null) {
                    WidgetConfigScreen(
                        viewModel = viewModel,
                        settings = settings,
                        type = config.type,
                    )
                }
            } else {
                MainTabs(
                    viewModel = viewModel,
                    settings = settings,
                    tabs = tabs,
                    selectedIndex = tabIndex,
                )
            }
        }
        UpdateDialogHost(viewModel = viewModel)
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

    LaunchedEffect(selectedIndex) {
        if (pagerState.currentPage != selectedIndex) {
            pagerState.animateScrollToPage(selectedIndex)
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            val target = tabs.getOrNull(page)?.screen ?: return@collect
            if (viewModel.screen.value != target) {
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
            when (tabs[page].screen) {
                Screen.Home -> HomeScreen(viewModel = viewModel, settings = settings)
                Screen.Theme -> ThemeScreen(viewModel = viewModel, settings = settings)
                Screen.Guide -> GuideScreen(viewModel = viewModel)
                else -> Unit
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(176.dp)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            0.42f to MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                            0.62f to MaterialTheme.colorScheme.background,
                            1f to MaterialTheme.colorScheme.background,
                        )
                    )
                ),
        )
        WidjetNavBar(
            items = tabs.map { it.item },
            selectedIndex = selectedIndex,
            onSelect = { index ->
                scope.launch { pagerState.animateScrollToPage(index) }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
