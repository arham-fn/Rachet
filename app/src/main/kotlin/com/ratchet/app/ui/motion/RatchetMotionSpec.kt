package com.ratchet.app.ui.motion

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

enum class MotionLevel {
    FULL,
    REDUCED,
    CALM_ZERO
}

/**
 * Single motion specification for Ratchet:
 * 3 springs, 3 durations. Mechanical feel: fast, decisive, slight overshoot.
 */
object RatchetMotionSpec {
    // 3 durations (ms) — kept in crisp 150-300ms range for transitions
    const val QUICK_MS: Int = 150
    const val STANDARD_MS: Int = 220
    const val HERO_MS: Int = 300

    // 3 springs
    fun <T> clickSnap(): SpringSpec<T> = spring(
        stiffness = 700f,
        dampingRatio = 0.72f
    )

    fun <T> panelShift(): SpringSpec<T> = spring(
        stiffness = 420f,
        dampingRatio = 0.85f
    )

    fun <T> wheelAdvance(): SpringSpec<T> = spring(
        stiffness = 520f,
        dampingRatio = 0.62f
    )

    fun <T> calmSnap(): SpringSpec<T> = spring(
        stiffness = Spring.StiffnessHigh,
        dampingRatio = Spring.DampingRatioNoBouncy
    )
}
