package com.ratchet.app.domain.parser

import com.ratchet.app.domain.recurrence.MonthlyPattern
import com.ratchet.app.domain.recurrence.RecurrenceFrequency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class QuickAddParserTest {
    private val parser = QuickAddParser()
    private val refDate = LocalDate.of(2026, 4, 10)

    @Test
    fun parsesGymTomorrow6pm() {
        val result = parser.parse("gym tomorrow 6pm", refDate)
        assertTrue(result.isValid)
        assertEquals("gym", result.title)
        assertEquals(LocalDate.of(2026, 4, 11), result.dueDate)
        assertEquals(LocalTime.of(18, 0), result.dueTime)
    }

    @Test
    fun parsesPayRentEvery1st() {
        val result = parser.parse("pay rent every 1st", refDate)
        assertEquals("pay rent", result.title)
        assertEquals(RecurrenceFrequency.MONTHLY, result.recurrence?.frequency)
        assertEquals(MonthlyPattern.DayOfMonth(1), result.recurrence?.monthlyPattern)
        assertEquals(LocalDate.of(2026, 5, 1), result.dueDate)
        assertTrue(result.isDueDateInferredFromRecurrence)
    }

    @Test
    fun doesNotMisparseEmailOrCSharp() {
        val result = parser.parse("Email alice@example.com about C# port tomorrow", refDate)
        assertEquals("Email alice@example.com about C# port", result.title)
        assertNull(result.projectName)
        assertTrue(result.tags.isEmpty())
    }

    @Test
    fun dismissesChipByRange() {
        val first = parser.parse("Meet tomorrow 6pm", refDate)
        val dateChip = first.chips.first { it.kind == ChipKind.DUE_DATE }
        val after = parser.parse("Meet tomorrow 6pm", refDate, ignoredRanges = setOf(dateChip.range))
        assertEquals("Meet tomorrow", after.title)
        assertNull(after.dueDate)
        assertEquals(LocalTime.of(18, 0), after.dueTime)
    }

    @Test
    fun metadataOnlyIsInvalid() {
        assertFalse(parser.parse("tomorrow 6pm #errands", refDate).isValid)
    }
}
