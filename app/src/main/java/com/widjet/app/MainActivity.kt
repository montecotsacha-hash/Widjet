package com.widjet.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.ui.MainViewModel
import com.widjet.app.ui.WidjetApp
import com.widjet.app.ui.theme.WidjetTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIntent(intent)
        setContent {
            val settings by viewModel.settings.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings.theme.mode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
            WidjetTheme(theme = settings.theme, language = settings.language) {
                WidjetApp(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResume()
    }

    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val updatedVersion = intent.getStringExtra(EXTRA_UPDATED_VERSION)
        if (updatedVersion != null) {
            viewModel.showUpdateInstalled(updatedVersion.ifBlank { BuildConfig.VERSION_NAME })
            intent.removeExtra(EXTRA_UPDATED_VERSION)
            return
        }
        val key = intent.getStringExtra(EXTRA_OPEN_WIDGET)
        if (key != null) {
            viewModel.openConfigByKey(key)
            intent.removeExtra(EXTRA_OPEN_WIDGET)
            return
        }
        val categoryKey = intent.getStringExtra(EXTRA_OPEN_CATEGORY)
        if (categoryKey != null) {
            viewModel.openCategoryByKey(categoryKey)
            intent.removeExtra(EXTRA_OPEN_CATEGORY)
        }
    }

    companion object {
        const val EXTRA_OPEN_WIDGET = "com.widjet.app.extra.OPEN_WIDGET"
        const val EXTRA_OPEN_CATEGORY = "com.widjet.app.extra.OPEN_CATEGORY"
        const val EXTRA_UPDATED_VERSION = "com.widjet.app.extra.UPDATED_VERSION"
    }
}
