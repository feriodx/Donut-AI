package com.survival.guide

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager

/** Preflight for a future local voice engine. This does not measure temperature
 * directly and cannot guarantee that a device will not heat up. */
class VoiceSafetyGate(context: Context) {
    private val app = context.applicationContext

    fun canStart(): Boolean {
        val power = app.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        val activity = app.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        val memory = ActivityManager.MemoryInfo()
        activity.getMemoryInfo(memory)
        if (memory.lowMemory || memory.availMem < 512L * 1024L * 1024L) return false
        // Thermal status is not available before Android 10; do not start heavy
        // local inference on those devices without another validated safeguard.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        return power.currentThermalStatus < PowerManager.THERMAL_STATUS_MODERATE
    }

    fun shouldStop(): Boolean = !canStart()

    fun recommendedThreads(): Int = 1
}
