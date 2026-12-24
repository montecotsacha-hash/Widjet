package com.widjet.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.widjet.app.ui.category.CategoryScreen
import com.widjet.app.ui.components.NavItem
import com.widjet.app.ui.components.WidjetNavBar
import com.widjet.app.ui.config.WidgetConfigScreen
import com.widjet.app.ui.home.HomeScreen
import com.widjet.app.ui.i18n.LocalStrings
import com.widjet.app.ui.settings.SettingsScreen
import com.widjet.app.ui.update.UpdateDialogHost

/** Profondeur de chaque écran : sert à choisir le sens de l'animation d'entrée et de retour. */
private fun Screen.order(): Int = when (this) {
    Screen.Home -> 0
    Screen.Settings -> 1
    is Screen.Category -> 2
    is Screen.Config -> 3
}

@Composable
fun WidjetApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    val screen by viewModel.screen.collectAsState()
    val strings = LocalStrings.current
    val tabs = listOf(
        NavItem(strings.tabWidgets, Icons.Rounded.GridView),
        NavItem(strings.tabSettings, Icons.Rounded.Tune),
    )
    val activeTab = if (screen is Screen.Settings) 1 else 0
    val showTabs = screen is Screen.Home || screen is Screen.Settings

    BackHandler(enabled = screen !is Screen.Home) { viewModel.goBack() }

    // Surface racine : fournit le fond et la couleur de texte onBackground, y compris en thème sombre.
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = screen,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    val forward = targetState.order() >= initialState.order()
                    // Entrée : glissement court (+20 % de largeur), léger zoom et fondu.
                    val enter = slideInHorizontally(
                        animationSpec = tween(380, easing = FastOutSlowInEasing),
                    ) { full -> if (forward) full / 5 else -full / 5 } +
                        scaleIn(
                            animationSpec = tween(380, easing = LinearOutSlowInEasing),
                            initialScale = 0.94f,
                        ) +
                        fadeIn(tween(260, delayMillis = 30))
                    // Sortie : parallaxe opposée, zoom arrière discret et fondu plus court.
                    val exit = slideOutHorizontally(
                        animationSpec = tween(320, easing = FastOutSlowInEasing),
                    ) { full -> if (forward) -full / 9 else full / 9 } +
                        scaleOut(
                            animationSpec = tween(320, easing = FastOutLinearInEasing),
                            targetScale = 0.97f,
                        ) +
                        fadeOut(tween(190))
                    (enter togetherWith exit).using(SizeTransform(clip = false))
                },
                label = "screen",
            ) { current ->
                when (current) {
                    Screen.Home -> HomeScreen(viewModel = viewModel, settings = settings)
                    Screen.Settings -> SettingsScreen(viewModel = viewModel, settings = settings)
                    is Screen.Category -> CategoryScreen(viewModel = viewModel, categoryKey = current.key)
                    is Screen.Config -> WidgetConfigScreen(viewModel = viewModel, settings = settings, type = current.type, widgetKey = current.widgetKey)
                }
            }

            AnimatedVisibility(
                visible = showTabs,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { it + 64 },
                ) + fadeIn(tween(220)),
                exit = slideOutVertically(
                    animationSpec = tween(230, easing = FastOutLinearInEasing),
                    targetOffsetY = { it + 64 },
                ) + fadeOut(tween(150)),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                WidjetNavBar(
                    items = tabs,
                    selectedIndex = activeTab,
                    onSelect = { index -> viewModel.selectTab(if (index == 0) Screen.Home else Screen.Settings) },
                    modifier = Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }

            UpdateDialogHost(viewModel = viewModel)
        }
    }
}
