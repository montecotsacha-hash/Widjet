package com.widjet.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.widjet.app.ui.theme.Barlow
import com.widjet.app.ui.theme.WidjetCobalt

data class NavItem(val label: String, val icon: ImageVector)

/**
 * Marque Widjet : un carré cobalt et un W géométrique tracé au trait, comme une lettre de presse.
 */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    background: Color = WidjetCobalt,
    letter: Color = Color.White,
) {
    Canvas(modifier) {
        drawRect(color = background)
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.20f, h * 0.34f)
            lineTo(w * 0.33f, h * 0.68f)
            lineTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.67f, h * 0.68f)
            lineTo(w * 0.80f, h * 0.34f)
        }
        drawPath(
            path = path,
            color = letter,
            style = Stroke(
                width = w * 0.105f,
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter,
            ),
        )
    }
}

/** Signature Widjet : la marque suivie du nom, en grotesque serré. */
@Composable
fun Wordmark(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
    markSize: Int = 22,
    fontSize: Int = 21,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BrandMark(modifier = Modifier.size(markSize.dp))
        Spacer(Modifier.width(9.dp))
        Text(
            text = "Widjet",
            fontFamily = Barlow,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize.sp,
            letterSpacing = (-0.4).sp,
            color = color,
        )
    }
}

@Composable
fun Hairline(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outlineVariant,
) {
    Box(modifier = modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
fun Eyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text.uppercase(Locale.FRENCH),
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = modifier,
        maxLines = 1,
    )
}

/** En-tête d'onglet : repère mono, grand titre serif, sous-titre. */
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
                    .size(5.dp)
                    .background(colors.primary),
            )
            Spacer(Modifier.width(7.dp))
            Eyebrow(eyebrow)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.displayMedium,
            color = colors.onSurface,
            maxLines = 1,
            softWrap = false,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** Barre de navigation posée au bas de l'écran : deux onglets numérotés, filet supérieur, trait cobalt actif. */
@Composable
fun WidjetNavBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.background,
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Hairline()
            Row(modifier = Modifier.fillMaxWidth().height(62.dp)) {
                items.forEachIndexed { index, item ->
                    val selected = index == selectedIndex
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) colors.primary else colors.onSurfaceVariant,
                        animationSpec = tween(180),
                        label = "navContent",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(62.dp)
                            .clickable { onSelect(index) }
                            .padding(horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "0${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor.copy(alpha = 0.72f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    letterSpacing = 0.sp,
                                ),
                                color = contentColor,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(2.dp)
                                .background(if (selected) colors.primary else Color.Transparent),
                        )
                    }
                }
            }
        }
    }
}
