package com.ratchet.app.domain.recurrence

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.Month
import java.time.Year
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters

class RecurrenceEngine {

    fun nextOccurrence(
        rule: RecurrenceRule,
        scheduledDate: LocalDate,
        completedDate: LocalDate? = null,
        seriesAnchorDate: LocalDate = scheduledDate,
        completedOccurrenceCount: Int = 1
    ): LocalDate? {
        if (rule.endCondition is RecurrenceEndCondition.AfterCount &&
            completedOccurrenceCount >= rule.endCondition.maxOccurrences
        ) {
            return null
        }

        val baseDate = when (rule.anchorMode) {
            RecurrenceAnchorMode.SCHEDULED -> scheduledDate
            RecurrenceAnchorMode.COMPLETION -> completedDate ?: scheduledDate
        }

        val anchorDay = when (rule.anchorMode) {
            RecurrenceAnchorMode.SCHEDULED -> seriesAnchorDate.dayOfMonth
            RecurrenceAnchorMode.COMPLETION -> baseDate.dayOfMonth
        }

        val anchorMonth = when (rule.anchorMode) {
            RecurrenceAnchorMode.SCHEDULED -> seriesAnchorDate.month
            RecurrenceAnchorMode.COMPLETION -> baseDate.month
        }

        val next = when (rule.frequency) {
            RecurrenceFrequency.DAILY -> baseDate.plusDays(rule.interval.toLong())
            RecurrenceFrequency.WEEKLY -> nextWeeklyDate(baseDate, rule.interval, rule.daysOfWeek, rule.weekStart)
            RecurrenceFrequency.MONTHLY -> {
                val pattern = rule.monthlyPattern ?: MonthlyPattern.DayOfMonth(anchorDay)
                resolveMonthlyDate(YearMonth.from(baseDate).plusMonths(rule.interval.toLong()), pattern)
            }
            RecurrenceFrequency.YEARLY -> {
                val targetYear = baseDate.year + rule.interval
                val maxDay = anchorMonth.length(Year.isLeap(targetYear.toLong()))
                LocalDate.of(targetYear, anchorMonth, anchorDay.coerceIn(1, maxDay))
            }
        }

        if (rule.endCondition is RecurrenceEndCondition.UntilDate &&
            next.isAfter(rule.endCondition.endDateInclusive)
        ) {
            return null
        }

        return next
    }

    fun resolveWallClock(
        date: LocalDate,
        time: LocalTime,
        zoneId: ZoneId
    ): WallClockResolution {
        val localDateTime = LocalDateTime.of(date, time)
        val validOffsets = zoneId.rules.getValidOffsets(localDateTime)

        return when (validOffsets.size) {
            1 -> WallClockResolution(ZonedDateTime.of(localDateTime, zoneId), DstAdjustment.NONE)
            0 -> WallClockResolution(ZonedDateTime.of(localDateTime, zoneId), DstAdjustment.SPRING_FORWARD_SHIFTED)
            else -> WallClockResolution(
                ZonedDateTime.ofLocal(localDateTime, zoneId, validOffsets.first()),
                DstAdjustment.FALL_BACK_EARLIER_OFFSET
            )
        }
    }

    private fun nextWeeklyDate(
        baseDate: LocalDate,
        intervalWeeks: Int,
        daysOfWeek: Set<DayOfWeek>,
        weekStart: DayOfWeek
    ): LocalDate {
        if (daysOfWeek.isEmpty()) return baseDate.plusWeeks(intervalWeeks.toLong())
        val sortedOffsets = daysOfWeek.map { (it.value - weekStart.value + 7) % 7 }.sorted()
        val baseWeekStart = baseDate.with(TemporalAdjusters.previousOrSame(weekStart))
        val baseOffset = (baseDate.dayOfWeek.value - weekStart.value + 7) % 7
        val laterInSameWeek = sortedOffsets.firstOrNull { it > baseOffset }
        return if (laterInSameWeek != null) {
            baseWeekStart.plusDays(laterInSameWeek.toLong())
        } else {
            baseWeekStart.plusWeeks(intervalWeeks.toLong()).plusDays(sortedOffsets.first().toLong())
        }
    }

    private fun resolveMonthlyDate(ym: YearMonth, pattern: MonthlyPattern): LocalDate = when (pattern) {
        is MonthlyPattern.DayOfMonth -> ym.atDay(pattern.day.coerceIn(1, ym.lengthOfMonth()))
        MonthlyPattern.LastDayOfMonth -> ym.atEndOfMonth()
        is MonthlyPattern.NthWeekday -> {
            if (pattern.ordinal == -1) {
                ym.atEndOfMonth().with(TemporalAdjusters.previousOrSame(pattern.dayOfWeek))
            } else {
                ym.atDay(1).with(TemporalAdjusters.nextOrSame(pattern.dayOfWeek))
                    .plusWeeks((pattern.ordinal - 1).toLong())
            }
        }
    }
}
