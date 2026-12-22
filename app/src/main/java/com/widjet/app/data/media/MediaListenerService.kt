package com.widjet.app.data.media

import android.os.SystemClock
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.glance.appwidget.updateAll
import com.widjet.app.widgets.music.MusicWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * L'accès aux notifications permet de lire la session média active et de piloter la lecture.
 * Le service ne lit ni ne stocke le contenu des notifications.
 */
class MediaListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var lastWidgetUpdate = 0L

    override fun onListenerConnected() {
        super.onListenerConnected()
        updateMusicWidgets(force = true)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        updateMusicWidgets(force = false)
    }

    private fun updateMusicWidgets(force: Boolean) {
        val now = SystemClock.elapsedRealtime()
        if (!force && now - lastWidgetUpdate < 1_200L) return
        lastWidgetUpdate = now
        scope.launch {
            runCatching { MusicWidget().updateAll(applicationContext) }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
