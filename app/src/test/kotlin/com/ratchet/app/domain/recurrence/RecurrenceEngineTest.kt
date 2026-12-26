package com.ratchet.app.domain.recurrence

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class RecurrenceEngineTest {
    private val engine = RecurrenceEngine()

    @Test
    fun monthly31stClampsFebAndRestoresMar31() {
        val rule = RecurrenceRule(RecurrenceFrequency.MONTHLY, 1, monthlyPattern = MonthlyPattern.DayOfMonth(31))
        val jan = LocalDate.of(2026, 1, 31)
        val feb = engine.nextOccurrence(rule, jan, seriesAnchorDate = jan)!!
        val mar = engine.nextOccurrence(rule, feb, seriesAnchorDate = jan)!!
        assertEquals(LocalDate.of(2026, 2, 28), feb)
        assertEquals(LocalDate.of(2026, 3, 31), mar)
    }

    @Test
    fun dailyRespectsAnchorMode() {
        val scheduled = LocalDate.of(2026, 4, 1)
        val late = LocalDate.of(2026, 4, 5)
        val schedRule = RecurrenceRule(RecurrenceFrequency.DAILY, 3, anchorMode = RecurrenceAnchorMode.SCHEDULED)
        val compRule = schedRule.copy(anchorMode = RecurrenceAnchorMode.COMPLETION)
        assertEquals(LocalDate.of(2026, 4, 4), engine.nextOccurrence(schedRule, scheduled, late))
        assertEquals(LocalDate.of(2026, 4, 8), engine.nextOccurrence(compRule, scheduled, late))
    }

    @Test
    fun untilDateStopsNextOccurrence() {
        val rule = RecurrenceRule(
            RecurrenceFrequency.DAILY, 2,
            endCondition = RecurrenceEndCondition.UntilDate(LocalDate.of(2026, 4, 5))
        )
        assertNull(engine.nextOccurrence(rule, LocalDate.of(2026, 4, 5)))
    }

    @Test
    fun dstSpringForwardAndFallBackHandled() {
        val ny = ZoneId.of("America/New_York")
        val spring = engine.resolveWallClock(LocalDate.of(2026, 3, 8), LocalTime.of(2, 30), ny)
        assertEquals(DstAdjustment.SPRING_FORWARD_SHIFTED, spring.adjustment)
        val fall = engine.resolveWallClock(LocalDate.of(2026, 11, 1), LocalTime.of(1, 30), ny)
        assertEquals(DstAdjustment.FALL_BACK_EARLIER_OFFSET, fall.adjustment)
    }
}
