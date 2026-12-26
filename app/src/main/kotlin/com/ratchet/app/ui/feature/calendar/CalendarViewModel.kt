package com.ratchet.app.ui.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ratchet.app.data.db.dao.CalendarDao
import com.ratchet.app.data.db.entity.CalendarEventEntity
import com.ratchet.app.domain.calendar.SlotConflictResolver
import com.ratchet.app.domain.calendar.SlotConflictResult
import com.ratchet.app.domain.calendar.TimeSlot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

enum class CalendarViewMode { DAY, WEEK, MONTH }

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val calendarDao: CalendarDao,
    private val conflictResolver: SlotConflictResolver
) : ViewModel() {

    val selectedDate = MutableStateFlow(LocalDate.now())
    val viewMode = MutableStateFlow(CalendarViewMode.DAY)
    val lastConflict = MutableStateFlow<SlotConflictResult?>(null)

    val events: StateFlow<List<CalendarEventEntity>> = selectedDate
        .flatMapLatest { date ->
            val start = date.minusDays(14).toEpochDay()
            val end = date.plusDays(30).toEpochDay()
            calendarDao.observeEventsInRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addEvent(title: String, startMinute: Int, durationMinutes: Int, isTimeBlock: Boolean, isHabitReserved: Boolean) {
        if (title.isBlank()) return
        val day = selectedDate.value.toEpochDay()
        val existing = events.value
            .filter { it.dateEpochDay == day }
            .map { TimeSlot(it.id, it.title, it.startMinute, it.endMinute) }

        val check = conflictResolver.checkAndPropose(
            candidateStartMinute = startMinute,
            durationMinutes = durationMinutes,
            existingSlots = existing
        )
        if (check.hasConflict) {
            lastConflict.value = check
            return
        }
        lastConflict.value = null
        insertEvent(title.trim(), day, startMinute, (startMinute + durationMinutes).coerceAtMost(1440), isTimeBlock, isHabitReserved)
    }

    fun acceptProposedSlot(title: String, isTimeBlock: Boolean, isHabitReserved: Boolean) {
        val conflict = lastConflict.value ?: return
        val start = conflict.proposedStartMinute ?: return
        val end = conflict.proposedEndMinute ?: return
        lastConflict.value = null
        insertEvent(title.trim().ifEmpty { "Scheduled block" }, selectedDate.value.toEpochDay(), start, end, isTimeBlock, isHabitReserved)
    }

    fun shiftEvent(event: CalendarEventEntity, deltaMinutes: Int) {
        val duration = event.endMinute - event.startMinute
        val newStart = (event.startMinute + deltaMinutes).coerceIn(0, 1440 - duration)
        val newEnd = newStart + duration
        viewModelScope.launch {
            calendarDao.rescheduleEvent(event.id, event.dateEpochDay, newStart, newEnd, System.currentTimeMillis())
        }
    }

    fun moveToNextDay(event: CalendarEventEntity) {
        viewModelScope.launch {
            calendarDao.rescheduleEvent(event.id, event.dateEpochDay + 1, event.startMinute, event.endMinute, System.currentTimeMillis())
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            calendarDao.softDeleteEvent(eventId, System.currentTimeMillis())
        }
    }

    private fun insertEvent(
        title: String,
        epochDay: Long,
        start: Int,
        end: Int,
        isTimeBlock: Boolean,
        isHabitReserved: Boolean
    ) {
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            calendarDao.upsertEvent(
                CalendarEventEntity(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    dateEpochDay = epochDay,
                    startMinute = start,
                    endMinute = end,
                    isTimeBlock = isTimeBlock,
                    isHabitReserved = isHabitReserved,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    class Factory(
        private val calendarDao: CalendarDao,
        private val conflictResolver: SlotConflictResolver
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CalendarViewModel(calendarDao, conflictResolver) as T
        }
    }
}
