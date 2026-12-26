package com.ratchet.app.domain.capacity

import com.ratchet.app.domain.model.LoadAdjustmentCode
import com.ratchet.app.domain.model.WellnessSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CrossDomainLoadRulesTest {
    private val rules = CrossDomainLoadRules()
    private val today = LocalDate.of(2026, 4, 10)

    @Test
    fun lowSleepAndLowEnergyReduceSuggestedLoadWithReason() {
        val result = rules.evaluate(
            baseCapacityMinutes = 240,
            today = WellnessSnapshot(today, sleepMinutes = 270, energyLevel = 1)
        )
        assertTrue(result.isReduced)
        assertEquals(0.50, result.combinedMultiplier, 0.001)
        assertEquals(120, result.adjustedCapacityMinutes)
        assertEquals(listOf(LoadAdjustmentCode.VERY_LOW_SLEEP, LoadAdjustmentCode.VERY_LOW_ENERGY), result.appliedFactors.map { it.code })
        assertTrue(result.summaryReason!!.contains("4h 30m"))
        assertTrue(result.summaryReason!!.contains("Energy rated 1/5"))
    }

    @Test
    fun normalWellnessLeavesCapacityUnchanged() {
        val result = rules.evaluate(
            baseCapacityMinutes = 240,
            today = WellnessSnapshot(today, sleepMinutes = 450, energyLevel = 4)
        )
        assertFalse(result.isReduced)
        assertEquals(240, result.adjustedCapacityMinutes)
    }
}
