package com.widjet.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.min

data class NavItem(val label: String, val icon: ImageVector)

/**
 * Marque Widjet : quatre tuiles posées en carré, dont une mandarine et une menthe.
 * Le coin bas-gauche de la marque rappelle la tuile signature des cartes.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    accent: Color = MaterialTheme.colorScheme.primary,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary,
) {
    Canvas(modifier) {
        val tile = size.minDimension * 0.44f
        val gap = size.minDimension * 0.12f
        val radius = CornerRadius(tile * 0.28f, tile * 0.28f)
        val second = tile + gap
        // Tuile haute-gauche : encre
        drawRoundRect(tint, Offset(0f, 0f), Size(tile, tile), radius)
        // Tuile haute-droite : mandarine
        drawRoundRect(accent, Offset(second, 0f), Size(tile, tile), radius)
        // Tuile basse-gauche : menthe
        drawRoundRect(secondaryColor, Offset(0f, second), Size(tile, tile), radius)
        // Tuile basse-droite : encre atténuée
        drawRoundRect(tint.copy(alpha = 0.38f), Offset(second, second), Size(tile, tile), radius)
    }
}

/** Trame de tuiles : petits carrés arrondis en quinconce, motif de fond Widjet. */
@Composable
fun TilePattern(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.055f),
    step: Dp = 22.dp,
    tile: Dp = 5.dp,
) {
    Canvas(modifier) {
        val spacing = step.toPx()
        val side = tile.toPx()
        val radius = CornerRadius(side * 0.32f, side * 0.32f)
        var row = 0
        var y = spacing * 0.25f
        while (y < size.height) {
            var x = if (row % 2 == 0) spacing * 0.25f else spacing * 0.75f
            while (x < size.width) {
                drawRoundRect(color, Offset(x, y), Size(side, side), radius)
                x += spacing
            }
            y += spacing
            row++
        }
    }
}

/** En-tête d'onglet : petit index, titre lourd, sous-titre. */
@Composable
fun TabTitle(
    eyebrow: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandMark(
                modifier = Modifier.size(14.dp),
                tint = colors.onSurface,
                accent = colors.primary,
                secondaryColor = colors.secondary,
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = eyebrow.uppercase(Locale.FRENCH),
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title.uppercase(Locale.FRENCH),
            fontSize = 34.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.9).sp,
            color = colors.onSurface,
            maxLines = 1,
            softWrap = false,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** Barre de navigation flottante : deux onglets, un indicateur qui glisse avec un ressort. */
@Composable
fun WidjetNavBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 22.dp)
            .padding(bottom = 12.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(34.dp),
        color = colors.surfaceContainerHigh,
        shadowElevation = 16.dp,
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
        ) {
            val count = items.size.coerceAtLeast(1)
            val itemWidth = maxWidth / count
            val indicatorX by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                label = "navIndicator",
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            ) {
                Box(
                    modifier = Modifier
                        .offset(x = indicatorX)
                        .width(itemWidth)
                        .height(54.dp)
                        .clip(RoundedCornerShape(29.dp))
                        .background(colors.primary),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        val selected = index == selectedIndex
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            animationSpec = tween(220),
                            label = "navContent",
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1f else 0.88f,
                            animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                            label = "navScale",
                        )
                        Row(
                            modifier = Modifier
                                .width(itemWidth)
                                .height(54.dp)
                                .clip(RoundedCornerShape(29.dp))
                                .clickable { onSelect(index) }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    },
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = item.label.uppercase(Locale.FRENCH),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}
