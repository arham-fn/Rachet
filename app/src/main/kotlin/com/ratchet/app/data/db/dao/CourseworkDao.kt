package com.ratchet.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ratchet.app.data.db.entity.CourseworkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseworkDao {
    @Query(
        """
        SELECT * FROM coursework
        WHERE deleted_at IS NULL AND status != 'SUBMITTED'
        ORDER BY deadline_epoch_day ASC, deadline_minute ASC
        """
    )
    fun observeActive(): Flow<List<CourseworkEntity>>

    @Query(
        """
        SELECT * FROM coursework
        WHERE deleted_at IS NULL AND status = 'SUBMITTED'
        ORDER BY deadline_epoch_day DESC
        """
    )
    fun observeSubmitted(): Flow<List<CourseworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CourseworkEntity)

    @Query("UPDATE coursework SET status = :status, updated_at = :nowMillis WHERE id = :id")
    suspend fun updateStatus(id: String, status: String, nowMillis: Long)

    @Query("UPDATE coursework SET deleted_at = :nowMillis, updated_at = :nowMillis WHERE id = :id")
    suspend fun softDelete(id: String, nowMillis: Long)
}
