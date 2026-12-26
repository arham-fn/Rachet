package com.ratchet.app.domain.habit

import com.ratchet.app.domain.model.HabitCadenceType
import com.ratchet.app.domain.model.HabitCompletionLevel
import com.ratchet.app.domain.model.HabitConsistencyConfig
import com.ratchet.app.domain.model.HabitConsistencySnapshot
import com.ratchet.app.domain.model.HabitDayState
import com.ratchet.app.domain.model.HabitDefinition
import com.ratchet.app.domain.model.HabitHeatmapCell
import com.ratchet.app.domain.model.HabitLogEntry
import com.ratchet.app.domain.model.MissRecoveryPrompt
import com.ratchet.app.domain.model.WeeklyConsistencySummary
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import kotlin.math.min

/**
 * Pure Kotlin habit consistency engine.
 * Philosophy: Progress over streaks. A miss is neutral and offers the minimum version.
 */
class HabitConsistencyCalculator {

    fun calculate(
        habit: HabitDefinition,
        logs: List<HabitLogEntry>,
        asOfDate: LocalDate,
        config: HabitConsistencyConfig = HabitConsistencyConfig()
    ): HabitConsistencySnapshot {
        val logsByDate = logs.associateBy { it.date }
        val weekStart = asOfDate.with(TemporalAdjusters.previousOrSame(config.weekStart))
        val weekEnd = weekStart.plusDays(6)

        var fullInWeek = 0
        var minInWeek = 0
        var skippedInWeek = 0
        var activeDaysInWeek = 0
        var scheduledInWeek = 0

        for (offset in 0L..6L) {
            val d = weekStart.plusDays(offset)
            if (d.isBefore(habit.startDate)) continue
            activeDaysInWeek++
            val log = logsByDate[d]
            val skipped = log?.level == HabitCompletionLevel.SKIPPED_NEUTRAL
            if (skipped) skippedInWeek++
            if (habit.cadenceType != HabitCadenceType.WEEKLY_TARGET && isScheduledOn(habit, d)) {
                scheduledInWeek++
            }
            if (!d.isAfter(asOfDate) && log != null) {
                when (log.level) {
                    HabitCompletionLevel.FULL -> fullInWeek++
                    HabitCompletionLevel.MINIMUM -> minInWeek++
                    HabitCompletionLevel.SKIPPED_NEUTRAL -> Unit
                }
            }
        }

        val target = when (habit.cadenceType) {
            HabitCadenceType.WEEKLY_TARGET -> min(habit.weeklyTarget, activeDaysInWeek)
            else -> scheduledInWeek
        }
        val effectiveTarget = (target - skippedInWeek).coerceAtLeast(0)
        val totalActive = fullInWeek + minInWeek
        val showUpRate = if (effectiveTarget > 0) (totalActive.toDouble() / effectiveTarget).coerceIn(0.0, 1.0) else null

        val currentWeek = WeeklyConsistencySummary(
            weekStart = weekStart,
            weekEnd = weekEnd,
            targetCount = target,
            effectiveTargetCount = effectiveTarget,
            fullCount = fullInWeek,
            minimumCount = minInWeek,
            skippedNeutralCount = skippedInWeek,
            totalActiveCount = totalActive,
            showUpRate = showUpRate,
            targetMet = effectiveTarget > 0 && totalActive >= effectiveTarget
        )

        val allTimeClicks = logsByDate.values.count {
            it.level == HabitCompletionLevel.FULL || it.level == HabitCompletionLevel.MINIMUM
        }

        val missPrompt = buildMissPrompt(habit, logsByDate, asOfDate, config)
        val heatmap = buildHeatmap(habit, logsByDate, asOfDate, config)

        return HabitConsistencySnapshot(
            habitId = habit.id,
            asOfDate = asOfDate,
            currentWeek = currentWeek,
            ratchetClicksAllTime = allTimeClicks,
            activeMissPrompt = missPrompt,
            heatmap = heatmap
        )
    }

    fun isScheduledOn(habit: HabitDefinition, date: LocalDate): Boolean {
        if (date.isBefore(habit.startDate)) return false
        return when (habit.cadenceType) {
            HabitCadenceType.DAILY -> true
            HabitCadenceType.SPECIFIC_DAYS -> date.dayOfWeek in habit.specificDays
            HabitCadenceType.INTERVAL -> ChronoUnit.DAYS.between(habit.startDate, date) % habit.intervalDays.toLong() == 0L
            HabitCadenceType.WEEKLY_TARGET -> false
        }
    }

    private fun buildMissPrompt(
        habit: HabitDefinition,
        logsByDate: Map<LocalDate, HabitLogEntry>,
        asOfDate: LocalDate,
        config: HabitConsistencyConfig
    ): MissRecoveryPrompt? {
        if (logsByDate[asOfDate] != null) return null
        for (daysBack in 1..config.missPromptLookbackDays) {
            val candidate = asOfDate.minusDays(daysBack.toLong())
            if (candidate.isBefore(habit.startDate)) break
            if (habit.cadenceType != HabitCadenceType.WEEKLY_TARGET && !isScheduledOn(habit, candidate)) continue
            if (logsByDate[candidate] == null) {
                return MissRecoveryPrompt(
                    habitId = habit.id,
                    relevantDate = candidate,
                    minimumVersionLabel = habit.minimumVersionLabel,
                    message = "Unlogged ${if (daysBack == 1) "yesterday" else "${daysBack}d ago"}. Minimum version: ${habit.minimumVersionLabel}."
                )
            }
        }
        return null
    }

    private fun buildHeatmap(
        habit: HabitDefinition,
        logsByDate: Map<LocalDate, HabitLogEntry>,
        asOfDate: LocalDate,
        config: HabitConsistencyConfig
    ): List<HabitHeatmapCell> {
        val currentWeekStart = asOfDate.with(TemporalAdjusters.previousOrSame(config.weekStart))
        val gridStart = currentWeekStart.minusWeeks((config.heatmapWeeks - 1).toLong())
        val gridEnd = currentWeekStart.plusDays(6)

        val cells = mutableListOf<HabitHeatmapCell>()
        var cursor = gridStart
        while (!cursor.isAfter(gridEnd)) {
            val log = logsByDate[cursor]
            val state = when {
                cursor.isAfter(asOfDate) -> HabitDayState.FUTURE
                cursor.isBefore(habit.startDate) -> HabitDayState.BEFORE_START
                log?.level == HabitCompletionLevel.FULL -> HabitDayState.FULL
                log?.level == HabitCompletionLevel.MINIMUM -> HabitDayState.MINIMUM
                log?.level == HabitCompletionLevel.SKIPPED_NEUTRAL -> HabitDayState.SKIPPED_NEUTRAL
                habit.cadenceType == HabitCadenceType.WEEKLY_TARGET -> HabitDayState.NOT_DUE
                isScheduledOn(habit, cursor) -> HabitDayState.UNLOGGED_DUE
                else -> HabitDayState.NOT_DUE
            }
            val intensity = when (state) {
                HabitDayState.FULL -> 2
                HabitDayState.MINIMUM -> 1
                else -> 0
            }
            cells += HabitHeatmapCell(date = cursor, state = state, intensity = intensity, note = log?.note)
            cursor = cursor.plusDays(1)
        }
        return cells
    }
}
