package com.ratchet.app.ui.feature.calendar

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
import com.ratchet.app.data.db.entity.CalendarEventEntity
import com.ratchet.app.domain.calendar.SlotConflictResult
import com.ratchet.app.notify.OemBatteryDiagnostics
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.SegmentedControl
import com.ratchet.app.ui.theme.RatchetTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun CalendarScreen(
    selectedDate: LocalDate,
    viewMode: CalendarViewMode,
    events: List<CalendarEventEntity>,
    lastConflict: SlotConflictResult?,
    onChangeViewMode: (CalendarViewMode) -> Unit,
    onShiftDate: (Long) -> Unit,
    onAddEvent: (title: String, startMinute: Int, durationMinutes: Int, isTimeBlock: Boolean, isHabitReserved: Boolean) -> Unit,
    onAcceptProposal: (title: String) -> Unit,
    onShiftEvent: (CalendarEventEntity, Int) -> Unit,
    onMoveNextDay: (CalendarEventEntity) -> Unit,
    onDeleteEvent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    var newTitle by remember { mutableStateOf("") }
    var startHour by remember { mutableIntStateOf(9) }
    var showAdd by remember { mutableStateOf(false) }
    var batteryWarningDismissed by remember { mutableStateOf(false) }
    val batteryDiag = remember { OemBatteryDiagnostics.check() }
    val context = LocalContext.current

    val dayEvents = when (viewMode) {
        CalendarViewMode.DAY -> events.filter { it.dateEpochDay == selectedDate.toEpochDay() }
        CalendarViewMode.WEEK -> events.filter { it.dateEpochDay in selectedDate.toEpochDay()..(selectedDate.toEpochDay() + 6) }
        CalendarViewMode.MONTH -> events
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
                    Text("CALENDAR", style = RatchetTheme.typography.displayLarge, color = colors.textPrimary)
                    Text(
                        text = selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)).uppercase(),
                        style = RatchetTheme.typography.labelLarge,
                        color = colors.info
                    )
                }
                HardShadowButton(
                    label = if (showAdd) "Close" else "Block",
                    variant = if (showAdd) HardButtonVariant.SECONDARY else HardButtonVariant.PRIMARY,
                    onClick = { showAdd = !showAdd }
                )
            }
        }

        // View mode switcher: Day / Week / Month
        item {
            SegmentedControl(
                options = CalendarViewMode.entries.map { it.name },
                selectedIndex = CalendarViewMode.entries.indexOf(viewMode),
                onSelect = { onChangeViewMode(CalendarViewMode.entries[it]) }
            )
        }

        // Date navigation
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                HardShadowButton(label = "Prev", variant = HardButtonVariant.SECONDARY, onClick = { onShiftDate(-1) }, modifier = Modifier.weight(1f))
                HardShadowButton(label = "Next", variant = HardButtonVariant.SECONDARY, onClick = { onShiftDate(1) }, modifier = Modifier.weight(1f))
            }
        }

        if (batteryDiag.isXiaomiFamily && batteryDiag.guidance != null && !batteryWarningDismissed) {
            item {
                IndustrialCard(borderColor = colors.warning, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Text(text = batteryDiag.guidance, style = RatchetTheme.typography.bodyMedium, color = colors.warning)
                        Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            HardShadowButton(
                                label = "Open Settings",
                                variant = HardButtonVariant.SECONDARY,
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            HardShadowButton(
                                label = "Dismiss",
                                variant = HardButtonVariant.SECONDARY,
                                onClick = { batteryWarningDismissed = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (showAdd) {
            item {
                IndustrialCard(borderColor = colors.info, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Text("ADD TIME BLOCK", style = RatchetTheme.typography.labelLarge, color = colors.info)
                        BasicTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.ink)
                                .border(2.dp, colors.border)
                                .padding(spacing.md),
                            decorationBox = { inner ->
                                if (newTitle.isEmpty()) Text("Block title (e.g. Deep work, Gym)", color = colors.textSecondary)
                                inner()
                            }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = String.format(Locale.US, "START: %02d:00 (60m)", startHour),
                                style = RatchetTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                                HardShadowButton(label = "-1h", variant = HardButtonVariant.SECONDARY, onClick = { startHour = (startHour - 1).coerceAtLeast(6) })
                                HardShadowButton(label = "+1h", variant = HardButtonVariant.SECONDARY, onClick = { startHour = (startHour + 1).coerceAtMost(22) })
                            }
                        }
                        HardShadowButton(
                            label = "Schedule Block",
                            enabled = newTitle.isNotBlank(),
                            onClick = { onAddEvent(newTitle, startHour * 60, 60, true, false) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        lastConflict?.let { conflict ->
            item {
                IndustrialCard(borderColor = colors.warning, modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Text("SLOT CONFLICT", style = RatchetTheme.typography.labelLarge, color = colors.warning)
                        val prop = conflict.proposedStartMinute
                        if (prop != null && conflict.proposedEndMinute != null) {
                            Text(
                                text = "Overlaps existing block. Nearest open slot: ${formatMinute(prop)}–${formatMinute(conflict.proposedEndMinute)}.",
                                style = RatchetTheme.typography.bodyMedium,
                                color = colors.textPrimary
                            )
                            HardShadowButton(
                                label = "Use ${formatMinute(prop)}",
                                onClick = {
                                    onAcceptProposal(newTitle)
                                    newTitle = ""
                                    showAdd = false
                                }
                            )
                        } else {
                            Text("No free slot left today.", style = RatchetTheme.typography.bodyMedium, color = colors.textPrimary)
                        }
                    }
                }
            }
        }

        if (dayEvents.isEmpty()) {
            item {
                IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No blocks scheduled for this view.",
                        style = RatchetTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
            }
        }

        items(dayEvents, key = { it.id }) { event ->
            IndustrialCard(
                borderColor = if (event.isHabitReserved) colors.accent else colors.info,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${formatMinute(event.startMinute)}–${formatMinute(event.endMinute)}",
                                style = RatchetTheme.typography.labelLarge,
                                color = if (event.isHabitReserved) colors.accent else colors.info
                            )
                            Text(text = event.title, style = RatchetTheme.typography.titleLarge, color = colors.textPrimary)
                        }
                        HardShadowButton(
                            label = "Del",
                            variant = HardButtonVariant.DESTRUCTIVE,
                            onClick = { onDeleteEvent(event.id) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        HardShadowButton(label = "-30m", variant = HardButtonVariant.SECONDARY, onClick = { onShiftEvent(event, -30) })
                        HardShadowButton(label = "+30m", variant = HardButtonVariant.SECONDARY, onClick = { onShiftEvent(event, 30) })
                        HardShadowButton(label = "Tomorrow", variant = HardButtonVariant.SECONDARY, onClick = { onMoveNextDay(event) })
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

private fun formatMinute(minute: Int): String =
    String.format(Locale.US, "%02d:%02d", minute / 60, minute % 60)
