package com.widjet.app.widgets.catalog

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.currentState
import androidx.glance.action.Action
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.layout.Box
import androidx.glance.layout.fillMaxSize
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.graphics.Color
import com.widjet.app.core.model.AppLanguage
import com.widjet.app.core.model.KadWidget
import com.widjet.app.core.model.KadrelCatalog
import com.widjet.app.data.media.MediaRepository
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.widgets.openCategoryIntent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object KadKeys {
    val WIDGET = ActionParameters.Key<String>("kad_widget")
    val ACTION = ActionParameters.Key<String>("kad_action")
    val REV = intPreferencesKey("kad_rev")
}

/** Incrémente la révision Glance d'un widget : le contenu est rechargé à la prochaine composition. */
suspend fun bumpWidgetRevision(context: Context, glanceId: GlanceId) {
    updateAppWidgetState(context, glanceId) { prefs -> prefs[KadKeys.REV] = (prefs[KadKeys.REV] ?: 0) + 1 }
}

fun catalogAction(widgetKey: String, action: String): Action =
    actionRunCallback<CatalogActionCallback>(actionParametersOf(KadKeys.WIDGET to widgetKey, KadKeys.ACTION to action))

fun categoryAction(context: Context, categoryKey: String): Action =
    actionStartActivity(openCategoryIntent(context, categoryKey))

/** Widget Glance du catalogue Kadrel : chaque widget a son style et son contenu propre. */
open class CatalogGlanceWidget(val key: String) : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val widget = KadrelCatalog.widget(key) ?: return
        val style = KadrelCatalog.styleByKey[widget.styleKey] ?: KadrelCatalog.styles.first()
        provideContent {
            val revision = currentState(KadKeys.REV) ?: 0
            var loaded by remember { mutableStateOf<Pair<WidgetContent, Boolean>?>(null) }
            LaunchedEffect(revision) {
                val content = CatalogData.build(context, widget)
                val language = runCatching { WidgetPreferences(context).currentSettings().language }.getOrDefault(AppLanguage.FR)
                loaded = content to (language == AppLanguage.FR)
            }
            val data = loaded
            if (data != null) {
                CatalogContent(widget = widget, style = style, content = data.first, fr = data.second)
            } else {
                Box(modifier = GlanceModifier.fillMaxSize().background(ColorProvider(Color(style.bg))).cornerRadius(style.radiusDp.dp)) {}
            }
        }
    }
}

/** Exécute les interactions des widgets (compteurs, jeux, listes, volume, musique, interrupteurs). */
class CatalogActionCallback : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val key = parameters[KadKeys.WIDGET] ?: return
        val action = parameters[KadKeys.ACTION] ?: return
        val widget = KadrelCatalog.widget(key) ?: return
        val prefs = WidgetPreferences(context)
        withContext(Dispatchers.IO) {
            when {
                action == "counter+" -> prefs.changeCounter(key, 1)
                action == "counter-" -> prefs.changeCounter(key, -1)
                action == "game" -> CatalogData.playGame(context, widget)
                action == "toggle" -> toggle(context, widget, prefs)
                action == "vol+" -> CatalogLive.adjustVolume(context, widget.layoutKey.substringAfterLast("_"), 1)
                action == "vol-" -> CatalogLive.adjustVolume(context, widget.layoutKey.substringAfterLast("_"), -1)
                action.startsWith("music_") -> MediaRepository.control(
                    context,
                    when (action) {
                        "music_next" -> "next"
                        "music_prev" -> "previous"
                        else -> "toggle"
                    },
                )
                action.startsWith("toggleitem:") -> {
                    val index = action.substringAfter("toggleitem:").toIntOrNull() ?: return@withContext
                    val mask = prefs.intState("check_$key", 0)
                    prefs.setIntState("check_$key", mask xor (1 shl index))
                }
            }
        }
        try {
            bumpWidgetRevision(context, glanceId)
            KadGlanceRegistry.get(key)?.update(context, glanceId)
        } catch (t: Throwable) {
            android.util.Log.e("KadGlance", "update failed key=$key action=$action", t)
        }
    }

    private suspend fun toggle(context: Context, widget: KadWidget, prefs: WidgetPreferences) {
        when (widget.layoutKey.removePrefix("qs_")) {
            "torch" -> {
                val target = !prefs.boolFlag("torch_on")
                val ok = CatalogLive.toggleTorch(context, target)
                prefs.setBoolFlag("torch_on", if (ok) target else false)
            }
            "dnd" -> {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                val granted = nm?.isNotificationPolicyAccessGranted == true
                if (granted && nm != null) {
                    val target = !CatalogLive.dndOn(context)
                    runCatching {
                        nm.setInterruptionFilter(
                            if (target) NotificationManager.INTERRUPTION_FILTER_PRIORITY else NotificationManager.INTERRUPTION_FILTER_ALL,
                        )
                    }
                } else {
                    runCatching { context.startActivity(CatalogIntents.dndPanel().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
            }
        }
    }
}
