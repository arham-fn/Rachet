package com.ratchet.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CourseworkModelsTest {
    private val today = LocalDate.of(2026, 4, 10)

    @Test
    fun detectsOverdueOnlyWhenNotSubmitted() {
        val overdue = CourseworkSummary("1", "Lab 3", CourseworkType.ASSIGNMENT, "CS101", today.minusDays(2), CourseworkStatus.IN_PROGRESS)
        val submitted = overdue.copy(status = CourseworkStatus.SUBMITTED)
        assertTrue(overdue.isOverdue(today))
        assertFalse(submitted.isOverdue(today))
        assertEquals(-2L, overdue.daysLeft(today))
    }
}
