package com.widjet.app.widgets

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.widjet.app.widgets.calendar.CalendarWidget
import com.widjet.app.widgets.music.MusicWidget
import com.widjet.app.widgets.shortcuts.ShortcutsWidget
import com.widjet.app.widgets.weather.WeatherWidget

object WidgetUpdater {
    suspend fun updateAll(context: Context) {
        updateWeather(context)
        updateCalendar(context)
        updateMusic(context)
        updateShortcuts(context)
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
}
