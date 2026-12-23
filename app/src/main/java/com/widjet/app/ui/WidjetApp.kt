package com.widjet.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.widjet.app.ui.category.CategoryScreen
import com.widjet.app.ui.components.NavItem
import com.widjet.app.ui.components.WidjetNavBar
import com.widjet.app.ui.config.WidgetConfigScreen
import com.widjet.app.ui.home.HomeScreen
import com.widjet.app.ui.i18n.LocalStrings
import com.widjet.app.ui.settings.SettingsScreen
import com.widjet.app.ui.update.UpdateDialogHost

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

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (val current = screen) {
            Screen.Home -> HomeScreen(viewModel = viewModel, settings = settings)
            Screen.Settings -> SettingsScreen(viewModel = viewModel, settings = settings)
            is Screen.Category -> CategoryScreen(viewModel = viewModel, categoryKey = current.key)
            is Screen.Config -> WidgetConfigScreen(viewModel = viewModel, settings = settings, type = current.type, widgetKey = current.widgetKey)
        }

        if (showTabs) {
            WidjetNavBar(
                items = tabs,
                selectedIndex = activeTab,
                onSelect = { index -> viewModel.selectTab(if (index == 0) Screen.Home else Screen.Settings) },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        UpdateDialogHost(viewModel = viewModel)
    }
}
