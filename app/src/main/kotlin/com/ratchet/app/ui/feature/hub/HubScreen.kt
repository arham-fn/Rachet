package com.ratchet.app.ui.feature.hub

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.domain.model.BacklogPruningRule
import com.ratchet.app.domain.model.CountdownItem
import com.ratchet.app.domain.model.GoalItem
import com.ratchet.app.domain.model.RoutineItem
import com.ratchet.app.domain.model.RoutineStepItem
import com.ratchet.app.ui.components.GaugeBar
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.theme.RatchetTheme
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.util.Locale

@Composable
fun HubScreen(
    openTasks: List<TaskEntity>,
    completedCount: Int,
    onClose: () -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onOpenCoursework: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenAnalytics: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val today = remember { LocalDate.now() }
    val nowMs = remember { System.currentTimeMillis() }

    // Focus timer state (25 min default)
    var timerSeconds by remember { mutableIntStateOf(25 * 60) }
    var timerRunning by remember { mutableStateOf(false) }
    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
        }
        if (timerSeconds == 0) timerRunning = false
    }

    // Stale backlog tasks (30+ days untouched)
    val staleTasks = remember(openTasks, nowMs) {
        openTasks.filter { BacklogPruningRule.isStale(it.lastTouchedAt, nowMs) }
    }

    // Empty lists by default (no seeded demo data)
    val goals = remember { emptyList<GoalItem>() }
    val countdowns = remember { emptyList<CountdownItem>() }
    val morningSteps = remember {
        mutableStateListOf(
            RoutineStepItem("m1", "Check Today queue", false),
            RoutineStepItem("m2", "Log sleep & energy", false),
            RoutineStepItem("m3", "Pick 1 priority action", false)
        )
    }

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
                    Text("WORKSHOP HUB", style = RatchetTheme.typography.displayLarge, color = colors.textPrimary)
                    Text("REVIEW · FOCUS · GOALS · RECAP", style = RatchetTheme.typography.labelLarge, color = colors.accent)
                }
                HardShadowButton(label = "Back", variant = HardButtonVariant.SECONDARY, onClick = onClose)
            }
        }

        // Quick links to Coursework, Analytics & Settings
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                modifier = Modifier.fillMaxWidth()
            ) {
                HardShadowButton(
                    label = "Course",
                    variant = HardButtonVariant.SECONDARY,
                    onClick = onOpenCoursework,
                    modifier = Modifier.weight(1f)
                )
                HardShadowButton(
                    label = "Stats",
                    variant = HardButtonVariant.SECONDARY,
                    onClick = onOpenAnalytics,
                    modifier = Modifier.weight(1f)
                )
                HardShadowButton(
                    label = "Settings",
                    variant = HardButtonVariant.SECONDARY,
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Focus Timer
        item {
            val mins = timerSeconds / 60
            val secs = timerSeconds % 60
            IndustrialCard(borderColor = colors.accent, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("FOCUS TIMER", style = RatchetTheme.typography.labelLarge, color = colors.accent)
                    Text(
                        text = String.format(Locale.US, "%02d:%02d", mins, secs),
                        style = RatchetTheme.typography.numeralHero,
                        color = colors.textPrimary
                    )
                    Text(
                        text = openTasks.firstOrNull()?.title ?: "No open task selected",
                        style = RatchetTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        HardShadowButton(
                            label = if (timerRunning) "Pause" else "Start",
                            onClick = { timerRunning = !timerRunning },
                            modifier = Modifier.weight(1f)
                        )
                        HardShadowButton(
                            label = "Reset",
                            variant = HardButtonVariant.SECONDARY,
                            onClick = { timerRunning = false; timerSeconds = 25 * 60 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Weekly Review (2 min) & Recap
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("WEEKLY REVIEW & RECAP", style = RatchetTheme.typography.labelLarge, color = colors.info)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DONE TOTAL: $completedCount", style = RatchetTheme.typography.titleMedium, color = colors.textPrimary)
                        Text("OPEN: ${openTasks.size}", style = RatchetTheme.typography.titleMedium, color = colors.textSecondary)
                    }
                    Text(
                        text = "Pick up to 3 focus items from Tasks and prune anything untouched for 30 days.",
                        style = RatchetTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            }
        }

        // Backlog Pruning (30 days)
        item {
            IndustrialCard(
                borderColor = if (staleTasks.isNotEmpty()) colors.warning else colors.border,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("BACKLOG PRUNING (30+ DAYS)", style = RatchetTheme.typography.labelLarge, color = if (staleTasks.isNotEmpty()) colors.warning else colors.textSecondary)
                    if (staleTasks.isEmpty()) {
                        Text("No stale tasks. Backlog is clean.", style = RatchetTheme.typography.bodyMedium, color = colors.textSecondary)
                    } else {
                        staleTasks.take(5).forEach { task ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(task.title, style = RatchetTheme.typography.bodyLarge, color = colors.textPrimary, modifier = Modifier.weight(1f))
                                HardShadowButton(
                                    label = "Delete",
                                    leadingIcon = RatchetIcons.Trash,
                                    variant = HardButtonVariant.DESTRUCTIVE,
                                    onClick = { onDeleteTask(task) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Goals with 14-day stall flag
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    Text("GOALS", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    if (goals.isEmpty()) {
                        Text(
                            text = "No goals yet. Add goals once goal persistence is wired.",
                            style = RatchetTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    } else goals.forEach { goal ->
                        val stalled = goal.isStalled(today)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(goal.title, style = RatchetTheme.typography.titleMedium, color = colors.textPrimary)
                                if (stalled) {
                                    Text("NO ACTIVITY 14D", style = RatchetTheme.typography.labelSmall, color = colors.warning)
                                }
                            }
                            GaugeBar(
                                label = "Progress",
                                progress = goal.progressPercent / 100f,
                                fillColor = if (stalled) colors.warning else colors.accentFill
                            )
                        }
                    }
                }
            }
        }

        // Morning Routine checklist
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("MORNING ROUTINE", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    morningSteps.forEachIndexed { idx, step ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (step.done) colors.surfaceRaised else colors.ink)
                                .border(1.5.dp, if (step.done) colors.accent else colors.border)
                                .clickable {
                                    morningSteps[idx] = step.copy(done = !step.done)
                                }
                                .padding(spacing.md)
                        ) {
                            Text(
                                text = if (step.done) "[X]" else "[ ]",
                                style = RatchetTheme.typography.labelLarge,
                                color = if (step.done) colors.accent else colors.textSecondary
                            )
                            Text(
                                text = step.title,
                                style = RatchetTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Countdowns
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("COUNTDOWNS", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    if (countdowns.isEmpty()) {
                        Text(
                            text = "No deadlines tracked yet.",
                            style = RatchetTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    } else countdowns.forEach { cd ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cd.title, style = RatchetTheme.typography.bodyLarge, color = colors.textPrimary)
                            Text("${cd.daysRemaining(today)}D", style = RatchetTheme.typography.labelLarge, color = colors.accent)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
