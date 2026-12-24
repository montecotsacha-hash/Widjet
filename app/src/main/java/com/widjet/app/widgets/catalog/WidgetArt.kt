package com.widjet.app.widgets.catalog

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.widjet.app.core.model.WidgetStyle
import java.util.Collections
import kotlin.math.cos
import kotlin.math.sin

/** Illustrations dessinées pour les widgets : rose des vents de la boussole et paysage de secours des cadres photo. */
object WidgetArt {

    private val cache = Collections.synchronizedMap(object : LinkedHashMap<String, Bitmap>(0, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean = size > 40
    })

    fun compass(style: WidgetStyle, angle: Float, fr: Boolean, sizePx: Int = 240): Bitmap {
        val size = sizePx.coerceIn(96, 420)
        val step = (Math.round(angle / 4f) * 4) % 360
        val key = "compass|${style.key}|$fr|$step|$size"
        cache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = size / 100f
        c.scale(s, s)
        val dark = style.isDarkBg()
        val face = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(style.bg, style.accent, if (dark) 0.20f else 0.14f) }
        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(style.bg, style.accent, 0.55f); this.style = Paint.Style.STROKE; strokeWidth = 2.4f }
        val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(style.bg, style.muted, 0.75f); this.style = Paint.Style.STROKE; strokeWidth = 1.8f; strokeCap = Paint.Cap.ROUND }
        c.drawCircle(50f, 50f, 48f, face)
        c.drawCircle(50f, 50f, 46f, ring)

        // Graduations : 24 traits, les quatre points cardinaux plus marqués.
        for (i in 0 until 24) {
            if (i % 6 == 0) continue
            val a = Math.toRadians((i * 15 - 90).toDouble())
            val dx = cos(a).toFloat(); val dy = sin(a).toFloat()
            c.drawLine(50f + dx * 40f, 50f + dy * 40f, 50f + dx * 44f, 50f + dy * 44f, tick)
        }

        // Lettres des points cardinaux.
        val letters = if (fr) listOf("N", "E", "S", "O") else listOf("N", "E", "S", "W")
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 11f
        }
        val positions = listOf(0f, 90f, 180f, 270f)
        positions.forEachIndexed { i, deg ->
            val a = Math.toRadians((deg - 90).toDouble())
            textPaint.color = if (i == 0) style.accent else blendColors(style.fg, style.bg, 0.25f)
            val x = 50f + cos(a).toFloat() * 34f
            val y = 50f + sin(a).toFloat() * 34f + 3.8f
            c.drawText(letters[i], x, y, textPaint)
        }

        // Aiguille : moitié nord couleur d'accent, moitié sud plus discrète.
        c.save()
        c.rotate(-angle, 50f, 50f)
        val north = Path().apply { moveTo(50f, 18f); lineTo(57f, 50f); lineTo(50f, 54f); lineTo(43f, 50f); close() }
        val south = Path().apply { moveTo(50f, 82f); lineTo(43f, 50f); lineTo(50f, 46f); lineTo(57f, 50f); close() }
        c.drawPath(south, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(style.bg, style.fg, 0.55f) })
        c.drawPath(north, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.accent })
        c.drawCircle(50f, 50f, 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.bg })
        c.drawCircle(50f, 50f, 2.2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.accent })
        c.restore()

        cache[key] = bmp
        return bmp
    }

    /** Barre de progression dessinée avec sa vraie proportion (Glance ne gère pas les largeurs fractionnaires). */
    fun progress(style: WidgetStyle, progress: Float, heightPx: Int): Bitmap {
        val w = 600
        val h = heightPx.coerceIn(8, 96)
        val p = progress.coerceIn(0f, 1f)
        val key = "bar|${style.key}|${Math.round(p * 100f)}|$h"
        cache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val rad = h / 2f
        c.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), rad, rad, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.softColor() })
        if (p > 0.01f) {
            val fw = maxOf(rad * 2f, w * p).coerceAtMost(w.toFloat())
            c.drawRoundRect(RectF(0f, 0f, fw, h.toFloat()), rad, rad, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = style.accent })
        }
        cache[key] = bmp
        return bmp
    }

    /** Paysage stylisé aux couleurs du widget, affiché quand aucune photo n'est choisie. */
    fun landscape(style: WidgetStyle, widthPx: Int = 320, heightPx: Int = 240): Bitmap {
        val w = widthPx.coerceIn(96, 720)
        val h = heightPx.coerceIn(96, 720)
        val key = "landscape|${style.key}|$w|$h"
        cache[key]?.let { if (!it.isRecycled) return it }
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val dark = style.isDarkBg()
        val top = blendColors(style.bg, style.accent, if (dark) 0.42f else 0.30f)
        val bottom = blendColors(style.bg, 0xFFFFFFFF.toInt(), if (dark) 0.16f else 0.72f)
        val sky = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = LinearGradient(0f, 0f, 0f, h.toFloat(), top, bottom, Shader.TileMode.CLAMP) }
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), sky)

        val sun = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(0xFFFFF1C2.toInt(), style.accent, 0.30f) }
        c.drawCircle(w * 0.74f, h * 0.30f, h * 0.13f, sun)
        val halo = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(0xFFFFF1C2.toInt(), style.accent, 0.15f); alpha = 70 }
        c.drawCircle(w * 0.74f, h * 0.30f, h * 0.20f, halo)

        val back = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(style.bg, style.fg, 0.32f) }
        c.drawPath(Path().apply {
            moveTo(0f, h.toFloat())
            lineTo(0f, h * 0.70f)
            lineTo(w * 0.22f, h * 0.42f)
            lineTo(w * 0.40f, h * 0.62f)
            lineTo(w * 0.60f, h * 0.36f)
            lineTo(w * 0.82f, h * 0.64f)
            lineTo(w.toFloat(), h * 0.52f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }, back)

        val front = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blendColors(style.bg, style.fg, 0.62f) }
        c.drawPath(Path().apply {
            moveTo(0f, h.toFloat())
            lineTo(0f, h * 0.84f)
            lineTo(w * 0.18f, h * 0.68f)
            lineTo(w * 0.34f, h * 0.80f)
            lineTo(w * 0.52f, h * 0.62f)
            lineTo(w * 0.72f, h * 0.82f)
            lineTo(w * 0.88f, h * 0.70f)
            lineTo(w.toFloat(), h * 0.80f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }, front)

        cache[key] = bmp
        return bmp
    }
}
