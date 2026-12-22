package com.widjet.app.data.shortcuts

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import androidx.annotation.DrawableRes
import com.widjet.app.R
import com.widjet.app.core.model.QuickAction
import com.widjet.app.core.model.ShortcutSlot
import com.widjet.app.core.model.ShortcutType
import com.widjet.app.core.util.toAppIconBitmap
import java.util.Locale

data class InstalledApp(
    val label: String,
    val packageName: String,
    val className: String,
    val icon: Bitmap?,
)

data class ResolvedShortcut(
    val label: String,
    val intent: Intent?,
    @DrawableRes val actionIconRes: Int?,
    val appIcon: Bitmap?,
)

object ShortcutsRepository {

    fun loadInstalledApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return runCatching {
            pm.queryIntentActivities(intent, 0)
                .asSequence()
                .mapNotNull { info ->
                    val activity = info.activityInfo ?: return@mapNotNull null
                    if (activity.packageName == context.packageName) return@mapNotNull null
                    val label = info.loadLabel(pm).toString().trim().ifBlank { activity.packageName }
                    val icon = runCatching { info.loadIcon(pm).toAppIconBitmap(128) }.getOrNull()
                    InstalledApp(label, activity.packageName, activity.name, icon)
                }
                .distinctBy { it.packageName }
                .sortedBy { it.label.lowercase(Locale.getDefault()) }
                .toList()
        }.getOrDefault(emptyList())
    }

    fun resolve(context: Context, slot: ShortcutSlot): ResolvedShortcut {
        if (slot.type == ShortcutType.ACTION) {
            val action = QuickAction.fromKey(slot.key) ?: QuickAction.Browser
            return ResolvedShortcut(
                label = slot.label.ifBlank { action.defaultLabel },
                intent = quickActionIntent(action),
                actionIconRes = action.iconRes,
                appIcon = null,
            )
        }

        val pm = context.packageManager
        val explicit = if (slot.className.isNotBlank()) {
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClassName(slot.key, slot.className)
        } else {
            null
        }
        val launchIntent = explicit?.takeIf { it.resolveActivity(pm) != null }
            ?: pm.getLaunchIntentForPackage(slot.key)
        val icon = runCatching {
            val drawable = if (slot.className.isNotBlank()) {
                pm.getActivityIcon(ComponentName(slot.key, slot.className))
            } else {
                pm.getApplicationIcon(slot.key)
            }
            drawable.toAppIconBitmap(128)
        }.getOrNull()

        return ResolvedShortcut(
            label = slot.label.ifBlank { "Application" },
            intent = launchIntent,
            actionIconRes = if (icon == null) R.drawable.ic_shortcut_app else null,
            appIcon = icon,
        )
    }

    fun quickActionIntent(action: QuickAction): Intent = when (action) {
        QuickAction.Phone -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
        QuickAction.Messages -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
        QuickAction.Camera -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
        QuickAction.Browser -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
        QuickAction.Clock -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
        QuickAction.Calculator -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR)
        QuickAction.Email -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
        QuickAction.Settings -> Intent(Settings.ACTION_SETTINGS)
        else -> Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
    }
}
