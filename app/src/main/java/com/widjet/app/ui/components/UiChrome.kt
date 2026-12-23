package com.widjet.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NavItem(val label: String, val icon: ImageVector)

/** Marque Kadrel : quatre formes arrondies sur un conteneur Material You. */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    background: Color = MaterialTheme.colorScheme.primary,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(color = background, cornerRadius = CornerRadius(w * 0.28f, w * 0.28f))
        val pad = w * 0.20f
        val gap = w * 0.07f
        val cell = (w - pad * 2 - gap) / 2f
        // carré arrondi blanc (haut gauche)
        drawRoundRect(color = Color.White, topLeft = Offset(pad, pad), size = Size(cell, cell), cornerRadius = CornerRadius(cell * 0.32f, cell * 0.32f))
        // cercle lavande (haut droite)
        drawCircle(color = Color(0xFFC7D2FE), radius = cell * 0.5f, center = Offset(pad + cell + gap + cell * 0.5f, pad + cell * 0.5f))
        // pilule menthe (bas gauche)
        drawRoundRect(color = Color(0xFF99F6E4), topLeft = Offset(pad, pad + cell + gap + cell * 0.16f), size = Size(cell, cell * 0.68f), cornerRadius = CornerRadius(cell * 0.34f, cell * 0.34f))
        // carré arrondi ambre (bas droite)
        drawRoundRect(color = Color(0xFFFDE68A), topLeft = Offset(pad + cell + gap, pad + cell + gap), size = Size(cell, cell), cornerRadius = CornerRadius(cell * 0.32f, cell * 0.32f))
    }
}

@Composable
fun Wordmark(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    markSize: Int = 30,
    fontSize: Int = 23,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BrandMark(modifier = Modifier.size(markSize.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = "Kadrel",
            fontWeight = FontWeight.Bold,
            fontSize = fontSize.sp,
            letterSpacing = (-0.3).sp,
            color = color,
        )
    }
}

/** Barre de navigation Material You : indicateur en pilule et icônes pleines. */
@Composable
fun WidjetNavBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
    ) {
        val colors = MaterialTheme.colorScheme
        items.forEachIndexed { index, item ->
            val selected = index == selectedIndex
            NavigationBarItem(
                selected = selected,
                onClick = { onSelect(index) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.onSecondaryContainer,
                    selectedTextColor = colors.onSurface,
                    indicatorColor = colors.secondaryContainer,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}
