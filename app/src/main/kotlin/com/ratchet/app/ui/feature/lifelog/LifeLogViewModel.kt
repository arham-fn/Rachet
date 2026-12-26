package com.ratchet.app.ui.feature.lifelog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ratchet.app.data.db.dao.LifeLogDao
import com.ratchet.app.data.db.entity.LifeLogEntryEntity
import com.ratchet.app.domain.capacity.CrossDomainLoadRules
import com.ratchet.app.domain.insight.InsightCard
import com.ratchet.app.domain.insight.RuleBasedInsightEngine
import com.ratchet.app.domain.model.CrossDomainLoadAdjustment
import com.ratchet.app.domain.model.WellnessSnapshot
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class LifeLogViewModel(
    private val lifeLogDao: LifeLogDao,
    private val loadRules: CrossDomainLoadRules,
    private val insightEngine: RuleBasedInsightEngine
) : ViewModel() {

    private val today = LocalDate.now()
    private val todayEpochDay = today.toEpochDay()
    private val baseCapacityMinutes = 240

    val todayEntry: StateFlow<LifeLogEntryEntity> = lifeLogDao
        .observeEntry(todayEpochDay)
        .map { it ?: LifeLogEntryEntity(dateEpochDay = todayEpochDay, updatedAt = 0L) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            LifeLogEntryEntity(dateEpochDay = todayEpochDay, updatedAt = 0L)
        )

    val recentEntries: StateFlow<List<LifeLogEntryEntity>> = lifeLogDao
        .observeRecent(14)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val loadAdjustment: StateFlow<CrossDomainLoadAdjustment> = todayEntry
        .map { entry ->
            loadRules.evaluate(
                baseCapacityMinutes = baseCapacityMinutes,
                today = WellnessSnapshot(
                    date = today,
                    sleepMinutes = entry.sleepMinutes,
                    energyLevel = entry.energy,
                    moodLevel = entry.mood
                )
            )
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            loadRules.evaluate(baseCapacityMinutes, null)
        )

    val insight: StateFlow<InsightCard?> = recentEntries
        .map { rows ->
            insightEngine.generate(
                rows.map {
                    WellnessSnapshot(
                        date = LocalDate.ofEpochDay(it.dateEpochDay),
                        sleepMinutes = it.sleepMinutes,
                        energyLevel = it.energy,
                        moodLevel = it.mood
                    )
                }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setMood(mood: Int) = updateToday { it.copy(mood = mood.coerceIn(1, 5)) }
    fun setEnergy(energy: Int) = updateToday { it.copy(energy = energy.coerceIn(1, 5)) }
    fun adjustSleep(deltaMinutes: Int) = updateToday {
        val current = it.sleepMinutes ?: 420
        it.copy(sleepMinutes = (current + deltaMinutes).coerceIn(0, 960))
    }
    fun setJournalNote(note: String) = updateToday { it.copy(journalNote = note) }

    private fun updateToday(transform: (LifeLogEntryEntity) -> LifeLogEntryEntity) {
        val updated = transform(todayEntry.value).copy(updatedAt = System.currentTimeMillis())
        viewModelScope.launch { lifeLogDao.upsert(updated) }
    }

    class Factory(
        private val lifeLogDao: LifeLogDao,
        private val loadRules: CrossDomainLoadRules,
        private val insightEngine: RuleBasedInsightEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LifeLogViewModel(lifeLogDao, loadRules, insightEngine) as T
        }
    }
}
