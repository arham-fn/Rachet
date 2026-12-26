package com.ratchet.app.domain.persona

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PersonaEngineTest {
    private val engine = PersonaEngine()
    private val date = LocalDate.of(2026, 4, 10)

    @Test
    fun deterministicForSameDateAndStats() {
        val first = engine.resolve(date, PersonaStats(hourOfDay = 10))
        val second = engine.resolve(date, PersonaStats(hourOfDay = 10))
        assertEquals(first, second)
    }

    @Test
    fun allSixModesHaveAtLeast15Greetings() {
        PersonaMode.entries.forEach { mode ->
            assertTrue("Mode $mode must have >= 15 greetings", engine.greetingsFor(mode).size >= 15)
        }
    }

    @Test
    fun nightAndRecoveryModesTriggerFromStats() {
        assertEquals(PersonaMode.NIGHT, engine.resolve(date, PersonaStats(hourOfDay = 22)).mode)
        assertEquals(PersonaMode.RECOVERY, engine.resolve(date, PersonaStats(hourOfDay = 10, sleepMinutes = 300)).mode)
    }
}
