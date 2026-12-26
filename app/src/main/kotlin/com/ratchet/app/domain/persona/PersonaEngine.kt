package com.ratchet.app.domain.persona

import java.time.LocalDate

enum class PersonaMode {
    DRILL,
    CALM,
    FOCUS,
    MOMENTUM,
    RECOVERY,
    NIGHT
}

enum class PersonaPolicy {
    AUTO,
    LOCKED,
    SHUFFLE,
    OFF
}

data class PersonaStats(
    val hourOfDay: Int = 10,
    val tasksCompletedToday: Int = 0,
    val energyLevel: Int? = null,
    val sleepMinutes: Int? = null
)

data class ResolvedPersona(
    val mode: PersonaMode,
    val greeting: String
)

/**
 * Offline, deterministic personality engine.
 * Seed = LocalDate (+ optional shuffle salt). Never flickers on recomposition.
 * Numbers stay honest; voice stays plain, direct, dry.
 */
class PersonaEngine {

    fun resolve(
        date: LocalDate,
        stats: PersonaStats = PersonaStats(),
        policy: PersonaPolicy = PersonaPolicy.AUTO,
        lockedMode: PersonaMode = PersonaMode.FOCUS,
        shuffleSalt: Int = 0
    ): ResolvedPersona {
        if (policy == PersonaPolicy.OFF) {
            return ResolvedPersona(PersonaMode.FOCUS, "Today's queue is ready.")
        }

        val mode = when (policy) {
            PersonaPolicy.LOCKED -> lockedMode
            PersonaPolicy.SHUFFLE -> {
                val idx = ((date.toEpochDay().toInt() + shuffleSalt).mod(PersonaMode.entries.size))
                PersonaMode.entries[idx]
            }
            PersonaPolicy.AUTO -> resolveAutoMode(date, stats)
            PersonaPolicy.OFF -> PersonaMode.FOCUS
        }

        val lines = greetingsFor(mode)
        val lineIndex = ((date.toEpochDay().toInt() + shuffleSalt).mod(lines.size))
        return ResolvedPersona(mode = mode, greeting = lines[lineIndex])
    }

    private fun resolveAutoMode(date: LocalDate, stats: PersonaStats): PersonaMode {
        if (stats.hourOfDay >= 21 || stats.hourOfDay < 5) return PersonaMode.NIGHT
        if ((stats.sleepMinutes != null && stats.sleepMinutes < 360) || (stats.energyLevel != null && stats.energyLevel <= 2)) {
            return PersonaMode.RECOVERY
        }
        if (stats.tasksCompletedToday >= 3) return PersonaMode.MOMENTUM
        return when (date.dayOfWeek.value % 3) {
            0 -> PersonaMode.DRILL
            1 -> PersonaMode.FOCUS
            else -> PersonaMode.CALM
        }
    }

    fun greetingsFor(mode: PersonaMode): List<String> = when (mode) {
        PersonaMode.DRILL -> listOf(
            "One task. Start the clock.",
            "Cut the noise. Move the first block.",
            "No warm-up needed. First click now.",
            "Execute the top item.",
            "Less sorting, more closing.",
            "Pick one. Finish it.",
            "Standards hold when time is tight.",
            "Direct line to done.",
            "Clear the queue in order.",
            "Keep the ratchet turning.",
            "Start with the hardest two minutes.",
            "Action beats planning.",
            "Lock in on the next block.",
            "Move the needle before noon.",
            "Finish what is already open."
        )
        PersonaMode.CALM -> listOf(
            "Steady pace today.",
            "One notch at a time.",
            "No rush. Just consistent progress.",
            "Do the smallest real step first.",
            "Clear space, then begin.",
            "Keep the list honest.",
            "Small wins still turn the wheel.",
            "Focus on what is actually due.",
            "Quiet progress counts.",
            "Leave margin in the day.",
            "Step by step.",
            "Work clean, not frantic.",
            "Trim what does not matter today.",
            "One finished item is enough to start.",
            "Keep momentum light and steady."
        )
        PersonaMode.FOCUS -> listOf(
            "Single-task mode.",
            "Top priority is queued.",
            "Protect the next focus block.",
            "Work the list from the top.",
            "Minimize context switches.",
            "One open loop at a time.",
            "Clarity first, speed second.",
            "Stay on the current task.",
            "Close one tab, finish one step.",
            "Uninterrupted time pays off.",
            "Stick to the plan for this hour.",
            "Do the next concrete action.",
            "Precision over volume.",
            "Keep the target visible.",
            "Measured progress."
        )
        PersonaMode.MOMENTUM -> listOf(
            "Wheel is moving. Keep pace.",
            "Good run. Pick the next notch.",
            "Solid output so far.",
            "Stack another clean completion.",
            "Strong tempo. Stay deliberate.",
            "Queue is shrinking.",
            "Carry this pace into the next block.",
            "Clean execution today.",
            "Keep the chain of clicks going.",
            "Real progress on the board.",
            "Maintain form, take the next item.",
            "You have traction. Use it.",
            "Don't overbook the finish line.",
            "Bank the wins and keep moving.",
            "Next click is ready."
        )
        PersonaMode.RECOVERY -> listOf(
            "Low fuel logged. Scale down.",
            "Minimum version counts today.",
            "Protect energy. Pick essentials only.",
            "Short blocks, low friction.",
            "Defer non-critical items.",
            "Show up small today.",
            "Rest is part of forward motion.",
            "Keep only the must-dos.",
            "Lower load is the smart call today.",
            "One essential task is a win.",
            "Avoid overbooking on low sleep.",
            "Pace yourself. Tomorrow is still there.",
            "Use the 2-minute version for habits.",
            "Reset cleanly instead of forcing it.",
            "Maintenance mode today."
        )
        PersonaMode.NIGHT -> listOf(
            "Close out the day cleanly.",
            "Log what is done. Park the rest.",
            "No new big loops tonight.",
            "Stage tomorrow's top item.",
            "Wrap up and step back.",
            "Quick check-in before shutting down.",
            "Tomorrow starts from a clean queue.",
            "Keep evening work light.",
            "Record the day as it actually went.",
            "Capture loose notes and rest.",
            "Finish the checklist and power down.",
            "Unfinished items can roll to tomorrow.",
            "Quiet wrap-up.",
            "Honest log, clean slate.",
            "End on one finished notch."
        )
    }
}
