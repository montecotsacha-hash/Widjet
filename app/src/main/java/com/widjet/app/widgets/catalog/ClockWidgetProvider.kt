package com.widjet.app.widgets.catalog

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.widget.RemoteViews
import com.widjet.app.R
import com.widjet.app.core.model.AppLanguage
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.core.model.UserSettings
import com.widjet.app.core.model.WorldClockCity
import com.widjet.app.data.preferences.WidgetPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Provider RemoteViews pour les 60 widgets d'horloge (analogiques, numériques, réveils, mondiales, montres). */
open class ClockWidgetProvider(private val key: String) : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                ClockRenderer.refresh(context, appWidgetManager, appWidgetIds, key)
                ClockTicker.schedule(context)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: Bundle) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                ClockRenderer.refresh(context, appWidgetManager, intArrayOf(appWidgetId), key)
            } finally {
                pending.finish()
            }
        }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
    }
}

/** Reçoit le tick périodique et rafraîchit toutes les horloges posées. */
open class ClockTickReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val manager = AppWidgetManager.getInstance(context)
                KadrelCatalog.allWidgets.filter { it.engine == "clock" }.forEach { widget ->
                    val ids = runCatching {
                        manager.getAppWidgetIds(ComponentName(context.packageName, widget.fullReceiver))
                    }.getOrDefault(IntArray(0))
                    if (ids.isNotEmpty()) ClockRenderer.refresh(context, manager, ids, widget.key)
                }
                ClockTicker.schedule(context)
            } finally {
                pending.finish()
            }
        }
    }
}

object ClockTicker {
    private const val TICK_MS = 30_000L

    fun schedule(context: Context) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, ClockTickReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        runCatching {
            manager.setAndAllowWhileIdle(AlarmManager.RTC, System.currentTimeMillis() + TICK_MS, pending)
        }
    }
}

object ClockRenderer {

    suspend fun refresh(context: Context, manager: AppWidgetManager, ids: IntArray, key: String) {
        val widget = KadrelCatalog.widget(key) ?: return
        val settings = runCatching { WidgetPreferences(context).currentSettings() }.getOrDefault(UserSettings())
        val language = settings.language
        val worldCities = if (widget.categoryKey == "world_clock") settings.worldClock.resolved() else emptyList()
        ids.forEach { id -> runCatching { manager.updateAppWidget(id, build(context, manager, id, widget, language, worldCities)) } }
    }

    private fun localized(context: Context, language: AppLanguage): Locale =
        if (language == AppLanguage.FR) Locale.FRENCH else Locale.ENGLISH

    private fun build(context: Context, manager: AppWidgetManager, appWidgetId: Int, widget: KadWidget, language: AppLanguage, worldCities: List<WorldClockCity>): RemoteViews {
        val style = KadrelCatalog.styleByKey[widget.styleKey] ?: KadrelCatalog.styles.first()
        val tpl = widget.clockTemplate
        val options = manager.getAppWidgetOptions(appWidgetId)
        val density = context.resources.displayMetrics.density
        val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).takeIf { it > 0 } ?: (widget.cellsW * 70)
        val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT).takeIf { it > 0 } ?: (widget.cellsH * 70)
        val shapeRes = context.resources.getIdentifier("widget_shape_${style.key}", "drawable", context.packageName)
        val loc = localized(context, language)

        if (widget.layoutKey.startsWith("clock_analog") || widget.layoutKey.startsWith("watch")) {
            val rv = RemoteViews(context.packageName, analogLayout(tpl))
            if (shapeRes != 0) rv.setInt(R.id.clock_root, "setBackgroundResource", shapeRes)
            val sizeDp = if (widget.layoutKey.startsWith("watch")) minOf(widthDp, heightDp) else minOf(widthDp, heightDp)
            val face = ClockFaceRenderer.render(
                context = context,
                style = style,
                template = tpl,
                face = widget.layoutKey.removePrefix("watch_"),
                sizePx = (sizeDp * density).toInt().coerceIn(140, 900),
                mini = widget.cellsW == 1 && widget.cellsH == 1,
            )
            rv.setImageViewBitmap(R.id.clock_image, face)
            return rv
        }

        val rv = RemoteViews(context.packageName, context.resources.getIdentifier(tpl, "layout", context.packageName))
        if (shapeRes != 0) rv.setInt(R.id.clock_root, "setBackgroundResource", shapeRes)
        val ids = ClockTemplates.ids[tpl] ?: emptyList()
        fun has(id: String) = ids.contains(id)

        if (has("clock_time")) rv.setTextColor(R.id.clock_time, style.fg)
        if (has("clock_alarm")) rv.setTextColor(R.id.clock_alarm, style.fg)
        if (has("clock_date")) {
            rv.setTextColor(R.id.clock_date, style.muted)
            rv.setTextViewText(R.id.clock_date, formatDate(Date(), TimeZone.getDefault(), loc, language))
        }
        if (has("clock_label")) {
            rv.setTextColor(R.id.clock_label, style.accent)
            rv.setTextViewText(R.id.clock_label, labelFor(tpl, language))
        }
        listOf("clock_s1", "clock_s2", "clock_s3").forEach { if (has(it)) rv.setTextColor(resId(it), style.muted) }
        listOf("clock_c1", "clock_c2", "clock_c3").forEach { if (has(it)) rv.setTextColor(resId(it), style.fg) }
        listOf("clock_w1", "clock_w2", "clock_w3").forEachIndexed { index, id ->
            if (has(id) && !tpl.startsWith("widget_clock_world")) rv.setTextColor(resId(id), style.fg)
        }

        if (tpl.startsWith("widget_clock_alarm")) {
            val next = runCatching { android.provider.Settings.System.getString(context.contentResolver, android.provider.Settings.System.NEXT_ALARM_FORMATTED) }.getOrNull().orEmpty()
            val text = if (next.isBlank()) (if (language == AppLanguage.FR) "Aucune alarme" else "No alarm") else next
            if (has("clock_alarm")) rv.setTextViewText(R.id.clock_alarm, text)
        }

        if (tpl.startsWith("widget_clock_world")) {
            val now = Date()
            val fr = language == AppLanguage.FR
            val localDay = dayIndex(TimeZone.getDefault(), now)
            val single = tpl.endsWith("_badge") || tpl.endsWith("_card")
            val last = if (single) 1 else 3
            val cities = worldCities.ifEmpty { com.widjet.app.core.model.WorldClockConfig().resolved() }
            for (n in 1..last) {
                val city = cities.getOrElse(n - 1) { cities.last() }
                val zone = TimeZone.getTimeZone(city.zone)
                val fmt = SimpleDateFormat("HH:mm", loc).apply { timeZone = zone }
                if (has("clock_w$n")) {
                    rv.setTextViewText(resId("clock_w$n"), fmt.format(now))
                    val accent = n == 1 && single
                    rv.setTextColor(resId("clock_w$n"), if (accent) style.accent else style.fg)
                }
                if (has("clock_c$n")) rv.setTextViewText(resId("clock_c$n"), city.name(fr))
                if (has("clock_s$n")) {
                    val dayThere = dayIndex(zone, now)
                    val sub = when {
                        dayThere > localDay -> if (fr) "Demain" else "Tomorrow"
                        dayThere < localDay -> if (fr) "Hier" else "Yesterday"
                        else -> if (fr) "Aujourd'hui" else "Today"
                    }
                    rv.setTextViewText(resId("clock_s$n"), sub)
                }
                if (n == 1 && has("clock_date")) {
                    rv.setTextViewText(R.id.clock_date, formatDate(now, zone, loc, language))
                }
            }
        }
        return rv
    }

    private fun formatDate(now: Date, zone: TimeZone, loc: Locale, language: AppLanguage): String {
        val pattern = if (language == AppLanguage.FR) "EEEE d MMMM" else "EEEE, MMMM d"
        val raw = SimpleDateFormat(pattern, loc).apply { timeZone = zone }.format(now)
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(loc) else it.toString() }
    }

    private fun dayIndex(zone: TimeZone, now: Date): Int {
        val cal = Calendar.getInstance(zone)
        cal.time = now
        return cal.get(Calendar.YEAR) * 400 + cal.get(Calendar.DAY_OF_YEAR)
    }

    private fun labelFor(tpl: String, language: AppLanguage): String {
        val fr = language == AppLanguage.FR
        return when {
            tpl.startsWith("widget_clock_world_list") -> if (fr) "Horloge mondiale" else "World clock"
            tpl.startsWith("widget_clock_world_duo") -> if (fr) "HORLOGE MONDIALE" else "WORLD CLOCK"
            tpl.startsWith("widget_clock_world_card") -> if (fr) "HORLOGE MONDIALE" else "WORLD CLOCK"
            tpl.startsWith("widget_clock_alarm_wide") || tpl.startsWith("widget_clock_alarm_card") -> if (fr) "PROCHAINE ALARME" else "NEXT ALARM"
            tpl.startsWith("widget_clock_alarm") -> if (fr) "RÉVEIL" else "ALARM"
            tpl.startsWith("widget_clock_panel") -> if (fr) "HORLOGE" else "CLOCK"
            else -> "KADREL"
        }
    }

    private fun resId(name: String): Int = R.id::class.java.getField(name).getInt(null)
}

private fun analogLayout(tpl: String): Int = when (tpl) {
    "widget_clock_watch" -> R.layout.widget_clock_watch
    "widget_clock_analog_min" -> R.layout.widget_clock_analog_min
    else -> R.layout.widget_clock_analog
}
