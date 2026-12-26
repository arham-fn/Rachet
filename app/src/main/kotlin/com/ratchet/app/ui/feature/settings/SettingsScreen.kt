package com.ratchet.app.ui.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ratchet.app.data.prefs.UserPreferences
import com.ratchet.app.domain.persona.PersonaPolicy
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.motion.MotionLevel
import com.ratchet.app.ui.theme.CornerStyle
import com.ratchet.app.ui.theme.RatchetTheme

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    onToggleTheme: () -> Unit,
    onCycleCornerStyle: () -> Unit,
    onCycleMotionLevel: () -> Unit,
    onCyclePersonaPolicy: () -> Unit,
    onResetAppearance: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = modifier
            .fillMaxSize()
            .background(colors.ink)
            .padding(horizontal = spacing.lg, vertical = spacing.lg)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SETTINGS", style = RatchetTheme.typography.displayLarge, color = colors.textPrimary)
                    Text("LIVE CUSTOMIZATION (DATASTORE)", style = RatchetTheme.typography.labelLarge, color = colors.accent)
                }
                HardShadowButton(label = "Back", variant = HardButtonVariant.SECONDARY, onClick = onClose)
            }
        }

        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("APPEARANCE", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    HardShadowButton(
                        label = "Theme: ${if (prefs.darkTheme) "DARK" else "LIGHT"}",
                        variant = HardButtonVariant.SECONDARY,
                        onClick = onToggleTheme,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HardShadowButton(
                        label = "Corners: ${prefs.cornerStyle.name}",
                        variant = HardButtonVariant.SECONDARY,
                        onClick = onCycleCornerStyle,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HardShadowButton(
                        label = "Reset Appearance",
                        variant = HardButtonVariant.DESTRUCTIVE,
                        onClick = onResetAppearance,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("PERSONALITY & MOTION", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    HardShadowButton(
                        label = "Persona: ${prefs.personaPolicy.name}",
                        variant = HardButtonVariant.SECONDARY,
                        onClick = onCyclePersonaPolicy,
                        modifier = Modifier.fillMaxWidth()
                    )
                    HardShadowButton(
                        label = "Motion: ${prefs.motionLevel.name}",
                        variant = HardButtonVariant.SECONDARY,
                        onClick = onCycleMotionLevel,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "One-tap Calm mode sets motion to zero immediately.",
                        style = RatchetTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }

        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Text("PRIVACY & OFFLINE", style = RatchetTheme.typography.labelLarge, color = colors.info)
                    Text(
                        text = "Zero INTERNET permission. Zero analytics. All data stays on this device.",
                        style = RatchetTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

fun nextCornerStyle(current: CornerStyle): CornerStyle = when (current) {
    CornerStyle.CLIPPED -> CornerStyle.SHARP
    CornerStyle.SHARP -> CornerStyle.CHAMFERED
    CornerStyle.CHAMFERED -> CornerStyle.CLIPPED
}

fun nextMotionLevel(current: MotionLevel): MotionLevel = when (current) {
    MotionLevel.FULL -> MotionLevel.REDUCED
    MotionLevel.REDUCED -> MotionLevel.CALM_ZERO
    MotionLevel.CALM_ZERO -> MotionLevel.FULL
}

fun nextPersonaPolicy(current: PersonaPolicy): PersonaPolicy = when (current) {
    PersonaPolicy.AUTO -> PersonaPolicy.LOCKED
    PersonaPolicy.LOCKED -> PersonaPolicy.SHUFFLE
    PersonaPolicy.SHUFFLE -> PersonaPolicy.OFF
    PersonaPolicy.OFF -> PersonaPolicy.AUTO
}
