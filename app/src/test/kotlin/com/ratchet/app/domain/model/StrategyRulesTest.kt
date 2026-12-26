package com.ratchet.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StrategyRulesTest {
    private val today = LocalDate.of(2026, 4, 10)

    @Test
    fun goalFlagsStallAfter14Days() {
        val active = GoalItem("1", "Ship v1", 50, today.minusDays(5))
        val stalled = GoalItem("2", "Strength", 30, today.minusDays(14))
        assertFalse(active.isStalled(today))
        assertTrue(stalled.isStalled(today))
    }

    @Test
    fun countdownComputesDaysRemaining() {
        val cd = CountdownItem("c1", "Exam", today.plusDays(10))
        assertEquals(10L, cd.daysRemaining(today))
    }

    @Test
    fun backlogPruningFlagsUntouched30Days() {
        val now = 40L * 24L * 60L * 60L * 1000L
        val twentyDaysAgo = now - (20L * 24L * 60L * 60L * 1000L)
        val thirtyOneDaysAgo = now - (31L * 24L * 60L * 60L * 1000L)
        assertFalse(BacklogPruningRule.isStale(twentyDaysAgo, now))
        assertTrue(BacklogPruningRule.isStale(thirtyOneDaysAgo, now))
    }
}
