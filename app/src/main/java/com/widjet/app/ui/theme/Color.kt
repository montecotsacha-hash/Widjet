package com.widjet.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Identité Widjet : encre indigo, papier crème, mandarine et menthe. */
val WidjetInk = Color(0xFF1D1B3A)
val WidjetPaper = Color(0xFFF7F2E8)
val WidjetOrange = Color(0xFFFF6B35)
val WidjetMint = Color(0xFF17B8A6)
val WidjetSun = Color(0xFFFFC53D)

fun widjetLightScheme(): ColorScheme = lightColorScheme(
    primary = Color(0xFFC8431D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE2D4),
    onPrimaryContainer = Color(0xFF4A1804),
    secondary = Color(0xFF0E8F80),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDEFE9),
    onSecondaryContainer = Color(0xFF06332E),
    tertiary = Color(0xFF9A6B00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFEBC0),
    onTertiaryContainer = Color(0xFF332400),
    background = WidjetPaper,
    onBackground = WidjetInk,
    surface = WidjetPaper,
    onSurface = WidjetInk,
    surfaceVariant = Color(0xFFEDE6D8),
    onSurfaceVariant = Color(0xFF5F5878),
    outline = Color(0xFF8B83A3),
    outlineVariant = Color(0xFFDCD2C1),
    surfaceBright = Color(0xFFFFFDF8),
    surfaceDim = Color(0xFFE6DDCC),
    surfaceContainerLowest = Color(0xFFFFFDF8),
    surfaceContainerLow = Color(0xFFFDF9F0),
    surfaceContainer = Color(0xFFF3EDE1),
    surfaceContainerHigh = Color(0xFFEDE6D8),
    surfaceContainerHighest = Color(0xFFE5DDCD),
    inverseSurface = WidjetInk,
    inverseOnSurface = WidjetPaper,
)

fun widjetDarkScheme(): ColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A5C),
    onPrimary = Color(0xFF3A1204),
    primaryContainer = Color(0xFF5A2A16),
    onPrimaryContainer = Color(0xFFFFD9C7),
    secondary = Color(0xFF5FD6C8),
    onSecondary = Color(0xFF003730),
    secondaryContainer = Color(0xFF0F4E48),
    onSecondaryContainer = Color(0xFFB8F2EA),
    tertiary = Color(0xFFFFD166),
    onTertiary = Color(0xFF332400),
    tertiaryContainer = Color(0xFF4C3A07),
    onTertiaryContainer = Color(0xFFFFEBC0),
    background = Color(0xFF15132B),
    onBackground = WidjetPaper,
    surface = Color(0xFF15132B),
    onSurface = WidjetPaper,
    surfaceVariant = Color(0xFF232045),
    onSurfaceVariant = Color(0xFFC2BBDC),
    outline = Color(0xFF716A98),
    outlineVariant = Color(0xFF39335F),
    surfaceBright = Color(0xFF302A58),
    surfaceDim = Color(0xFF0F0D21),
    surfaceContainerLowest = Color(0xFF100E23),
    surfaceContainerLow = Color(0xFF1B1836),
    surfaceContainer = Color(0xFF211D40),
    surfaceContainerHigh = Color(0xFF28234B),
    surfaceContainerHighest = Color(0xFF302A58),
    inverseSurface = WidjetPaper,
    inverseOnSurface = WidjetInk,
)
