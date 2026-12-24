package com.widjet.app.data.system

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs

data class BatteryInfo(
    val level: Int = 0,
    val isCharging: Boolean = false,
    val temperatureC: Float? = null,
    val voltageV: Float? = null,
    val healthCode: Int = BatteryManager.BATTERY_HEALTH_UNKNOWN,
)

data class StorageInfo(
    val usedFraction: Float = 0f,
    val freeGb: Float = 0f,
    val totalGb: Float = 0f,
)

data class MemoryInfo(
    val usedFraction: Float = 0f,
    val freeGb: Float = 0f,
    val totalGb: Float = 0f,
)

data class SystemSnapshot(
    val battery: BatteryInfo = BatteryInfo(),
    val storage: StorageInfo = StorageInfo(),
    val memory: MemoryInfo = MemoryInfo(),
) {
    companion object {
        val Empty = SystemSnapshot()
    }
}

object SystemStats {

    fun read(context: Context): SystemSnapshot = SystemSnapshot(
        battery = battery(context),
        storage = storage(),
        memory = memory(context),
    )

    fun battery(context: Context): BatteryInfo {
        val intent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull() ?: return BatteryInfo()
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL ||
            plugged != 0
        val percent = if (level >= 0 && scale > 0) (level * 100f / scale).toInt().coerceIn(0, 100) else 0
        val tenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        val temp = if (tenths != Int.MIN_VALUE) tenths / 10f else null
        val millivolts = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        val voltage = if (millivolts > 0) millivolts / 1000f else null
        val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        return BatteryInfo(level = percent, isCharging = charging, temperatureC = temp, voltageV = voltage, healthCode = health)
    }

    fun storage(): StorageInfo {
        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull() ?: return StorageInfo()
        val total = stat.totalBytes
        val free = stat.availableBytes
        if (total <= 0L) return StorageInfo()
        val gb = 1024f * 1024f * 1024f
        return StorageInfo(
            usedFraction = ((total - free).toFloat() / total.toFloat()).coerceIn(0f, 1f),
            freeGb = free / gb,
            totalGb = total / gb,
        )
    }

    fun memory(context: Context): MemoryInfo {
        val info = ActivityManager.MemoryInfo()
        runCatching {
            context.getSystemService(Context.ACTIVITY_SERVICE)?.let { manager ->
                (manager as ActivityManager).getMemoryInfo(info)
            }
        }
        if (info.totalMem <= 0L) return MemoryInfo()
        val gb = 1024f * 1024f * 1024f
        return MemoryInfo(
            usedFraction = ((info.totalMem - info.availMem).toFloat() / info.totalMem.toFloat()).coerceIn(0f, 1f),
            freeGb = info.availMem / gb,
            totalGb = info.totalMem / gb,
        )
    }
}
