package com.widjet.app.widgets.catalog

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.WidgetFontFamily
import com.widjet.app.core.model.WidgetStyle

fun blendColors(a: Int, b: Int, t: Float): Int = android.graphics.Color.rgb(
    (android.graphics.Color.red(a) * (1 - t) + android.graphics.Color.red(b) * t).toInt(),
    (android.graphics.Color.green(a) * (1 - t) + android.graphics.Color.green(b) * t).toInt(),
    (android.graphics.Color.blue(a) * (1 - t) + android.graphics.Color.blue(b) * t).toInt(),
)

fun WidgetStyle.isDarkBg(): Boolean = (android.graphics.Color.red(bg) * 0.299 + android.graphics.Color.green(bg) * 0.587 + android.graphics.Color.blue(bg) * 0.114) < 128
fun WidgetStyle.softColor(): Int = blendColors(bg, accent, if (isDarkBg()) 0.22f else 0.16f)
fun WidgetStyle.lineColor(): Int = blendColors(bg, muted, 0.30f)
fun WidgetStyle.titleFamily(): FontFamily = when (fontFamily) {
    WidgetFontFamily.SERIF -> FontFamily.Serif
    WidgetFontFamily.MONO -> FontFamily.Monospace
    else -> FontFamily.SansSerif
}
fun WidgetStyle.numWeight(): FontWeight = if (fontFamily == WidgetFontFamily.SANS) FontWeight.Bold else FontWeight.Normal

@Composable
fun GText(
    text: String, color: Int, size: Int,
    weight: FontWeight = FontWeight.Normal,
    family: FontFamily = FontFamily.SansSerif,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = 2,
    modifier: GlanceModifier = GlanceModifier,
) {
    Text(
        text = text,
        modifier = modifier,
        maxLines = maxLines,
        style = TextStyle(
            color = ColorProvider(Color(color)),
            fontSize = size.sp,
            fontWeight = weight,
            fontFamily = family,
            textAlign = align,
        ),
    )
}

/** Pastille circulaire avec une icône dessinée (ou un emoji de secours si le glyphe est inconnu). */
@Composable
fun GIcon(symbol: String, style: WidgetStyle, size: Int = 34, filled: Boolean = false, modifier: GlanceModifier = GlanceModifier, clickableMod: GlanceModifier = GlanceModifier) {
    val context = LocalContext.current
    val tint = if (filled) style.onAccent else style.accent
    val density = context.resources.displayMetrics.density
    val bmp = GlyphArt.bitmap(symbol, tint, (size * density).toInt())
    Box(
        modifier = modifier.size(size.dp).background(ColorProvider(Color(if (filled) style.accent else style.softColor()))).cornerRadius((size / 2).dp).then(clickableMod),
        contentAlignment = Alignment.Center,
    ) {
        if (bmp != null) {
            Image(
                provider = ImageProvider(bmp),
                contentDescription = null,
                modifier = GlanceModifier.size((size * 0.62f).dp),
                contentScale = ContentScale.Fit,
            )
        } else {
            GText(Glyphs.symbol(symbol), tint, (size * 0.5f).toInt(), FontWeight.Medium, align = TextAlign.Center, maxLines = 1)
        }
    }
}

/** Icône dessinée sans pastille, pour les boutons et les lignes. */
@Composable
fun GArt(symbol: String, color: Int, size: Int, modifier: GlanceModifier = GlanceModifier) {
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val bmp = GlyphArt.bitmap(symbol, color, (size * density).toInt())
    if (bmp != null) {
        Image(
            provider = ImageProvider(bmp),
            contentDescription = null,
            modifier = modifier.size(size.dp),
            contentScale = ContentScale.Fit,
        )
    } else {
        GText(Glyphs.symbol(symbol), color, (size * 0.62f).toInt(), FontWeight.Bold, align = TextAlign.Center, maxLines = 1, modifier = modifier.size(size.dp))
    }
}

/** Pastille d'initiales colorée, utilisée pour les contacts sans photo et les raccourcis sans icône. */
@Composable
fun GInitials(initials: String, style: WidgetStyle, size: Int = 40, modifier: GlanceModifier = GlanceModifier) {
    Box(
        modifier = modifier.size(size.dp).background(ColorProvider(Color(style.accent))).cornerRadius(50.dp),
        contentAlignment = Alignment.Center,
    ) {
        GText(initials.take(2).uppercase(), style.onAccent, (size * 0.36f).toInt().coerceAtLeast(8), FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
    }
}

@Composable
fun GProgress(progress: Float?, style: WidgetStyle, height: Int = 6, modifier: GlanceModifier = GlanceModifier) {
    if (progress == null) return
    val context = LocalContext.current
    val density = context.resources.displayMetrics.density
    val bmp = WidgetArt.progress(style, progress, (height * density).toInt())
    Image(
        provider = ImageProvider(bmp),
        contentDescription = null,
        modifier = modifier.fillMaxWidth().height(height.dp),
        contentScale = ContentScale.FillBounds,
    )
}

@Composable
fun GLineRow(line: CLine, style: WidgetStyle, clickableMod: GlanceModifier = GlanceModifier) {
    Row(
        modifier = GlanceModifier.fillMaxWidth().then(clickableMod).padding(vertical = 1.5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (line.active) GText("✓", style.accent, 10, FontWeight.Bold, maxLines = 1)
        else GText("•", style.muted, 10, FontWeight.Bold, maxLines = 1)
        Spacer(GlanceModifier.width(4.dp))
        GText(line.label, style.fg, if (line.value.isBlank() || line.label.length > 8) 10 else 11, FontWeight.Medium, maxLines = 1, modifier = GlanceModifier.defaultWeight())
        if (line.value.isNotBlank()) {
            Spacer(GlanceModifier.width(4.dp))
            GText(line.value, style.accent, if (line.value.length > 8) 9 else 10, FontWeight.Medium, FontFamily.Monospace, TextAlign.End, maxLines = 1)
        }
    }
}

fun mainClick(context: Context, widget: KadWidget, content: WidgetContent): GlanceModifier = when {
    content.action.isNotBlank() -> GlanceModifier.clickable(catalogAction(widget.key, content.action))
    content.mainIntent != null -> GlanceModifier.clickable(actionStartActivity(content.mainIntent!!))
    else -> GlanceModifier.clickable(categoryAction(context, widget.categoryKey))
}

@Composable
fun GBitmapImage(bitmap: Bitmap, size: Int, modifier: GlanceModifier = GlanceModifier, radius: Int = 10, clickableMod: GlanceModifier = GlanceModifier) {
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        modifier = modifier.size(size.dp).cornerRadius(radius.dp).then(clickableMod),
        contentScale = ContentScale.Crop,
    )
}

/** Image bitmap qui remplit tout l'espace disponible (photos, boussole). */
@Composable
fun GFillImage(bitmap: Bitmap, modifier: GlanceModifier = GlanceModifier, radius: Int = 0, contentScale: ContentScale = ContentScale.Crop) {
    val base = if (radius > 0) modifier.cornerRadius(radius.dp) else modifier
    Image(
        provider = ImageProvider(bitmap),
        contentDescription = null,
        modifier = base,
        contentScale = contentScale,
    )
}

// ------------------------------------------------------------------ Point d'entrée
@Composable
fun CatalogContent(widget: KadWidget, style: WidgetStyle, content: WidgetContent, fr: Boolean) {
    val context = LocalContext.current
    val pad = when {
        widget.cellsW == 1 && widget.cellsH == 1 -> 9
        widget.cellsW >= 4 && widget.cellsH >= 2 -> 16
        widget.cellsW >= 4 || widget.cellsH >= 2 -> 14
        else -> 11
    }
    val shapeRes = context.resources.getIdentifier("widget_shape_${style.key}", "drawable", context.packageName)
    val bgMod = if (shapeRes != 0) GlanceModifier.background(ImageProvider(shapeRes)) else GlanceModifier.background(ColorProvider(Color(style.bg))).cornerRadius(style.radiusDp.dp)
    val base = GlanceModifier.fillMaxSize().then(bgMod).padding(pad.dp).then(mainClick(context, widget, content))
    Box(modifier = base, contentAlignment = Alignment.TopStart) {
        when (widget.arch) {
            "badge" -> RenderBasic.badge(style, content, widget)
            "stat" -> RenderBasic.stat(style, content, widget)
            "gauge" -> RenderBasic.gauge(style, content, widget)
            "bar" -> RenderBasic.bar(style, content, widget, big = true)
            "row" -> RenderBasic.bar(style, content, widget, big = false)
            "card" -> RenderBasic.card(style, content, widget)
            "list" -> RenderBasic.list(style, content, widget)
            "strip" -> RenderBasic.strip(style, content, widget)
            "grid" -> RenderBasic.grid(style, content, widget)
            "dial" -> RenderMore.dial(style, content, widget, fr)
            "search" -> RenderMore.search(style, content, widget)
            "slider", "slider_mini" -> RenderMore.slider(style, content, widget)
            "photo" -> RenderMore.photo(style, content, widget)
            "toggle" -> RenderMore.toggle(style, content, widget)
            "counter" -> RenderMore.counter(style, content, widget)
            "game" -> RenderMore.game(style, content, widget)
            "calc" -> RenderMore.calc(style, content, widget)
            "note" -> RenderMore.note(style, content, widget)
            "checklist" -> RenderMore.checklist(style, content, widget)
            "month" -> RenderMore.month(style, content, widget)
            "music" -> RenderMore.music(style, content, widget)
        }
    }
}

/** Archétypes de base : pastille, chiffre, jauge, barre, carte, liste, bandeau, grille. */
object RenderBasic {

    @Composable
    private fun Avatar(c: WidgetContent, style: WidgetStyle, size: Int) {
        val bmp = c.iconBitmap ?: c.photo
        when {
            bmp != null -> GBitmapImage(bmp, size, radius = if (c.glyph == "contact") 50 else 10)
            c.glyph.startsWith("initials:") -> GInitials(c.glyph.removePrefix("initials:"), style, size)
            c.glyph.isNotBlank() -> GIcon(c.glyph, style, size)
            else -> GIcon("apps", style, size)
        }
    }

    @Composable
    fun badge(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val small = widget.cellsW == 1 && widget.cellsH == 1
        val iconSize = when {
            !small -> 40
            c.glyph.startsWith("initials:") -> 42
            else -> 36
        }
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val bmp = c.iconBitmap ?: c.photo
            val round = c.glyph == "contact" || c.glyph.startsWith("initials:") || widget.layoutKey == "app_pastille" || widget.layoutKey == "custom_badge"
            when {
                bmp != null -> Image(
                    provider = ImageProvider(bmp),
                    contentDescription = null,
                    modifier = GlanceModifier.size(iconSize.dp).cornerRadius(if (round && widget.layoutKey != "app_icon") 50.dp else 12.dp),
                    contentScale = ContentScale.Crop,
                )
                c.glyph.startsWith("initials:") -> GInitials(c.glyph.removePrefix("initials:"), style, iconSize)
                else -> GIcon(c.glyph.ifBlank { "apps" }, style, iconSize)
            }
            if (c.label.isNotBlank()) {
                Spacer(GlanceModifier.height(if (small) 6.dp else 8.dp))
                GText(c.label, style.fg, if (small) 9 else 13, FontWeight.Medium, style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
            }
            if (c.sub.isNotBlank() && !small) {
                Spacer(GlanceModifier.height(2.dp))
                GText(c.sub, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun stat(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val small = widget.cellsW == 1 && widget.cellsH == 1
        if (small) {
            val shown = if (c.value.contains('%')) c.value.replace(" ", "") else c.value
            val vs = when {
                shown.length > 6 -> 11
                shown.length == 6 -> 12
                shown.length == 5 -> 13
                shown.length == 4 -> 15
                shown.length == 3 -> 20
                shown.length <= 1 -> 26
                else -> 24
            }
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GText(shown, style.fg, vs, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                if (c.caption.isNotBlank()) {
                    GText(c.caption, style.muted, 8, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                }
                if (c.progress != null) {
                    Spacer(GlanceModifier.height(4.dp))
                    GProgress(c.progress, style, 4)
                }
            }
            return
        }
        val wide = widget.cellsW >= 3
        val valueSize = when {
            c.value.length > 7 -> 18
            c.value.length > 5 -> 23
            small -> 28
            wide -> 34
            c.eyebrow.isNotBlank() -> 34
            else -> 36
        }
        if (c.eyebrow.isNotBlank()) {
            Column(modifier = GlanceModifier.fillMaxSize()) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    GText(c.eyebrow, style.muted, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                    if (c.glyph.isNotBlank()) GIcon(c.glyph, style, if (small) 22 else 26)
                }
                Column(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = if (wide) Alignment.Start else Alignment.CenterHorizontally,
                ) {
                    GText(c.value, style.fg, valueSize, style.numWeight(), style.titleFamily(), if (wide) TextAlign.Start else TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                    if (c.caption.isNotBlank()) {
                        GText(c.caption, style.muted, if (small) 8 else 10, FontWeight.Normal, align = if (wide) TextAlign.Start else TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                    }
                }
                if (c.progress != null) {
                    GProgress(c.progress, style, if (small) 5 else 6)
                    Spacer(GlanceModifier.height(3.dp))
                }
                if (c.footer.isNotBlank()) GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        } else {
            Column(
                modifier = GlanceModifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!small && c.glyph.isNotBlank()) {
                    GIcon(c.glyph, style, 28)
                    Spacer(GlanceModifier.height(5.dp))
                }
                GText(c.value, style.fg, valueSize, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                if (c.caption.isNotBlank()) {
                    GText(c.caption, style.muted, if (small) 9 else 10, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                }
                if (c.progress != null) {
                    Spacer(GlanceModifier.height(6.dp))
                    GProgress(c.progress, style, 5)
                }
                if (c.footer.isNotBlank()) {
                    Spacer(GlanceModifier.height(4.dp))
                    GText(c.footer, style.muted, 8, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
                }
            }
        }
    }

    @Composable
    fun gauge(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val wide = widget.cellsW >= 3
        val tall = widget.cellsH >= 2
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.eyebrow, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                if (c.glyph.isNotBlank()) GIcon(c.glyph, style, if (tall) 30 else 26)
            }
            if (c.eyebrow.isNotBlank()) Spacer(GlanceModifier.height(if (tall) 8.dp else 4.dp))
            val valueSize = when {
                c.value.length > 13 -> 12
                c.value.length > 11 -> 13
                c.value.length > 10 -> 14
                c.value.length > 9 -> 15
                c.value.length > 8 -> 19
                c.value.length > 7 -> 24
                c.value.length > 5 -> 30
                wide -> 34
                tall -> 38
                else -> 26
            }
            GText(c.value, style.fg, valueSize, style.numWeight(), style.titleFamily(), maxLines = 1)
            if (c.caption.isNotBlank()) GText(c.caption, style.muted, if (tall) 11 else 10, FontWeight.Normal, maxLines = 2)
            if (c.progress != null) {
                Spacer(GlanceModifier.height(if (tall) 10.dp else 6.dp))
                GProgress(c.progress, style, if (tall) 8 else 6)
            }
            if (c.lines.isNotEmpty()) {
                Spacer(GlanceModifier.height(8.dp))
                c.lines.take(if (widget.cellsH >= 3) 5 else if (tall) 4 else 3).forEach { GLineRow(it, style) }
            }
            if (c.footer.isNotBlank()) {
                Spacer(GlanceModifier.defaultWeight())
                GText(c.footer, style.muted, 9, FontWeight.Normal, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun bar(style: WidgetStyle, c: WidgetContent, widget: KadWidget, big: Boolean) {
        val compact = widget.cellsW <= 2
        val iconSize = when {
            widget.cellsW >= 4 -> 36
            compact -> 32
            else -> 34
        }
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val bmp = c.iconBitmap
                when {
                    bmp != null -> GBitmapImage(bmp, iconSize, radius = if (c.glyph == "contact") 50 else 10)
                    c.glyph.startsWith("initials:") -> GInitials(c.glyph.removePrefix("initials:"), style, iconSize)
                    else -> GIcon(c.glyph.ifBlank { "apps" }, style, iconSize)
                }
                Spacer(GlanceModifier.width(10.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    GText(c.title.ifBlank { c.value }, style.fg, if (compact) 13 else 14, FontWeight.Medium, style.titleFamily(), maxLines = 1)
                    if (c.caption.isNotBlank()) GText(c.caption, style.muted, 10, FontWeight.Normal, maxLines = 1)
                }
                if (c.title.isNotBlank() && c.value.isNotBlank()) {
                    val value = c.value
                    if (value.length > 2 && value.any { it.isLetter() } && value.length <= 10) {
                        Spacer(GlanceModifier.width(6.dp))
                        Box(modifier = GlanceModifier.background(ColorProvider(Color(style.accent))).cornerRadius(50.dp).padding(horizontal = 9.dp, vertical = 4.dp)) {
                            GText(value, style.onAccent, 10, FontWeight.Medium, maxLines = 1)
                        }
                    } else {
                        Spacer(GlanceModifier.width(8.dp))
                        GText(value, style.accent, if (value.length > 6) 15 else 18, style.numWeight(), style.titleFamily(), TextAlign.End, maxLines = 1)
                    }
                }
            }
            if (c.progress != null) {
                Spacer(GlanceModifier.height(8.dp))
                GProgress(c.progress, style, 6, GlanceModifier.padding(start = (iconSize + 10).dp))
            }
            if (c.footer.isNotBlank() && widget.cellsH >= 2) {
                Spacer(GlanceModifier.defaultWeight())
                GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun card(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val big = widget.cellsH >= 2
        val wide = widget.cellsW >= 3
        val title = c.title
        val numeric = title.any { it.isDigit() } || title.length <= 4
        var tSize = when {
            title.isBlank() -> 20
            !big -> 20
            numeric && title.length <= 4 -> if (wide) 44 else 46
            numeric && title.length <= 6 -> if (wide) 38 else 34
            numeric -> 26
            title.length <= 12 -> 23
            title.length <= 16 -> 18
            else -> 11
        }
        if (c.lines.isNotEmpty() && tSize > 24) tSize = 24
        val titleLines = if (big && c.lines.isEmpty() && c.progress == null) 2 else 1
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.eyebrow, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                val bmp = c.iconBitmap ?: c.photo
                when {
                    bmp != null -> GBitmapImage(bmp, if (c.glyph == "contact") 44 else 36, radius = if (c.glyph == "contact") 50 else 10)
                    c.glyph.startsWith("initials:") -> GInitials(c.glyph.removePrefix("initials:"), style, if (c.glyph == "contact") 44 else 40)
                    c.glyph.isNotBlank() -> GIcon(c.glyph, style, if (c.bigIcon) 42 else 34)
                }
            }
            if (title.isNotBlank()) {
                if (c.eyebrow.isNotBlank()) Spacer(GlanceModifier.height(if (titleLines == 1 && numeric) 2.dp else 6.dp))
                GText(title, style.fg, tSize, if (numeric) style.numWeight() else FontWeight.Medium, style.titleFamily(), maxLines = titleLines)
            }
            if (c.caption.isNotBlank()) {
                Spacer(GlanceModifier.height(2.dp))
                GText(c.caption, style.muted, if (big) 11 else 9, FontWeight.Normal, maxLines = if (big) 3 else 1)
            }
            if (c.lines.isNotEmpty()) {
                Spacer(GlanceModifier.height(8.dp))
                c.lines.take(if (widget.cellsH >= 3) 5 else if (big) 4 else 1).forEach { GLineRow(it, style) }
            }
            if (c.progress != null) {
                Spacer(GlanceModifier.height(if (big) 10.dp else 5.dp))
                GProgress(c.progress, style, 7)
            }
            if (c.footer.isNotBlank()) {
                Spacer(GlanceModifier.defaultWeight())
                GText(c.footer, style.muted, 9, FontWeight.Normal, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun list(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (c.eyebrow.isNotBlank()) GText(c.eyebrow, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
            if (c.title.isNotBlank()) {
                Spacer(GlanceModifier.height(1.dp))
                GText(c.title, style.fg, 15, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(5.dp))
            val maxRows = when {
                widget.cellsH >= 3 -> 8
                widget.cellsH >= 2 -> 5
                else -> 2
            }
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                c.lines.take(maxRows).forEach { GLineRow(it, style) }
            }
            if (c.footer.isNotBlank()) GText(c.footer, style.muted, 9, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
        }
    }

    @Composable
    fun strip(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val big = widget.cellsH >= 2
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = if (big) Alignment.Top else Alignment.CenterVertically) {
            if (c.eyebrow.isNotBlank()) {
                GText(c.eyebrow, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
                Spacer(GlanceModifier.height(4.dp))
            }
            if (c.title.isNotBlank()) {
                GText(c.title, style.fg, 14, FontWeight.Medium, maxLines = 1)
                Spacer(GlanceModifier.height(4.dp))
            }
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                c.cols.forEach { col ->
                    val valueChar = { s: String -> s.any { it.isDigit() || it == '°' || it == '%' } }
                    val topTime = col.top.contains(":")
                    val topValue = valueChar(col.top) && !topTime
                    val bottomValue = valueChar(col.bottom)
                    val topIsBig = when {
                        bottomValue && !topValue -> false
                        topValue && !bottomValue -> true
                        topTime && bottomValue -> false
                        else -> true
                    }
                    val bigText = if (topIsBig) col.top else col.bottom
                    val smallText = if (topIsBig) col.bottom else col.top
                    Column(modifier = GlanceModifier.defaultWeight().padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (topIsBig) {
                            GText(bigText, style.fg, if (big) (if (bigText.length > 5) 16 else 22) else (if (bigText.length > 6) 12 else 16), if (valueChar(bigText)) style.numWeight() else FontWeight.Medium, style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                            if (smallText.isNotBlank()) GText(smallText, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
                        } else {
                            if (smallText.isNotBlank()) GText(smallText, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                            GText(bigText, style.fg, if (big) (if (bigText.length > 5) 16 else 22) else (if (bigText.length > 6) 12 else 16), style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                        }
                    }
                }
            }
            if (c.footer.isNotBlank()) {
                if (big) Spacer(GlanceModifier.defaultWeight()) else Spacer(GlanceModifier.height(6.dp))
                GText(c.footer, style.muted, 9, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun grid(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val n = c.tiles.size
        val horizontal = widget.cellsW >= 4
        val dense = !horizontal && widget.cellsH <= 2
        val cols = when {
            horizontal && (n == 4 || n == 8 || n == 12) -> 4
            horizontal -> 3
            n <= 1 -> 1
            else -> 2
        }
        val context = LocalContext.current
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (c.title.isNotBlank()) {
                GText(c.title, style.fg, if (dense) 11 else 12, FontWeight.Medium, maxLines = 1)
                Spacer(GlanceModifier.height(if (dense) 2.dp else 4.dp))
            }
            val rows = c.tiles.chunked(cols)
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                rows.forEachIndexed { ri, rowTiles ->
                    if (ri > 0) Spacer(GlanceModifier.height(if (dense) 5.dp else if (widget.cellsH >= 2) 8.dp else 4.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        rowTiles.forEach { tile ->
                            val click = if (tile.intent != null) GlanceModifier.clickable(actionStartActivity(tile.intent)) else GlanceModifier.clickable(categoryAction(context, widget.categoryKey))
                            Column(modifier = GlanceModifier.defaultWeight().then(click), horizontalAlignment = Alignment.CenterHorizontally) {
                                val iconSize = if (widget.cellsH <= 1 && horizontal) 32 else if (dense) 38 else if (horizontal) 38 else 42
                                if (tile.bitmap != null) GBitmapImage(tile.bitmap, iconSize, radius = if (tile.glyph == "contact") 50 else 12)
                                else if (tile.glyph.startsWith("initials:")) GInitials(tile.glyph.removePrefix("initials:"), style, iconSize)
                                else GIcon(tile.glyph.ifBlank { "apps" }, style, iconSize)
                                if (tile.label.isNotBlank() && !(widget.cellsH <= 1 && horizontal)) {
                                    Spacer(GlanceModifier.height(if (dense) 3.dp else 4.dp))
                                    GText(tile.label, style.fg, if (dense) 8 else 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                                }
                            }
                        }
                        repeat(cols - rowTiles.size) { Spacer(GlanceModifier.defaultWeight()) }
                    }
                }
            }
            if (c.footer.isNotBlank()) GText(c.footer, style.muted, if (dense) 8 else 9, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
        }
    }
}
