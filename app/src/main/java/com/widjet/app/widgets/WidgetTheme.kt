package com.widjet.app.widgets

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme
import androidx.glance.color.ColorProviders
import androidx.glance.material3.ColorProviders as materialColorProviders
import com.widjet.app.MainActivity
import com.widjet.app.core.model.ThemeMode
import com.widjet.app.core.model.ThemeSettings
import com.widjet.app.ui.theme.darkScheme
import com.widjet.app.ui.theme.lightScheme

/**
 * Material You dynamique sur Android 12+ (mode Système), sinon palette choisie dans l'application.
 */
@Composable
fun widgetColorProviders(theme: ThemeSettings): ColorProviders {
    val useDynamic = theme.useDynamicColor && theme.mode == ThemeMode.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    if (useDynamic) return GlanceTheme.colors
    val light = theme.palette.lightScheme()
    val dark = theme.palette.darkScheme()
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
