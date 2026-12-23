package com.widjet.app.widgets.catalog

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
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
            GText(symbol, if (filled) style.onAccent else style.fg, (size * 0.48f).toInt(), FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
        }
    }

    @Composable
    fun dial(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val wide = widget.cellsW >= 3
        val small = widget.cellsW == 1 && widget.cellsH == 1
        if (wide) {
            Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                GIcon("compass", style, 52)
                Spacer(GlanceModifier.width(14.dp))
                Column {
                    GText(c.dialHeading, style.fg, 28, style.numWeight(), style.titleFamily(), maxLines = 1)
                    GText(c.caption, style.muted, 10, FontWeight.Normal, maxLines = 1)
                    GText(if (c.caption.contains("°")) "BOUSSOLE" else "COMPASS", style.accent, 7, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
                }
            }
        } else if (small) {
            Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GIcon("compass", style, 28)
                Spacer(GlanceModifier.height(2.dp))
                GText(c.caption, style.fg, 8, FontWeight.Medium, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        } else {
            Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                if (c.eyebrow.isNotBlank()) {
                    GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                }
                GIcon("compass", style, 52)
                Spacer(GlanceModifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GText(c.dialHeading, style.fg, 17, style.numWeight(), style.titleFamily(), maxLines = 1)
                    Spacer(GlanceModifier.width(6.dp))
                    GText(c.caption, style.muted, 10, FontWeight.Medium, maxLines = 1)
                }
            }
        }
    }

    @Composable
    fun search(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val dark = c.variant == "g_search_dark"
        val pill = if (dark) blendColors(style.bg, 0xFFFFFFFF.toInt(), 0.08f) else if (style.isDarkBg()) blendColors(style.bg, 0xFFFFFFFF.toInt(), 0.10f) else 0xFFFFFFFF.toInt()
        val compact = widget.cellsW <= 2
        Box(modifier = GlanceModifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Row(
                modifier = GlanceModifier.fillMaxWidth().height(if (compact) 38.dp else 44.dp)
                    .background(ColorProvider(Color(pill))).cornerRadius(50.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GText("G", 0xFF4285F4.toInt(), if (compact) 16 else 20, FontWeight.Bold, maxLines = 1)
                Spacer(GlanceModifier.width(8.dp))
                GText(c.caption, style.muted, if (compact) 10 else 12, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                if (!compact) {
                    GText("🎤", style.muted, 13, FontWeight.Normal, maxLines = 1)
                    Spacer(GlanceModifier.width(5.dp))
                }
                GText("🔍", 0xFF4285F4.toInt(), 12, FontWeight.Normal, maxLines = 1)
            }
        }
    }

    @Composable
    fun slider(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val mini = widget.cellsW <= 1 && widget.cellsH <= 1
        if (mini) {
            Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GIcon(c.glyph, style, 22)
                Spacer(GlanceModifier.height(2.dp))
                GText(c.value, style.fg, 16, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                GText(c.title, style.muted, 7, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                Spacer(GlanceModifier.height(4.dp))
                GProgress(c.progress, style, 5)
            }
            return
        }
        val key = widget.key
        Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GIcon(c.glyph, style, 28)
                Spacer(GlanceModifier.width(8.dp))
                GText(c.title, style.fg, 12, FontWeight.Medium, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                RoundButton("−", style, 22, false, click = GlanceModifier.clickable(catalogAction(key, "vol-")))
                Spacer(GlanceModifier.width(6.dp))
                GText(c.value, style.accent, 13, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.width(40.dp))
                Spacer(GlanceModifier.width(6.dp))
                RoundButton("+", style, 22, true, click = GlanceModifier.clickable(catalogAction(key, "vol+")))
            }
            Spacer(GlanceModifier.height(6.dp))
            GProgress(c.progress, style, 5)
        }
    }

    @Composable
    fun photo(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val mini = widget.cellsW == 1 && widget.cellsH == 1
        val polaroid = c.variant == "polaroid"
        val gallery = c.variant == "gallery"
        if (polaroid) {
            Column(modifier = GlanceModifier.fillMaxSize().background(ColorProvider(Color(0xFFFAF7F0.toInt()))).cornerRadius(12.dp).padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), contentAlignment = Alignment.Center) {
                    PhotoArea(style, c.photo, modifier = GlanceModifier.fillMaxSize().cornerRadius(6.dp), iconSize = 40)
                }
                Spacer(GlanceModifier.height(4.dp))
                GText(c.caption, 0xFF2D2823.toInt(), 12, FontWeight.Medium, FontFamily.Serif, TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
            }
            return
        }
        Box(modifier = GlanceModifier.fillMaxSize()) {
            PhotoArea(style, c.photo, modifier = GlanceModifier.fillMaxSize(), iconSize = if (mini) 26 else 42)
            if (!mini && c.caption.isNotBlank()) {
                Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.Bottom) {
                    Column(
                        modifier = GlanceModifier.fillMaxWidth().background(ColorProvider(Color(0x88000000.toInt()))).padding(horizontal = 8.dp, vertical = 5.dp),
                    ) {
                        GText(c.caption, 0xFFFFFFFF.toInt(), if (gallery) 12 else 13, FontWeight.Medium, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                        if (c.sub.isNotBlank() && !gallery) GText(c.sub, 0xE0FFFFFF.toInt(), 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
                    }
                }
            }
            if (gallery && c.photo == null) {
                Row(modifier = GlanceModifier.fillMaxWidth().padding(5.dp), ) {
                    repeat(3) { i ->
                        Box(modifier = GlanceModifier.size(38.dp).background(ColorProvider(Color(0x66FFFFFF))).cornerRadius(8.dp), contentAlignment = Alignment.Center) {
                            GText("📷", 0xFFFFFFFF.toInt(), 16, FontWeight.Normal, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun PhotoArea(style: WidgetStyle, photo: Bitmap?, modifier: GlanceModifier, iconSize: Int) {
        if (photo != null) {
            Image(
                provider = ImageProvider(photo),
                contentDescription = null,
                modifier = modifier,
                contentScale = androidx.glance.layout.ContentScale.Crop,
            )
        } else {
            Box(modifier = modifier.background(ColorProvider(Color(blendColors(style.accent, style.fg, 0.35f)))), contentAlignment = Alignment.Center) {
                GText("📷", 0xFFFFFFFF.toInt(), iconSize, FontWeight.Normal, align = TextAlign.Center, maxLines = 1)
            }
        }
    }

    @Composable
    fun toggle(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            GIcon(c.glyph.ifBlank { "star" }, style, 38, filled = c.active)
            Spacer(GlanceModifier.width(9.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                GText(c.title, style.fg, 12, FontWeight.Medium, style.titleFamily(), maxLines = 1)
                GText(c.caption, if (c.active) style.accent else style.muted, 9, FontWeight.Medium, maxLines = 1)
            }
            Spacer(GlanceModifier.width(6.dp))
            Box(
                modifier = GlanceModifier.width(38.dp).height(21.dp).background(ColorProvider(Color(if (c.active) style.accent else style.softColor()))).cornerRadius(50.dp).padding(2.dp),
                contentAlignment = if (c.active) Alignment.CenterEnd else Alignment.CenterStart,
            ) {
                Box(modifier = GlanceModifier.size(17.dp).background(ColorProvider(Color(if (c.active) 0xFFFFFFFF.toInt() else style.bg))).cornerRadius(50.dp)) {}
            }
        }
    }

    @Composable
    fun counter(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val mini = widget.cellsW == 1 && widget.cellsH == 1
        val horiz = c.horizontal && widget.cellsH == 1
        if (mini) {
            Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GText(c.value, style.fg, 24, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                GText(c.caption, style.muted, 8, FontWeight.Normal, align = TextAlign.Center, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
            return
        }
        if (horiz) {
            Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    if (c.title.isNotBlank()) GText(c.title, style.muted, 9, FontWeight.Medium, maxLines = 1)
                    GText(c.value, style.fg, 24, style.numWeight(), style.titleFamily(), maxLines = 1)
                    if (c.caption.isNotBlank()) GText(c.caption, style.muted, 8, FontWeight.Normal, maxLines = 1)
                }
                if (c.buttons) {
                    RoundButton("−", style, 28, false, click = GlanceModifier.clickable(catalogAction(widget.key, "counter-")))
                    Spacer(GlanceModifier.width(7.dp))
                    RoundButton("+", style, 28, true, click = GlanceModifier.clickable(catalogAction(widget.key, "counter+")))
                } else {
                    RoundButton("+", style, 28, true)
                }
            }
            return
        }
        Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            if (c.title.isNotBlank() && c.eyebrow.isBlank()) GText(c.title, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            if (c.eyebrow.isNotBlank()) GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GText(c.value, style.fg, if (c.value.length > 3) 30 else 38, style.numWeight(), style.titleFamily(), TextAlign.Center, 1, GlanceModifier.fillMaxWidth())
                if (c.caption.isNotBlank()) GText(c.caption, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
            }
            if (c.buttons) {
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    RoundButton("−", style, 32, false, click = GlanceModifier.clickable(catalogAction(widget.key, "counter-")))
                    Spacer(GlanceModifier.defaultWeight())
                    RoundButton("+", style, 32, true, click = GlanceModifier.clickable(catalogAction(widget.key, "counter+")))
                }
            } else {
                Box(modifier = GlanceModifier.background(ColorProvider(Color(style.softColor()))).cornerRadius(50.dp).padding(horizontal = 14.dp, vertical = 4.dp).clickable(catalogAction(widget.key, "counter+"))) {
                    GText("+1", style.accent, 11, FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }

    @Composable
    fun game(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        if (widget.cellsW >= 4) {
            Row(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                GIcon(c.glyph, style, 44)
                Spacer(GlanceModifier.width(12.dp))
                Column {
                    GText(c.value, style.fg, 17, style.numWeight(), style.titleFamily(), maxLines = 1)
                    GText(c.caption, style.muted, 9, FontWeight.Normal, maxLines = 1)
                }
            }
            return
        }
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.eyebrow, style.accent, 7, FontWeight.Medium, FontFamily.Monospace, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                GIcon(c.glyph, style, 26)
            }
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                GText(c.value, style.fg, if (c.value.length > 8) 19 else 25, style.numWeight(), style.titleFamily(), TextAlign.Center, 2, GlanceModifier.fillMaxWidth())
                Spacer(GlanceModifier.height(2.dp))
                GText(c.caption, style.muted, 9, FontWeight.Normal, align = TextAlign.Center, maxLines = 2, modifier = GlanceModifier.fillMaxWidth())
            }
            Box(modifier = GlanceModifier.fillMaxWidth().background(ColorProvider(Color(style.softColor()))).cornerRadius(50.dp).padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
                GText("＋", style.accent, 12, FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
            }
        }
    }

    @Composable
    fun calc(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val wide = widget.cellsW >= 4
        Column(modifier = GlanceModifier.fillMaxSize()) {
            Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.title, if (wide) style.muted else style.fg, if (wide) 9 else 13, FontWeight.Medium, style.titleFamily(), maxLines = 1, modifier = GlanceModifier.defaultWeight())
                if (c.value.isNotBlank()) GText(c.value, style.fg, if (wide) 20 else 14, style.numWeight(), style.titleFamily(), TextAlign.End, maxLines = 1)
            }
            Spacer(GlanceModifier.height(4.dp))
            val rows = c.keys.take(if (widget.cellsH >= 2) 4 else 2)
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                rows.forEachIndexed { ri, rowKeys ->
                    if (ri > 0) Spacer(GlanceModifier.height(3.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        rowKeys.forEachIndexed { ci, key ->
                            val op = ci == rowKeys.size - 1 || key == "="
                            if (ci > 0) Spacer(GlanceModifier.width(3.dp))
                            Box(
                                modifier = GlanceModifier.defaultWeight().fillMaxHeight().background(ColorProvider(Color(if (op) style.accent else style.softColor()))).cornerRadius(7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                GText(key, if (op) style.onAccent else style.fg, if (wide) 12 else 11, FontWeight.Medium, align = TextAlign.Center, maxLines = 1)
                            }
                        }
                    }
                }
            }
            if (!wide && c.footer.isNotBlank()) {
                Spacer(GlanceModifier.height(3.dp))
                GText(c.footer, style.muted, 7, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
            }
        }
    }

    @Composable
    fun note(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val big = widget.cellsH >= 2
        Column(modifier = GlanceModifier.fillMaxSize()) {
            if (c.eyebrow.isNotBlank()) GText(c.eyebrow, style.accent, 8, FontWeight.Medium, FontFamily.Monospace, maxLines = 1)
            if (c.title.isNotBlank()) GText(c.title, style.fg, if (big) 14 else 12, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            if (c.text.isNotBlank()) {
                Spacer(GlanceModifier.height(2.dp))
                GText(c.text, style.fg, if (big) 10 else 9, FontWeight.Normal, maxLines = if (big) 7 else 2, modifier = GlanceModifier.fillMaxWidth().defaultWeight())
            } else {
                Spacer(GlanceModifier.defaultWeight())
            }
            if (c.footer.isNotBlank()) GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
        }
    }

    @Composable
    fun checklist(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val horizontal = c.horizontal && widget.cellsH <= 1
        if (horizontal) {
            Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                GText(c.title, style.fg, 12, FontWeight.Medium, maxLines = 1)
                Spacer(GlanceModifier.height(6.dp))
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    c.items.forEach { item ->
                        val checked = item.active
                        Row(
                            modifier = GlanceModifier.defaultWeight().clickable(catalogAction(widget.key, "toggleitem:${item.value}")).padding(end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = GlanceModifier.size(13.dp).background(ColorProvider(Color(if (checked) style.accent else style.softColor()))).cornerRadius(4.dp), contentAlignment = Alignment.Center) {
                                if (checked) GText("✓", style.onAccent, 8, FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
                            }
                            Spacer(GlanceModifier.width(4.dp))
                            GText(item.label, if (checked) style.muted else style.fg, 8, FontWeight.Medium, maxLines = 1)
                        }
                    }
                }
            }
            return
        }
        Column(modifier = GlanceModifier.fillMaxSize()) {
            GText(c.title, style.fg, 13, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            Spacer(GlanceModifier.height(4.dp))
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                c.items.forEach { item ->
                    val checked = item.active
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().clickable(catalogAction(widget.key, "toggleitem:${item.value}")).padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(modifier = GlanceModifier.size(14.dp).background(ColorProvider(Color(if (checked) style.accent else style.softColor()))).cornerRadius(4.dp), contentAlignment = Alignment.Center) {
                            if (checked) GText("✓", style.onAccent, 9, FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
                        }
                        Spacer(GlanceModifier.width(7.dp))
                        GText(item.label, if (checked) style.muted else style.fg, 10, FontWeight.Medium, maxLines = 1, modifier = GlanceModifier.defaultWeight())
                    }
                }
            }
            if (c.footer.isNotBlank()) GText(c.footer, style.muted, 8, FontWeight.Normal, maxLines = 1, modifier = GlanceModifier.fillMaxWidth())
        }
    }

    @Composable
    fun month(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        Column(modifier = GlanceModifier.fillMaxSize()) {
            GText(c.title.replaceFirstChar { it.uppercase() }, style.fg, 13, FontWeight.Medium, style.titleFamily(), maxLines = 1)
            Spacer(GlanceModifier.height(4.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                c.cols.forEach { col ->
                    GText(col.top, style.muted, 8, FontWeight.Medium, FontFamily.Monospace, TextAlign.Center, 1, GlanceModifier.defaultWeight())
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
                                    Box(modifier = GlanceModifier.size(22.dp).background(ColorProvider(Color(style.accent))).cornerRadius(50.dp), contentAlignment = Alignment.Center) {
                                        GText(day, style.onAccent, 9, FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
                                    }
                                } else if (day.isNotBlank()) {
                                    GText(day, style.fg, 9, FontWeight.Medium, align = TextAlign.Center, maxLines = 1)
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
        if (photo != null) GBitmapImage(photo, size, radius = radius)
        else Box(modifier = GlanceModifier.size(size.dp).background(ColorProvider(Color(style.softColor()))).cornerRadius(radius.dp), contentAlignment = Alignment.Center) {
            GText("♫", style.accent, (size * 0.42f).toInt(), FontWeight.Bold, align = TextAlign.Center, maxLines = 1)
        }
    }

    @Composable
    private fun MusicControls(style: WidgetStyle, c: WidgetContent, widget: KadWidget, size: Int) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundButton("⏮", style, size, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_prev")))
            Spacer(GlanceModifier.width(7.dp))
            RoundButton(if (c.active) "⏸" else "▶", style, size + 6, true, click = GlanceModifier.clickable(catalogAction(widget.key, "music_toggle")))
            Spacer(GlanceModifier.width(7.dp))
            RoundButton("⏭", style, size, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_next")))
        }
    }

    @Composable
    fun music(style: WidgetStyle, c: WidgetContent, widget: KadWidget) {
        val layout = widget.layoutKey
        when (layout) {
            "music_card" -> {
                Column(modifier = GlanceModifier.fillMaxSize()) {
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(style, c.photo, 76, 16)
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
                Column(modifier = GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Row(modifier = GlanceModifier.fillMaxWidth().defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                        Artwork(style, c.photo, 44, 10)
                        Spacer(GlanceModifier.width(8.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            GText(c.title, style.fg, 11, FontWeight.Medium, maxLines = 1)
                            GText(c.caption, style.muted, 8, FontWeight.Normal, maxLines = 1)
                            Spacer(GlanceModifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RoundButton("⏮", style, 20, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_prev")))
                                Spacer(GlanceModifier.width(4.dp))
                                RoundButton(if (c.active) "⏸" else "▶", style, 24, true, click = GlanceModifier.clickable(catalogAction(widget.key, "music_toggle")))
                                Spacer(GlanceModifier.width(4.dp))
                                RoundButton("⏭", style, 20, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_next")))
                            }
                        }
                    }
                    Spacer(GlanceModifier.height(4.dp))
                    GProgress(c.progress, style, 4)
                }
            }
            "music_wave" -> {
                Column(modifier = GlanceModifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalAlignment = Alignment.CenterVertically) {
                    Artwork(style, c.photo, 68, 16)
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
                        Artwork(style, c.photo, 44, 10)
                        Spacer(GlanceModifier.width(8.dp))
                        Column(modifier = GlanceModifier.defaultWeight()) {
                            GText(c.title, style.fg, 12, FontWeight.Medium, maxLines = 1)
                            GText(c.caption, style.muted, 9, FontWeight.Normal, maxLines = 1)
                        }
                        Spacer(GlanceModifier.width(6.dp))
                        RoundButton("⏮", style, 20, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_prev")))
                        Spacer(GlanceModifier.width(4.dp))
                        RoundButton(if (c.active) "⏸" else "▶", style, 26, true, click = GlanceModifier.clickable(catalogAction(widget.key, "music_toggle")))
                        Spacer(GlanceModifier.width(4.dp))
                        RoundButton("⏭", style, 20, false, click = GlanceModifier.clickable(catalogAction(widget.key, "music_next")))
                    }
                    Spacer(GlanceModifier.height(4.dp))
                    GProgress(c.progress, style, 4)
                }
            }
        }
    }
}
