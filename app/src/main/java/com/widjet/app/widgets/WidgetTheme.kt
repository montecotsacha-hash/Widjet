package com.widjet.app.widgets

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme
import androidx.glance.color.ColorProviders
import androidx.glance.material3.ColorProviders as materialColorProviders
import com.widjet.app.MainActivity
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.ThemeSettings
import com.widjet.app.ui.theme.widjetDarkScheme
import com.widjet.app.ui.theme.widjetLightScheme

/**
 * Les widgets suivent l'identité Widjet : noir, blanc et rouge, en clair comme en sombre.
 * Sur Android 12+, Material You n'est plus utilisé : tous les widgets gardent le même style.
 */
@Composable
fun widgetColorProviders(theme: ThemeSettings): ColorProviders {
    val light = widjetLightScheme()
    val dark = widjetDarkScheme()
    return when (theme.mode) {
        ThemeMode.SYSTEM -> materialColorProviders(light = light, dark = dark)
        ThemeMode.LIGHT -> materialColorProviders(light = light, dark = light)
        ThemeMode.DARK -> materialColorProviders(light = dark, dark = dark)
    }
}

fun openAppIntent(context: Context, widgetKey: String? = null): Intent =
    Intent(context, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (widgetKey != null) putExtra(MainActivity.EXTRA_OPEN_WIDGET, widgetKey)
    }

fun openCategoryIntent(context: Context, categoryKey: String? = null): Intent =
    Intent(context, MainActivity::class.java).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (categoryKey != null) putExtra(MainActivity.EXTRA_OPEN_CATEGORY, categoryKey)
    }
