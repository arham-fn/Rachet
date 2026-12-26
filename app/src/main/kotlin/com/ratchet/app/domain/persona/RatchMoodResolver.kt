package com.ratchet.app.domain.persona

import java.time.LocalDate

enum class RatchExpression {
    NEUTRAL,
    PROUD,
    SMUG,
    DISAPPOINTED,
    DRILL,
    FOCUSED,
    SLEEPY,
    RECOVERY
}

data class RatchState(
    val expression: RatchExpression,
    val dialogue: String,
    val personaMode: PersonaMode
)

data class RatchContext(
    val date: LocalDate = LocalDate.now(),
    val hourOfDay: Int = 10,
    val completedToday: Int = 0,
    val openToday: Int = 0,
    val overdueCount: Int = 0,
    val energyLevel: Int? = null,
    val sleepMinutes: Int? = null,
    val minHabitLoggedToday: Boolean = false
)

/**
 * Offline, deterministic mood and dialogue resolver for RATCH.
 * Never invents activity, never shames recovery days, never flickers on recomposition.
 */
object RatchMoodResolver {
    fun resolve(
        ctx: RatchContext,
        policy: PersonaPolicy = PersonaPolicy.AUTO,
        lockedMode: PersonaMode = PersonaMode.FOCUS
    ): RatchState {
        val personaEngine = PersonaEngine()
        val resolvedPersona = personaEngine.resolve(
            date = ctx.date,
            stats = PersonaStats(
                hourOfDay = ctx.hourOfDay,
                tasksCompletedToday = ctx.completedToday,
                energyLevel = ctx.energyLevel,
                sleepMinutes = ctx.sleepMinutes
            ),
            policy = policy,
            lockedMode = lockedMode
        )

        val expression = when {
            ctx.hourOfDay >= 23 || ctx.hourOfDay < 5 -> RatchExpression.SLEEPY
            (ctx.sleepMinutes != null && ctx.sleepMinutes < 360) || (ctx.energyLevel != null && ctx.energyLevel <= 2) -> RatchExpression.RECOVERY
            ctx.overdueCount >= 3 -> RatchExpression.DISAPPOINTED
            ctx.completedToday >= 3 && ctx.openToday == 0 -> RatchExpression.PROUD
            ctx.completedToday >= 2 -> RatchExpression.SMUG
            ctx.minHabitLoggedToday -> RatchExpression.RECOVERY
            resolvedPersona.mode == PersonaMode.DRILL -> RatchExpression.DRILL
            resolvedPersona.mode == PersonaMode.FOCUS -> RatchExpression.FOCUSED
            else -> RatchExpression.NEUTRAL
        }

        val line = dialogueFor(expression, ctx)
        return RatchState(expression = expression, dialogue = line, personaMode = resolvedPersona.mode)
    }

    private fun dialogueFor(expression: RatchExpression, ctx: RatchContext): String {
        val seed = ctx.date.toEpochDay().toInt()
        val lines = when (expression) {
            RatchExpression.SLEEPY -> listOf(
                "It is late. Your future self is filing a complaint.",
                "Low-power hours. Close the open loops and rest.",
                "System prefers sleep over heroics at this hour."
            )
            RatchExpression.RECOVERY -> listOf(
                "Minimum counts. You still showed up.",
                "Not every day needs to be a record-breaking performance.",
                "Lower fuel logged. Keep the load realistic today."
            )
            RatchExpression.DISAPPOINTED -> listOf(
                "${ctx.overdueCount} overdue tasks. We need to discuss your management style.",
                "${ctx.overdueCount} items waiting past due. Prune or move one.",
                "Overdue queue is growing. Pick one to clear."
            )
            RatchExpression.PROUD -> listOf(
                "A productive day. I have updated my opinion of you.",
                "Queue cleared. Clean execution.",
                "All open items handled. Good calibration."
            )
            RatchExpression.SMUG -> listOf(
                "You actually did what you planned. Suspicious.",
                "${ctx.completedToday} done today. Momentum confirmed.",
                "Steady output. Keep it quiet and consistent."
            )
            RatchExpression.DRILL -> listOf(
                "Top item is waiting. Start the clock.",
                "Less sorting, more closing.",
                "One clean notch. Execute."
            )
            RatchExpression.FOCUSED -> listOf(
                "Single-task mode. Protect this block.",
                "One open loop at a time.",
                "Target acquired. Begin."
            )
            RatchExpression.NEUTRAL -> listOf(
                if (ctx.openToday == 0) "Queue is empty. Add what actually matters." else "${ctx.openToday} open today. Pick one.",
                "Standing by for the next click.",
                "One notch at a time."
            )
        }
        return lines[seed.mod(lines.size)]
    }
}
