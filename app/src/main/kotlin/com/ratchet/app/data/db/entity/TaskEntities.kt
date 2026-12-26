package com.ratchet.app.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["deleted_at", "status", "due_date_epoch_day", "priority"], name = "idx_tasks_today"),
        Index(value = ["deleted_at", "completed_at"], name = "idx_tasks_completed")
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notes: String = "",
    @ColumnInfo(name = "project_name") val projectName: String? = null,
    @ColumnInfo(name = "tags_csv") val tagsCsv: String = "",
    val priority: Int = 1,
    @ColumnInfo(name = "due_date_epoch_day") val dueDateEpochDay: Long? = null,
    @ColumnInfo(name = "due_time_minute") val dueTimeMinute: Int? = null,
    @ColumnInfo(name = "recurrence_label") val recurrenceLabel: String? = null,
    @ColumnInfo(name = "estimate_minutes") val estimateMinutes: Int? = null,
    @ColumnInfo(name = "actual_minutes") val actualMinutes: Int = 0,
    val status: String = STATUS_OPEN,
    @ColumnInfo(name = "completed_at") val completedAt: Long? = null,
    @ColumnInfo(name = "last_touched_at") val lastTouchedAt: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null
) {
    companion object {
        const val STATUS_OPEN = "OPEN"
        const val STATUS_DONE = "DONE"
    }
}

/**
 * Singleton row (id = 1) so Quick-Add drafts survive process death.
 */
@Entity(tableName = "quick_add_draft")
data class QuickAddDraftEntity(
    @PrimaryKey val id: Int = SINGLETON_ID,
    @ColumnInfo(name = "raw_text") val rawText: String = "",
    @ColumnInfo(name = "updated_at") val updatedAt: Long = 0L
) {
    companion object {
        const val SINGLETON_ID = 1
    }
}

@Entity(tableName = "undo_journal")
data class UndoJournalEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "task_id") val taskId: String,
    val action: String,
    val label: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
) {
    companion object {
        const val ACTION_DELETE = "DELETE"
        const val ACTION_COMPLETE = "COMPLETE"
    }
}
