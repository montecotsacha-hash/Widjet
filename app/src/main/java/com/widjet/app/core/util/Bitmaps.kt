package com.widjet.app.core.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.min
import kotlin.math.roundToInt

/** Applique des coins très arrondis, utile car les widgets distants ne découpent pas les images. */
fun Bitmap.withRoundedCorners(radiusFraction: Float = 0.22f): Bitmap {
    if (width <= 0 || height <= 0) return this
    val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val radius = min(width, height) * radiusFraction
    canvas.drawRoundRect(0f, 0f, width.toFloat(), height.toFloat(), radius, radius, paint)
    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(this, 0f, 0f, paint)
    return output
}

fun Bitmap.scaleToMax(maxSize: Int): Bitmap {
    if (width <= 0 || height <= 0) return this
    val scale = min(maxSize.toFloat() / width, maxSize.toFloat() / height).coerceAtMost(1f)
    if (scale >= 1f) return this
    val targetWidth = (width * scale).roundToInt().coerceAtLeast(1)
    val targetHeight = (height * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(this, targetWidth, targetHeight, true)
}

fun android.graphics.drawable.Drawable.toAppIconBitmap(size: Int = 128): Bitmap? = runCatching {
    val source = toBitmap(size, size)
    val squared = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(squared)
    val srcRect = Rect(0, 0, source.width, source.height)
    val dstRect = Rect(0, 0, size, size)
    canvas.drawBitmap(source, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
    squared.withRoundedCorners(0.24f)
}.getOrNull()
