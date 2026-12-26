package com.ratchet.app.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class GoalItem(
    val id: String,
    val title: String,
    val progressPercent: Int,
    val lastActivityDate: LocalDate
) {
    fun isStalled(asOfDate: LocalDate, thresholdDays: Long = 14L): Boolean =
        ChronoUnit.DAYS.between(lastActivityDate, asOfDate) >= thresholdDays
}

data class RoutineStepItem(
    val id: String,
    val title: String,
    val done: Boolean = false
)

data class RoutineItem(
    val id: String,
    val name: String,
    val type: String, // MORNING / EVENING
    val steps: List<RoutineStepItem>
)

data class CountdownItem(
    val id: String,
    val title: String,
    val targetDate: LocalDate
) {
    fun daysRemaining(asOfDate: LocalDate): Long =
        ChronoUnit.DAYS.between(asOfDate, targetDate)
}

object BacklogPruningRule {
    const val STALE_THRESHOLD_DAYS: Long = 30L

    fun isStale(lastTouchedEpochMillis: Long, nowEpochMillis: Long): Boolean {
        val thirtyDaysMs = STALE_THRESHOLD_DAYS * 24L * 60L * 60L * 1000L
        return (nowEpochMillis - lastTouchedEpochMillis) >= thirtyDaysMs
    }
}
