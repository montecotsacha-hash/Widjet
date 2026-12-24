package com.widjet.app.widgets.catalog

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import java.util.Collections
import kotlin.math.cos
import kotlin.math.sin

/**
 * Icônes dessinées sur un canevas 100 × 100 puis converties en bitmap pour les widgets Glance.
 * Elles remplacent les emoji : forme fidèle au nom du widget et couleur assortie au style.
 */
object GlyphArt {

    private val cache = Collections.synchronizedMap(object : LinkedHashMap<String, Bitmap>(0, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean = size > 160
    })

    private val KNOWN = setOf(
        "sun", "moon", "cloud", "rain", "battery", "calendar", "music", "steps", "compass", "storage",
        "screen", "folder", "note", "calc", "alarm", "wifi", "bluetooth", "torch", "plane", "volume",
        "bell", "phone", "contact", "buds", "globe", "gemini", "lens", "mic", "search", "youtube", "maps",
        "gmail", "drive", "photos", "chrome", "game", "dice", "coin", "rps", "wheel", "lottery", "heart",
        "star", "play", "pause", "prev", "next", "plus", "minus", "check", "close", "chart", "photo", "event",
    )

    fun has(glyph: String): Boolean = glyph in KNOWN

    fun bitmap(glyph: String, color: Int, sizePx: Int = 144): Bitmap? {
        if (glyph !in KNOWN) return null
        val size = sizePx.coerceIn(48, 256)
        val key = "$glyph|$color|$size"
        cache[key]?.let { if (!it.isRecycled) return it }
        val bmp = runCatching { render(glyph, color, size) }.getOrNull() ?: return null
        cache[key] = bmp
        return bmp
    }

    private fun render(glyph: String, color: Int, size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(size / 100f, size / 100f)
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 7.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }
        val clear = Paint(Paint.ANTI_ALIAS_FLAG).apply { xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR) }
        fun ink(col: Int, style: Paint.Style = Paint.Style.FILL, width: Float = 7.5f): Paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = col
                this.style = style
                strokeWidth = width
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, paint: Paint = stroke) {
            c.drawLine(x1, y1, x2, y2, paint)
        }
        fun segs(points: List<Float>, paint: Paint = stroke, close: Boolean = false) {
            val path = Path()
            var i = 0
            while (i + 1 < points.size) {
                if (i == 0) path.moveTo(points[i], points[i + 1]) else path.lineTo(points[i], points[i + 1])
                i += 2
            }
            if (close) path.close()
            c.drawPath(path, paint)
        }
        fun rr(l: Float, t: Float, r: Float, b: Float, rad: Float, paint: Paint = stroke) {
            c.drawRoundRect(RectF(l, t, r, b), rad, rad, paint)
        }
        fun circle(cx: Float, cy: Float, rad: Float, paint: Paint = stroke) {
            c.drawCircle(cx, cy, rad, paint)
        }
        fun arc(cx: Float, cy: Float, rad: Float, start: Float, sweep: Float, paint: Paint = stroke) {
            c.drawArc(RectF(cx - rad, cy - rad, cx + rad, cy + rad), start, sweep, false, paint)
        }
        fun dots(vararg points: Float, rad: Float = 5.5f, paint: Paint = fill) {
            var i = 0
            while (i + 1 < points.size) {
                c.drawCircle(points[i], points[i + 1], rad, paint)
                i += 2
            }
        }
        fun cloud(cy: Float = 0f, paint: Paint = fill) {
            c.drawCircle(35f, 60f + cy, 14f, paint)
            c.drawCircle(52f, 47f + cy, 18f, paint)
            c.drawCircle(68f, 60f + cy, 13f, paint)
            rr(34f, 56f + cy, 69f, 74f + cy, 9f, paint)
        }

        when (glyph) {
            "sun" -> {
                circle(50f, 50f, 16f, fill)
                for (i in 0 until 8) {
                    val a = Math.toRadians((i * 45).toDouble())
                    val dx = cos(a).toFloat()
                    val dy = sin(a).toFloat()
                    line(50f + dx * 26f, 50f + dy * 26f, 50f + dx * 37f, 50f + dy * 37f)
                }
            }
            "moon" -> {
                c.saveLayer(null, null)
                circle(47f, 52f, 29f, fill)
                circle(64f, 39f, 25f, clear)
                c.restore()
            }
            "cloud" -> cloud()
            "rain" -> {
                cloud(-10f)
                line(35f, 72f, 31f, 84f)
                line(50f, 76f, 46f, 88f)
                line(65f, 72f, 61f, 84f)
            }
            "battery" -> {
                rr(11f, 29f, 85f, 73f, 10f)
                rr(88f, 42f, 95f, 60f, 3f, fill)
                rr(19f, 37f, 67f, 65f, 5f, fill)
            }
            "calendar" -> {
                rr(15f, 21f, 85f, 87f, 11f)
                line(15f, 42f, 85f, 42f)
                line(33f, 12f, 33f, 27f)
                line(67f, 12f, 67f, 27f)
                dots(34f, 58f, 50f, 58f, 66f, 58f, 34f, 72f, rad = 5f)
            }
            "music" -> {
                circle(31f, 73f, 11f, fill)
                circle(67f, 65f, 11f, fill)
                line(42f, 72f, 42f, 28f)
                line(78f, 64f, 78f, 20f)
                line(42f, 28f, 78f, 20f)
            }
            "steps" -> {
                c.save()
                c.rotate(-20f, 36f, 36f)
                rr(26f, 24f, 46f, 60f, 10f, fill)
                rr(29f, 11f, 43f, 20f, 4f, fill)
                c.restore()
                c.save()
                c.rotate(20f, 64f, 64f)
                rr(54f, 48f, 74f, 84f, 10f, fill)
                rr(57f, 35f, 71f, 44f, 4f, fill)
                c.restore()
            }
            "compass" -> {
                circle(50f, 50f, 35f)
                c.drawPath(Path().apply {
                    moveTo(50f, 17f); lineTo(61f, 51f); lineTo(50f, 58f); lineTo(39f, 51f); close()
                }, fill)
                segs(listOf(39f, 51f, 50f, 58f, 61f, 51f, 50f, 83f, 39f, 51f))
                circle(50f, 50f, 4.5f, fill)
            }
            "storage" -> {
                rr(14f, 17f, 86f, 37f, 7f)
                rr(14f, 40f, 86f, 60f, 7f)
                rr(14f, 63f, 86f, 83f, 7f)
                dots(74f, 27f, 74f, 50f, 74f, 73f, rad = 4f)
                line(26f, 27f, 48f, 27f)
                line(26f, 50f, 48f, 50f)
                line(26f, 73f, 48f, 73f)
            }
            "screen" -> {
                rr(28f, 10f, 72f, 90f, 11f)
                line(43f, 78f, 57f, 78f)
                rr(38f, 24f, 62f, 31f, 3f, fill)
                rr(38f, 38f, 54f, 45f, 3f, fill)
                rr(38f, 52f, 58f, 59f, 3f, fill)
            }
            "folder" -> {
                rr(13f, 23f, 51f, 45f, 9f, fill)
                rr(13f, 34f, 87f, 84f, 11f, fill)
            }
            "note" -> {
                rr(22f, 12f, 78f, 88f, 11f)
                line(34f, 32f, 66f, 32f)
                line(34f, 48f, 66f, 48f)
                line(34f, 64f, 56f, 64f)
            }
            "calc" -> {
                rr(24f, 11f, 76f, 89f, 11f)
                rr(32f, 19f, 68f, 34f, 4f, fill)
                dots(38f, 48f, 50f, 48f, 62f, 48f, 38f, 62f, 50f, 62f, 62f, 62f, 38f, 76f, 50f, 76f, 62f, 76f, rad = 4.2f)
            }
            "alarm" -> {
                circle(50f, 56f, 27f)
                segs(listOf(50f, 56f, 50f, 41f))
                segs(listOf(50f, 56f, 61f, 61f))
                arc(24f, 24f, 12f, 190f, 110f)
                arc(76f, 24f, 12f, -120f, 110f)
                line(34f, 84f, 26f, 93f)
                line(66f, 84f, 74f, 93f)
            }
            "wifi" -> {
                arc(50f, 74f, 14f, -135f, 90f)
                arc(50f, 74f, 29f, -135f, 90f)
                arc(50f, 74f, 44f, -135f, 90f)
                circle(50f, 77f, 5.5f, fill)
            }
            "bluetooth" -> {
                line(50f, 12f, 50f, 88f)
                segs(listOf(50f, 12f, 69f, 31f, 31f, 59f, 50f, 77f))
                segs(listOf(50f, 88f, 69f, 69f, 31f, 41f))
            }
            "torch" -> {
                c.drawPath(Path().apply {
                    moveTo(37f, 14f); lineTo(63f, 14f); lineTo(69f, 47f); lineTo(31f, 47f); close()
                }, fill)
                rr(42f, 47f, 58f, 88f, 5f, fill)
                line(42f, 58f, 58f, 58f)
            }
            "plane" -> {
                val path = Path().apply {
                    moveTo(50f, 7f)
                    cubicTo(46f, 7f, 43f, 11f, 43f, 17f)
                    lineTo(43f, 36f)
                    lineTo(12f, 56f)
                    lineTo(12f, 64f)
                    lineTo(43f, 55f)
                    lineTo(43f, 73f)
                    lineTo(32f, 81f)
                    lineTo(32f, 87f)
                    lineTo(50f, 82f)
                    lineTo(68f, 87f)
                    lineTo(68f, 81f)
                    lineTo(57f, 73f)
                    lineTo(57f, 55f)
                    lineTo(88f, 64f)
                    lineTo(88f, 56f)
                    lineTo(57f, 36f)
                    lineTo(57f, 17f)
                    cubicTo(57f, 11f, 54f, 7f, 50f, 7f)
                    close()
                }
                c.drawPath(path, fill)
            }
            "volume" -> {
                c.drawPath(Path().apply {
                    moveTo(12f, 40f); lineTo(27f, 40f); lineTo(45f, 23f); lineTo(45f, 77f); lineTo(27f, 60f); lineTo(12f, 60f); close()
                }, fill)
                arc(44f, 50f, 17f, -48f, 96f)
                arc(44f, 50f, 32f, -48f, 96f)
            }
            "bell" -> {
                c.drawPath(Path().apply {
                    moveTo(50f, 12f)
                    cubicTo(37f, 12f, 31f, 24f, 31f, 38f)
                    lineTo(31f, 58f)
                    lineTo(22f, 70f)
                    lineTo(78f, 70f)
                    lineTo(69f, 58f)
                    lineTo(69f, 38f)
                    cubicTo(69f, 24f, 63f, 12f, 50f, 12f)
                    close()
                }, fill)
                circle(50f, 81f, 7.5f, fill)
                circle(50f, 9f, 3.5f, fill)
            }
            "phone" -> {
                c.drawPath(Path().apply {
                    moveTo(25f, 11f)
                    cubicTo(19f, 11f, 14f, 16f, 14f, 22f)
                    cubicTo(14f, 58f, 42f, 86f, 78f, 86f)
                    cubicTo(84f, 86f, 89f, 81f, 89f, 76f)
                    lineTo(89f, 65f)
                    cubicTo(89f, 62f, 87f, 60f, 84f, 60f)
                    lineTo(71f, 60f)
                    cubicTo(68f, 60f, 66f, 62f, 66f, 65f)
                    lineTo(66f, 70f)
                    cubicTo(54f, 65f, 35f, 46f, 30f, 34f)
                    lineTo(35f, 34f)
                    cubicTo(38f, 34f, 40f, 32f, 40f, 29f)
                    lineTo(40f, 16f)
                    cubicTo(40f, 13f, 38f, 11f, 35f, 11f)
                    close()
                }, fill)
            }
            "contact" -> {
                circle(50f, 33f, 17f, fill)
                c.drawPath(Path().apply {
                    moveTo(17f, 87f)
                    cubicTo(17f, 64f, 31f, 54f, 50f, 54f)
                    cubicTo(69f, 54f, 83f, 64f, 83f, 87f)
                    close()
                }, fill)
            }
            "buds" -> {
                circle(31f, 34f, 14f, fill)
                circle(69f, 34f, 14f, fill)
                rr(24f, 42f, 38f, 80f, 7f, fill)
                rr(62f, 42f, 76f, 80f, 7f, fill)
                dots(27f, 34f, 65f, 34f, rad = 3.2f, paint = clear)
            }
            "globe" -> {
                circle(50f, 50f, 34f)
                c.drawOval(RectF(33f, 16f, 67f, 84f), stroke)
                line(16f, 50f, 84f, 50f)
                arc(50f, 50f, 50f, 28f, 124f)
                arc(50f, 50f, 50f, 208f, 124f)
            }
            "gemini" -> {
                c.drawPath(Path().apply {
                    moveTo(50f, 5f)
                    cubicTo(54f, 32f, 68f, 46f, 95f, 50f)
                    cubicTo(68f, 54f, 54f, 68f, 50f, 95f)
                    cubicTo(46f, 68f, 32f, 54f, 5f, 50f)
                    cubicTo(32f, 46f, 46f, 32f, 50f, 5f)
                    close()
                }, fill)
            }
            "lens" -> {
                circle(43f, 43f, 21f)
                circle(43f, 43f, 8f, fill)
                line(59f, 59f, 82f, 82f, ink(color, Paint.Style.STROKE, 9f))
            }
            "mic" -> {
                rr(38f, 11f, 62f, 57f, 12f, fill)
                arc(50f, 40f, 24f, 0f, 180f)
                line(50f, 64f, 50f, 84f)
                line(35f, 86f, 65f, 86f)
            }
            "search" -> {
                circle(43f, 43f, 22f)
                line(59f, 59f, 81f, 81f, ink(color, Paint.Style.STROKE, 9f))
            }
            "youtube" -> {
                rr(6f, 22f, 94f, 78f, 20f, ink(0xFFFF0033.toInt()))
                c.drawPath(Path().apply {
                    moveTo(40f, 34f); lineTo(69f, 50f); lineTo(40f, 66f); close()
                }, ink(0xFFFFFFFF.toInt()))
            }
            "maps" -> {
                c.drawPath(Path().apply {
                    moveTo(50f, 6f)
                    cubicTo(30f, 6f, 17f, 21f, 17f, 40f)
                    cubicTo(17f, 62f, 50f, 94f, 50f, 94f)
                    cubicTo(50f, 94f, 83f, 62f, 83f, 40f)
                    cubicTo(83f, 21f, 70f, 6f, 50f, 6f)
                    close()
                }, ink(0xFFEA4335.toInt()))
                circle(50f, 40f, 13f, ink(0xFFFFFFFF.toInt()))
                circle(50f, 40f, 5f, ink(0xFF4285F4.toInt()))
            }
            "gmail" -> {
                rr(9f, 23f, 91f, 79f, 11f, ink(0xFFFFFFFF.toInt()))
                segs(listOf(19f, 34f, 50f, 57f, 81f, 34f), ink(0xFFEA4335.toInt(), Paint.Style.STROKE, 8f))
                line(19f, 68f, 34f, 54f, ink(0xFFEA4335.toInt(), Paint.Style.STROKE, 5f))
                line(81f, 68f, 66f, 54f, ink(0xFFEA4335.toInt(), Paint.Style.STROKE, 5f))
            }
            "drive" -> {
                segs(listOf(50f, 16f, 84f, 76f), ink(0xFF34A853.toInt(), Paint.Style.STROKE, 10f))
                segs(listOf(84f, 76f, 16f, 76f), ink(0xFF4285F4.toInt(), Paint.Style.STROKE, 10f))
                segs(listOf(16f, 76f, 50f, 16f), ink(0xFFFBBC05.toInt(), Paint.Style.STROKE, 10f))
            }
            "photos" -> {
                circle(50f, 30f, 15f, ink(0xFFEA4335.toInt()))
                circle(70f, 50f, 15f, ink(0xFFFBBC05.toInt()))
                circle(50f, 70f, 15f, ink(0xFF34A853.toInt()))
                circle(30f, 50f, 15f, ink(0xFF4285F4.toInt()))
                circle(50f, 50f, 8f, ink(0xFFFFFFFF.toInt()))
            }
            "chrome" -> {
                circle(50f, 50f, 33f, ink(0xFF4285F4.toInt()))
                arc(50f, 50f, 26f, 0f, 130f, ink(0xFF34A853.toInt(), Paint.Style.STROKE, 14f))
                arc(50f, 50f, 26f, 130f, 115f, ink(0xFFFBBC05.toInt(), Paint.Style.STROKE, 14f))
                arc(50f, 50f, 26f, 245f, 115f, ink(0xFFEA4335.toInt(), Paint.Style.STROKE, 14f))
                circle(50f, 50f, 13f, ink(0xFFFFFFFF.toInt()))
                circle(50f, 50f, 9f, ink(0xFF4285F4.toInt(), Paint.Style.STROKE, 5f))
            }
            "game" -> {
                rr(9f, 32f, 91f, 74f, 21f)
                line(28f, 46f, 28f, 62f)
                line(20f, 54f, 36f, 54f)
                dots(66f, 48f, 75f, 59f, rad = 4.5f)
            }
            "dice" -> {
                rr(15f, 15f, 85f, 85f, 15f)
                dots(32f, 32f, 50f, 50f, 68f, 68f, 68f, 32f, 32f, 68f, rad = 6f)
            }
            "coin" -> {
                circle(50f, 50f, 35f)
                circle(50f, 50f, 24f)
                rr(46f, 36f, 54f, 65f, 3f, fill)
                rr(40f, 62f, 60f, 68f, 3f, fill)
            }
            "rps" -> {
                circle(29f, 74f, 11f)
                circle(71f, 74f, 11f)
                line(35f, 65f, 72f, 22f)
                line(65f, 65f, 28f, 22f)
            }
            "wheel" -> {
                circle(50f, 50f, 35f)
                for (i in 0 until 8) {
                    val a = Math.toRadians((i * 45).toDouble())
                    val dx = cos(a).toFloat()
                    val dy = sin(a).toFloat()
                    line(50f + dx * 10f, 50f + dy * 10f, 50f + dx * 35f, 50f + dy * 35f)
                }
                circle(50f, 50f, 7f, fill)
            }
            "lottery" -> {
                rr(10f, 26f, 90f, 74f, 10f)
                line(69f, 33f, 69f, 42f)
                line(69f, 47f, 69f, 53f)
                line(69f, 58f, 69f, 67f)
                dots(28f, 50f, 42f, 50f, rad = 6f)
                dots(54f, 50f, rad = 6f)
            }
            "heart" -> {
                c.drawPath(Path().apply {
                    moveTo(50f, 86f)
                    cubicTo(20f, 65f, 10f, 49f, 10f, 34f)
                    cubicTo(10f, 21f, 20f, 12f, 32f, 12f)
                    cubicTo(41f, 12f, 47f, 17f, 50f, 24f)
                    cubicTo(53f, 17f, 59f, 12f, 68f, 12f)
                    cubicTo(80f, 12f, 90f, 21f, 90f, 34f)
                    cubicTo(90f, 49f, 80f, 65f, 50f, 86f)
                    close()
                }, fill)
            }
            "star" -> {
                c.drawPath(Path().apply {
                    moveTo(50f, 8f); lineTo(61f, 37f); lineTo(92f, 38f); lineTo(68f, 58f)
                    lineTo(76f, 88f); lineTo(50f, 71f); lineTo(24f, 88f); lineTo(32f, 58f)
                    lineTo(8f, 38f); lineTo(39f, 37f); close()
                }, fill)
            }
            "play" -> {
                val p = ink(color, Paint.Style.FILL, 9f)
                c.drawPath(Path().apply {
                    moveTo(32f, 19f); lineTo(82f, 50f); lineTo(32f, 81f); close()
                }, p)
                c.drawPath(Path().apply {
                    moveTo(32f, 19f); lineTo(82f, 50f); lineTo(32f, 81f); close()
                }, ink(color, Paint.Style.STROKE, 9f))
            }
            "pause" -> {
                rr(27f, 20f, 43f, 80f, 5f, fill)
                rr(57f, 20f, 73f, 80f, 5f, fill)
            }
            "prev" -> {
                rr(19f, 20f, 29f, 80f, 4f, fill)
                val tri = Path().apply { moveTo(72f, 19f); lineTo(28f, 50f); lineTo(72f, 81f); close() }
                c.drawPath(tri, fill)
                c.drawPath(tri, ink(color, Paint.Style.STROKE, 8f))
            }
            "next" -> {
                rr(71f, 20f, 81f, 80f, 4f, fill)
                val tri = Path().apply { moveTo(28f, 19f); lineTo(72f, 50f); lineTo(28f, 81f); close() }
                c.drawPath(tri, fill)
                c.drawPath(tri, ink(color, Paint.Style.STROKE, 8f))
            }
            "plus" -> {
                line(50f, 20f, 50f, 80f, ink(color, Paint.Style.STROKE, 11f))
                line(20f, 50f, 80f, 50f, ink(color, Paint.Style.STROKE, 11f))
            }
            "minus" -> line(20f, 50f, 80f, 50f, ink(color, Paint.Style.STROKE, 11f))
            "check" -> segs(listOf(18f, 52f, 41f, 75f, 83f, 27f), ink(color, Paint.Style.STROKE, 11f))
            "close" -> {
                line(22f, 22f, 78f, 78f, ink(color, Paint.Style.STROKE, 11f))
                line(78f, 22f, 22f, 78f, ink(color, Paint.Style.STROKE, 11f))
            }
            "chart" -> {
                rr(15f, 56f, 32f, 86f, 5f, fill)
                rr(41f, 36f, 58f, 86f, 5f, fill)
                rr(67f, 16f, 84f, 86f, 5f, fill)
            }
            "photo" -> {
                rr(11f, 21f, 89f, 79f, 11f)
                circle(33f, 39f, 8f, fill)
                segs(listOf(18f, 71f, 40f, 52f, 55f, 64f, 67f, 54f, 82f, 69f))
            }
            "event" -> {
                line(37f, 18f, 31f, 82f, ink(color, Paint.Style.STROKE, 8f))
                line(63f, 18f, 69f, 82f, ink(color, Paint.Style.STROKE, 8f))
                line(20f, 37f, 80f, 37f, ink(color, Paint.Style.STROKE, 8f))
                line(16f, 63f, 76f, 63f, ink(color, Paint.Style.STROKE, 8f))
            }
        }
        return bmp
    }
}
