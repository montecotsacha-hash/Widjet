package com.widjet.app.widgets.catalog

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.widjet.app.core.model.WidgetStyle
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Dessine les cadrans bitmap des widgets d'horloge : analogiques, montres et ambiances. */
object ClockFaceRenderer {

    fun render(context: Context, style: WidgetStyle, template: String, face: String, sizePx: Int, mini: Boolean = false): Bitmap {
        val size = sizePx.coerceIn(140, 900)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cal = Calendar.getInstance()
        when {
            template == "widget_clock_watch" -> drawWatch(canvas, size, style, face, mini, cal)
            template == "widget_clock_analog_min" -> drawAnalog(canvas, size, style, mini = true, cal = cal)
            else -> drawAnalog(canvas, size, style, mini = false, cal = cal)
        }
        return bitmap
    }

    private fun blend(a: Int, b: Int, t: Float): Int = Color.rgb(
        (Color.red(a) * (1 - t) + Color.red(b) * t).toInt(),
        (Color.green(a) * (1 - t) + Color.green(b) * t).toInt(),
        (Color.blue(a) * (1 - t) + Color.blue(b) * t).toInt(),
    )

    private fun paint(color: Int, strokeWidth: Float = 0f, fill: Boolean = true): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        setStyle(if (fill) Paint.Style.FILL else Paint.Style.STROKE)
        if (!fill) {
            this.strokeWidth = strokeWidth
            strokeCap = Paint.Cap.ROUND
        }
    }

    private fun drawAnalog(canvas: Canvas, size: Int, style: WidgetStyle, mini: Boolean, cal: Calendar) {
        val cx = size / 2f
        val cy = size / 2f
        val r = size * 0.47f
        val faceColor = blend(style.bg, style.fg, if (isDark(style.bg)) 0.10f else 0.09f)
        val fg = style.fg
        val accent = style.accent
        canvas.drawCircle(cx, cy, r, paint(faceColor))
        canvas.drawCircle(cx, cy, r, paint(blend(faceColor, fg, 0.25f), size * 0.022f, false))
        // graduations
        val count = if (mini) 12 else 60
        for (i in 0 until count) {
            val angle = Math.toRadians((i * 360.0 / count) - 90.0)
            val major = if (count == 60) i % 5 == 0 else true
            val third = if (count == 60) (i / 5) % 3 == 0 else ((i % 3) == 0)
            val r1 = r * if (major) (if (third) 0.80f else 0.85f) else 0.90f
            val r2 = r * 0.94f
            val col = if (major) fg else blend(fg, faceColor, 0.55f)
            val w = if (major) size * (if (third) 0.030f else 0.016f) else size * 0.008f
            canvas.drawLine((cx + cos(angle) * r1).toFloat(), (cy + sin(angle) * r1).toFloat(), (cx + cos(angle) * r2).toFloat(), (cy + sin(angle) * r2).toFloat(), paint(col, w, false))
        }
        if (!mini) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fg
                textSize = r * 0.25f
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            listOf(0 to "12", 3 to "3", 6 to "6", 9 to "9").forEach { (k, label) ->
                val a = Math.toRadians(k * 30.0 - 90.0)
                val x = (cx + cos(a) * r * 0.64).toFloat()
                val y = (cy + sin(a) * r * 0.64 + tp.textSize * 0.36f).toFloat()
                canvas.drawText(label, x, y, tp)
            }
        }
        drawHands(canvas, cx, cy, r, cal, fg, accent, size, lw = if (mini) 0.86f else 1f)
    }

    private fun drawHands(canvas: Canvas, cx: Float, cy: Float, r: Float, cal: Calendar, fg: Int, accent: Int, size: Int, lw: Float, withHands: Boolean = true) {
        val hour = cal.get(Calendar.HOUR).toFloat()
        val minute = cal.get(Calendar.MINUTE).toFloat()
        val second = cal.get(Calendar.SECOND).toFloat()
        val hourAngle = (hour + minute / 60f) * 30f
        val minAngle = (minute + second / 60f) * 6f
        val secAngle = second * 6f
        if (withHands) {
            hand(canvas, cx, cy, hourAngle, r * 0.48f, fg, size * 0.055f * lw, r * 0.12f)
            hand(canvas, cx, cy, minAngle, r * 0.72f, fg, size * 0.036f * lw, r * 0.14f)
            hand(canvas, cx, cy, secAngle, r * 0.82f, accent, size * 0.014f, r * 0.20f)
            canvas.drawCircle(cx, cy, r * 0.075f, paint(accent))
            canvas.drawCircle(cx, cy, r * 0.04f, paint(fg))
        }
    }

    private fun hand(canvas: Canvas, cx: Float, cy: Float, angleDeg: Float, length: Float, color: Int, width: Float, tail: Float) {
        val a = Math.toRadians(angleDeg - 90.0)
        val dx = cos(a).toFloat()
        val dy = sin(a).toFloat()
        canvas.drawLine(cx - dx * tail, cy - dy * tail, cx + dx * length, cy + dy * length, paint(color, width.coerceAtLeast(2f), false))
    }

    private fun isDark(color: Int): Boolean = (Color.red(color) * 0.299 + Color.green(color) * 0.587 + Color.blue(color) * 0.114) < 128

    private fun drawWatch(canvas: Canvas, size: Int, style: WidgetStyle, face: String, mini: Boolean, cal: Calendar) {
        val cx = size / 2f
        val cy = size / 2f
        val r = if (mini) size * 0.40f else size * 0.341f
        if (face == "sport" && !mini) {
            val strap = blend(style.fg, style.bg, 0.55f)
            canvas.drawRoundRect(RectF(cx - r * 0.72f, 0f, cx + r * 0.72f, size.toFloat()), r * 0.25f, r * 0.25f, paint(strap))
            canvas.drawRect(cx - r * 0.72f, size * 0.02f, cx + r * 0.72f, size * 0.19f, paint(style.accent))
            canvas.drawRect(cx - r * 0.72f, size * 0.81f, cx + r * 0.72f, size * 0.98f, paint(style.accent))
            val dark = 0xFF3A1710.toInt()
            canvas.drawCircle(cx, cy, r, paint(dark))
            val colors = intArrayOf(0xFFFF8A50.toInt(), 0xFF99F6E4.toInt(), 0xFFFDE68A.toInt())
            val progress = floatArrayOf(0.78f, 0.62f, 0.45f)
            for (i in 0..2) {
                val rr = r * (0.86f - i * 0.16f)
                val rect = RectF(cx - rr, cy - rr, cx + rr, cy + rr)
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors[i]; setStyle(Paint.Style.STROKE); strokeWidth = r * 0.085f; strokeCap = Paint.Cap.ROUND }
                canvas.drawArc(rect, -90f, 360f * progress[i], false, p)
            }
            val time = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = r * 0.36f; typeface = Typeface.create("sans-serif", Typeface.BOLD); textAlign = Paint.Align.CENTER }
            canvas.drawText(String.format("%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE)), cx, cy + time.textSize * 0.3f, time)
            return
        }
        if (!mini) {
            val strap = blend(if (isDark(style.bg)) style.fg else style.fg, style.bg, if (isDark(style.bg)) 0.28f else 0.72f)
            canvas.drawRoundRect(RectF(cx - r * 0.72f, 0f, cx + r * 0.72f, size.toFloat()), r * 0.25f, r * 0.25f, paint(strap))
            canvas.drawRoundRect(RectF(cx - r * 0.72f, size * 0.015f, cx + r * 0.72f, size * 0.20f), r * 0.2f, r * 0.2f, paint(style.accent))
            canvas.drawRoundRect(RectF(cx - r * 0.72f, size * 0.80f, cx + r * 0.72f, size * 0.985f), r * 0.2f, r * 0.2f, paint(style.accent))
        }
        val faceColor: Int
        val fg: Int
        val accent: Int
        when (face) {
            "light" -> { faceColor = 0xFFFAF7F0.toInt(); fg = 0xFF26231E.toInt(); accent = 0xFFF97316.toInt() }
            "round" -> { faceColor = blend(0xFF052E22.toInt(), 0xFF34D399.toInt(), 0.14f); fg = 0xFFE7FFF4.toInt(); accent = 0xFF34D399.toInt() }
            "minimal" -> { faceColor = blend(style.bg, style.fg, 0.12f); fg = style.fg; accent = style.accent }
            "classic" -> { faceColor = blend(style.bg, Color.WHITE, 0.10f); fg = style.fg; accent = style.accent }
            else -> { faceColor = blend(style.bg, style.fg, 0.09f); fg = style.fg; accent = style.accent }
        }
        canvas.drawCircle(cx, cy, r, paint(faceColor))
        if (face != "minimal" || mini) {
            canvas.drawCircle(cx, cy, r, paint(blend(faceColor, fg, 0.25f), size * 0.014f, false))
        }
        val n = if (face == "minimal") 12 else 60
        for (i in 0 until n) {
            val angle = Math.toRadians((i * 360.0 / n) - 90.0)
            val major = if (n == 60) i % 5 == 0 else true
            val third = if (n == 60) (i / 5) % 3 == 0 else ((i % 3) == 0)
            if (face == "minimal" && !third) continue
            val r1 = r * if (major) (if (third) 0.80f else 0.85f) else 0.90f
            val r2 = r * 0.94f
            val w = if (major) size * (if (third) 0.022f else 0.012f) else size * 0.007f
            val col = if (major) fg else blend(fg, faceColor, 0.55f)
            canvas.drawLine((cx + cos(angle) * r1).toFloat(), (cy + sin(angle) * r1).toFloat(), (cx + cos(angle) * r2).toFloat(), (cy + sin(angle) * r2).toFloat(), paint(col, w, false))
        }
        if (face != "minimal" && !mini) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fg; textSize = r * 0.25f; typeface = Typeface.create("sans-serif", Typeface.BOLD); textAlign = Paint.Align.CENTER
            }
            listOf(0 to "12", 3 to "3", 6 to "6", 9 to "9").forEach { (k, label) ->
                val a = Math.toRadians(k * 30.0 - 90.0)
                canvas.drawText(label, (cx + cos(a) * r * 0.64).toFloat(), (cy + sin(a) * r * 0.64 + tp.textSize * 0.36f).toFloat(), tp)
            }
        }
        drawHands(canvas, cx, cy, r, cal, fg, accent, size, lw = if (face == "minimal") 0.8f else 0.9f, withHands = true)
    }
}
