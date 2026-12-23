package com.widjet.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Identité Widjet : monochrome, points, et un seul rouge, comme une petite étincelle. */
val WidjetRed = Color(0xFFD71921)
val WidjetBlack = Color(0xFF0A0A0A)
val WidjetWhite = Color(0xFFF5F5F2)

fun widjetLightScheme(): ColorScheme = lightColorScheme(
    primary = WidjetRed,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE0DE),
    onPrimaryContainer = Color(0xFF4A0004),
    secondary = WidjetBlack,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6E6E1),
    onSecondaryContainer = WidjetBlack,
    tertiary = Color(0xFF4A4A46),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE6E6E1),
    onTertiaryContainer = WidjetBlack,
    background = WidjetWhite,
    onBackground = WidjetBlack,
    surface = WidjetWhite,
    onSurface = WidjetBlack,
    surfaceVariant = Color(0xFFEAEAE5),
    onSurfaceVariant = Color(0xFF5E5E59),
    outline = Color(0xFF8E8E88),
    outlineVariant = Color(0xFFD9D9D3),
    surfaceBright = Color(0xFFFDFDFB),
    surfaceDim = Color(0xFFE4E4DF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F0EC),
    surfaceContainer = Color(0xFFEAEAE5),
    surfaceContainerHigh = Color(0xFFE4E4DF),
    surfaceContainerHighest = Color(0xFFDDDDD7),
    inverseSurface = Color(0xFF141414),
    inverseOnSurface = WidjetWhite,
)

fun widjetDarkScheme(): ColorScheme = darkColorScheme(
    primary = Color(0xFFFF6B61),
    onPrimary = Color(0xFF2B0000),
    primaryContainer = Color(0xFF3D0B0D),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFF2F2EE),
    onSecondary = Color(0xFF141414),
    secondaryContainer = Color(0xFF1F1F1F),
    onSecondaryContainer = Color(0xFFF2F2EE),
    tertiary = Color(0xFFC9C9C3),
    onTertiary = Color(0xFF141414),
    tertiaryContainer = Color(0xFF1F1F1F),
    onTertiaryContainer = Color(0xFFF2F2EE),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF4F4F1),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF4F4F1),
    surfaceVariant = Color(0xFF151515),
    onSurfaceVariant = Color(0xFFA6A6A0),
    outline = Color(0xFF5C5C57),
    outlineVariant = Color(0xFF262626),
    surfaceBright = Color(0xFF1E1E1E),
    surfaceDim = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF050505),
    surfaceContainerLow = Color(0xFF0C0C0C),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF222222),
    inverseSurface = Color(0xFFF4F4F1),
    inverseOnSurface = Color(0xFF141414),
)
