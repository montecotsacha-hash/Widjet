package com.widjet.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.widjet.app.core.model.Palette

private fun lightScheme(
    primary: Long,
    primaryContainer: Long,
    onPrimaryContainer: Long,
    secondary: Long,
    tertiary: Long,
    tertiaryContainer: Long,
    onTertiaryContainer: Long,
    background: Long,
    surfaceHigh: Long,
    surfaceHighest: Long,
    onSurfaceVariant: Long,
    outline: Long,
): ColorScheme = lightColorScheme(
    primary = Color(primary),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(primaryContainer),
    onPrimaryContainer = Color(onPrimaryContainer),
    secondary = Color(secondary),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(primaryContainer),
    onSecondaryContainer = Color(onPrimaryContainer),
    tertiary = Color(tertiary),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(tertiaryContainer),
    onTertiaryContainer = Color(onTertiaryContainer),
    background = Color(background),
    onBackground = Color(0xFF12141A),
    surface = Color(background),
    onSurface = Color(0xFF12141A),
    surfaceVariant = Color(surfaceHigh),
    onSurfaceVariant = Color(onSurfaceVariant),
    outline = Color(outline),
    outlineVariant = Color(surfaceHighest),
    surfaceBright = Color(background),
    surfaceDim = Color(surfaceHigh),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(background),
    surfaceContainer = Color(surfaceHigh),
    surfaceContainerHigh = Color(surfaceHigh),
    surfaceContainerHighest = Color(surfaceHighest),
    inverseSurface = Color(0xFF2E3138),
    inverseOnSurface = Color(0xFFF0F1F7),
)

private fun darkScheme(
    primary: Long,
    onPrimary: Long,
    primaryContainer: Long,
    onPrimaryContainer: Long,
    secondary: Long,
    tertiary: Long,
    tertiaryContainer: Long,
    onTertiaryContainer: Long,
    background: Long,
    surfaceHigh: Long,
    surfaceHighest: Long,
    onSurfaceVariant: Long,
    outline: Long,
): ColorScheme = darkColorScheme(
    primary = Color(primary),
    onPrimary = Color(onPrimary),
    primaryContainer = Color(primaryContainer),
    onPrimaryContainer = Color(onPrimaryContainer),
    secondary = Color(secondary),
    onSecondary = Color(onPrimary),
    secondaryContainer = Color(primaryContainer),
    onSecondaryContainer = Color(onPrimaryContainer),
    tertiary = Color(tertiary),
    onTertiary = Color(onPrimary),
    tertiaryContainer = Color(tertiaryContainer),
    onTertiaryContainer = Color(onTertiaryContainer),
    background = Color(background),
    onBackground = Color(0xFFE6E9F2),
    surface = Color(background),
    onSurface = Color(0xFFE6E9F2),
    surfaceVariant = Color(surfaceHigh),
    onSurfaceVariant = Color(onSurfaceVariant),
    outline = Color(outline),
    outlineVariant = Color(surfaceHighest),
    surfaceBright = Color(surfaceHighest),
    surfaceDim = Color(background),
    surfaceContainerLowest = Color(background),
    surfaceContainerLow = Color(background),
    surfaceContainer = Color(surfaceHigh),
    surfaceContainerHigh = Color(surfaceHigh),
    surfaceContainerHighest = Color(surfaceHighest),
    inverseSurface = Color(0xFFE6E9F2),
    inverseOnSurface = Color(0xFF2A2E36),
)

fun Palette.lightScheme(): ColorScheme = when (this) {
    Palette.OCEAN -> lightScheme(
        primary = 0xFF1F5EFF, primaryContainer = 0xFFDCE6FF, onPrimaryContainer = 0xFF00164D,
        secondary = 0xFF525E7A, tertiary = 0xFF0E8F8A, tertiaryContainer = 0xFFB8F2EE, onTertiaryContainer = 0xFF00201E,
        background = 0xFFF8F9FF, surfaceHigh = 0xFFEEF1FA, surfaceHighest = 0xFFE5E9F5,
        onSurfaceVariant = 0xFF48506A, outline = 0xFF7A839C,
    )
    Palette.FOREST -> lightScheme(
        primary = 0xFF1E8E5A, primaryContainer = 0xFFC6F2D9, onPrimaryContainer = 0xFF003920,
        secondary = 0xFF4F6B5B, tertiary = 0xFF2F7D8C, tertiaryContainer = 0xFFB9EAF4, onTertiaryContainer = 0xFF001F26,
        background = 0xFFF6FBF7, surfaceHigh = 0xFFEAF3EC, surfaceHighest = 0xFFE0ECE3,
        onSurfaceVariant = 0xFF3F4A42, outline = 0xFF6F7A72,
    )
    Palette.SUNSET -> lightScheme(
        primary = 0xFFD9531E, primaryContainer = 0xFFFFDCCF, onPrimaryContainer = 0xFF3B0900,
        secondary = 0xFF76574B, tertiary = 0xFF9C4C7C, tertiaryContainer = 0xFFFFD7EA, onTertiaryContainer = 0xFF3D0027,
        background = 0xFFFFF8F5, surfaceHigh = 0xFFFBEDE7, surfaceHighest = 0xFFF5E3DC,
        onSurfaceVariant = 0xFF55433C, outline = 0xFF88736A,
    )
    Palette.BERRY -> lightScheme(
        primary = 0xFFB02F7A, primaryContainer = 0xFFFFD9E8, onPrimaryContainer = 0xFF3D0024,
        secondary = 0xFF72566A, tertiary = 0xFF7B5AA6, tertiaryContainer = 0xFFEBDCFF, onTertiaryContainer = 0xFF2B0F52,
        background = 0xFFFFF8FA, surfaceHigh = 0xFFFAEDF2, surfaceHighest = 0xFFF4E2EA,
        onSurfaceVariant = 0xFF53414A, outline = 0xFF867079,
    )
    Palette.VIOLET -> lightScheme(
        primary = 0xFF5B4BE8, primaryContainer = 0xFFE3DFFF, onPrimaryContainer = 0xFF160066,
        secondary = 0xFF625D7C, tertiary = 0xFF0F7C98, tertiaryContainer = 0xFFC4ECFA, onTertiaryContainer = 0xFF001F29,
        background = 0xFFF9F8FF, surfaceHigh = 0xFFEEEBFA, surfaceHighest = 0xFFE6E2F5,
        onSurfaceVariant = 0xFF49445F, outline = 0xFF7D7894,
    )
    Palette.GRAPHITE -> lightScheme(
        primary = 0xFF2C3440, primaryContainer = 0xFFDDE5F3, onPrimaryContainer = 0xFF131B26,
        secondary = 0xFF5C6470, tertiary = 0xFF4C6B8A, tertiaryContainer = 0xFFD2E4FF, onTertiaryContainer = 0xFF081D33,
        background = 0xFFF8F9FB, surfaceHigh = 0xFFEDEFF3, surfaceHighest = 0xFFE4E7EC,
        onSurfaceVariant = 0xFF454B55, outline = 0xFF767D88,
    )
}

fun Palette.darkScheme(): ColorScheme = when (this) {
    Palette.OCEAN -> darkScheme(
        primary = 0xFFB3C7FF, onPrimary = 0xFF002A7A, primaryContainer = 0xFF1D3F9E, onPrimaryContainer = 0xFFDCE6FF,
        secondary = 0xFFBAC5E2, tertiary = 0xFF7AD6D1, tertiaryContainer = 0xFF00504D, onTertiaryContainer = 0xFFB8F2EE,
        background = 0xFF0D111C, surfaceHigh = 0xFF181D2C, surfaceHighest = 0xFF222839,
        onSurfaceVariant = 0xFFC3CAE0, outline = 0xFF8D95AE,
    )
    Palette.FOREST -> darkScheme(
        primary = 0xFF7EDBA8, onPrimary = 0xFF003921, primaryContainer = 0xFF005232, onPrimaryContainer = 0xFFC6F2D9,
        secondary = 0xFFB4CCBC, tertiary = 0xFF8AD0DF, tertiaryContainer = 0xFF004E5B, onTertiaryContainer = 0xFFB9EAF4,
        background = 0xFF0D1510, surfaceHigh = 0xFF16221B, surfaceHighest = 0xFF1F2E25,
        onSurfaceVariant = 0xFFBDC9C0, outline = 0xFF87938A,
    )
    Palette.SUNSET -> darkScheme(
        primary = 0xFFFFB59C, onPrimary = 0xFF5B1A00, primaryContainer = 0xFF7E2F0B, onPrimaryContainer = 0xFFFFDCCF,
        secondary = 0xFFE6BEB0, tertiary = 0xFFFFAFD5, tertiaryContainer = 0xFF7C2A5B, onTertiaryContainer = 0xFFFFD7EA,
        background = 0xFF1B110D, surfaceHigh = 0xFF271A15, surfaceHighest = 0xFF33241E,
        onSurfaceVariant = 0xFFDCC1B7, outline = 0xFFA48B82,
    )
    Palette.BERRY -> darkScheme(
        primary = 0xFFFFAFD4, onPrimary = 0xFF65003D, primaryContainer = 0xFF8C1460, onPrimaryContainer = 0xFFFFD9E8,
        secondary = 0xFFE1BDD0, tertiary = 0xFFD4BBFF, tertiaryContainer = 0xFF48257A, onTertiaryContainer = 0xFFEBDCFF,
        background = 0xFF1B1015, surfaceHigh = 0xFF271A20, surfaceHighest = 0xFF33242B,
        onSurfaceVariant = 0xFFDCC0CA, outline = 0xFFA48993,
    )
    Palette.VIOLET -> darkScheme(
        primary = 0xFFC6BFFF, onPrimary = 0xFF2A00A2, primaryContainer = 0xFF3D27C7, onPrimaryContainer = 0xFFE3DFFF,
        secondary = 0xFFCBC3E6, tertiary = 0xFF8AD2EC, tertiaryContainer = 0xFF004D63, onTertiaryContainer = 0xFFC4ECFA,
        background = 0xFF100E1C, surfaceHigh = 0xFF1B182B, surfaceHighest = 0xFF252138,
        onSurfaceVariant = 0xFFCBC4E3, outline = 0xFF958EB1,
    )
    Palette.GRAPHITE -> darkScheme(
        primary = 0xFFBEC7D6, onPrimary = 0xFF28313D, primaryContainer = 0xFF3A4452, onPrimaryContainer = 0xFFDDE5F3,
        secondary = 0xFFC1C8D4, tertiary = 0xFFA8C8EA, tertiaryContainer = 0xFF264A68, onTertiaryContainer = 0xFFD2E4FF,
        background = 0xFF0F1216, surfaceHigh = 0xFF191D23, surfaceHighest = 0xFF232830,
        onSurfaceVariant = 0xFFC4CAD5, outline = 0xFF8D949F,
    )
}
