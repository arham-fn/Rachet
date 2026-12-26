package com.ratchet.app.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

enum class HabitCadenceType {
    DAILY,
    WEEKLY_TARGET,
    SPECIFIC_DAYS,
    INTERVAL
}

enum class HabitCompletionLevel {
    FULL,
    MINIMUM,
    SKIPPED_NEUTRAL
}

enum class HabitDayState {
    FULL,
    MINIMUM,
    UNLOGGED_DUE,
    SKIPPED_NEUTRAL,
    NOT_DUE,
    BEFORE_START,
    FUTURE
}

data class HabitDefinition(
    val id: String,
    val name: String,
    val cadenceType: HabitCadenceType,
    val startDate: LocalDate,
    val minimumVersionLabel: String,
    val weeklyTarget: Int = 7,
    val specificDays: Set<DayOfWeek> = emptySet(),
    val intervalDays: Int = 1,
    val isArchived: Boolean = false
)

data class HabitLogEntry(
    val date: LocalDate,
    val level: HabitCompletionLevel,
    val note: String? = null
)

data class HabitHeatmapCell(
    val date: LocalDate,
    val state: HabitDayState,
    val intensity: Int,
    val note: String? = null
)

data class WeeklyConsistencySummary(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val targetCount: Int,
    val effectiveTargetCount: Int,
    val fullCount: Int,
    val minimumCount: Int,
    val skippedNeutralCount: Int,
    val totalActiveCount: Int,
    val showUpRate: Double?,
    val targetMet: Boolean
)

data class MissRecoveryPrompt(
    val habitId: String,
    val relevantDate: LocalDate,
    val minimumVersionLabel: String,
    val message: String
)

data class HabitConsistencySnapshot(
    val habitId: String,
    val asOfDate: LocalDate,
    val currentWeek: WeeklyConsistencySummary,
    val ratchetClicksAllTime: Int,
    val activeMissPrompt: MissRecoveryPrompt?,
    val heatmap: List<HabitHeatmapCell>
)

data class HabitConsistencyConfig(
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val heatmapWeeks: Int = 12,
    val missPromptLookbackDays: Int = 2
)
