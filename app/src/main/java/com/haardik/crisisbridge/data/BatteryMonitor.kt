package com.haardik.crisisbridge.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager

/**
 * Monitors device battery state.
 */
class BatteryMonitor(private val context: Context) {

    /**
     * Returns current battery percentage (0–100).
     */
    fun getBatteryPercentage(): Int {
        val intent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        ) ?: return -1

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)

        if (level < 0 || scale <= 0) return -1

        return ((level * 100) / scale.toFloat()).toInt()
    }

    /**
     * Returns a coarse battery bucket for advertising.
     */
    fun getBatteryBucket(): BatteryBucket {
        val percent = getBatteryPercentage()

        return when {
            percent < 0 -> BatteryBucket.UNKNOWN
            percent <= 15 -> BatteryBucket.CRITICAL
            percent <= 40 -> BatteryBucket.LOW
            else -> BatteryBucket.NORMAL
        }
    }
}

/**
 * Coarse battery levels to avoid leaking precise state.
 */
enum class BatteryBucket {
    NORMAL,
    LOW,
    CRITICAL,
    UNKNOWN
}
