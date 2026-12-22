package com.widjet.app

import android.app.Application
import com.widjet.app.widgets.WidgetUpdater
import com.widjet.app.work.RefreshScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class WidjetApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        RefreshScheduler.schedule(this)
        // Garantit que les widgets sont rendus après une mise à jour de l'application ou un redémarrage.
        appScope.launch { WidgetUpdater.updateAll(this@WidjetApplication) }
    }
}
