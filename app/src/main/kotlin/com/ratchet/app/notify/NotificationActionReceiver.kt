package com.ratchet.app.notify

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ratchet.app.data.db.RatchetDatabase
import com.ratchet.app.data.db.entity.ReminderEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID) ?: return
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Ratchet reminder"
        val nm = context.getSystemService(NotificationManager::class.java)
        nm?.cancel(reminderId.hashCode())

        val db = RatchetDatabase.getInstance(context)
        val now = System.currentTimeMillis()
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_DONE -> {
                        db.calendarDao().updateReminderStatus(reminderId, ReminderEntity.STATUS_DONE, now)
                    }
                    ACTION_SNOOZE -> {
                        val trigger = now + 15L * 60_000L
                        ReminderScheduler.schedule(context, reminderId, title, trigger)
                        db.calendarDao().updateReminderStatus(reminderId, ReminderEntity.STATUS_SNOOZED, now)
                    }
                    ACTION_TOMORROW -> {
                        val trigger = now + 24L * 60L * 60_000L
                        ReminderScheduler.schedule(context, reminderId, title, trigger)
                        db.calendarDao().updateReminderStatus(reminderId, ReminderEntity.STATUS_SNOOZED, now)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_DONE = "com.ratchet.app.ACTION_REMINDER_DONE"
        const val ACTION_SNOOZE = "com.ratchet.app.ACTION_REMINDER_SNOOZE"
        const val ACTION_TOMORROW = "com.ratchet.app.ACTION_REMINDER_TOMORROW"
    }
}
