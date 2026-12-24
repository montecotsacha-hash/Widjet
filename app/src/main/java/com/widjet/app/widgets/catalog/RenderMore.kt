package com.widjet.app.widgets.catalog

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.LocalContext
import androidx.glance.action.clickable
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
import androidx.glance.text.TextAlign
import androidx.glance.unit.ColorProvider
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.WidgetStyle

/** Archétypes enrichis : boussole, recherche, curseur, photo, interrupteur, compteur, jeu, calculatrice, notes, listes, mois, musique. */
object RenderMore {

    @Composable
    private fun RoundButton(symbol: String, style: WidgetStyle, size: Int, filled: Boolean, modifier: GlanceModifier = GlanceModifier, click: GlanceModifier = GlanceModifier) {
        Box(
            modifier = modifier.size(size.dp).background(ColorProvider(Color(if (filled) style.accent else style.softColor()))).cornerRadius(50.dp).then(click),
            contentAlignment = Alignment.Center,
        ) {
            val color = if (filled) style.onAccent else blendColors(style.fg, style.accent, 0.25f)
            if (GlyphArt.has(symbol)) {
                GArt(symbol, color, (size * 0.58f).toInt().coerceAtLeast(9))
            } else {
                GText(symbol, color, (size * 0.5f).toInt(), FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
            }
        }
    }

    @Composable
    fun dial(style: WidgetStyle, c: WidgetContent, widget: KadWidget, fr: Boolean = true) {
        val context = LocalContext.current
        val density = context.resources.displayMetrics.density
        val wide = widget.cellsW >= 3
        val small = widget.cellsW == 1 && widget.cellsH == 1
        val heading = c.dialHeading.ifBlank { "N" }
        val label = c.eyebrow.ifBlank { if (fr) "BOUSSOLE" else "COMPASS" }
        when {
            small -> {
                val bmp = WidgetArt.compass(style, c.dialAngle, fr, (46 * density).toInt())
                Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                    Image(provider = ImageProviderCompat.of(bmp), contentDescription = null, modifier = GlanceModifier.size(46.dp), contentScale = ContentScale.Fit)
                    Spacer(GlanceModifier.height(2.dp))
                    GText(c.caption.ifBlank { heading }, style.fg, 10, FontWeight.Bold, style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                }
            }
            wide -> {
                val bmp = WidgetArt.compass(style, c.dialAngle, fr, (82 * density).toInt())
                Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Image(provider = ImageProviderCompat.of(bmp), contentDescription = null, modifier = GlanceModifier.size(82.dp), contentScale = ContentScale.Fit)
                    Spacer(GlanceModifier.width(14.dp))
                    Column {
                        GText(label, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
                        GText(heading, style.fg, 34, style.numWeight(), style.titleFamily(), maxLines = 1)
                        GText(c.caption, style.muted, 11, FontWeight.Normal, maxLines = 2)
                    }
                }
            }
            else -> {
                val bmp = WidgetArt.compass(style, c.dialAngle, fr, (108 * density).toInt())
                Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        GText(label, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                        GIcon("compass", style, 26)
                    }
                    Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                        Image(provider = ImageProviderCompat.of(bmp), contentDescription = null, modifier = GlanceModifier.size(108.dp), contentScale = ContentScale.Fit)
                        Spacer(GlanceModifier.height(6.dp))
                        GText(heading, style.fg, 22, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                        GText(c.caption, style.muted, 10, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    @Composable
    fun search(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val dark = c.variant == "g_search_dark"
        val round = c.variant == "g_search_round"
        val pill = if (dark) blendColors(style.bg, 0xFFFFFFFF.toInt(), 0.08f) else if (style.isDarkBg()) blendColors(style.bg, 0xFFFFFFFF.toInt(), 0.10f) else 0xFFFFFFFF.toInt()
        val compact = widget.cellsW <= 2
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().height(if (compact) 40.dp else 46.dp)
                    .background(ColorProvider(Color(pill))).cornerRadius(50.dp).padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (round) {
                    GArt("lens", 0xFF4285F4.toInt(), 18)
                } else {
                    GText("G", 0xFF4285F4.toInt(), if (compact) 18 else 22, FontWeight.Bold, maxLines = 1)
                }
                Spacer(GlanceModifier.width(10.dp))
                GText(c.caption, style.muted, if (compact) 11 else 13, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                GArt("mic", style.muted, 18)
                Spacer(GlanceModifier.width(8.dp))
                GArt("search", 0xFF4285F4.toInt(), 18)
            }
        }
    }

    @Composable
    fun slider(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val mini = widget.cellsW <= 1 && widget.cellsH <= 1
        if (mini) {
            Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GIcon(c.glyph, style, 20)
                Spacer(GlanceModifier.height(2.dp))
                GText(c.value, style.fg, 16, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                GText(c.title, style.muted, 8, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                Spacer(GlanceModifier.height(3.dp))
                GProgress(c.progress, style, 4)
            }
            return
        }
        val key = widget.key
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GIcon(c.glyph, style, 30)
                Spacer(GlanceModifier.width(9.dp))
                GText(c.title, style.fg, 13, FontWeight.Medium, style.titleFamily(), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                RoundButton("minus", style, 24, false, click = GlanceModifier.clickable(catalogAction(key, "vol-")))
                Spacer(GlanceModifier.width(5.dp))
                GText(c.value, style.accent, 13, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.width(42.dp))
                Spacer(GlanceModifier.width(5.dp))
                RoundButton("plus", style, 24, true, click = GlanceModifier.clickable(catalogAction(key, "vol+")))
            }
            Spacer(GlanceModifier.height(7.dp))
            GProgress(c.progress, style, 6)
        }
    }

    @Composable
    fun photo(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val mini = widget.cellsW == 1 && widget.cellsH == 1
        val polaroid = c.variant == "polaroid"
        val gallery = c.variant == "gallery"
        if (polaroid) {
            Column(modifier = GlanceModifier.fillMaxSize().background(ColorProvider(Color(0xFFFAF7F0.toInt()))).cornerRadius(12.dp).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight().cornerRadius(6.dp), contentAlignment = Alignment.Center) {
                    PhotoArea(style, c.photo, modifier = GlanceModifier.fillMaxSize().cornerRadius(6.dp))
                }
                Spacer(GlanceModifier.height(5.dp))
                GText(c.caption, 0xFF2D2823.toInt(), 12, FontWeight.Medium, FontFamily.Serif, TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
            }
            return
        }
        Box(modifier = GlanceModifier.fillMaxSize().cornerRadius(if (mini) 8.dp else 6.dp)) {
            PhotoArea(style, c.photo, modifier = GlanceModifier.fillMaxSize())
            if (!mini && c.caption.isNotBlank()) {
                Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Bottom) {
                    Column(
                        modifier = GlanceModifier.fillMaxWidth().background(ColorProvider(Color(0x99000000.toInt()))).padding(horizontal = 9.dp, vertical = 6.dp),
                    ) {
                        GText(c.caption, 0xFFFFFFFF.toInt(), if (gallery) 13 else 13, FontWeight.Medium, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                        if (c.sub.isNotBlank() && !gallery) GText(c.sub, 0xE6FFFFFF.toInt(), 9, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                    }
                }
            }
            if (gallery && c.photo == null) {
                Row(modifier = GlanceModifier.fillMaxSize().padding(8.dp), verticalAlignment = Alignment.Bottom) {
                    val context = LocalContext.current
                    val density = context.resources.displayMetrics.density
                    val thumb = WidgetArt.landscape(style, (64 * density).toInt(), (64 * density).toInt())
                    repeat(3) { i ->
                        Box(modifier = GlanceModifier.size(40.dp).cornerRadius(8.dp), contentAlignment = Alignment.Center) {
                            Image(provider = ImageProviderCompat.of(thumb), contentDescription = null, modifier = GlanceModifier.fillMaxSize().cornerRadius(8.dp), contentScale = ContentScale.Crop)
                            if (i == 0) {
                                Box(modifier = GlanceModifier.fillMaxSize().background(ColorProvider(Color(0x33000000))).cornerRadius(8.dp)) {}
                            }
                        }
                        if (i < 2) Spacer(GlanceModifier.width(6.dp))
                    }
                }
            }
        }
    }

    @Composable
    private fun PhotoArea(style: WidgetStyle, photo: Bitmap?, modifier: GlanceModifier) {
        if (photo != null) {
            Image(
                provider = ImageProviderCompat.of(photo),
                contentDescription = null,
                modifier = modifier,
                contentScale = ContentScale.Crop,
            )
        } else {
            val context = LocalContext.current
            val density = context.resources.displayMetrics.density
            val art = WidgetArt.landscape(style, (420 * density).toInt().coerceAtMost(900), (420 * density).toInt().coerceAtMost(900))
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Image(
                    provider = ImageProviderCompat.of(art),
                    contentDescription = null,
                    modifier = GlanceModifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }

    @Composable
    fun toggle(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            GIcon(c.glyph.ifBlank { "star" }, style, 30, filled = c.active)
            Spacer(GlanceModifier.width(7.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                GText(c.title, style.fg, 12, FontWeight.Medium, style.titleFamily(), maxLines = 1)
                GText(c.caption, if (c.active) style.accent else style.muted, 10, FontWeight.Medium, maxLines = 1)
            }
            Spacer(GlanceModifier.width(3.dp))
            Box(
                modifier = GlanceModifier.width(36.dp).height(22.dp).background(ColorProvider(Color(if (c.active) style.accent else style.softColor()))).cornerRadius(50.dp).padding(3.dp),
                contentAlignment = if (c.active) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(modifier = GlanceModifier.size(16.dp).background(ColorProvider(Color(if (c.active) 0xFFFFFFFF.toInt() else blendColors(style.bg, style.fg, 0.45f)))).cornerRadius(50.dp)) {}
            }
        }
    }

    @Composable
    fun counter(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val mini = widget.cellsW == 1 && widget.cellsH == 1
        val horiz = c.horizontal && widget.cellsH == 1
        if (mini) {
            Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GText(c.value, style.fg, if (c.value.length > 3) 20 else 28, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                GText(c.caption, style.muted, 8, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
            }
            return
        }
        if (horiz) {
            Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    if (c.title.isNotBlank()) GText(c.title, style.muted, 9, FontWeight.Medium, maxLines = 1)
                    GText(c.value, style.fg, 26, style.numWeight(), style.titleFamily(), maxLines = 1)
                    if (c.caption.isNotBlank()) GText(c.caption, style.muted, 9, FontWeight.Normal, maxLines = 1)
                }
                if (c.buttons) {
                    RoundButton("minus", style, 30, false, click = GlanceModifier.clickable(catalogAction(widget.key, "counter-")))
                    Spacer(GlanceModifier.width(7.dp))
                    RoundButton("plus", style, 30, true, click = GlanceModifier.clickable(catalogAction(widget.key, "counter+")))
                } else {
                    Box(modifier = GlanceModifier.background(ColorProvider(Color(style.accent))).cornerRadius(50.dp).padding(horizontal = 14.dp, vertical = 7.dp)) {
                        GText("+1", style.onAccent, 13, FontWeight.Bold, maxLines = 1)
                    }
                }
            }
            return
        }
        Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            val header = c.eyebrow.ifBlank { c.title }
            if (header.isNotBlank()) GText(header, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GText(c.value, style.fg, if (c.value.length > 3) 34 else 42, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                if (c.caption.isNotBlank()) GText(c.caption, style.muted, 10, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
            }
            if (c.buttons) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    RoundButton("minus", style, 34, false, click = GlanceModifier.clickable(catalogAction(widget.key, "counter-")))
                    Spacer(GlanceModifier.defaultWeight())
                    RoundButton("plus", style, 34, true, click = GlanceModifier.clickable(catalogAction(widget.key, "counter+")))
                }
            } else {
                Box(modifier = GlanceModifier.background(ColorProvider(Color(style.accent))).cornerRadius(50.dp).padding(horizontal = 18.dp, vertical = 6.dp)) {
                    GText("+1", style.onAccent, 12, FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }

    @Composable
    fun game(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        if (widget.cellsW >= 4) {
            Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                GIcon(c.glyph.ifBlank { "dice" }, style, 34)
                Spacer(GlanceModifier.width(7.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    GText(c.value, style.fg, if (c.value.length > 16) 12 else if (c.value.length > 12) 15 else 20, style.numWeight(), style.titleFamily(), maxLines = 1)
                    GText(c.caption, style.muted, 9, FontWeight.Normal, maxLines = 1)
                }
                Spacer(GlanceModifier.width(5.dp))
                if (c.sub.isNotBlank()) {
                    Box(modifier = GlanceModifier.background(ColorProvider(Color(style.accent))).cornerRadius(50.dp).padding(horizontal = 9.dp, vertical = 5.dp)) {
                        GText(c.sub, style.onAccent, 10, FontWeight.Medium, maxLines = 1)
                    }
                }
            }
            return
        }
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.eyebrow, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                GIcon(c.glyph.ifBlank { "dice" }, style, 32)
            }
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GText(c.value, style.fg, if (c.value.length > 9) 20 else if (c.value.length > 5) 26 else 34, style.numWeight(), style.titleFamily(), TextAlign.Center, 2, GlanceModifier.fillMaxWidth())
                Spacer(GlanceModifier.height(4.dp))
                GText(c.caption, style.muted, 10, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
            }
            Box(
                modifier = GlanceModifier.fillMaxWidth().background(ColorProvider(Color(style.accent))).cornerRadius(50.dp).padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                GText(c.sub.ifBlank { "+" }, style.onAccent, 12, FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
            }
        }
    }

    @Composable
    fun calc(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val wide = widget.cellsW >= 4
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (wide) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    GText(c.title, style.muted, 10, FontWeight.Medium, style.titleFamily(), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                    GText(c.value, style.fg, 22, style.numWeight(), style.titleFamily(), TextAlign.End, maxLines = 1)
                }
            } else {
                GText(c.title, style.fg, 13, FontWeight.Medium, style.titleFamily(), maxLines = 1)
                if (c.value.isNotBlank()) GText(c.value, style.accent, 10, style.numWeight(), style.titleFamily(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(5.dp))
            val rows = c.keys.take(if (widget.cellsH >= 2) 4 else 2)
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                rows.forEachIndexed { ri, rowKeys ->
                    if (ri > 0) Spacer(GlanceModifier.height(3.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        rowKeys.forEachIndexed { ci, key ->
                            val op = ci == rowKeys.size - 1 || key == "="
                            if (ci > 0) Spacer(GlanceModifier.width(3.dp))
                            Box(
                                modifier = GlanceModifier.defaultWeight().fillMaxHeight().background(ColorProvider(Color(if (op) style.accent else style.softColor()))).cornerRadius(8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                GText(key, if (op) style.onAccent else style.fg, if (wide) 13 else 12, FontWeight.Medium, align = TextAlign.Center, maxLines = 1)
                            }
                        }
                    }
                }
            }
            if (!wide && c.footer.isNotBlank()) {
                Spacer(GlanceModifier.height(4.dp))
                GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun note(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val big = widget.cellsH >= 2
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (c.eyebrow.isNotBlank()) GText(c.eyebrow, style.accent, 9, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
            if (c.title.isNotBlank()) {
                Spacer(GlanceModifier.height(1.dp))
                GText(c.title, style.fg, if (big) 15 else 13, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            }
            Spacer(GlanceModifier.height(5.dp))
            if (c.items.isNotEmpty()) {
                Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                    c.items.take(if (big) 6 else 2).forEach { item ->
                        Row(modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            GText("•", style.accent, 11, FontWeight.Bold, maxLines = 1)
                            Spacer(GlanceModifier.width(6.dp))
                            GText(item.label, style.fg, if (big) 12 else 10, FontWeight.Normal, maxLines = 1)
                        }
                    }
                }
            } else {
                GText(c.text, style.fg, if (big) 12 else 11, FontWeight.Normal, maxLines = if (big) 7 else 2, modifier = GlanceModifier.fillMaxWidth().defaultWeight())
            }
            if (c.footer.isNotBlank()) GText(c.footer, style.muted, 9, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
        }
    }

    @Composable
    fun checklist(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val horizontal = c.horizontal && widget.cellsH <= 1
        if (horizontal) {
            Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.title, style.fg, 13, FontWeight.Medium, style.titleFamily(), maxLines = 1)
                Spacer(GlanceModifier.height(7.dp))
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    c.items.take(4).forEach { item ->
                        val checked = item.active
                        Row(
                            modifier = GlanceModifier.defaultWeight().clickable(catalogAction(widget.key, "toggleitem:${item.value}")).padding(end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = GlanceModifier.size(13.dp).background(ColorProvider(Color(if (checked) style.accent else style.softColor()))).cornerRadius(4.dp), contentAlignment = Alignment.Center) {
                                if (checked) GArt("check", style.onAccent, 8)
                            }
                            Spacer(GlanceModifier.width(3.dp))
                            GText(item.label, if (checked) style.muted else style.fg, 8, FontWeight.Medium, maxLines = 1)
                        }
                    }
                }
            }
            return
        }
        Column(modifier = GlanceModifier.fillMaxSize()) {
            GText(c.title, style.fg, 14, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            Spacer(GlanceModifier.height(6.dp))
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                c.items.take(if (widget.cellsH >= 2) 7 else 4).forEach { item ->
                    val checked = item.active
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().clickable(catalogAction(widget.key, "toggleitem:${item.value}")).padding(vertical = 2.5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = GlanceModifier.size(15.dp).background(ColorProvider(Color(if (checked) style.accent else style.softColor()))).cornerRadius(5.dp), contentAlignment = Alignment.Center) {
                            if (checked) GArt("check", style.onAccent, 10)
                        }
                        Spacer(GlanceModifier.width(8.dp))
                        GText(item.label, if (checked) style.muted else style.fg, if (widget.cellsW >= 4) 11 else 11, FontWeight.Medium, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                    }
                }
            }
            if (c.footer.isNotBlank()) GText(c.footer, style.muted, 9, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
        }
    }

    @Composable
    fun month(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            GText(c.title.replaceFirstChar { it.uppercase() }, style.fg, 14, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            Spacer(GlanceModifier.height(5.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                c.cols.forEach { col ->
                    GText(col.top, style.muted, 9, FontWeight.Medium, FontFamily.Monospace, TextAlign.Center, 1, GlanceModifier.defaultWeight())
                }
            }
            Spacer(GlanceModifier.height(2.dp))
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                c.items.forEach { week ->
                    val cells = week.label.split("|")
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        for (i in 0 until 7) {
                            val raw = cells.getOrNull(i).orEmpty()
                            val isToday = raw.startsWith("[") && raw.endsWith("]")
                            val day = raw.removePrefix("[").removeSuffix("]")
                            Box(modifier = GlanceModifier.defaultWeight().fillMaxHeight(), contentAlignment = Alignment.Center) {
                                if (isToday) {
                                    Box(modifier = GlanceModifier.size(24.dp).background(ColorProvider(Color(style.accent))).cornerRadius(50.dp), contentAlignment = Alignment.Center) {
                                        GText(day, style.onAccent, 10, FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
                                    }
                                } else if (day.isNotBlank()) {
                                    GText(day, style.fg, 10, FontWeight.Medium, align = TextAlign.Center, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun Artwork(style: WidgetStyle, photo: Bitmap?, size: Int, radius: Int = 12) {
        if (photo != null) {
            GBitmapImage(photo, size, radius = radius)
        } else {
            Box(modifier = GlanceModifier.size(size.dp).background(ColorProvider(Color(style.softColor()))).cornerRadius(radius.dp), contentAlignment = Alignment.Center) {
                GArt("music", style.accent, (size * 0.46f).toInt())
            }
        }
    }

    @Composable
    private fun MusicControls(style: WidgetStyle, c: WidgetContent, widget: KadWidget, size: Int) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundButton("prev", style, size, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_prev")))
            Spacer(GlanceModifier.width(7.dp))
            RoundButton(if (c.active) "pause" else "play", style, size + 6, true, click = GlanceModifier.clickable(catalogAction(widget.key, "music_toggle")))
            Spacer(GlanceModifier.width(7.dp))
            RoundButton("next", style, size, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_next")))
        }
    }

    @Composable
    fun music(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val layout = widget.layoutKey
        when (layout) {
            "music_card" -> {
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(style, c.photo, 72, 16)
                        Spacer(GlanceModifier.width(12.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
                            GText(c.title, style.fg, 16, FontWeight.Bold, style.titleFamily(), maxLines = 1)
                            GText(c.caption, style.muted, 10, FontWeight.Normal, maxLines = 1)
                            Spacer(GlanceModifier.height(6.dp))
                            GProgress(c.progress, style, 5)
                            Spacer(GlanceModifier.height(8.dp))
                            MusicControls(style, c, widget, 26)
                        }
                    }
                }
            }
            "music_mini" -> {
                Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Artwork(style, c.photo, 34, 9)
                    Spacer(GlanceModifier.width(6.dp))
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        GText(c.title, style.fg, 10, FontWeight.Medium, maxLines = 1)
                        GText(c.caption, style.muted, 8, FontWeight.Normal, maxLines = 1)
                        Spacer(GlanceModifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RoundButton("prev", style, 17, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_prev")))
                            Spacer(GlanceModifier.width(2.dp))
                            RoundButton(if (c.active) "pause" else "play", style, 21, true, click = GlanceModifier.clickable(catalogAction(widget.key, "music_toggle")))
                            Spacer(GlanceModifier.width(2.dp))
                            RoundButton("next", style, 17, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_next")))
                        }
                    }
                }
            }
            "music_wave" -> {
                Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                    Artwork(style, c.photo, 64, 16)
                    Spacer(GlanceModifier.height(8.dp))
                    GText(c.title, style.fg, 13, FontWeight.Bold, style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                    GText(c.caption, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                    Spacer(GlanceModifier.height(6.dp))
                    MusicControls(style, c, widget, 22)
                    Spacer(GlanceModifier.height(6.dp))
                    GProgress(c.progress, style, 4)
                }
            }
            else -> {
                Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(style, c.photo, 42, 10)
                        Spacer(GlanceModifier.width(9.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            GText(c.title, style.fg, 12, FontWeight.Medium, maxLines = 1)
                            GText(c.caption, style.muted, 9, FontWeight.Normal, maxLines = 1)
                        }
                        Spacer(GlanceModifier.width(6.dp))
                        RoundButton("prev", style, 22, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_prev")))
                        Spacer(GlanceModifier.width(5.dp))
                        RoundButton(if (c.active) "pause" else "play", style, 28, true, click = GlanceModifier.clickable(catalogAction(widget.key, "music_toggle")))
                        Spacer(GlanceModifier.width(5.dp))
                        RoundButton("next", style, 22, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_next")))
                    }
                    Spacer(GlanceModifier.height(4.dp))
                    GProgress(c.progress, style, 4)
                }
            }
        }
    }
}

/** Petit adaptateur pour construire un ImageProvider à partir d'un bitmap sans ambiguïté d'import. */
object ImageProviderCompat {
    fun of(bitmap: Bitmap): androidx.glance.ImageProvider = androidx.glance.ImageProvider(bitmap)
}
