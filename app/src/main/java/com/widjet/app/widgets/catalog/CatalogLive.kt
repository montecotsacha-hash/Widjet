package com.widjet.app.widgets.catalog

import android.Manifest
import android.app.AppOpsManager
import android.app.NotificationManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.widjet.app.core.util.scaleToMax
import com.widjet.app.data.preferences.WidgetPreferences
import com.widjet.app.data.system.BatteryInfo
import com.widjet.app.data.system.SystemStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume

data class StreamVol(val key: String, val labelFr: String, val labelEn: String, val glyph: String, val percent: Int)

data class ContactInfo(val name: String, val number: String, val photo: Bitmap?)

data class EarbudsInfo(val connected: Boolean, val name: String)

data class ScreenTimeInfo(val totalMinutes: Int, val apps: List<Pair<String, Int>>, val goalHours: Int = 6)

/** Lecture des données système réelles pour les widgets (batterie, capteurs, audio, usage…). */
object CatalogLive {

    private val STREAM_KEYS = listOf(
        Triple("media", "Médias" to "Media", "music"),
        Triple("alarm", "Alarme" to "Alarm", "alarm"),
        Triple("ring", "Sonnerie" to "Ringtone", "bell"),
        Triple("call", "Appels" to "Calls", "phone"),
        Triple("notif", "Notifications" to "Notifications", "bell"),
    )

    fun audioStream(context: Context, key: String): Int = when (key) {
        "media" -> AudioManager.STREAM_MUSIC
        "alarm" -> AudioManager.STREAM_ALARM
        "ring" -> AudioManager.STREAM_RING
        "call" -> AudioManager.STREAM_VOICE_CALL
        else -> AudioManager.STREAM_NOTIFICATION
    }

    fun streamInfo(context: Context, key: String): StreamVol {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val stream = audioStream(context, key)
        val max = am?.getStreamMaxVolume(stream)?.coerceAtLeast(1) ?: 1
        val cur = am?.getStreamVolume(stream) ?: 0
        val meta = STREAM_KEYS.firstOrNull { it.first == key } ?: STREAM_KEYS.first()
        return StreamVol(key, meta.second.first, meta.second.second, meta.third, (cur * 100f / max).toInt().coerceIn(0, 100))
    }

    fun adjustVolume(context: Context, key: String, delta: Int): Int {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0
        val stream = audioStream(context, key)
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        val cur = am.getStreamVolume(stream)
        val target = (cur + delta).coerceIn(0, max)
        runCatching { am.setStreamVolume(stream, target, 0) }
        return (target * 100f / max).toInt().coerceIn(0, 100)
    }

    fun battery(context: Context): BatteryInfo = SystemStats.battery(context)

    private suspend fun awaitSensor(context: Context, type: Int, timeoutMs: Long): FloatArray? {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return null
        val sensor = manager.getDefaultSensor(type) ?: return null
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        manager.unregisterListener(this)
                        if (cont.isActive) cont.resume(event.values.copyOf())
                    }
                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }
                manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI, Handler(Looper.getMainLooper()))
                cont.invokeOnCancellation { manager.unregisterListener(listener) }
            }
        }
    }

    /** Nombre de pas du jour, ou null si aucun capteur. Mémorise une base quotidienne. */
    suspend fun stepsToday(context: Context, prefs: WidgetPreferences): Int? {
        val values = awaitSensor(context, Sensor.TYPE_STEP_COUNTER, 700L) ?: return null
        val total = values.getOrNull(0)?.toInt() ?: return null
        val today = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
        val savedDate = prefs.stringState("steps_date", "")
        var base = prefs.intState("steps_base", -1)
        if (savedDate != today) {
            val last = prefs.intState("steps_last", total)
            base = last.coerceAtMost(total)
            prefs.setStringState("steps_date", today)
            prefs.setIntState("steps_base", base)
        }
        if (base < 0) { base = total; prefs.setIntState("steps_base", base) }
        prefs.setIntState("steps_last", total)
        return (total - base).coerceAtLeast(0)
    }

    suspend fun compassAzimuth(context: Context): Float? {
        val rot = awaitSensor(context, Sensor.TYPE_ROTATION_VECTOR, 500L)
        if (rot != null && rot.size >= 3) {
            val m = FloatArray(9)
            val o = FloatArray(3)
            SensorManager.getRotationMatrixFromVector(m, rot)
            SensorManager.getOrientation(m, o)
            return ((Math.toDegrees(o[0].toDouble()) + 360.0) % 360.0).toFloat()
        }
        val accel = awaitSensor(context, Sensor.TYPE_ACCELEROMETER, 400L) ?: return null
        val mag = awaitSensor(context, Sensor.TYPE_MAGNETIC_FIELD, 400L) ?: return null
        val m = FloatArray(9)
        val o = FloatArray(3)
        if (!SensorManager.getRotationMatrix(m, null, accel, mag)) return null
        SensorManager.getOrientation(m, o)
        return ((Math.toDegrees(o[0].toDouble()) + 360.0) % 360.0).toFloat()
    }

    suspend fun contact(context: Context): ContactInfo? = withContext(Dispatchers.IO) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) return@withContext null
        runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
            )
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI, projection, null, null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
            )?.use { cursor ->
                if (!cursor.moveToFirst()) return@use null
                val name = cursor.getString(0).orEmpty().ifBlank { "Contact" }
                val number = cursor.getString(1).orEmpty()
                val id = cursor.getLong(2)
                val photo = runCatching {
                    ContactsContract.Contacts.openContactPhotoInputStream(context.contentResolver, android.content.ContentUris.withAppendedId(ContactsContract.Contacts.CONTENT_URI, id), false)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.scaleToMax(160)
                    }
                }.getOrNull()
                ContactInfo(name, number, photo)
            }
        }.getOrNull()
    }

    fun contactInitials(name: String): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(1).uppercase(Locale.getDefault())
            else -> (parts[0].take(1) + parts[1].take(1)).uppercase(Locale.getDefault())
        }
    }

    fun earbuds(context: Context): EarbudsInfo {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val btTypes = setOf(
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
        ) + if (Build.VERSION.SDK_INT >= 31) setOf(AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_BLE_SPEAKER) else emptySet()
        val connected = runCatching { am?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.any { it.type in btTypes } ?: false }.getOrDefault(false)
        val name = runCatching {
            val adapter = BluetoothAdapter.getDefaultAdapter()
            if (adapter != null) {
                if (Build.VERSION.SDK_INT < 31 || ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                    adapter.bondedDevices?.firstOrNull { it.type == BluetoothDevice.DEVICE_TYPE_LE || it.type == BluetoothDevice.DEVICE_TYPE_DUAL || it.type == BluetoothDevice.DEVICE_TYPE_CLASSIC }?.name
                } else null
            } else null
        }.getOrNull()
        return EarbudsInfo(connected, name ?: "")
    }

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= 29) {
            appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName)
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    suspend fun screenTime(context: Context): ScreenTimeInfo? = withContext(Dispatchers.IO) {
        if (!hasUsageAccess(context)) return@withContext null
        runCatching {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return@runCatching null
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val start = cal.timeInMillis
            val end = System.currentTimeMillis()
            val events = usm.queryEvents(start, end) ?: return@runCatching null
            val foregroundSince = mutableMapOf<String, Long>()
            val totals = mutableMapOf<String, Long>()
            val event = UsageEvents.Event()
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                val t = event.timeStamp
                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED -> foregroundSince[pkg] = t
                    UsageEvents.Event.ACTIVITY_PAUSED, UsageEvents.Event.ACTIVITY_STOPPED -> {
                        val since = foregroundSince.remove(pkg)
                        if (since != null && t > since) totals[pkg] = (totals[pkg] ?: 0L) + (t - since)
                    }
                }
            }
            foregroundSince.forEach { (pkg, since) -> if (end > since) totals[pkg] = (totals[pkg] ?: 0L) + (end - since) }
            val pm = context.packageManager
            val apps = totals.entries
                .filter { it.key != context.packageName && it.value > 30_000L }
                .sortedByDescending { it.value }
                .take(4)
                .map { (pkg, ms) ->
                    val label = runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
                    label to (ms / 60_000L).toInt()
                }
            val total = (totals.values.sum() / 60_000L).toInt()
            ScreenTimeInfo(total, apps)
        }.getOrNull()
    }

    /** Active ou coupe la lampe torche via CameraManager. Renvoie le nouvel état. */
    fun toggleTorch(context: Context, turnOn: Boolean): Boolean {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
        return runCatching {
            val id = manager.cameraIdList.firstOrNull { cam ->
                val chars = manager.getCameraCharacteristics(cam)
                chars.get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return@runCatching false
            manager.setTorchMode(id, turnOn)
            turnOn
        }.getOrDefault(false)
    }

    fun wifiOn(context: Context): Boolean = runCatching {
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        @Suppress("DEPRECATION")
        wm?.isWifiEnabled == true
    }.getOrDefault(false)

    fun bluetoothOn(context: Context): Boolean = runCatching {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return false
        if (Build.VERSION.SDK_INT >= 31 && ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) return false
        adapter.isEnabled
    }.getOrDefault(false)

    fun dndOn(context: Context): Boolean = runCatching {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm != null && nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
    }.getOrDefault(false)

    fun airplaneOn(context: Context): Boolean = runCatching {
        Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
    }.getOrDefault(false)

    fun loadPhoto(context: Context, uriString: String): Bitmap? = runCatching {
        if (uriString.isBlank()) return null
        context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeStream(stream, null, opts)
            stream.close()
            context.contentResolver.openInputStream(Uri.parse(uriString))?.use { s2 ->
                val sample = (maxOf(opts.outWidth, opts.outHeight) / 640).coerceAtLeast(1)
                BitmapFactory.decodeStream(s2, null, BitmapFactory.Options().apply { inSampleSize = sample })
            }
        }
    }.getOrNull()
}

fun formatMinutes(totalMinutes: Int, fr: Boolean): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return when {
        h <= 0 -> if (fr) "$m min" else "${m}m"
        m == 0 -> if (fr) "${h} h" else "${h}h"
        else -> if (fr) "${h} h ${m.toString().padStart(2, '0')}" else "${h}h ${m.toString().padStart(2, '0')}"
    }
}
