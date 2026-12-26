package com.ratchet.app.ui.feature.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ratchet.app.ui.components.EditableChip
import com.ratchet.app.ui.components.GaugeBar
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.HeatmapGrid
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.RatchetBottomNavBar
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.components.RatchetNavItem
import com.ratchet.app.ui.motion.MotionLevel
import com.ratchet.app.ui.motion.RatchetWheelBadge
import com.ratchet.app.ui.theme.ContrastChecker
import com.ratchet.app.ui.theme.CornerStyle
import com.ratchet.app.ui.theme.RatchetTheme
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComponentGalleryScreen(
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    cornerStyle: CornerStyle,
    onCycleCornerStyle: () -> Unit
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    var tickCount by remember { mutableIntStateOf(0) }
    var motionLevel by remember { mutableStateOf(MotionLevel.FULL) }
    var selectedTab by remember { mutableStateOf("today") }
    val demoChips = remember { mutableStateListOf("Tomorrow", "18:00", "@work", "#core") }
    val sampleHeatmap = remember {
        List(84) { idx ->
            when {
                idx % 9 == 0 -> 0
                idx % 4 == 0 -> 1
                else -> 2
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.ink)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.lg),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(spacing.lg)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "RATCHET",
                        style = RatchetTheme.typography.displayLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "PHASE 2 // COMPONENT GALLERY",
                        style = RatchetTheme.typography.labelLarge,
                        color = colors.accent
                    )
                }
                RatchetWheelBadge(
                    tickCount = tickCount,
                    motionLevel = motionLevel,
                    size = 68.dp,
                    onClick = { tickCount++ }
                )
            }

            // Live controls
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                HardShadowButton(
                    label = if (darkTheme) "Light Theme" else "Dark Theme",
                    onClick = onToggleTheme,
                    variant = HardButtonVariant.SECONDARY
                )
                HardShadowButton(
                    label = "Corner: ${cornerStyle.name}",
                    onClick = onCycleCornerStyle,
                    variant = HardButtonVariant.SECONDARY
                )
            }

            // Hero ratchet wheel card
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text(
                        text = "CLICKS LOGGED",
                        style = RatchetTheme.typography.labelLarge,
                        color = colors.textSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(Locale.US, "%03d", tickCount),
                            style = RatchetTheme.typography.numeralHero,
                            color = colors.textPrimary
                        )
                        HardShadowButton(
                            label = "Advance +1",
                            leadingIcon = RatchetIcons.Check,
                            onClick = { tickCount++ }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        HardShadowButton(
                            label = "Motion: ${motionLevel.name}",
                            variant = HardButtonVariant.SECONDARY,
                            onClick = {
                                motionLevel = when (motionLevel) {
                                    MotionLevel.FULL -> MotionLevel.REDUCED
                                    MotionLevel.REDUCED -> MotionLevel.CALM_ZERO
                                    MotionLevel.CALM_ZERO -> MotionLevel.FULL
                                }
                            }
                        )
                    }
                }
            }

            // Buttons showcase
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    SectionHeader("Buttons")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        HardShadowButton(label = "Save", onClick = {})
                        HardShadowButton(label = "Undo", leadingIcon = RatchetIcons.Undo, variant = HardButtonVariant.SECONDARY, onClick = {})
                        HardShadowButton(label = "Delete", leadingIcon = RatchetIcons.Trash, variant = HardButtonVariant.DESTRUCTIVE, onClick = {})
                        HardShadowButton(label = "Disabled", enabled = false, onClick = {})
                    }
                }
            }

            // Gauges
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    SectionHeader("Gauges & Capacity")
                    GaugeBar(label = "Daily Capacity", progress = 0.72f, readoutText = "2h 55m / 4h")
                    GaugeBar(label = "Overbooked Warning", progress = 1.0f, fillColor = colors.warning, readoutText = "5h 10m / 4h")
                    GaugeBar(label = "Weekly Consistency", progress = 0.85f, fillColor = colors.info, readoutText = "6 / 7")
                }
            }

            // Heatmap
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    SectionHeader("Habit Heatmap (12w)")
                    HeatmapGrid(intensities = sampleHeatmap)
                }
            }

            // Editable Chips
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    SectionHeader("Quick-Add Preview Chips")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        demoChips.forEach { chip ->
                            EditableChip(
                                label = chip,
                                onDismiss = { demoChips.remove(chip) }
                            )
                        }
                        if (demoChips.isEmpty()) {
                            HardShadowButton(
                                label = "Reset Chips",
                                variant = HardButtonVariant.SECONDARY,
                                onClick = { demoChips.addAll(listOf("Tomorrow", "18:00", "@work", "#core")) }
                            )
                        }
                    }
                }
            }

            // Palette & verified contrast
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    SectionHeader("Palette & Contrast (vs Surface)")
                    SwatchRow("Ink", colors.ink, colors.surface)
                    SwatchRow("TextPrimary", colors.textPrimary, colors.surface)
                    SwatchRow("TextSecondary", colors.textSecondary, colors.surface)
                    SwatchRow("Accent", colors.accent, colors.surface)
                    SwatchRow("Warning", colors.warning, colors.surface)
                    SwatchRow("Info", colors.info, colors.surface)
                }
            }

            // Custom vector icon set (uniform 2dp stroke)
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    SectionHeader("Custom Icons (2dp stroke)")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(spacing.md)
                    ) {
                        RatchetIcons.All.forEach { (name, icon) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.size(width = 56.dp, height = 48.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = name,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = name.uppercase(),
                                    style = RatchetTheme.typography.labelSmall,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))
        }

        RatchetBottomNavBar(
            items = listOf(
                RatchetNavItem("today", "Today", RatchetIcons.Today),
                RatchetNavItem("tasks", "Tasks", RatchetIcons.Tasks),
                RatchetNavItem("habits", "Habits", RatchetIcons.Habits),
                RatchetNavItem("calendar", "Cal", RatchetIcons.Calendar),
                RatchetNavItem("more", "More", RatchetIcons.Settings)
            ),
            selectedId = selectedTab,
            onSelect = { selectedTab = it }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = RatchetTheme.typography.titleLarge,
        color = RatchetTheme.colors.textPrimary
    )
}

@Composable
private fun SwatchRow(name: String, swatch: Color, against: Color) {
    val ratio = ContrastChecker.contrastRatio(swatch, against)
    val pass = ContrastChecker.meetsAaText(swatch, against)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(swatch)
                    .border(1.dp, RatchetTheme.colors.borderStrong)
            )
            Text(
                text = name.uppercase(),
                style = RatchetTheme.typography.labelLarge,
                color = RatchetTheme.colors.textPrimary
            )
        }
        Text(
            text = String.format(Locale.US, "%.1f:1 %s", ratio, if (pass) "AA" else "BG"),
            style = RatchetTheme.typography.labelSmall,
            color = if (pass) RatchetTheme.colors.accent else RatchetTheme.colors.textSecondary
        )
    }
}
