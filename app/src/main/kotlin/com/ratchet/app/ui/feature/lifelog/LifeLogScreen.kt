package com.ratchet.app.ui.feature.lifelog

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.ratchet.app.data.db.entity.LifeLogEntryEntity
import com.ratchet.app.domain.insight.InsightCard
import com.ratchet.app.domain.model.CrossDomainLoadAdjustment
import com.ratchet.app.ui.components.GaugeBar
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.theme.RatchetTheme

@Composable
fun LifeLogScreen(
    todayEntry: LifeLogEntryEntity,
    recentEntries: List<LifeLogEntryEntity>,
    loadAdjustment: CrossDomainLoadAdjustment,
    insight: InsightCard?,
    onSetMood: (Int) -> Unit,
    onSetEnergy: (Int) -> Unit,
    onAdjustSleep: (Int) -> Unit,
    onSetJournalNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val sleepMins = todayEntry.sleepMinutes

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = modifier
            .fillMaxSize()
            .background(colors.ink)
            .padding(horizontal = spacing.lg, vertical = spacing.lg)
    ) {
        item {
            Column {
                Text("LIFE LOG", style = RatchetTheme.typography.displayLarge, color = colors.textPrimary)
                Text(
                    text = "CHECK-IN & REALITY CHECK",
                    style = RatchetTheme.typography.labelLarge,
                    color = colors.accent
                )
            }
        }

        // Cross-domain Reality Check load card
        item {
            IndustrialCard(
                borderColor = if (loadAdjustment.isReduced) colors.warning else colors.accent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text(
                        text = "REALITY CHECK // SUGGESTED LOAD",
                        style = RatchetTheme.typography.labelLarge,
                        color = if (loadAdjustment.isReduced) colors.warning else colors.accent
                    )
                    GaugeBar(
                        label = "Daily Capacity",
                        progress = loadAdjustment.combinedMultiplier.toFloat(),
                        fillColor = if (loadAdjustment.isReduced) colors.warning else colors.accentFill,
                        readoutText = "${loadAdjustment.adjustedCapacityMinutes / 60}h ${loadAdjustment.adjustedCapacityMinutes % 60}m"
                    )
                    Text(
                        text = loadAdjustment.summaryReason ?: "Baseline capacity intact. No sleep/energy penalty active.",
                        style = RatchetTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }
        }

        // Mood 1-5
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("MOOD (1–5)", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        (1..5).forEach { value ->
                            HardShadowButton(
                                label = "$value",
                                variant = if (todayEntry.mood == value) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                                onClick = { onSetMood(value) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Energy 1-5
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("ENERGY (1–5)", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        (1..5).forEach { value ->
                            HardShadowButton(
                                label = "$value",
                                variant = if (todayEntry.energy == value) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                                onClick = { onSetEnergy(value) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Sleep duration
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("SLEEP", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                        Text(
                            text = if (sleepMins != null) "${sleepMins / 60}h ${sleepMins % 60}m" else "NOT LOGGED",
                            style = RatchetTheme.typography.displayMedium,
                            color = colors.textPrimary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        HardShadowButton(label = "-30m", variant = HardButtonVariant.SECONDARY, onClick = { onAdjustSleep(-30) })
                        HardShadowButton(label = "+30m", variant = HardButtonVariant.SECONDARY, onClick = { onAdjustSleep(30) })
                    }
                }
            }
        }

        // Rule-based Insight (only shown once minimum data threshold is met)
        insight?.let { card ->
            item {
                IndustrialCard(borderColor = colors.info, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Text(
                            text = "${card.title} (N=${card.sampleSize})",
                            style = RatchetTheme.typography.labelLarge,
                            color = colors.info
                        )
                        Text(text = card.message, style = RatchetTheme.typography.bodyLarge, color = colors.textPrimary)
                    }
                }
            }
        }

        // Short journal note
        item {
            IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Text("JOURNAL NOTE", style = RatchetTheme.typography.labelLarge, color = colors.textSecondary)
                    BasicTextField(
                        value = todayEntry.journalNote,
                        onValueChange = onSetJournalNote,
                        textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                        cursorBrush = SolidColor(colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.ink)
                            .border(2.dp, colors.border)
                            .padding(spacing.md),
                        decorationBox = { inner ->
                            if (todayEntry.journalNote.isEmpty()) {
                                Text("One or two lines. Keep it factual.", color = colors.textSecondary)
                            }
                            inner()
                        }
                    )
                    Text(
                        text = "RECENT CHECK-INS: ${recentEntries.size}",
                        style = RatchetTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}
