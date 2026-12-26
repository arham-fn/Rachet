package com.ratchet.app.domain.model

import java.time.LocalDate

data class WellnessSnapshot(
    val date: LocalDate,
    val sleepMinutes: Int? = null,
    val energyLevel: Int? = null,
    val moodLevel: Int? = null
)

enum class LoadAdjustmentCode {
    VERY_LOW_SLEEP,
    LOW_SLEEP,
    VERY_LOW_ENERGY,
    LOW_ENERGY
}

data class LoadFactorReason(
    val code: LoadAdjustmentCode,
    val multiplier: Double,
    val reasonText: String
)

data class CrossDomainLoadAdjustment(
    val baseCapacityMinutes: Int,
    val adjustedCapacityMinutes: Int,
    val combinedMultiplier: Double,
    val appliedFactors: List<LoadFactorReason>,
    val summaryReason: String?
) {
    val isReduced: Boolean
        get() = adjustedCapacityMinutes < baseCapacityMinutes
}
