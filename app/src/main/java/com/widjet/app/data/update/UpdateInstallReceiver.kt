package com.widjet.app.data.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build

/** Reçoit le résultat des sessions d'installation Android (confirmation, succès, échec). */
class UpdateInstallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTALL_STATUS) return
        when (intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = if (Build.VERSION.SDK_INT >= 33) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT) as? Intent
                }
                if (confirm != null) {
                    confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(confirm) }
                        .onFailure { UpdateInstaller.notifyFailed("Impossible d'ouvrir la fenêtre d'installation.") }
                } else {
                    UpdateInstaller.notifyFailed("Impossible d'ouvrir la fenêtre d'installation.")
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                val version = intent.getStringExtra(EXTRA_VERSION)?.takeIf { it.isNotBlank() }
                    ?: com.widjet.app.BuildConfig.VERSION_NAME
                UpdateInstaller.notifySuccess(version)
                // Android remplace le processus : on mémorise la version pour l'afficher au prochain démarrage.
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putString(KEY_INSTALLED_VERSION, version)
                    .apply()
                // Tentative de réouverture immédiate (autorisée par les anciens Android, sinon bloquée par le système).
                val open = Intent(context, com.widjet.app.MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra(com.widjet.app.MainActivity.EXTRA_UPDATED_VERSION, version)
                }
                runCatching { context.startActivity(open) }
            }

            else -> {
                val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                    ?.takeIf { it.isNotBlank() }
                UpdateInstaller.notifyFailed(message ?: "L'installation a échoué.")
            }
        }
    }

    companion object {
        const val ACTION_INSTALL_STATUS = "com.widjet.app.action.INSTALL_STATUS"
        const val EXTRA_VERSION = "com.widjet.app.extra.INSTALL_VERSION"
        const val PREFS = "kadrel_update"
        const val KEY_INSTALLED_VERSION = "installed_version"
    }
}
