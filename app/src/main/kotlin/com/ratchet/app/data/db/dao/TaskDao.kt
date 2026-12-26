package com.ratchet.app.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ratchet.app.data.db.entity.QuickAddDraftEntity
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.data.db.entity.UndoJournalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL
          AND status = 'OPEN'
          AND (due_date_epoch_day IS NULL OR due_date_epoch_day <= :todayEpochDay)
        ORDER BY priority DESC, due_date_epoch_day ASC, created_at ASC
        """
    )
    fun observeTodayOpen(todayEpochDay: Long): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL AND status = 'OPEN'
        ORDER BY priority DESC, due_date_epoch_day ASC, created_at DESC
        """
    )
    fun observeAllOpen(): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL AND status = 'DONE'
        ORDER BY completed_at DESC
        LIMIT 200
        """
    )
    fun observeCompleted(): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks WHERE deleted_at IS NULL AND status = 'DONE'")
    fun observeTotalCompletedCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM tasks
        WHERE deleted_at IS NULL
          AND (title LIKE '%' || :query || '%' OR notes LIKE '%' || :query || '%' OR project_name LIKE '%' || :query || '%')
        ORDER BY status ASC, priority DESC, created_at DESC
        LIMIT 200
        """
    )
    fun searchTasks(query: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: TaskEntity)

    @Query(
        """
        UPDATE tasks
        SET status = 'DONE', completed_at = :nowMillis, last_touched_at = :nowMillis, updated_at = :nowMillis
        WHERE id = :taskId
        """
    )
    suspend fun markDone(taskId: String, nowMillis: Long)

    @Query(
        """
        UPDATE tasks
        SET status = 'OPEN', completed_at = NULL, last_touched_at = :nowMillis, updated_at = :nowMillis
        WHERE id = :taskId
        """
    )
    suspend fun markOpen(taskId: String, nowMillis: Long)

    @Query(
        """
        UPDATE tasks
        SET deleted_at = :nowMillis, updated_at = :nowMillis
        WHERE id = :taskId
        """
    )
    suspend fun softDelete(taskId: String, nowMillis: Long)

    @Query(
        """
        UPDATE tasks
        SET deleted_at = NULL, updated_at = :nowMillis
        WHERE id = :taskId
        """
    )
    suspend fun restore(taskId: String, nowMillis: Long)

    @Query("SELECT * FROM quick_add_draft WHERE id = 1")
    fun observeDraft(): Flow<QuickAddDraftEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: QuickAddDraftEntity)

    @Query("DELETE FROM quick_add_draft WHERE id = 1")
    suspend fun clearDraft()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pushUndo(entry: UndoJournalEntity)

    @Query("SELECT * FROM undo_journal ORDER BY created_at DESC LIMIT 1")
    fun observeLatestUndo(): Flow<UndoJournalEntity?>

    @Query("DELETE FROM undo_journal WHERE id = :id")
    suspend fun deleteUndo(id: String)
}
