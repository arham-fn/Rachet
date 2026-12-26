package com.ratchet.app.ui.feature.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ratchet.app.data.db.dao.HabitDao
import com.ratchet.app.data.db.entity.HabitEntity
import com.ratchet.app.data.db.entity.HabitLogEntity
import com.ratchet.app.domain.habit.HabitConsistencyCalculator
import com.ratchet.app.domain.model.HabitCadenceType
import com.ratchet.app.domain.model.HabitCompletionLevel
import com.ratchet.app.domain.model.HabitConsistencySnapshot
import com.ratchet.app.domain.model.HabitDefinition
import com.ratchet.app.domain.model.HabitLogEntry
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class HabitCardUiModel(
    val entity: HabitEntity,
    val todayLevel: HabitCompletionLevel?,
    val snapshot: HabitConsistencySnapshot
)

class HabitsViewModel(
    private val habitDao: HabitDao,
    private val calculator: HabitConsistencyCalculator
) : ViewModel() {

    private val today: LocalDate = LocalDate.now()
    private val sinceEpochDay: Long = today.minusWeeks(14).toEpochDay()

    val habits: StateFlow<List<HabitCardUiModel>> = combine(
        habitDao.observeActiveHabits(),
        habitDao.observeLogsSince(sinceEpochDay)
    ) { habitEntities, logEntities ->
        val logsByHabit = logEntities.groupBy { it.habitId }
        habitEntities.map { entity ->
            val domainHabit = HabitDefinition(
                id = entity.id,
                name = entity.name,
                cadenceType = runCatching { HabitCadenceType.valueOf(entity.cadenceType) }
                    .getOrDefault(HabitCadenceType.DAILY),
                startDate = LocalDate.ofEpochDay(entity.startDateEpochDay),
                minimumVersionLabel = entity.minimumVersionLabel,
                weeklyTarget = entity.weeklyTarget
            )
            val domainLogs = logsByHabit[entity.id].orEmpty().mapNotNull { log ->
                val level = runCatching { HabitCompletionLevel.valueOf(log.completionLevel) }.getOrNull()
                    ?: return@mapNotNull null
                HabitLogEntry(date = LocalDate.ofEpochDay(log.dateEpochDay), level = level, note = log.note)
            }
            val todayLevel = domainLogs.firstOrNull { it.date == today }?.level
            val snapshot = calculator.calculate(domainHabit, domainLogs, asOfDate = today)
            HabitCardUiModel(entity = entity, todayLevel = todayLevel, snapshot = snapshot)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addHabit(name: String, minimumVersion: String, weeklyTarget: Int) {
        if (name.isBlank()) return
        val now = System.currentTimeMillis()
        val cadence = if (weeklyTarget >= 7) HabitCadenceType.DAILY.name else HabitCadenceType.WEEKLY_TARGET.name
        viewModelScope.launch {
            habitDao.upsertHabit(
                HabitEntity(
                    id = UUID.randomUUID().toString(),
                    name = name.trim(),
                    cadenceType = cadence,
                    weeklyTarget = weeklyTarget.coerceIn(1, 7),
                    minimumVersionLabel = minimumVersion.trim().ifEmpty { "2 minutes" },
                    startDateEpochDay = today.toEpochDay(),
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    fun logToday(habitId: String, level: HabitCompletionLevel) {
        val now = System.currentTimeMillis()
        val epochDay = today.toEpochDay()
        viewModelScope.launch {
            habitDao.upsertLog(
                HabitLogEntity(
                    id = "${habitId}_$epochDay",
                    habitId = habitId,
                    dateEpochDay = epochDay,
                    completionLevel = level.name,
                    loggedAt = now,
                    updatedAt = now
                )
            )
        }
    }

    fun clearToday(habitId: String) {
        viewModelScope.launch {
            habitDao.deleteLog(habitId, today.toEpochDay())
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch {
            habitDao.softDeleteHabit(habitId, System.currentTimeMillis())
        }
    }

    class Factory(
        private val habitDao: HabitDao,
        private val calculator: HabitConsistencyCalculator
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HabitsViewModel(habitDao, calculator) as T
        }
    }
}
