package com.ratchet.app.ui.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ratchet.app.data.db.dao.TaskDao
import com.ratchet.app.data.db.entity.QuickAddDraftEntity
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.data.db.entity.UndoJournalEntity
import com.ratchet.app.domain.parser.ChipKind
import com.ratchet.app.domain.parser.QuickAddParseResult
import com.ratchet.app.domain.parser.QuickAddParser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    private val taskDao: TaskDao,
    private val parser: QuickAddParser
) : ViewModel() {

    private val _todayDate = MutableStateFlow(LocalDate.now())
    val todayDate: StateFlow<LocalDate> = _todayDate

    val searchQuery = MutableStateFlow("")
    val draftText = MutableStateFlow("")
    private val ignoredRanges = MutableStateFlow<Set<IntRange>>(emptySet())

    val todayTasks: StateFlow<List<TaskEntity>> = _todayDate
        .flatMapLatest { date -> taskDao.observeTodayOpen(date.toEpochDay()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun refreshToday() {
        _todayDate.value = LocalDate.now()
    }

    val allOpenTasks: StateFlow<List<TaskEntity>> = searchQuery
        .flatMapLatest { q ->
            if (q.isBlank()) taskDao.observeAllOpen() else taskDao.searchTasks(q.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val completedTasks: StateFlow<List<TaskEntity>> = taskDao
        .observeCompleted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalCompletedCount: StateFlow<Int> = taskDao
        .observeTotalCompletedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val latestUndo: StateFlow<UndoJournalEntity?> = taskDao
        .observeLatestUndo()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val parsedPreview: StateFlow<QuickAddParseResult> = combine(draftText, ignoredRanges) { text, ignored ->
        parser.parse(input = text, referenceDate = LocalDate.now(), ignoredRanges = ignored)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        QuickAddParseResult(rawInput = "", title = "")
    )

    init {
        viewModelScope.launch {
            taskDao.observeDraft().collect { saved ->
                if (saved != null && draftText.value.isEmpty() && saved.rawText.isNotEmpty()) {
                    draftText.value = saved.rawText
                }
            }
        }
    }

    fun onDraftChanged(text: String) {
        draftText.value = text
        ignoredRanges.value = emptySet()
        viewModelScope.launch {
            taskDao.saveDraft(QuickAddDraftEntity(rawText = text, updatedAt = System.currentTimeMillis()))
        }
    }

    fun dismissChip(range: IntRange) {
        ignoredRanges.value = ignoredRanges.value + setOf(range)
    }

    fun saveQuickAdd(): Boolean {
        val parsed = parsedPreview.value
        if (!parsed.isValid) return false
        val now = System.currentTimeMillis()
        val task = TaskEntity(
            id = UUID.randomUUID().toString(),
            title = parsed.title,
            projectName = parsed.projectName,
            tagsCsv = parsed.tags.joinToString(","),
            priority = parsed.priority?.level ?: 1,
            dueDateEpochDay = parsed.dueDate?.toEpochDay() ?: _todayDate.value.toEpochDay(),
            dueTimeMinute = parsed.dueTime?.let { it.hour * 60 + it.minute },
            recurrenceLabel = parsed.chips.firstOrNull { it.kind == ChipKind.RECURRENCE }?.label,
            estimateMinutes = parsed.estimateMinutes,
            status = TaskEntity.STATUS_OPEN,
            lastTouchedAt = now,
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            taskDao.upsertTask(task)
            taskDao.clearDraft()
        }
        draftText.value = ""
        ignoredRanges.value = emptySet()
        return true
    }

    fun completeTask(task: TaskEntity) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            taskDao.markDone(task.id, now)
            taskDao.pushUndo(
                UndoJournalEntity(
                    id = UUID.randomUUID().toString(),
                    taskId = task.id,
                    action = UndoJournalEntity.ACTION_COMPLETE,
                    label = "Completed: ${task.title}",
                    createdAt = now
                )
            )
        }
    }

    fun reopenTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.markOpen(task.id, System.currentTimeMillis())
        }
    }

    fun deleteTask(task: TaskEntity) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            taskDao.softDelete(task.id, now)
            taskDao.pushUndo(
                UndoJournalEntity(
                    id = UUID.randomUUID().toString(),
                    taskId = task.id,
                    action = UndoJournalEntity.ACTION_DELETE,
                    label = "Deleted: ${task.title}",
                    createdAt = now
                )
            )
        }
    }

    fun undoLatest() {
        val entry = latestUndo.value ?: return
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            when (entry.action) {
                UndoJournalEntity.ACTION_DELETE -> taskDao.restore(entry.taskId, now)
                UndoJournalEntity.ACTION_COMPLETE -> taskDao.markOpen(entry.taskId, now)
            }
            taskDao.deleteUndo(entry.id)
        }
    }

    fun dismissUndo() {
        val entry = latestUndo.value ?: return
        viewModelScope.launch {
            taskDao.deleteUndo(entry.id)
        }
    }

    class Factory(
        private val taskDao: TaskDao,
        private val parser: QuickAddParser
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TasksViewModel(taskDao, parser) as T
        }
    }
}
