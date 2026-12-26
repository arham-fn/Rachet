package com.ratchet.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ratchet.app.data.db.entity.HabitEntity
import com.ratchet.app.data.db.entity.HabitLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query(
        """
        SELECT * FROM habits
        WHERE deleted_at IS NULL AND is_archived = 0
        ORDER BY sort_order ASC, created_at ASC
        """
    )
    fun observeActiveHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_logs WHERE date_epoch_day >= :sinceEpochDay")
    fun observeLogsSince(sinceEpochDay: Long): Flow<List<HabitLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habit_id = :habitId AND date_epoch_day = :epochDay")
    suspend fun deleteLog(habitId: String, epochDay: Long)

    @Query("UPDATE habits SET deleted_at = :nowMillis, updated_at = :nowMillis WHERE id = :habitId")
    suspend fun softDeleteHabit(habitId: String, nowMillis: Long)
}
