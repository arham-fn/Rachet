package com.ratchet.app.domain.insight

import com.ratchet.app.domain.model.WellnessSnapshot

data class InsightCard(
    val id: String,
    val title: String,
    val message: String,
    val sampleSize: Int
)

/**
 * Rule-based insight generator.
 * Enforces minimum-data thresholds, uses "tends to" wording, and never makes causal claims.
 */
class RuleBasedInsightEngine(
    private val minSamples: Int = 5
) {
    fun generate(snapshots: List<WellnessSnapshot>): InsightCard? {
        val withSleepAndEnergy = snapshots.filter { it.sleepMinutes != null && it.energyLevel != null }
        if (withSleepAndEnergy.size < minSamples) return null

        val wellRested = withSleepAndEnergy.filter { (it.sleepMinutes ?: 0) >= 420 }
        val shortSleep = withSleepAndEnergy.filter { (it.sleepMinutes ?: 0) < 390 }
        if (wellRested.size >= 2 && shortSleep.size >= 2) {
            val highAvg = wellRested.mapNotNull { it.energyLevel }.average()
            val lowAvg = shortSleep.mapNotNull { it.energyLevel }.average()
            if (highAvg - lowAvg >= 0.6) {
                return InsightCard(
                    id = "sleep_energy_pattern",
                    title = "SLEEP & ENERGY PATTERN",
                    message = "After 7h+ sleep, your logged energy tends to be higher (avg %.1f/5 vs %.1f/5).".format(highAvg, lowAvg),
                    sampleSize = withSleepAndEnergy.size
                )
            }
        }

        val moods = snapshots.mapNotNull { it.moodLevel }
        if (moods.size >= minSamples) {
            val avgMood = moods.average()
            return InsightCard(
                id = "mood_baseline",
                title = "MOOD BASELINE",
                message = "Over the last ${moods.size} check-ins, your mood tends to sit around %.1f/5.".format(avgMood),
                sampleSize = moods.size
            )
        }
        return null
    }
}
