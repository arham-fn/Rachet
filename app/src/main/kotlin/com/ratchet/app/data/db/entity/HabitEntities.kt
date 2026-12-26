package com.ratchet.app.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "habits",
    indices = [
        Index(value = ["deleted_at", "is_archived", "sort_order"], name = "idx_habits_active")
    ]
)
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "cadence_type") val cadenceType: String = "DAILY",
    @ColumnInfo(name = "weekly_target") val weeklyTarget: Int = 7,
    @ColumnInfo(name = "minimum_version_label") val minimumVersionLabel: String = "2 minutes",
    @ColumnInfo(name = "start_date_epoch_day") val startDateEpochDay: Long,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habit_id", "date_epoch_day"], unique = true, name = "idx_habit_logs_unique"),
        Index(value = ["date_epoch_day", "completion_level"], name = "idx_habit_logs_date")
    ]
)
data class HabitLogEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "habit_id") val habitId: String,
    @ColumnInfo(name = "date_epoch_day") val dateEpochDay: Long,
    @ColumnInfo(name = "completion_level") val completionLevel: String,
    val note: String? = null,
    @ColumnInfo(name = "logged_at") val loggedAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)
