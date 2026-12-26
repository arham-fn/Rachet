package com.ratchet.app.ui.feature.coursework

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.ratchet.app.data.db.entity.CourseworkEntity
import com.ratchet.app.domain.model.CourseworkStatus
import com.ratchet.app.domain.model.CourseworkType
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.IndustrialCard
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.theme.RatchetTheme
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun CourseworkScreen(
    activeItems: List<CourseworkEntity>,
    submittedItems: List<CourseworkEntity>,
    onAddItem: (title: String, course: String, type: CourseworkType, description: String, daysFromToday: Long) -> Unit,
    onUpdateStatus: (id: String, status: CourseworkStatus) -> Unit,
    onDeleteItem: (id: String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    val today = remember { LocalDate.now() }
    var showArchive by remember { mutableStateOf(false) }
    var showCreate by remember { mutableStateOf(false) }
    var courseFilter by remember { mutableStateOf("") }

    val baseList = if (showArchive) submittedItems else activeItems
    val filtered = if (courseFilter.isBlank()) baseList else {
        baseList.filter { it.course.contains(courseFilter.trim(), ignoreCase = true) }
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
                    Text("COURSEWORK", style = RatchetTheme.typography.displayLarge, color = colors.textPrimary)
                    Text("ASSIGNMENTS & PROJECTS", style = RatchetTheme.typography.labelLarge, color = colors.info)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    HardShadowButton(
                        label = if (showCreate) "Close" else "New",
                        variant = if (showCreate) HardButtonVariant.SECONDARY else HardButtonVariant.PRIMARY,
                        onClick = { showCreate = !showCreate }
                    )
                    HardShadowButton(label = "Back", variant = HardButtonVariant.SECONDARY, onClick = onClose)
                }
            }
        }

        // Course filter
        item {
            BasicTextField(
                value = courseFilter,
                onValueChange = { courseFilter = it },
                textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .border(2.dp, colors.border)
                    .padding(spacing.md),
                decorationBox = { inner ->
                    if (courseFilter.isEmpty()) Text("Filter by course (e.g. CS101)", color = colors.textSecondary)
                    inner()
                }
            )
        }

        // Active vs Archive tabs
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                HardShadowButton(
                    label = "Active (${activeItems.size})",
                    variant = if (!showArchive) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                    onClick = { showArchive = false },
                    modifier = Modifier.weight(1f)
                )
                HardShadowButton(
                    label = "Archive (${submittedItems.size})",
                    variant = if (showArchive) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                    onClick = { showArchive = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showCreate) {
            item {
                CreateCourseworkCard(
                    onCreate = { title, course, type, desc, days ->
                        onAddItem(title, course, type, desc, days)
                        showCreate = false
                    }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                IndustrialCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (showArchive) "No submitted coursework yet." else "No active assignments or projects.",
                        style = RatchetTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val deadlineDate = LocalDate.ofEpochDay(item.deadlineEpochDay)
            val daysLeft = ChronoUnit.DAYS.between(today, deadlineDate)
            val overdue = item.status != CourseworkStatus.SUBMITTED.name && daysLeft < 0

            IndustrialCard(
                borderColor = if (overdue) colors.warning else colors.border,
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
                                text = "${item.course.uppercase()} · ${item.type}",
                                style = RatchetTheme.typography.labelSmall,
                                color = colors.info
                            )
                            Text(text = item.title, style = RatchetTheme.typography.titleLarge, color = colors.textPrimary)
                        }
                        if (overdue) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = RatchetIcons.Warning,
                                    contentDescription = "Overdue",
                                    tint = colors.warning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "OVERDUE ${-daysLeft}D",
                                    style = RatchetTheme.typography.labelSmall,
                                    color = colors.warning
                                )
                            }
                        } else {
                            Text(
                                text = if (daysLeft == 0L) "DUE TODAY" else "${daysLeft}D LEFT",
                                style = RatchetTheme.typography.labelLarge,
                                color = colors.accent
                            )
                        }
                    }

                    if (item.description.isNotBlank()) {
                        Text(text = item.description, style = RatchetTheme.typography.bodyMedium, color = colors.textSecondary)
                    }

                    Text(
                        text = "STATUS: ${item.status.replace('_', ' ')}",
                        style = RatchetTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        if (item.status != CourseworkStatus.IN_PROGRESS.name && item.status != CourseworkStatus.SUBMITTED.name) {
                            HardShadowButton(
                                label = "Start",
                                variant = HardButtonVariant.SECONDARY,
                                onClick = { onUpdateStatus(item.id, CourseworkStatus.IN_PROGRESS) }
                            )
                        }
                        if (item.status != CourseworkStatus.SUBMITTED.name) {
                            HardShadowButton(
                                label = "Submit",
                                leadingIcon = RatchetIcons.Check,
                                onClick = { onUpdateStatus(item.id, CourseworkStatus.SUBMITTED) }
                            )
                        }
                        HardShadowButton(
                            label = "Delete",
                            variant = HardButtonVariant.DESTRUCTIVE,
                            onClick = { onDeleteItem(item.id) }
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun CreateCourseworkCard(
    onCreate: (title: String, course: String, type: CourseworkType, desc: String, daysFromToday: Long) -> Unit
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    var title by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(CourseworkType.ASSIGNMENT) }

    IndustrialCard(borderColor = colors.accent, modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Text("NEW COURSEWORK", style = RatchetTheme.typography.labelLarge, color = colors.accent)
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                HardShadowButton(
                    label = "Assignment",
                    variant = if (type == CourseworkType.ASSIGNMENT) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                    onClick = { type = CourseworkType.ASSIGNMENT },
                    modifier = Modifier.weight(1f)
                )
                HardShadowButton(
                    label = "Project",
                    variant = if (type == CourseworkType.PROJECT) HardButtonVariant.PRIMARY else HardButtonVariant.SECONDARY,
                    onClick = { type = CourseworkType.PROJECT },
                    modifier = Modifier.weight(1f)
                )
            }
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth().background(colors.ink).border(2.dp, colors.border).padding(spacing.md),
                decorationBox = { inner -> if (title.isEmpty()) Text("Title", color = colors.textSecondary); inner() }
            )
            BasicTextField(
                value = course,
                onValueChange = { course = it },
                textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth().background(colors.ink).border(2.dp, colors.border).padding(spacing.md),
                decorationBox = { inner -> if (course.isEmpty()) Text("Course (e.g. CS101)", color = colors.textSecondary); inner() }
            )
            BasicTextField(
                value = desc,
                onValueChange = { desc = it },
                textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accent),
                modifier = Modifier.fillMaxWidth().background(colors.ink).border(2.dp, colors.border).padding(spacing.md),
                decorationBox = { inner -> if (desc.isEmpty()) Text("Requirements / description", color = colors.textSecondary); inner() }
            )
            HardShadowButton(
                label = "Save (Due in 7 days)",
                enabled = title.isNotBlank() && course.isNotBlank(),
                onClick = { onCreate(title.trim(), course.trim(), type, desc.trim(), 7L) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
