package com.ratchet.app.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "life_log_entries")
data class LifeLogEntryEntity(
    @PrimaryKey
    @ColumnInfo(name = "date_epoch_day")
    val dateEpochDay: Long,
    val mood: Int? = null,
    val energy: Int? = null,
    @ColumnInfo(name = "sleep_minutes") val sleepMinutes: Int? = null,
    @ColumnInfo(name = "journal_note") val journalNote: String = "",
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)
