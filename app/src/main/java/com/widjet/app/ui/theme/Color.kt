package com.widjet.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Anciennes couleurs Widjet conservées pour les aperçus de configuration ; l'application utilise Material You. */
val WidjetInk = Color(0xFF101012)
val WidjetPaper = Color(0xFFF5F5F2)
val WidjetCobalt = Color(0xFF2B3BFF)
val WidjetLime = Color(0xFFC8F53C)
val WidjetWhite = Color(0xFFFFFFFF)

fun widjetLightScheme(): ColorScheme = lightColorScheme(
    primary = Color(0xFF2B3BFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3E6FF),
    onPrimaryContainer = Color(0xFF0A1478),
    secondary = Color(0xFF141416),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE7E7E2),
    onSecondaryContainer = Color(0xFF141416),
    tertiary = Color(0xFF4E6400),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE2F7A6),
    onTertiaryContainer = Color(0xFF1B2400),
    background = Color(0xFFF5F5F2),
    onBackground = Color(0xFF101012),
    surface = Color(0xFFF5F5F2),
    onSurface = Color(0xFF101012),
    surfaceVariant = Color(0xFFEAEAE5),
    onSurfaceVariant = Color(0xFF5A5A56),
    outline = Color(0xFF9B9B94),
    outlineVariant = Color(0xFFD8D8D1),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE4E4DE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF0F0EC),
    surfaceContainerHigh = Color(0xFFE9E9E4),
    surfaceContainerHighest = Color(0xFFE1E1DB),
    inverseSurface = Color(0xFF141416),
    inverseOnSurface = Color(0xFFF5F5F2),
)

fun widjetDarkScheme(): ColorScheme = darkColorScheme(
    primary = Color(0xFF8E98FF),
    onPrimary = Color(0xFF060C5C),
    primaryContainer = Color(0xFF1B2480),
    onPrimaryContainer = Color(0xFFDDE0FF),
    secondary = Color(0xFFE9E9E4),
    onSecondary = Color(0xFF141416),
    secondaryContainer = Color(0xFF27272B),
    onSecondaryContainer = Color(0xFFE9E9E4),
    tertiary = Color(0xFFC8F53C),
    onTertiary = Color(0xFF1A2200),
    tertiaryContainer = Color(0xFF344000),
    onTertiaryContainer = Color(0xFFE2F7A6),
    background = Color(0xFF0B0B0D),
    onBackground = Color(0xFFF2F2ED),
    surface = Color(0xFF0B0B0D),
    onSurface = Color(0xFFF2F2ED),
    surfaceVariant = Color(0xFF1B1B1F),
    onSurfaceVariant = Color(0xFFA8A8B0),
    outline = Color(0xFF6E6E76),
    outlineVariant = Color(0xFF2A2A2F),
    surfaceBright = Color(0xFF242429),
    surfaceDim = Color(0xFF09090B),
    surfaceContainerLowest = Color(0xFF08080A),
    surfaceContainerLow = Color(0xFF131316),
    surfaceContainer = Color(0xFF17171A),
    surfaceContainerHigh = Color(0xFF1E1E22),
    surfaceContainerHighest = Color(0xFF27272C),
    inverseSurface = Color(0xFFF2F2ED),
    inverseOnSurface = Color(0xFF101012),
)
