package com.widjet.app.widgets.catalog

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color as ComposeColor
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
import com.widjet.app.core.model.WidgetStyle
import com.widjet.app.core.model.WidgetFontFamily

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

@Composable
fun GIcon(symbol: String, style: WidgetStyle, size: Int = 34, filled: Boolean = false, modifier: GlanceModifier = GlanceModifier, clickableMod: GlanceModifier = GlanceModifier) {
    Box(
        modifier = modifier.size(size.dp).background(ColorProvider(Color(if (filled) style.accent else style.softColor()))).cornerRadius((size / 2).dp).then(clickableMod),
        contentAlignment = Alignment.Center,
    ) {
        GText(Glyphs.symbol(symbol), if (filled) style.onAccent else style.accent, (size * 0.5f).toInt(), FontWeight.Medium, align = TextAlign.Center, maxLines = 1)
    }
}

@Composable
fun GProgress(progress: Float?, style: WidgetStyle, height: Int = 6, modifier: GlanceModifier = GlanceModifier) {
    if (progress == null) return
    Box(modifier = modifier.fillMaxWidth().height(height.dp).background(ColorProvider(Color(style.softColor()))).cornerRadius((height / 2).dp)) {
        val p = progress.coerceIn(0f, 1f)
        if (p > 0.02f) {
            Box(modifier = GlanceModifier.fillMaxWidth().fillMaxHeight().background(ColorProvider(Color(style.accent))).cornerRadius((height / 2).dp)) {}
        }
    }
}

@Composable
fun GLineRow(line: CLine, style: WidgetStyle, clickableMod: GlanceModifier = GlanceModifier) {
    Row(
        modifier = GlanceModifier.fillMaxWidth().then(clickableMod).padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (line.active) GText("✓", style.accent, 10, FontWeight.Bold, maxLines = 1)
        else GText("•", style.muted, 10, FontWeight.Bold, maxLines = 1)
        Spacer(GlanceModifier.width(5.dp))
        GText(line.label, style.fg, 10, FontWeight.Medium, maxLines = 1, modifier = GlanceModifier.defaultWeight())
        if (line.value.isNotBlank()) {
            Spacer(GlanceModifier.width(4.dp))
            GText(line.value, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, TextAlign.End, maxLines = 1)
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
        contentScale = androidx.glance.layout.ContentScale.Crop,
    )
}

// ------------------------------------------------------------------ Point d'entrée
@Composable
fun CatalogContent(widget: KadWidget, style: WidgetStyle, content: WidgetContent, fr: Boolean) {
    val context = LocalContext.current
    val pad = if (widget.cellsW == 1 && widget.cellsH == 1) 9 else if (widget.cellsW >= 4 || widget.cellsH >= 2) 14 else 11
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
            "dial" -> RenderMore.dial(style, content, widget)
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
    fun badge(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val small = widget.cellsW == 1 && widget.cellsH == 1
        Column(
            modifier = GlanceModifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val bmp = c.iconBitmap ?: c.photo
            val iconSize = if (small) 34 else 38
            when {
                bmp != null -> GBitmapImage(bmp, iconSize, radius = if (c.glyph == "contact") 50 else 10)
                c.glyph.startsWith("initials:") -> Box(modifier = GlanceModifier.size(iconSize.dp).background(ColorProvider(Color(style.accent))).cornerRadius(50.dp), contentAlignment = Alignment.Center) {
                    GText(c.glyph.removePrefix("initials:").take(2), style.onAccent, 14, FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
                }
                else -> GIcon(c.glyph.ifBlank { "star" }, style, iconSize)
            }
            if (c.label.isNotBlank()) {
                Spacer(GlanceModifier.height(if (small) 5.dp else 7.dp))
                GText(c.label, style.fg, if (small) 10 else 12, FontWeight.Medium, style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
            }
            if (c.sub.isNotBlank() && !small) {
                Spacer(GlanceModifier.height(2.dp))
                GText(c.sub, style.muted, 8, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun stat(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val small = widget.cellsW == 1 && widget.cellsH == 1
        val wide = widget.cellsW >= 3
        val valueSize = when {
            c.eyebrow.isNotBlank() && wide -> 30
            c.value.length > 6 -> 20
            small -> 21
            wide -> 24
            else -> 30
        }
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = if (c.eyebrow.isNotBlank() || wide) Alignment.Top else Alignment.CenterVertically) {
            if (c.eyebrow.isNotBlank()) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    GText(c.eyebrow, style.muted, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                    if (c.glyph.isNotBlank()) GIcon(c.glyph, style, 22)
                }
                if (wide) Spacer(GlanceModifier.height(6.dp)) else Spacer(GlanceModifier.height(4.dp))
            }
            if (c.eyebrow.isNotBlank() || wide) {
                val alignStart = wide
                if (alignStart) {
                    GText(c.value, style.fg, valueSize, style.numWeight(), style.titleFamily(), maxLines = 1)
                    if (c.caption.isNotBlank()) GText(c.caption, style.muted, 10, FontWeight.Normal, maxLines = 1)
                } else {
                    Column(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        GText(c.value, style.fg, valueSize, style.numWeight(), style.titleFamily(), TextAlign.Center, 1)
                        if (c.caption.isNotBlank()) GText(c.caption, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                    }
                }
                if (c.progress != null) {
                    Spacer(GlanceModifier.defaultWeight())
                    GProgress(c.progress, style, 5)
                }
            } else {
                Column(modifier = GlanceModifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                    if (!small && c.glyph.isNotBlank()) {
                        GIcon(c.glyph, style, 22)
                        Spacer(GlanceModifier.height(3.dp))
                    }
                    GText(c.value, style.fg, valueSize, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                    if (c.caption.isNotBlank()) GText(c.caption, style.muted, if (small) 8 else 10, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                    if (c.progress != null) {
                        Spacer(GlanceModifier.height(5.dp))
                        GProgress(c.progress, style, 5)
                    }
                }
            }
        }
    }

    @Composable
    fun gauge(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val wide = widget.cellsW >= 3
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                if (c.glyph.isNotBlank()) GIcon(c.glyph, style, 24)
            }
            Spacer(GlanceModifier.height(4.dp))
            GText(c.value, style.fg, if (wide) (if (c.value.length > 8) 22 else 28) else (if (c.value.length > 9) 17 else 22), style.numWeight(), style.titleFamily(), maxLines = 1)
            if (c.caption.isNotBlank()) GText(c.caption, style.muted, 10, FontWeight.Normal, maxLines = 1)
            if (c.progress != null) {
                Spacer(GlanceModifier.height(6.dp))
                GProgress(c.progress, style, 6)
            }
            if (c.lines.isNotEmpty()) {
                Spacer(GlanceModifier.height(6.dp))
                c.lines.take(if (wide) 4 else 3).forEach { GLineRow(it, style) }
            }
            if (c.footer.isNotBlank()) {
                Spacer(GlanceModifier.defaultWeight())
                GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun bar(style: WidgetStyle, c: WidgetContent, widget: KadWidget, big: Boolean) {
        val small = widget.cellsW <= 2
        val iconSize = if (small) 28 else 34
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                val bmp = c.iconBitmap
                when {
                    bmp != null -> GBitmapImage(bmp, iconSize, radius = 10)
                    else -> GIcon(c.glyph.ifBlank { "star" }, style, iconSize)
                }
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    GText(c.title, style.fg, if (small) 12 else 13, FontWeight.Medium, style.titleFamily(), maxLines = 1)
                    if (c.caption.isNotBlank()) GText(c.caption, style.muted, 9, FontWeight.Normal, maxLines = 1)
                }
                val value = c.value
                if (value.isNotBlank()) {
                    if (value.length > 2 && value.any { it.isLetter() } && value.length <= 9) {
                        Box(modifier = GlanceModifier.background(ColorProvider(Color(style.accent))).cornerRadius(50.dp).padding(horizontal = 7.dp, vertical = 3.dp)) {
                            GText(value, style.onAccent, 9, FontWeight.Medium, maxLines = 1)
                        }
                    } else {
                        Spacer(GlanceModifier.width(6.dp))
                        GText(value, style.accent, 13, style.numWeight(), style.titleFamily(), TextAlign.End, maxLines = 1)
                    }
                }
            }
            if (c.progress != null) {
                Spacer(GlanceModifier.height(6.dp))
                GProgress(c.progress, style, 5, GlanceModifier.padding(start = (iconSize + 8).dp))
            }
        }
    }

    @Composable
    fun card(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val big = widget.cellsH >= 2
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                if (c.glyph.isNotBlank() || c.iconBitmap != null) {
                    val bmp = c.iconBitmap ?: c.photo
                    if (bmp != null) GBitmapImage(bmp, if (c.glyph == "contact") 38 else 34, radius = if (c.glyph == "contact") 50 else 10)
                    else GIcon(c.glyph, style, 34)
                }
            }
            if (c.title.isNotBlank()) {
                Spacer(GlanceModifier.height(2.dp))
                val numeric = c.title.any { it.isDigit() } || c.title.length <= 4
                val tSize = when {
                    !big -> 20
                    numeric -> if (c.title.length <= 5) 34 else 26
                    c.iconBitmap != null || c.bigIcon -> 20
                    else -> 19
                }
                GText(c.title, style.fg, tSize, if (numeric) style.numWeight() else FontWeight.Medium, style.titleFamily(), maxLines = if (big) 2 else 1)
            }
            if (c.caption.isNotBlank()) {
                GText(c.caption, style.muted, if (big) 10 else 9, FontWeight.Normal, maxLines = if (big) 2 else 1)
            }
            if (c.lines.isNotEmpty()) {
                Spacer(GlanceModifier.height(5.dp))
                c.lines.take(if (big) 3 else 1).forEach { GLineRow(it, style) }
            }
            if (c.progress != null) {
                Spacer(GlanceModifier.height(5.dp))
                GProgress(c.progress, style, 5)
            }
            if (c.footer.isNotBlank()) {
                Spacer(GlanceModifier.defaultWeight())
                GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun list(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (c.eyebrow.isNotBlank()) GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
            if (c.title.isNotBlank()) {
                Spacer(GlanceModifier.height(1.dp))
                GText(c.title, style.fg, 14, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(4.dp))
            val maxRows = when {
                widget.cellsH >= 3 -> 6
                widget.cellsH >= 2 -> 4
                else -> 2
            }
            c.lines.take(maxRows).forEach { GLineRow(it, style) }
            if (c.footer.isNotBlank()) {
                Spacer(GlanceModifier.defaultWeight())
                GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun strip(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val big = widget.cellsH >= 2
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = if (big) Alignment.Top else Alignment.CenterVertically) {
            if (c.eyebrow.isNotBlank()) {
                GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
                Spacer(GlanceModifier.height(4.dp))
            }
            if (c.title.isNotBlank()) {
                GText(c.title, style.fg, 14, FontWeight.Medium, maxLines = 1)
                Spacer(GlanceModifier.height(4.dp))
            }
            val n = c.cols.size
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                c.cols.forEach { col ->
                    val bottomBig = col.top.length <= 4 && (col.bottom.any { it.isDigit() } || col.bottom.length > col.top.length)
                    val bigText = if (bottomBig) col.bottom else col.top
                    val smallText = if (bottomBig) col.top else col.bottom
                    Column(modifier = GlanceModifier.defaultWeight().padding(horizontal = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (bottomBig) {
                            if (smallText.isNotBlank()) GText(smallText, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                            GText(bigText, style.fg, if (big) (if (bigText.length > 5) 15 else 20) else 15, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                        } else {
                            GText(bigText, style.fg, if (big) (if (bigText.length > 6) 11 else 16) else 13, FontWeight.Medium, style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                            if (smallText.isNotBlank()) GText(smallText, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
                        }
                    }
                }
            }
            if (c.footer.isNotBlank()) {
                Spacer(GlanceModifier.defaultWeight())
                GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
        if (false) Text("", style = TextStyle())
    }

    @Composable
    fun grid(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val n = c.tiles.size
        val horizontal = widget.cellsW >= 4
        val cols = when {
            horizontal && (n == 4 || n == 8 || n == 12) -> 4
            horizontal -> 3
            n <= 1 -> 1
            else -> 2
        }
        val context = LocalContext.current
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (c.title.isNotBlank()) {
                GText(c.title, style.fg, 11, FontWeight.Medium, maxLines = 1)
                Spacer(GlanceModifier.height(4.dp))
            }
            val rows = c.tiles.chunked(cols)
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                rows.forEachIndexed { ri, rowTiles ->
                    if (ri > 0) Spacer(GlanceModifier.height(if (widget.cellsH >= 2) 6.dp else 4.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        rowTiles.forEach { tile ->
                            val click = if (tile.intent != null) GlanceModifier.clickable(actionStartActivity(tile.intent)) else GlanceModifier.clickable(categoryAction(context, widget.categoryKey))
                            Column(modifier = GlanceModifier.defaultWeight().then(click), horizontalAlignment = Alignment.CenterHorizontally) {
                                val iconSize = if (widget.cellsH <= 1 && horizontal) 30 else if (horizontal) 34 else 38
                                if (tile.bitmap != null) GBitmapImage(tile.bitmap, iconSize, radius = if (tile.bitmap.width == tile.bitmap.height && tile.glyph == "contact") 50 else 11)
                                else GIcon(tile.glyph.ifBlank { "star" }, style, iconSize)
                                if (tile.label.isNotBlank() && !(widget.cellsH <= 1 && horizontal)) {
                                    Spacer(GlanceModifier.height(3.dp))
                                    GText(tile.label, style.fg, 8, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                                }
                            }
                        }
                        repeat(cols - rowTiles.size) { Spacer(GlanceModifier.defaultWeight()) }
                    }
                }
            }
            if (c.footer.isNotBlank()) GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
        }
    }
}
