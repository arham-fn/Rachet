package com.ratchet.app.ui.feature.analytics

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
import com.ratchet.app.data.db.entity.LifeLogEntryEntity
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.ui.components.CompletionDonutChart
import com.ratchet.app.ui.components.GaugeBar
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.WeeklyBarChart
import com.ratchet.app.ui.feature.habits.HabitCardUiModel
import com.ratchet.app.ui.theme.RatchetTheme
import java.time.LocalDate

/**
 * Dedicated offline analytics screen driven strictly by Room-backed state.
 * Missing data is represented as null/empty (never fabricated as zero).
 */
@Composable
fun AnalyticsScreen(
    openTasks: List<TaskEntity>,
    completedCount: Int,
    habits: List<HabitCardUiModel>,
    recentLogs: List<LifeLogEntryEntity>,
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
                    Text("ANALYTICS", style = RatchetTheme.typography.displayLarge, color = colors.textPrimary)
                    Text("RECORDED DATA ONLY", style = RatchetTheme.typography.labelLarge, color = colors.accent)
                }
                HardShadowButton(label = "Back", variant = HardButtonVariant.SECONDARY, onClick = onClose)
            }
        }

        // Task completion overview
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("TASK COMPLETION", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                        Text("$completedCount DONE", style = RatchetTheme.typography.displayMedium, color = colors.textPrimary)
                        Text("${openTasks.size} OPEN", style = RatchetTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                    CompletionDonutChart(completed = completedCount, remaining = openTasks.size, size = 76.dp)
                }
            }
        }

        // Open tasks by priority
        item {
            val high = openTasks.count { it.priority >= 2 }
            val normal = openTasks.count { it.priority == 1 }
            val low = openTasks.count { it.priority <= 0 }
            val total = openTasks.size.coerceAtLeast(1)
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("OPEN BY PRIORITY", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    GaugeBar(label = "High / Critical", progress = high.toFloat() / total, fillColor = colors.warning, readoutText = "$high")
                    GaugeBar(label = "Normal", progress = normal.toFloat() / total, fillColor = colors.accentFill, readoutText = "$normal")
                    GaugeBar(label = "Low", progress = low.toFloat() / total, fillColor = colors.info, readoutText = "$low")
                }
            }
        }

        // Habit consistency summary
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("HABIT CONSISTENCY (WEEK)", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    if (habits.isEmpty()) {
                        Text("No habits recorded yet.", style = RatchetTheme.typography.bodyMedium, color = colors.textSecondary)
                    } else {
                        habits.forEach { h ->
                            val wk = h.snapshot.currentWeek
                            GaugeBar(
                                label = h.entity.name,
                                progress = wk.showUpRate?.toFloat() ?: 0f,
                                readoutText = "${wk.totalActiveCount}/${wk.effectiveTargetCount}"
                            )
                        }
                    }
                }
            }
        }

        // 7-day Mood & Energy trends
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                    Text("MOOD & ENERGY (7D)", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    if (recentLogs.isEmpty()) {
                        Text("No life-log entries yet.", style = RatchetTheme.typography.bodyMedium, color = colors.textSecondary)
                    } else {
                        val last7 = recentLogs.take(7).reversed()
                        val labels = last7.map { LocalDate.ofEpochDay(it.dateEpochDay).dayOfWeek.name.take(2) }
                        Text("MOOD", style = RatchetTheme.typography.labelSmall, color = colors.info)
                        WeeklyBarChart(labels = labels, values = last7.map { it.mood?.div(5f) }, height = 64.dp)
                        Text("ENERGY", style = RatchetTheme.typography.labelSmall, color = colors.accent)
                        WeeklyBarChart(labels = labels, values = last7.map { it.energy?.div(5f) }, height = 64.dp)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
