package com.ratchet.app.domain.calendar

data class TimeSlot(
    val id: String,
    val title: String,
    val startMinute: Int,
    val endMinute: Int
) {
    init {
        require(startMinute in 0..1439) { "startMinute must be in 0..1439" }
        require(endMinute in 1..1440 && endMinute > startMinute) { "endMinute must be > startMinute and <= 1440" }
    }

    val durationMinutes: Int get() = endMinute - startMinute

    fun overlaps(other: TimeSlot): Boolean =
        startMinute < other.endMinute && other.startMinute < endMinute
}

data class SlotConflictResult(
    val hasConflict: Boolean,
    val conflictingSlots: List<TimeSlot>,
    val proposedStartMinute: Int?,
    val proposedEndMinute: Int?
)

/**
 * Pure Kotlin conflict detector for Calendar events, time blocks, and reserved habit slots.
 */
class SlotConflictResolver {

    fun checkAndPropose(
        candidateStartMinute: Int,
        durationMinutes: Int,
        existingSlots: List<TimeSlot>,
        dayStartMinute: Int = 6 * 60,
        dayEndMinute: Int = 23 * 60,
        stepMinutes: Int = 15
    ): SlotConflictResult {
        val candidateEnd = (candidateStartMinute + durationMinutes).coerceAtMost(1440)
        val candidate = TimeSlot("__candidate__", "Candidate", candidateStartMinute, candidateEnd)
        val conflicts = existingSlots.filter { it.overlaps(candidate) }

        if (conflicts.isEmpty()) {
            return SlotConflictResult(
                hasConflict = false,
                conflictingSlots = emptyList(),
                proposedStartMinute = candidateStartMinute,
                proposedEndMinute = candidateEnd
            )
        }

        val sorted = existingSlots.sortedBy { it.startMinute }
        var probe = maxOf(dayStartMinute, candidateStartMinute)
        while (probe + durationMinutes <= dayEndMinute) {
            val probeSlot = TimeSlot("__probe__", "Probe", probe, probe + durationMinutes)
            if (sorted.none { it.overlaps(probeSlot) }) {
                return SlotConflictResult(
                    hasConflict = true,
                    conflictingSlots = conflicts,
                    proposedStartMinute = probe,
                    proposedEndMinute = probe + durationMinutes
                )
            }
            probe += stepMinutes
        }

        // Try earlier in the day if nothing fits later
        probe = dayStartMinute
        while (probe + durationMinutes <= candidateStartMinute) {
            val probeSlot = TimeSlot("__probe__", "Probe", probe, probe + durationMinutes)
            if (sorted.none { it.overlaps(probeSlot) }) {
                return SlotConflictResult(
                    hasConflict = true,
                    conflictingSlots = conflicts,
                    proposedStartMinute = probe,
                    proposedEndMinute = probe + durationMinutes
                )
            }
            probe += stepMinutes
        }

        return SlotConflictResult(
            hasConflict = true,
            conflictingSlots = conflicts,
            proposedStartMinute = null,
            proposedEndMinute = null
        )
    }
}
