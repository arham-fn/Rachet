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
    // Dark industrial palette per UI/UX Implementation Brief
    val Dark = RatchetColors(
        isDark = true,
        ink = Color(0xFF0B0E10),
        surface = Color(0xFF151A1D),
        surfaceRaised = Color(0xFF1C2428),
        border = Color(0xFF303A3F),
        borderStrong = Color(0xFFEDF1EF),
        shadow = Color(0xFF050708),
        textPrimary = Color(0xFFEDF1EF),
        textSecondary = Color(0xFF98A5AA),
        accent = Color(0xFFB4E36A),
        accentFill = Color(0xFFB4E36A),
        onAccentFill = Color(0xFF0B0E10),
        warning = Color(0xFFFFB020),
        info = Color(0xFF7FB4FF),
        danger = Color(0xFFFF5A52),
        heatEmpty = Color(0xFF1C2428),
        heatMinimum = Color(0xFF5D7A32),
        heatFull = Color(0xFFB4E36A)
    )

    // Light theme (designed separately, not inverted)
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
        accentFill = Color(0xFFB4E36A),
        onAccentFill = Color(0xFF14171A),
        warning = Color(0xFF8A5300),
        info = Color(0xFF144B96),
        danger = Color(0xFFA61B15),
        heatEmpty = Color(0xFFDADCD2),
        heatMinimum = Color(0xFF5D7A32),
        heatFull = Color(0xFF2F5E00)
    )
}
