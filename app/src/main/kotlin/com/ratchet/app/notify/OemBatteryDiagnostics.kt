package com.ratchet.app.notify

import android.os.Build
import java.util.Locale

data class OemBatteryStatus(
    val isXiaomiFamily: Boolean,
    val guidance: String?
)

/**
 * Detects Xiaomi / Redmi / POCO (MIUI / HyperOS) devices where aggressive background
 * killing can suppress alarms even when exact-alarm permission is granted.
 */
object OemBatteryDiagnostics {
    fun check(): OemBatteryStatus {
        val mfg = Build.MANUFACTURER.orEmpty().lowercase(Locale.ROOT)
        val brand = Build.BRAND.orEmpty().lowercase(Locale.ROOT)
        val isXiaomi = listOf("xiaomi", "redmi", "poco").any { it in mfg || it in brand }
        return if (isXiaomi) {
            OemBatteryStatus(
                isXiaomiFamily = true,
                guidance = "Xiaomi/HyperOS detected: set Battery Saver to 'No restrictions' and enable Autostart for reliable reminders."
            )
        } else {
            OemBatteryStatus(
                isXiaomiFamily = false,
                guidance = null
            )
        }
    }
}
