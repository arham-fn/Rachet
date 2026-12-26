package com.ratchet.app.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ratchet.app.data.db.RatchetDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                val reminders = RatchetDatabase.getInstance(context).calendarDao().getPendingReminders()
                reminders.filter { it.triggerEpochMillis > now }.forEach { r ->
                    ReminderScheduler.schedule(context, r.id, r.title, r.triggerEpochMillis)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
