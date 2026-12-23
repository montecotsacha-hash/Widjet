package com.widjet.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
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

/** Barre de navigation flottante : pilule surélevée, onglet actif en pastille et icônes animées au toucher. */
@Composable
fun WidjetNavBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(36.dp),
        color = colors.surfaceContainerHigh.copy(alpha = 0.97f),
        contentColor = colors.onSurface,
        tonalElevation = 2.dp,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier
                .padding(6.dp)
                .animateContentSize(spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                FloatingNavItem(
                    item = item,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                )
            }
        }
    }
}

@Composable
private fun FloatingNavItem(item: NavItem, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // L'icône se comprime et penche légèrement sous le doigt, puis rebondit quand l'onglet s'active.
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.82f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium),
        label = "navPress",
    )
    val tilt by animateFloatAsState(
        targetValue = if (pressed) -12f else 0f,
        animationSpec = spring(dampingRatio = 0.35f, stiffness = Spring.StiffnessMedium),
        label = "navTilt",
    )
    val bounce = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        if (selected) {
            bounce.snapTo(0.72f)
            bounce.animateTo(1f, spring(dampingRatio = 0.3f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    val background by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else Color.Transparent,
        animationSpec = tween(260),
        label = "navBg",
    )
    val foreground by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        animationSpec = tween(220),
        label = "navFg",
    )
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = colors.primary),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = if (selected) 20.dp else 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.graphicsLayer {
                    scaleX = pressScale * bounce.value
                    scaleY = pressScale * bounce.value
                    rotationZ = tilt
                },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = foreground,
                    modifier = Modifier.size(24.dp),
                )
            }
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(tween(200, delayMillis = 40)) + expandHorizontally(tween(260), expandFrom = Alignment.Start),
                exit = fadeOut(tween(120)) + shrinkHorizontally(tween(160), shrinkTowards = Alignment.Start),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = foreground,
                        maxLines = 1,
                    )
                }
            }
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
