package com.ratchet.app.domain.insight

import com.ratchet.app.domain.model.WellnessSnapshot
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RuleBasedInsightEngineTest {
    private val engine = RuleBasedInsightEngine(minSamples = 5)
    private val base = LocalDate.of(2026, 4, 1)

    @Test
    fun returnsNullBelowMinimumDataThreshold() {
        val few = listOf(
            WellnessSnapshot(base, sleepMinutes = 480, energyLevel = 5),
            WellnessSnapshot(base.plusDays(1), sleepMinutes = 300, energyLevel = 2)
        )
        assertNull(engine.generate(few))
    }

    @Test
    fun usesTendsToWordingForSleepEnergyPattern() {
        val samples = listOf(
            WellnessSnapshot(base, sleepMinutes = 480, energyLevel = 5),
            WellnessSnapshot(base.plusDays(1), sleepMinutes = 450, energyLevel = 4),
            WellnessSnapshot(base.plusDays(2), sleepMinutes = 320, energyLevel = 2),
            WellnessSnapshot(base.plusDays(3), sleepMinutes = 340, energyLevel = 2),
            WellnessSnapshot(base.plusDays(4), sleepMinutes = 430, energyLevel = 4)
        )
        val insight = engine.generate(samples)
        assertNotNull(insight)
        assertTrue(insight!!.message.contains("tends to"))
    }
}
