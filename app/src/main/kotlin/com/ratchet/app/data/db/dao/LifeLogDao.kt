package com.ratchet.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ratchet.app.data.db.entity.LifeLogEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeLogDao {
    @Query("SELECT * FROM life_log_entries WHERE date_epoch_day = :epochDay")
    fun observeEntry(epochDay: Long): Flow<LifeLogEntryEntity?>

    @Query("SELECT * FROM life_log_entries ORDER BY date_epoch_day DESC LIMIT :limit")
    fun observeRecent(limit: Int = 14): Flow<List<LifeLogEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: LifeLogEntryEntity)
}
