package com.widjet.app.widgets.catalog

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.provider.CalendarContract

/** Raccourcis vers les applications et réglages Android utilisés par les widgets. */
object CatalogIntents {

    fun app(context: Context, packageName: String, fallbackUrl: String = ""): Intent? {
        val launch = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) return launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (fallbackUrl.isNotBlank()) return web(fallbackUrl)
        return null
    }

    fun web(url: String): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun dial(number: String = ""): Intent =
        Intent(Intent.ACTION_DIAL, Uri.parse(if (number.isBlank()) "tel:" else "tel:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun sms(): Intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun email(): Intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun camera(): Intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun clockApp(): Intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun calendarApp(): Intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun calculatorApp(): Intent = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun musicApp(context: Context): Intent? = app(context, "com.spotify.music", "https://open.spotify.com")
    fun settings(): Intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun battery(): Intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun deviceInfo(): Intent = Intent(Settings.ACTION_DEVICE_INFO_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun search(query: String = ""): Intent =
        Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, query).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun assistant(): Intent = Intent(Intent.ACTION_ASSIST).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun voice(): Intent = Intent(Intent.ACTION_VOICE_COMMAND).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun gemini(context: Context): Intent = app(context, "com.google.android.apps.bard", "https://gemini.google.com") ?: web("https://gemini.google.com")

    fun youtube(context: Context): Intent = app(context, "com.google.android.youtube", "https://www.youtube.com") ?: web("https://www.youtube.com")
    fun maps(context: Context): Intent = app(context, "com.google.android.apps.maps", "https://maps.google.com") ?: web("https://maps.google.com")
    fun gmail(context: Context): Intent = app(context, "com.google.android.gm", "https://mail.google.com") ?: web("https://mail.google.com")
    fun drive(context: Context): Intent = app(context, "com.google.android.apps.docs", "https://drive.google.com") ?: web("https://drive.google.com")
    fun photos(context: Context): Intent = app(context, "com.google.android.apps.photos", "https://photos.google.com") ?: web("https://photos.google.com")
    fun chrome(context: Context): Intent = app(context, "com.android.chrome", "https://www.google.com") ?: web("https://www.google.com")
    fun lens(): Intent = web("https://lens.google.com")

    fun wifiPanel(): Intent =
        if (android.os.Build.VERSION.SDK_INT >= 29) Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        else Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun bluetoothPanel(): Intent =
        Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    fun airplanePanel(): Intent = Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun dndPanel(): Intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun soundSettings(): Intent = Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun usageAccess(): Intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun contactsApp(): Intent = Intent(Intent.ACTION_VIEW, Uri.parse("content://contacts/people/")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    fun calendarEventAt(time: Long): Intent =
        Intent(Intent.ACTION_VIEW).setData(CalendarContract.CONTENT_URI.buildUpon().appendPath("time").appendPath(time.toString()).build())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
