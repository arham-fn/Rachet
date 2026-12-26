package com.ratchet.app.domain.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlotConflictResolverTest {
    private val resolver = SlotConflictResolver()

    @Test
    fun noConflictReturnsCandidateSlot() {
        val existing = listOf(TimeSlot("1", "Standup", 9 * 60, 9 * 60 + 30))
        val result = resolver.checkAndPropose(10 * 60, 60, existing)
        assertFalse(result.hasConflict)
        assertEquals(10 * 60, result.proposedStartMinute)
    }

    @Test
    fun overlappingSlotProposesNearestFreeSlotAfter() {
        val existing = listOf(TimeSlot("1", "Gym", 18 * 60, 19 * 60))
        val result = resolver.checkAndPropose(18 * 60 + 30, 60, existing)
        assertTrue(result.hasConflict)
        assertEquals(19 * 60, result.proposedStartMinute)
        assertEquals(20 * 60, result.proposedEndMinute)
    }
}
