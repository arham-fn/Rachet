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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.motion.RatchetWheelBadge
import com.ratchet.app.ui.theme.RatchetTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Launch screen: Today is visible at 0 taps. Complete from Today = 1 tap.
 */
@Composable
fun TodayScreen(
    todayTasks: List<TaskEntity>,
    totalCompletedCount: Int,
    onCompleteTask: (TaskEntity) -> Unit,
    onOpenQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val todayLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)).uppercase()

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
                RatchetWheelBadge(
                    tickCount = totalCompletedCount,
                    size = 64.dp
                )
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
                            text = "Queue clear. Add the next move.",
                            style = RatchetTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )
                        HardShadowButton(
                            label = "Add Task",
                            leadingIcon = RatchetIcons.Plus,
                            onClick = onOpenQuickAdd
                        )
                    }
                }
            }
        }

        items(todayTasks, key = { it.id }) { task ->
            TodayTaskRow(task = task, onComplete = { onCompleteTask(task) })
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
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
