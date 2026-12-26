package com.ratchet.app.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "coursework",
    indices = [
        Index(value = ["deleted_at", "status", "deadline_epoch_day"], name = "idx_coursework_deadline")
    ]
)
data class CourseworkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String = "ASSIGNMENT", // ASSIGNMENT / PROJECT
    val course: String,
    val description: String = "",
    @ColumnInfo(name = "deadline_epoch_day") val deadlineEpochDay: Long,
    @ColumnInfo(name = "deadline_minute") val deadlineMinute: Int = 23 * 60 + 59,
    val status: String = "NOT_STARTED", // NOT_STARTED / IN_PROGRESS / SUBMITTED
    @ColumnInfo(name = "checklist_lines") val checklistLines: String = "",
    val notes: String = "",
    @ColumnInfo(name = "attachments_csv") val attachmentsCsv: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null
)
