package com.ratchet.app.notify

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

object ReminderScheduler {
    const val CHANNEL_ID = "ratchet_reminders"
    const val EXTRA_REMINDER_ID = "reminder_id"
    const val EXTRA_TITLE = "reminder_title"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Ratchet Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Local task, habit, and calendar reminders."
        }
        nm.createNotificationChannel(channel)
    }

    fun canScheduleExact(context: Context): Boolean {
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun schedule(
        context: Context,
        reminderId: String,
        title: String,
        triggerEpochMillis: Long
    ): Boolean {
        ensureChannel(context)
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_TITLE, title)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            reminderId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return try {
            if (canScheduleExact(context)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerEpochMillis, pi)
                true
            } else {
                // Graceful fallback when exact-alarm permission is revoked
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerEpochMillis, pi)
                false
            }
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerEpochMillis, pi)
            false
        }
    }
}
