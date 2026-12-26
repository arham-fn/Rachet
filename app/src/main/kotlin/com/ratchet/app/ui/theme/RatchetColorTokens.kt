package com.ratchet.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class RatchetColors(
    val isDark: Boolean,
    val ink: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val border: Color,
    val borderStrong: Color,
    val shadow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentFill: Color,
    val onAccentFill: Color,
    val warning: Color,
    val info: Color,
    val danger: Color,
    val heatEmpty: Color,
    val heatMinimum: Color,
    val heatFull: Color
)

object RatchetPalette {
    // Dark theme (default)
    val Dark = RatchetColors(
        isDark = true,
        ink = Color(0xFF111315),
        surface = Color(0xFF1B1F22),
        surfaceRaised = Color(0xFF24292E),
        border = Color(0xFF3A4149),
        borderStrong = Color(0xFFF2F4F1),
        shadow = Color(0xFF000000),
        textPrimary = Color(0xFFF2F4F1),
        textSecondary = Color(0xFFA7B0B8),
        accent = Color(0xFFC8FF2E),
        accentFill = Color(0xFFC8FF2E),
        onAccentFill = Color(0xFF111315),
        warning = Color(0xFFFFB020),
        info = Color(0xFF7FB4FF),
        danger = Color(0xFFFF5A52),
        heatEmpty = Color(0xFF24292E),
        heatMinimum = Color(0xFF6B8A1B),
        heatFull = Color(0xFFC8FF2E)
    )

    // Light theme (designed separately, not inverted; lime is NEVER text on white)
    val Light = RatchetColors(
        isDark = false,
        ink = Color(0xFFECECE6),
        surface = Color(0xFFF7F7F2),
        surfaceRaised = Color(0xFFE1E2DA),
        border = Color(0xFF1A1D20),
        borderStrong = Color(0xFF14171A),
        shadow = Color(0xFF14171A),
        textPrimary = Color(0xFF14171A),
        textSecondary = Color(0xFF4A525A),
        accent = Color(0xFF2F5E00),
        accentFill = Color(0xFFC8FF2E),
        onAccentFill = Color(0xFF14171A),
        warning = Color(0xFF8A5300),
        info = Color(0xFF144B96),
        danger = Color(0xFFA61B15),
        heatEmpty = Color(0xFFDADCD2),
        heatMinimum = Color(0xFF6B8A1B),
        heatFull = Color(0xFF2F5E00)
    )
}
