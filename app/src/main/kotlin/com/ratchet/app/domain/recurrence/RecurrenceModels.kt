package com.ratchet.app.domain.recurrence

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZonedDateTime

enum class RecurrenceFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

enum class RecurrenceAnchorMode {
    SCHEDULED,
    COMPLETION
}

sealed interface MonthlyPattern {
    data class DayOfMonth(val day: Int) : MonthlyPattern {
        init {
            require(day in 1..31) { "Day of month must be in 1..31, got $day" }
        }
    }

    data object LastDayOfMonth : MonthlyPattern

    /**
     * [ordinal] must be 1..4 (1st..4th) or -1 (last weekday of month).
     */
    data class NthWeekday(
        val ordinal: Int,
        val dayOfWeek: DayOfWeek
    ) : MonthlyPattern {
        init {
            require(ordinal in 1..4 || ordinal == -1) {
                "Weekday ordinal must be 1..4 or -1 (last), got $ordinal"
            }
        }
    }
}

sealed interface RecurrenceEndCondition {
    data object Never : RecurrenceEndCondition
    data class UntilDate(val endDateInclusive: LocalDate) : RecurrenceEndCondition
    data class AfterCount(val maxOccurrences: Int) : RecurrenceEndCondition {
        init {
            require(maxOccurrences >= 1) { "maxOccurrences must be >= 1, got $maxOccurrences" }
        }
    }
}

data class RecurrenceRule(
    val frequency: RecurrenceFrequency,
    val interval: Int = 1,
    val daysOfWeek: Set<DayOfWeek> = emptySet(),
    val monthlyPattern: MonthlyPattern? = null,
    val anchorMode: RecurrenceAnchorMode = RecurrenceAnchorMode.SCHEDULED,
    val endCondition: RecurrenceEndCondition = RecurrenceEndCondition.Never,
    val weekStart: DayOfWeek = DayOfWeek.MONDAY
) {
    init {
        require(interval >= 1) { "Recurrence interval must be >= 1, got $interval" }
    }
}

enum class DstAdjustment {
    NONE,
    SPRING_FORWARD_SHIFTED,
    FALL_BACK_EARLIER_OFFSET
}

data class WallClockResolution(
    val zonedDateTime: ZonedDateTime,
    val adjustment: DstAdjustment
)
