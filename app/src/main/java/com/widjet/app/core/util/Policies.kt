package com.widjet.app.core.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.PowerManager

/**
 * Réduit les rafraîchissements quand la batterie est faible ou en mode économie d'énergie.
 * Les mises à jour manuelles restent toujours autorisées.
 */
object BatteryPolicy {
    fun shouldDeferBackgroundRefresh(context: Context): Boolean {
        val battery = context.getSystemService(BatteryManager::class.java) ?: return false
        if (battery.isCharging) return false
        val powerSave = context.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true
        val level = battery.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        return powerSave || level in 1..15
    }
}

object NetworkPolicy {
    fun isOnline(context: Context): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
