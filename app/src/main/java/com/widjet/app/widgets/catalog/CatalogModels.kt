package com.widjet.app.widgets.catalog

import android.content.Intent
import android.graphics.Bitmap

/** Petites briques de contenu partagées par tous les widgets Glance du catalogue Kadrel. */
data class CLine(val label: String, val value: String = "", val active: Boolean = false)

data class CCol(val top: String, val bottom: String = "")

data class CTile(
    val label: String = "",
    val glyph: String = "",
    val tint: String = "",
    val intent: Intent? = null,
    val bitmap: Bitmap? = null,
    val action: String = "",
)

data class WidgetContent(
    var eyebrow: String = "",
    var title: String = "",
    var value: String = "",
    var caption: String = "",
    var footer: String = "",
    var glyph: String = "",
    var label: String = "",
    var sub: String = "",
    var progress: Float? = null,
    var active: Boolean = false,
    var lines: List<CLine> = emptyList(),
    var cols: List<CCol> = emptyList(),
    var tiles: List<CTile> = emptyList(),
    var items: List<CLine> = emptyList(),
    var text: String = "",
    var keys: List<List<String>> = emptyList(),
    var bigIcon: Boolean = false,
    var horizontal: Boolean = false,
    var tap: Boolean = false,
    var buttons: Boolean = false,
    var dialAngle: Float = 0f,
    var dialHeading: String = "N",
    var photo: Bitmap? = null,
    var iconBitmap: Bitmap? = null,
    var mainIntent: Intent? = null,
    var action: String = "",
    var variant: String = "",
)

object Glyphs {
    fun symbol(glyph: String): String = when (glyph) {
        "sun" -> "☀"
        "cloud" -> "☁"
        "moon" -> "🌙"
        "battery" -> "🔋"
        "calendar" -> "📅"
        "music" -> "♫"
        "steps" -> "👟"
        "compass" -> "🧭"
        "storage" -> "💾"
        "screen" -> "📱"
        "folder" -> "📁"
        "note" -> "📝"
        "calc" -> "🧮"
        "alarm" -> "⏰"
        "wifi" -> "📶"
        "bluetooth" -> "🔗"
        "torch" -> "🔦"
        "plane" -> "✈"
        "volume" -> "🔊"
        "bell" -> "🔔"
        "phone" -> "📞"
        "contact" -> "👤"
        "buds" -> "🎧"
        "globe" -> "🌐"
        "gemini" -> "✨"
        "lens" -> "🔍"
        "mic" -> "🎤"
        "search" -> "🔍"
        "youtube" -> "▶"
        "maps" -> "📍"
        "gmail" -> "✉"
        "drive" -> "📁"
        "photos" -> "🌸"
        "chrome" -> "🌐"
        "game" -> "🎮"
        "dice" -> "🎲"
        "coin" -> "🟡"
        "rps" -> "✌"
        "wheel" -> "🎡"
        "lottery" -> "🎟"
        "heart" -> "❤"
        "star" -> "⭐"
        "play" -> "▶"
        "pause" -> "⏸"
        "prev" -> "⏮"
        "next" -> "⏭"
        "plus" -> "＋"
        "minus" -> "－"
        "check" -> "✓"
        else -> glyph.takeIf { it.length <= 2 && it.any { ch -> ch.isLetter() } } ?: "✦"
    }
}
