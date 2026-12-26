package com.ratchet.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ratchet.app.data.db.entity.CalendarEventEntity
import com.ratchet.app.data.db.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalendarDao {
    @Query(
        """
        SELECT * FROM calendar_events
        WHERE deleted_at IS NULL
          AND date_epoch_day BETWEEN :startEpochDay AND :endEpochDay
        ORDER BY date_epoch_day ASC, start_minute ASC
        """
    )
    fun observeEventsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvent(event: CalendarEventEntity)

    @Query("UPDATE calendar_events SET deleted_at = :nowMillis, updated_at = :nowMillis WHERE id = :id")
    suspend fun softDeleteEvent(id: String, nowMillis: Long)

    @Query(
        """
        UPDATE calendar_events
        SET date_epoch_day = :newEpochDay, start_minute = :newStart, end_minute = :newEnd, updated_at = :nowMillis
        WHERE id = :id
        """
    )
    suspend fun rescheduleEvent(id: String, newEpochDay: Long, newStart: Int, newEnd: Int, nowMillis: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: ReminderEntity)

    @Query("SELECT * FROM reminders WHERE status IN ('SCHEDULED', 'SNOOZED') ORDER BY trigger_epoch_millis ASC")
    suspend fun getPendingReminders(): List<ReminderEntity>

    @Query("UPDATE reminders SET status = :status, updated_at = :nowMillis WHERE id = :id")
    suspend fun updateReminderStatus(id: String, status: String, nowMillis: Long)
}
