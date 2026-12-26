package com.ratchet.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DensityMode {
    COMPACT,
    STANDARD,
    SPACIOUS
}

@Immutable
data class RatchetSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val borderWidth: Dp = 1.dp,
    val shadowOffset: Dp = 2.dp,
    val minTouchTarget: Dp = 48.dp
)

object RatchetSpacingTokens {
    fun forDensity(mode: DensityMode): RatchetSpacing = when (mode) {
        DensityMode.COMPACT -> RatchetSpacing(xs = 2.dp, sm = 6.dp, md = 10.dp, lg = 12.dp, xl = 18.dp, borderWidth = 1.dp, shadowOffset = 2.dp)
        DensityMode.STANDARD -> RatchetSpacing()
        DensityMode.SPACIOUS -> RatchetSpacing(xs = 6.dp, sm = 10.dp, md = 16.dp, lg = 20.dp, xl = 28.dp, borderWidth = 1.dp, shadowOffset = 2.dp)
    }
}
