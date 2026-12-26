package com.ratchet.app.notify

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.ratchet.app.R

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_ID) ?: return
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Ratchet reminder"

        ReminderScheduler.ensureChannel(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        fun actionPendingIntent(action: String, requestOffset: Int): PendingIntent {
            val actionIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                this.action = action
                putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
                putExtra(ReminderScheduler.EXTRA_TITLE, title)
            }
            return PendingIntent.getBroadcast(
                context,
                reminderId.hashCode() + requestOffset,
                actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(title)
            .setContentText("Move the ratchet one notch.")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "Done", actionPendingIntent(NotificationActionReceiver.ACTION_DONE, 1))
            .addAction(0, "Snooze", actionPendingIntent(NotificationActionReceiver.ACTION_SNOOZE, 2))
            .addAction(0, "Tomorrow", actionPendingIntent(NotificationActionReceiver.ACTION_TOMORROW, 3))
            .build()

        nm.notify(reminderId.hashCode(), notification)
    }
}
