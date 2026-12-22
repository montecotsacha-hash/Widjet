package com.widjet.app.ui.components

import android.animation.ValueAnimator
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.widjet.app.data.weather.WeatherCondition
import com.widjet.app.data.weather.conditionFor
import kotlin.math.cos
import kotlin.math.sin

private val SunColor = Color(0xFFFFD166)
private val CloudWhite = Color.White
private val CloudDim = Color(0xFFD7E3FF)
private val RainBlue = Color(0xFFB5E2FF)
private val BoltYellow = Color(0xFFFFE27A)
private val MoonColor = Color(0xFFEEF3FF)
private val StarColor = Color(0xFFFFF3C4)

private val CloudPath = Path().apply {
    moveTo(22f, 44f)
    cubicTo(16.5f, 44f, 12f, 39.5f, 12f, 34f)
    cubicTo(12f, 29f, 15.5f, 24.9f, 20.3f, 24.1f)
    cubicTo(22.2f, 18.6f, 27.5f, 15f, 33.5f, 15f)
    cubicTo(41.3f, 15f, 47.5f, 21.2f, 47.5f, 29f)
    cubicTo(51.1f, 29.7f, 54f, 32.9f, 54f, 36.8f)
    cubicTo(54f, 40.8f, 50.7f, 44f, 46.7f, 44f)
    close()
}

private val MoonPath = Path().apply {
    moveTo(47.04f, 35.44f)
    arcTo(Rect(16f, 14f, 48f, 46f), 19.9f, 248.2f, false)
    arcTo(Rect(29f, 8f, 57f, 36f), -145.3f, -141.7f, false)
    close()
}

private val BoltPath = Path().apply {
    moveTo(33f, 42f)
    lineTo(25f, 54f)
    lineTo(31f, 54f)
    lineTo(28f, 63f)
    lineTo(41f, 48f)
    lineTo(35f, 48f)
    lineTo(39f, 42f)
    close()
}

private val Stars = listOf(
    Triple(14f, 14f, 1.8f),
    Triple(50f, 12f, 2.2f),
    Triple(55f, 27f, 1.6f),
    Triple(17f, 52f, 1.6f),
    Triple(46f, 56f, 1.4f),
)

/**
 * Illustration météo dessinée en Compose : soleil qui tourne, nuages qui dérivent,
 * pluie, neige, éclairs et étoiles scintillantes.
 *
 * Si les animations sont désactivées dans les réglages Android (mode économie ou accessibilité),
 * une version statique est dessinée : aucun rendu n'est demandé en continu.
 */
@Composable
fun AnimatedWeatherArt(
    code: Int,
    isDay: Boolean,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = remember { runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true) }
    if (animationsEnabled) {
        LiveWeatherArt(code = code, isDay = isDay, modifier = modifier)
    } else {
        StaticWeatherArt(code = code, isDay = isDay, modifier = modifier)
    }
}

@Composable
private fun LiveWeatherArt(code: Int, isDay: Boolean, modifier: Modifier) {
    val condition = conditionFor(code)
    val night = !isDay && (condition == WeatherCondition.CLEAR || condition == WeatherCondition.PARTLY_CLOUDY)

    val transition = rememberInfiniteTransition(label = "weather")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "rotation",
    )
    val drift by transition.animateFloat(
        initialValue = -1.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift",
    )
    val fall by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "fall",
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "twinkle",
    )

    WeatherCanvas(
        modifier = modifier,
        condition = condition,
        night = night,
        rotation = rotation,
        drift = drift,
        fall = fall,
        twinkle = twinkle,
    )
}

@Composable
private fun StaticWeatherArt(code: Int, isDay: Boolean, modifier: Modifier) {
    val condition = conditionFor(code)
    val night = !isDay && (condition == WeatherCondition.CLEAR || condition == WeatherCondition.PARTLY_CLOUDY)
    WeatherCanvas(
        modifier = modifier,
        condition = condition,
        night = night,
        rotation = 18f,
        drift = 0f,
        fall = 0.35f,
        twinkle = 1f,
    )
}

@Composable
private fun WeatherCanvas(
    modifier: Modifier,
    condition: WeatherCondition,
    night: Boolean,
    rotation: Float,
    drift: Float,
    fall: Float,
    twinkle: Float,
) {
    Canvas(modifier = modifier) {
        val unit = size.minDimension / 64f
        withTransform({ scale(unit, unit, pivot = Offset.Zero) }) {
            drawWeatherScene(
                condition = condition,
                night = night,
                rotation = rotation,
                drift = drift,
                fall = fall,
                twinkle = twinkle,
            )
        }
    }
}

private fun DrawScope.drawWeatherScene(
    condition: WeatherCondition,
    night: Boolean,
    rotation: Float,
    drift: Float,
    fall: Float,
    twinkle: Float,
) {
    if (night) {
        Stars.forEachIndexed { index, (x, y, radius) ->
            val alpha = if (index % 2 == 0) twinkle else 1f - (twinkle - 0.35f) * 0.6f
            drawCircle(color = StarColor.copy(alpha = alpha), radius = radius, center = Offset(x, y))
        }
        drawPath(MoonPath, MoonColor)
        if (condition == WeatherCondition.PARTLY_CLOUDY) {
            withTransform({ translate(6f + drift * 0.7f, 10f) }) {
                drawPath(CloudPath, CloudWhite.copy(alpha = 0.97f))
            }
        }
        return
    }

    when (condition) {
        WeatherCondition.CLEAR -> drawSun(rotation, Offset(32f, 32f), 10f)
        WeatherCondition.PARTLY_CLOUDY -> {
            drawSun(rotation, Offset(25f, 23f), 9f)
            withTransform({ translate(4f + drift * 0.8f, 8f) }) {
                drawPath(CloudPath, CloudWhite)
            }
        }
        WeatherCondition.CLOUDY -> {
            withTransform({ translate(5f - drift * 0.8f, -7f) }) {
                drawPath(CloudPath, CloudWhite.copy(alpha = 0.55f))
            }
            withTransform({ translate(drift * 0.5f, 3f) }) {
                drawPath(CloudPath, CloudWhite)
            }
        }
        WeatherCondition.RAIN -> {
            withTransform({ translate(drift * 0.5f, -3f) }) {
                drawPath(CloudPath, CloudWhite)
            }
            for (i in 0..2) {
                val progress = (fall + i * 0.29f) % 1f
                val x = 22f + i * 10f
                val y = 43f + progress * 11f
                drawLine(
                    color = RainBlue.copy(alpha = 1f - progress * 0.35f),
                    start = Offset(x, y),
                    end = Offset(x - 2.2f, y + 5f),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }
        }
        WeatherCondition.SNOW -> {
            withTransform({ translate(drift * 0.4f, -3f) }) {
                drawPath(CloudPath, CloudWhite)
            }
            for (i in 0..2) {
                val progress = (fall + i * 0.33f) % 1f
                drawCircle(
                    color = CloudWhite.copy(alpha = 1f - progress * 0.35f),
                    radius = 2.2f,
                    center = Offset(22f + i * 10f, 46f + progress * 7f),
                )
            }
        }
        WeatherCondition.STORM -> {
            withTransform({ translate(drift * 0.4f, -3f) }) {
                drawPath(CloudPath, CloudDim)
            }
            drawLine(RainBlue, Offset(18f, 43f), Offset(16f, 49f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawLine(RainBlue, Offset(47f, 43f), Offset(45f, 49f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            drawPath(BoltPath, BoltYellow.copy(alpha = 0.65f + 0.35f * twinkle))
        }
        WeatherCondition.FOG -> {
            withTransform({ translate(drift * 0.3f, -5f) }) {
                drawPath(CloudPath, CloudWhite.copy(alpha = 0.94f))
            }
            val lines = listOf(14f to 50f, 18f to 46f, 11f to 49f)
            lines.forEachIndexed { index, (startX, endX) ->
                val y = 45f + index * 7f
                drawLine(
                    color = CloudDim.copy(alpha = 0.95f),
                    start = Offset(startX + drift, y),
                    end = Offset(endX + drift, y),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

private fun DrawScope.drawSun(rotation: Float, center: Offset, radius: Float) {
    rotate(degrees = rotation, pivot = center) {
        for (i in 0 until 8) {
            val angle = Math.toRadians((i * 45).toDouble())
            val direction = Offset(cos(angle).toFloat(), sin(angle).toFloat())
            drawLine(
                color = SunColor,
                start = center + direction * (radius + 3.5f),
                end = center + direction * (radius + 8.5f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round,
            )
        }
    }
    drawCircle(color = SunColor, radius = radius, center = center)
}
