package com.widjet.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Fait apparaître un élément en fondu et en léger glissement, avec un petit décalage par index. */
@Composable
fun Reveal(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (index > 0) delay(index * 65L)
        shown = true
    }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(360),
        label = "revealAlpha",
    )
    val offset by animateDpAsState(
        targetValue = if (shown) 0.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 220f),
        label = "revealOffset",
    )
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offset.toPx()
        },
    ) {
        content()
    }
}
