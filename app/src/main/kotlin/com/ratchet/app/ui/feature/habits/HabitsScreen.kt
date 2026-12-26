package com.ratchet.app.ui.feature.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.ratchet.app.domain.model.HabitCompletionLevel
import com.ratchet.app.ui.components.GaugeBar
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.HeatmapGrid
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.theme.RatchetTheme

@Composable
fun HabitsScreen(
    habits: List<HabitCardUiModel>,
    onAddHabit: (name: String, minVersion: String, weeklyTarget: Int) -> Unit,
    onLogToday: (habitId: String, level: HabitCompletionLevel) -> Unit,
    onClearToday: (habitId: String) -> Unit,
    onDeleteHabit: (habitId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    var showCreate by remember { mutableStateOf(false) }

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
                    Text(
                        text = "HABITS",
                        style = RatchetTheme.typography.displayLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "CONSISTENCY OVER STREAKS",
                        style = RatchetTheme.typography.labelLarge,
                        color = colors.accent
                    )
                }
                HardShadowButton(
                    label = if (showCreate) "Close" else "New",
                    leadingIcon = if (showCreate) RatchetIcons.Close else RatchetIcons.Plus,
                    variant = if (showCreate) HardButtonVariant.SECONDARY else HardButtonVariant.PRIMARY,
                    onClick = { showCreate = !showCreate }
                )
            }
        }

        if (showCreate) {
            item {
                CreateHabitCard(
                    onCreate = { name, minVer, target ->
                        onAddHabit(name, minVer, target)
                        showCreate = false
                    }
                )
            }
        }

        if (habits.isEmpty() && !showCreate) {
            item {
                IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Text(
                            text = "No habits yet.",
                            style = RatchetTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Define a habit with a small minimum version (e.g. \"2 minutes\") so a rough day still moves the ratchet.",
                            style = RatchetTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                        HardShadowButton(
                            label = "Add First Habit",
                            leadingIcon = RatchetIcons.Plus,
                            onClick = { showCreate = true }
                        )
                    }
                }
            }
        }

        items(habits, key = { it.entity.id }) { item ->
            val wk = item.snapshot.currentWeek
            val progress = wk.showUpRate?.toFloat() ?: 0f
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.entity.name,
                                style = RatchetTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "MIN: ${item.entity.minimumVersionLabel} · ${item.snapshot.ratchetClicksAllTime} CLICKS",
                                style = RatchetTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                        }
                        HardShadowButton(
                            label = "Del",
                            variant = HardButtonVariant.DESTRUCTIVE,
                            onClick = { onDeleteHabit(item.entity.id) }
                        )
                    }

                    // Neutral miss recovery prompt (never shaming)
                    item.snapshot.activeMissPrompt?.let { prompt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceRaised)
                                .border(1.5.dp, colors.warning)
                                .padding(horizontal = spacing.md, vertical = spacing.sm),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = prompt.message,
                                style = RatchetTheme.typography.bodyMedium,
                                color = colors.warning,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    GaugeBar(
                        label = "This Week",
                        progress = progress,
                        segments = item.entity.weeklyTarget.coerceIn(1, 7),
                        readoutText = "${wk.totalActiveCount} / ${wk.effectiveTargetCount}"
                    )

                    HeatmapGrid(
                        intensities = item.snapshot.heatmap.map { it.intensity },
                        weeks = 12
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        val isFull = item.todayLevel == HabitCompletionLevel.FULL
                        val isMin = item.todayLevel == HabitCompletionLevel.MINIMUM
                        HardShadowButton(
                            label = if (isFull) "Full ✓" else "Full",
                            leadingIcon = RatchetIcons.Check,
                            variant = if (isFull) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                            onClick = {
                                if (isFull) onClearToday(item.entity.id)
                                else onLogToday(item.entity.id, HabitCompletionLevel.FULL)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        HardShadowButton(
                            label = if (isMin) "Min ✓" else "Min",
                            variant = if (isMin) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                            onClick = {
                                if (isMin) onClearToday(item.entity.id)
                                else onLogToday(item.entity.id, HabitCompletionLevel.MINIMUM)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun CreateHabitCard(
    onCreate: (name: String, minVersion: String, weeklyTarget: Int) -> Unit
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    var name by remember { mutableStateOf("") }
    var minVersion by remember { mutableStateOf("2 minutes") }
    var weeklyTarget by remember { mutableIntStateOf(5) }

    IndustrialCard(
        borderColor = colors.accent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Text("NEW HABIT", style = RatchetTheme.typography.labelLarge, color = colors.accent)
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.ink)
                    .border(2.dp, colors.border)
                    .padding(spacing.md),
                decorationBox = { inner ->
                    if (name.isEmpty()) Text("Habit name (e.g. Lift, Read)", color = colors.textSecondary)
                    inner()
                }
            )
            BasicTextField(
                value = minVersion,
                onValueChange = { minVersion = it },
                textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.ink)
                    .border(2.dp, colors.border)
                    .padding(spacing.md),
                decorationBox = { inner ->
                    if (minVersion.isEmpty()) Text("Minimum version (e.g. 2 minutes)", color = colors.textSecondary)
                    inner()
                }
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "TARGET: $weeklyTarget / WK",
                    style = RatchetTheme.typography.labelLarge,
                    color = colors.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    HardShadowButton(
                        label = "-",
                        variant = HardButtonVariant.SECONDARY,
                        onClick = { weeklyTarget = (weeklyTarget - 1).coerceAtLeast(1) }
                    )
                    HardShadowButton(
                        label = "+",
                        variant = HardButtonVariant.SECONDARY,
                        onClick = { weeklyTarget = (weeklyTarget + 1).coerceAtMost(7) }
                    )
                }
            }
            HardShadowButton(
                label = "Save Habit",
                enabled = name.isNotBlank(),
                onClick = { onCreate(name, minVersion, weeklyTarget) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
