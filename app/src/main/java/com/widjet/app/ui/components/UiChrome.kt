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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.min

data class NavItem(val label: String, val icon: ImageVector)

/** Police de points 5 × 7 pour la marque : rien que des points, comme un afficheur. */
private val dotGlyphs: Map<Char, List<String>> = mapOf(
    'W' to listOf("#...#", "#...#", "#...#", "#.#.#", "#.#.#", "#.#.#", ".#.#."),
    'I' to listOf("#####", "..#..", "..#..", "..#..", "..#..", "..#..", "#####"),
    'D' to listOf("####.", "#...#", "#...#", "#...#", "#...#", "#...#", "####."),
    'J' to listOf("..###", "...#.", "...#.", "...#.", "...#.", "#..#.", ".##.."),
    'E' to listOf("#####", "#....", "#....", "####.", "#....", "#....", "#####"),
    'T' to listOf("#####", "..#..", "..#..", "..#..", "..#..", "..#..", "..#.."),
    '0' to listOf(".###.", "#...#", "#..##", "#.#.#", "##..#", "#...#", ".###."),
    '1' to listOf("..#..", ".##..", "..#..", "..#..", "..#..", "..#..", ".###."),
    '2' to listOf(".###.", "#...#", "....#", "...#.", "..#..", ".#...", "#####"),
    '3' to listOf("####.", "....#", "....#", ".###.", "....#", "....#", "####."),
    '4' to listOf("...#.", "..##.", ".#.#.", "#..#.", "#####", "...#.", "...#."),
    '5' to listOf("#####", "#....", "####.", "....#", "....#", "#...#", ".###."),
    '6' to listOf(".###.", "#....", "#....", "####.", "#...#", "#...#", ".###."),
    '7' to listOf("#####", "....#", "...#.", "..#..", "..#..", "..#..", "..#.."),
    '8' to listOf(".###.", "#...#", "#...#", ".###.", "#...#", "#...#", ".###."),
    '9' to listOf(".###.", "#...#", "#...#", ".####", "....#", "....#", ".###."),
    '/' to listOf("....#", "....#", "...#.", "..#..", ".#...", "#....", "#...."),
    ' ' to listOf(".....", ".....", ".....", ".....", ".....", ".....", "....."),
)

/** Texte dessiné en points, pour la marque et les numéros de section. */
@Composable
fun DotMatrixText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    val chars = text.uppercase(Locale.FRENCH).filter { it in dotGlyphs }
    Canvas(modifier) {
        if (chars.isEmpty()) return@Canvas
        val cols = chars.length * 6 - 1
        val cell = min(size.width / cols, size.height / 7f)
        val radius = cell * 0.34f
        var offset = 0
        chars.forEach { ch ->
            val glyph = dotGlyphs.getValue(ch)
            glyph.forEachIndexed { row, line ->
                line.forEachIndexed { col, c ->
                    if (c == '#') {
                        drawCircle(
                            color = color,
                            radius = radius,
                            center = Offset((offset + col + 0.5f) * cell, (row + 0.5f) * cell),
                        )
                    }
                }
            }
            offset += 6
        }
    }
}

/** Marque Widjet : un W en points, avec un seul point rouge. */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    accent: Color = MaterialTheme.colorScheme.primary,
) {
    Canvas(modifier) {
        val glyph = dotGlyphs.getValue('W')
        val cell = min(size.width / 5f, size.height / 7f)
        val startX = (size.width - cell * 5f) / 2f
        val startY = (size.height - cell * 7f) / 2f
        glyph.forEachIndexed { row, line ->
            line.forEachIndexed { col, c ->
                if (c == '#') {
                    val isAccent = row == 0 && col == 4
                    drawCircle(
                        color = if (isAccent) accent else tint,
                        radius = cell * 0.36f,
                        center = Offset(startX + (col + 0.5f) * cell, startY + (row + 0.5f) * cell),
                    )
                }
            }
        }
    }
}

/** Trame de petits points, motif de fond de l'identité Widjet. */
@Composable
fun DotGrid(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
    step: Dp = 16.dp,
    dot: Dp = 1.6.dp,
) {
    Canvas(modifier) {
        val spacing = step.toPx()
        val radius = dot.toPx() / 2f
        var y = spacing / 2f
        while (y < size.height) {
            var x = spacing / 2f
            while (x < size.width) {
                drawCircle(color, radius, Offset(x, y))
                x += spacing
            }
            y += spacing
        }
    }
}

/** En-tête d'onglet : petit index rouge, titre lourd, sous-titre. */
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
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.primary),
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

/** Barre de navigation flottante : deux onglets, un indicateur rouge qui glisse. */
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
                                    fontWeight = FontWeight.Bold,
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
