package com.ratchet.app.ui.feature.today

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ratchet.app.data.db.entity.LifeLogEntryEntity
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.domain.insight.InsightCard
import com.ratchet.app.domain.model.CrossDomainLoadAdjustment
import com.ratchet.app.domain.persona.RatchContext
import com.ratchet.app.domain.persona.RatchMoodResolver
import com.ratchet.app.ui.components.CompletionDonutChart
import com.ratchet.app.ui.components.GaugeBar
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.RatchBanner
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.components.WeeklyBarChart
import com.ratchet.app.ui.feature.habits.HabitCardUiModel
import java.time.LocalTime
import com.ratchet.app.ui.motion.RatchetWheelBadge
import com.ratchet.app.ui.theme.RatchetTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Launch screen: Today is visible at 0 taps. Complete from Today = 1 tap.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    todayDate: LocalDate = LocalDate.now(),
    todayTasks: List<TaskEntity>,
    totalCompletedCount: Int,
    habits: List<HabitCardUiModel> = emptyList(),
    loadAdjustment: CrossDomainLoadAdjustment? = null,
    recentLogs: List<LifeLogEntryEntity> = emptyList(),
    insight: InsightCard? = null,
    onCompleteTask: (TaskEntity) -> Unit,
    onOpenQuickAdd: () -> Unit,
    onOpenHub: () -> Unit = {},
    onRefresh: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val todayLabel = todayDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)).uppercase()
    var isRefreshing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = {
            scope.launch {
                isRefreshing = true
                onRefresh()
                delay(250L)
                isRefreshing = false
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(colors.ink)
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(spacing.md),
            modifier = Modifier
                .fillMaxSize()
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
                        text = "TODAY",
                        style = RatchetTheme.typography.displayLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "$todayLabel // ${todayTasks.size} OPEN",
                        style = RatchetTheme.typography.labelLarge,
                        color = colors.accent
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HardShadowButton(
                        label = "Hub",
                        variant = com.ratchet.app.ui.components.HardButtonVariant.SECONDARY,
                        onClick = onOpenHub
                    )
                    RatchetWheelBadge(
                        tickCount = totalCompletedCount,
                        size = 56.dp
                    )
                }
            }
        }

        // "What now?" single-action card
        val nextTask = todayTasks.firstOrNull()
        item {
            IndustrialCard(
                borderColor = colors.accent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text(
                        text = "WHAT NOW?",
                        style = RatchetTheme.typography.labelLarge,
                        color = colors.accent
                    )
                    if (nextTask != null) {
                        Text(
                            text = nextTask.title,
                            style = RatchetTheme.typography.displayMedium,
                            color = colors.textPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatTaskMeta(nextTask),
                                style = RatchetTheme.typography.labelSmall,
                                color = colors.textSecondary
                            )
                            HardShadowButton(
                                label = "Done",
                                leadingIcon = RatchetIcons.Check,
                                onClick = { onCompleteTask(nextTask) }
                            )
                        }
                    } else {
                        Text(
                            text = "Queue clear. Tap + ADD to add the next move.",
                            style = RatchetTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        // RATCH companion banner directly beneath "What now?"
        item {
            var ratchHidden by remember { mutableStateOf(false) }
            if (!ratchHidden) {
                val ratchState = remember(todayDate, todayTasks.size, totalCompletedCount) {
                    RatchMoodResolver.resolve(
                        RatchContext(
                            date = todayDate,
                            hourOfDay = LocalTime.now().hour,
                            completedToday = totalCompletedCount,
                            openToday = todayTasks.size
                        )
                    )
                }
                RatchBanner(
                    state = ratchState,
                    onDismiss = { ratchHidden = true }
                )
            }
        }

        // Compact task completion donut chart
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "COMPLETION",
                            style = RatchetTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "$totalCompletedCount DONE · ${todayTasks.size} OPEN",
                            style = RatchetTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                    }
                    CompletionDonutChart(
                        completed = totalCompletedCount,
                        remaining = todayTasks.size,
                        size = 64.dp
                    )
                }
            }
        }

        // 2. Today queue
        items(todayTasks, key = { it.id }) { task ->
            TodayTaskRow(task = task, onComplete = { onCompleteTask(task) })
        }

        // 3. Consistency (weekly habit progress without streak pressure)
        if (habits.isNotEmpty()) {
            item {
                val activeTotal = habits.sumOf { it.snapshot.currentWeek.totalActiveCount }
                val targetTotal = habits.sumOf { it.snapshot.currentWeek.effectiveTargetCount }
                val rate = if (targetTotal > 0) activeTotal.toFloat() / targetTotal.toFloat() else 0f
                IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Text(
                            text = "CONSISTENCY",
                            style = RatchetTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        GaugeBar(
                            label = "Weekly Habits",
                            progress = rate,
                            readoutText = "$activeTotal / $targetTotal"
                        )
                    }
                }
            }
        }

        // 4. Reality Check (planned workload vs available capacity)
        loadAdjustment?.let { adj ->
            item {
                IndustrialCard(
                    borderColor = if (adj.isReduced) colors.warning else colors.border,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Text(
                            text = "REALITY CHECK",
                            style = RatchetTheme.typography.labelLarge,
                            color = if (adj.isReduced) colors.warning else colors.textSecondary
                        )
                        GaugeBar(
                            label = "Daily Capacity",
                            progress = adj.combinedMultiplier.toFloat(),
                            fillColor = if (adj.isReduced) colors.warning else colors.accentFill,
                            readoutText = "${adj.adjustedCapacityMinutes / 60}h ${adj.adjustedCapacityMinutes % 60}m"
                        )
                        adj.summaryReason?.let { reason ->
                            Text(
                                text = reason,
                                style = RatchetTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // 5. Life Trend (compact 7-day energy trend; null = missing data)
        if (recentLogs.isNotEmpty()) {
            item {
                val last7 = recentLogs.take(7).reversed()
                val labels = last7.map {
                    LocalDate.ofEpochDay(it.dateEpochDay).dayOfWeek.name.take(2)
                }
                val energyValues = last7.map { entry ->
                    entry.energy?.let { it / 5f }
                }
                IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Text(
                            text = "LIFE TREND // ENERGY (7D)",
                            style = RatchetTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        WeeklyBarChart(
                            labels = labels,
                            values = energyValues,
                            height = 72.dp
                        )
                    }
                }
            }
        }

        // 6. Insight (rule-based, shown only when minimum data threshold is met)
        insight?.let { card ->
            item {
                IndustrialCard(borderColor = colors.info, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Text(
                            text = "${card.title} (N=${card.sampleSize})",
                            style = RatchetTheme.typography.labelLarge,
                            color = colors.info
                        )
                        Text(
                            text = card.message,
                            style = RatchetTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun TodayTaskRow(
    task: TaskEntity,
    onComplete: () -> Unit
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface, RatchetTheme.shapes.chip)
            .border(spacing.borderWidth, colors.border, RatchetTheme.shapes.chip)
            .padding(horizontal = spacing.md, vertical = spacing.sm)
    ) {
        // 48dp touch target for 1-tap completion
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(spacing.minTouchTarget)
                .clickable(role = Role.Checkbox, onClick = onComplete)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .background(colors.ink)
                    .border(2.dp, colors.accent)
            ) {
                Icon(
                    imageVector = RatchetIcons.Check,
                    contentDescription = "Complete ${task.title}",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = RatchetTheme.typography.titleMedium,
                color = colors.textPrimary
            )
            val meta = formatTaskMeta(task)
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    style = RatchetTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }
    }
}

fun formatTaskMeta(task: TaskEntity): String = buildList {
    task.projectName?.let { add("@$it") }
    task.dueTimeMinute?.let {
        add(String.format(Locale.US, "%02d:%02d", it / 60, it % 60))
    }
    task.estimateMinutes?.let { add("${it}m") }
    task.recurrenceLabel?.let { add(it) }
    if (task.priority >= 2) add(if (task.priority == 3) "CRITICAL" else "HIGH")
}.joinToString(" · ")
