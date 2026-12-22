package com.widjet.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.widjet.app.ui.config.WidgetConfigScreen
import com.widjet.app.ui.home.HomeScreen
import com.widjet.app.ui.theme.ThemeScreen

@Composable
fun WidjetApp(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    val screen by viewModel.screen.collectAsState()

    BackHandler(enabled = screen != Screen.Home) { viewModel.goBack() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Crossfade(
            targetState = screen,
            animationSpec = tween(durationMillis = 280),
            label = "ecran",
        ) { target ->
            when (target) {
                Screen.Home -> HomeScreen(viewModel = viewModel, settings = settings)
                Screen.Theme -> ThemeScreen(viewModel = viewModel, settings = settings)
                is Screen.Config -> WidgetConfigScreen(
                    viewModel = viewModel,
                    settings = settings,
                    type = target.type,
                )
            }
        }
    }
}
