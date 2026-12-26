package com.ratchet.app.domain.habit

import com.ratchet.app.domain.model.HabitCadenceType
import com.ratchet.app.domain.model.HabitCompletionLevel
import com.ratchet.app.domain.model.HabitDefinition
import com.ratchet.app.domain.model.HabitLogEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HabitConsistencyCalculatorTest {
    private val calc = HabitConsistencyCalculator()
    private val today = LocalDate.of(2026, 4, 10) // Friday

    @Test
    fun dailyHabitCountsFullAndMinimumAsClicks() {
        val habit = HabitDefinition(
            id = "h1",
            name = "Lift",
            cadenceType = HabitCadenceType.DAILY,
            startDate = today.minusDays(4),
            minimumVersionLabel = "2 minutes"
        )
        val logs = listOf(
            HabitLogEntry(today.minusDays(2), HabitCompletionLevel.FULL),
            HabitLogEntry(today.minusDays(1), HabitCompletionLevel.MINIMUM),
            HabitLogEntry(today, HabitCompletionLevel.FULL)
        )
        val snap = calc.calculate(habit, logs, asOfDate = today)
        assertEquals(3, snap.ratchetClicksAllTime)
        assertEquals(3, snap.currentWeek.totalActiveCount)
        assertNull(snap.activeMissPrompt)
        assertEquals(12 * 7, snap.heatmap.size)
    }

    @Test
    fun unloggedYesterdayTriggersNeutralMinimumVersionPrompt() {
        val habit = HabitDefinition(
            id = "h2",
            name = "Read",
            cadenceType = HabitCadenceType.DAILY,
            startDate = today.minusDays(3),
            minimumVersionLabel = "1 page"
        )
        val snap = calc.calculate(habit, emptyList(), asOfDate = today)
        assertNotNull(snap.activeMissPrompt)
        assertTrue(snap.activeMissPrompt!!.message.contains("1 page"))
    }
}
