package com.widjet.app.widgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.weather.WeatherRepository
import com.widjet.app.widgets.catalog.KadGlanceRegistry
import com.widjet.app.widgets.catalog.bumpWidgetRevision
import com.widjet.app.widgets.catalog.ClockRenderer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Met à jour les 335 widgets Kadrel posés sur les écrans d'accueil (Glance + horloges RemoteViews). */
object WidgetUpdater {

    suspend fun updateAll(context: Context) {
        val app = context.applicationContext
        updateCategory(app, null)
    }

    suspend fun updateCategory(context: Context, categoryKey: String?) {
        val app = context.applicationContext
        val manager = AppWidgetManager.getInstance(app)
        val widgets = KadrelCatalog.allWidgets.filter { categoryKey == null || it.categoryKey == categoryKey }
        widgets.forEach { widget ->
            val ids = runCatching {
                manager.getAppWidgetIds(ComponentName(app.packageName, widget.fullReceiver))
            }.getOrDefault(IntArray(0))
            if (ids.isNotEmpty()) {
                if (widget.engine == "clock") {
                    runCatching { ClockRenderer.refresh(app, manager, ids, widget.key) }
                } else {
                    val gm = GlanceAppWidgetManager(app)
                    ids.forEach { id ->
                        runCatching { bumpWidgetRevision(app, gm.getGlanceIdBy(id)) }
                    }
                    runCatching { KadGlanceRegistry.get(widget.key)?.updateAll(app) }
                }
            }
        }
    }

    /** Rafraîchit la météo des widgets météo et coup d'œil. */
    suspend fun refreshWeather(context: Context) {
        val app = context.applicationContext
        runCatching {
            val prefs = WidgetPreferences(app)
            val repo = WeatherRepository(app, prefs)
            repo.loadCached()
            repo.refresh(force = true)
        }
        updateCategory(app, "weather")
        updateCategory(app, "quick_view")
    }

    fun refreshWeatherAsync(context: Context) {
        val app = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { refreshWeather(app) }
        }
    }

    suspend fun updateWeather(context: Context) = updateCategory(context, "weather")
}
