package com.ratchet.app.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "calendar_events",
    indices = [
        Index(value = ["deleted_at", "date_epoch_day", "start_minute"], name = "idx_events_day")
    ]
)
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notes: String = "",
    @ColumnInfo(name = "date_epoch_day") val dateEpochDay: Long,
    @ColumnInfo(name = "start_minute") val startMinute: Int,
    @ColumnInfo(name = "end_minute") val endMinute: Int,
    @ColumnInfo(name = "is_time_block") val isTimeBlock: Boolean = false,
    @ColumnInfo(name = "is_habit_reserved") val isHabitReserved: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null
)

@Entity(
    tableName = "reminders",
    indices = [
        Index(value = ["status", "trigger_epoch_millis"], name = "idx_reminders_schedule")
    ]
)
data class ReminderEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "target_type") val targetType: String,
    @ColumnInfo(name = "target_id") val targetId: String,
    val title: String,
    @ColumnInfo(name = "trigger_epoch_millis") val triggerEpochMillis: Long,
    @ColumnInfo(name = "snooze_count") val snoozeCount: Int = 0,
    val status: String = STATUS_SCHEDULED,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
) {
    companion object {
        const val STATUS_SCHEDULED = "SCHEDULED"
        const val STATUS_FIRED = "FIRED"
        const val STATUS_SNOOZED = "SNOOZED"
        const val STATUS_DONE = "DONE"
        const val STATUS_CANCELLED = "CANCELLED"
    }
}
