package com.widjet.app.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.updateAll
import com.widjet.app.core.model.GeneratedWidgetCatalog
import com.widjet.app.widgets.generated.GenericGlanceWidget
import com.widjet.app.widgets.calendar.CalendarWidget
import com.widjet.app.widgets.extra.BatteryWidget
import com.widjet.app.widgets.extra.DiceWidget
import com.widjet.app.widgets.extra.HydrationWidget
import com.widjet.app.widgets.extra.MonthWidget
import com.widjet.app.widgets.extra.NoteWidget
import com.widjet.app.widgets.extra.PhotoWidget
import com.widjet.app.widgets.extra.QuoteWidget
import com.widjet.app.widgets.extra.SearchWidget
import com.widjet.app.widgets.extra.SystemWidget
import com.widjet.app.widgets.music.MusicWidget
import com.widjet.app.widgets.shortcuts.ShortcutsWidget
import com.widjet.app.widgets.weather.WeatherWidget

object WidgetUpdater {
    suspend fun updateAll(context: Context) {
        updateWeather(context)
        updateCalendar(context)
        updateMusic(context)
        updateShortcuts(context)
        updateBattery(context)
        updateSystem(context)
        updateHydration(context)
        updateQuote(context)
        updateNote(context)
        updatePhoto(context)
        updateSearch(context)
        updateMonth(context)
        updateDice(context)
        updateGenerated(context)
    }

    /** Met à jour uniquement les variantes générées qui sont posées sur un écran d'accueil. */
    suspend fun updateGenerated(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        GeneratedWidgetCatalog.all.forEach { spec ->
            val ids = runCatching { manager.getAppWidgetIds(ComponentName(context.packageName, spec.receiverClass)) }.getOrDefault(IntArray(0))
            if (ids.isNotEmpty()) {
                runCatching { GenericGlanceWidget(spec.key).updateAll(context) }
            }
        }
    }

    suspend fun updateWeather(context: Context) {
        runCatching { WeatherWidget().updateAll(context) }
    }

    suspend fun updateCalendar(context: Context) {
        runCatching { CalendarWidget().updateAll(context) }
    }

    suspend fun updateMusic(context: Context) {
        runCatching { MusicWidget().updateAll(context) }
    }

    suspend fun updateShortcuts(context: Context) {
        runCatching { ShortcutsWidget().updateAll(context) }
    }

    suspend fun updateBattery(context: Context) {
        runCatching { BatteryWidget().updateAll(context) }
    }

    suspend fun updateSystem(context: Context) {
        runCatching { SystemWidget().updateAll(context) }
    }

    suspend fun updateHydration(context: Context) {
        runCatching { HydrationWidget().updateAll(context) }
    }

    suspend fun updateQuote(context: Context) {
        runCatching { QuoteWidget().updateAll(context) }
    }

    suspend fun updateNote(context: Context) {
        runCatching { NoteWidget().updateAll(context) }
    }

    suspend fun updatePhoto(context: Context) {
        runCatching { PhotoWidget().updateAll(context) }
    }

    suspend fun updateSearch(context: Context) {
        runCatching { SearchWidget().updateAll(context) }
    }

    suspend fun updateMonth(context: Context) {
        runCatching { MonthWidget().updateAll(context) }
    }

    suspend fun updateDice(context: Context) {
        runCatching { DiceWidget().updateAll(context) }
    }
}
