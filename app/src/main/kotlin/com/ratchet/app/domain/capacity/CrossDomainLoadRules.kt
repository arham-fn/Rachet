package com.ratchet.app.domain.capacity

import com.ratchet.app.domain.model.CrossDomainLoadAdjustment
import com.ratchet.app.domain.model.LoadAdjustmentCode
import com.ratchet.app.domain.model.LoadFactorReason
import com.ratchet.app.domain.model.WellnessSnapshot
import kotlin.math.roundToInt

/**
 * Lowers suggested daily capacity on low sleep or low energy, always showing the exact reason.
 */
class CrossDomainLoadRules(
    private val minCombinedMultiplier: Double = 0.50,
    private val minAdjustedFloorMinutes: Int = 30
) {
    fun evaluate(
        baseCapacityMinutes: Int,
        today: WellnessSnapshot?
    ): CrossDomainLoadAdjustment {
        if (baseCapacityMinutes <= 0 || today == null) {
            return CrossDomainLoadAdjustment(baseCapacityMinutes, baseCapacityMinutes, 1.0, emptyList(), null)
        }

        val factors = mutableListOf<LoadFactorReason>()
        val sleep = today.sleepMinutes
        if (sleep != null) {
            when {
                sleep < 300 -> factors += LoadFactorReason(
                    LoadAdjustmentCode.VERY_LOW_SLEEP, 0.65, "Sleep logged at ${formatDuration(sleep)} (under 5h)"
                )
                sleep < 390 -> factors += LoadFactorReason(
                    LoadAdjustmentCode.LOW_SLEEP, 0.80, "Sleep logged at ${formatDuration(sleep)} (under 6h 30m)"
                )
            }
        }
        when (today.energyLevel) {
            1 -> factors += LoadFactorReason(LoadAdjustmentCode.VERY_LOW_ENERGY, 0.65, "Energy rated 1/5")
            2 -> factors += LoadFactorReason(LoadAdjustmentCode.LOW_ENERGY, 0.80, "Energy rated 2/5")
        }

        if (factors.isEmpty()) {
            return CrossDomainLoadAdjustment(baseCapacityMinutes, baseCapacityMinutes, 1.0, emptyList(), null)
        }

        val mult = factors.fold(1.0) { acc, f -> acc * f.multiplier }.coerceIn(minCombinedMultiplier, 1.0)
        val floor = minOf(baseCapacityMinutes, minAdjustedFloorMinutes)
        val adjusted = ((((baseCapacityMinutes * mult).roundToInt() + 2) / 5) * 5).coerceIn(floor, baseCapacityMinutes)
        val pct = (mult * 100.0).roundToInt()
        val reason = "${factors.joinToString("; ") { it.reasonText }}. Suggested load lowered to $pct% (${formatDuration(adjusted)})."

        return CrossDomainLoadAdjustment(baseCapacityMinutes, adjusted, mult, factors, reason)
    }

    private fun formatDuration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }
}
