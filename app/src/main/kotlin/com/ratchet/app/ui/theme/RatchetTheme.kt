package com.ratchet.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalRatchetColors = staticCompositionLocalOf { RatchetPalette.Dark }
val LocalRatchetTypography = staticCompositionLocalOf { RatchetTypographyTokens.Default }
val LocalRatchetShapes = staticCompositionLocalOf { RatchetShapeTokens.forStyle(CornerStyle.CLIPPED) }
val LocalRatchetSpacing = staticCompositionLocalOf { RatchetSpacingTokens.forDensity(DensityMode.STANDARD) }

object RatchetTheme {
    val colors: RatchetColors
        @Composable @ReadOnlyComposable get() = LocalRatchetColors.current
    val typography: RatchetTypography
        @Composable @ReadOnlyComposable get() = LocalRatchetTypography.current
    val shapes: RatchetShapes
        @Composable @ReadOnlyComposable get() = LocalRatchetShapes.current
    val spacing: RatchetSpacing
        @Composable @ReadOnlyComposable get() = LocalRatchetSpacing.current
}

/**
 * Retains Material 3 strictly for behavior (navigation, predictive back, accessibility, ripples).
 * Visual identity is completely replaced by RatchetTheme tokens.
 */
@Composable
fun RatchetTheme(
    darkTheme: Boolean = true,
    cornerStyle: CornerStyle = CornerStyle.CLIPPED,
    densityMode: DensityMode = DensityMode.STANDARD,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) RatchetPalette.Dark else RatchetPalette.Light
    val shapes = RatchetShapeTokens.forStyle(cornerStyle)
    val spacing = RatchetSpacingTokens.forDensity(densityMode)

    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccentFill,
            background = colors.ink,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            error = colors.danger
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.surface,
            background = colors.ink,
            onBackground = colors.textPrimary,
            surface = colors.surface,
            onSurface = colors.textPrimary,
            error = colors.danger
        )
    }

    CompositionLocalProvider(
        LocalRatchetColors provides colors,
        LocalRatchetTypography provides RatchetTypographyTokens.Default,
        LocalRatchetShapes provides shapes,
        LocalRatchetSpacing provides spacing
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content
        )
    }
}
