package com.ratchet.app.ui.feature.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.components.SegmentedControl
import com.ratchet.app.ui.feature.today.formatTaskMeta
import com.ratchet.app.ui.theme.RatchetTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    openTasks: List<TaskEntity>,
    completedTasks: List<TaskEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onCompleteTask: (TaskEntity) -> Unit,
    onReopenTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = RatchetTheme.colors
    val spacing = RatchetTheme.spacing
    var showDone by remember { mutableStateOf(false) }
    val activeList = if (showDone) completedTasks else openTasks

    Column(
        verticalArrangement = Arrangement.spacedBy(spacing.md),
        modifier = modifier
            .fillMaxSize()
            .background(colors.ink)
            .padding(horizontal = spacing.lg, vertical = spacing.lg)
    ) {
        Text(
            text = "TASKS",
            style = RatchetTheme.typography.displayLarge,
            color = colors.textPrimary
        )

        BasicTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            textStyle = RatchetTheme.typography.bodyLarge.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, RatchetTheme.shapes.chip)
                .border(spacing.borderWidth, colors.border, RatchetTheme.shapes.chip)
                .padding(spacing.md),
            decorationBox = { inner ->
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Search tasks, notes, @project...",
                        style = RatchetTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
                inner()
            }
        )

        SegmentedControl(
            options = listOf("Open (${openTasks.size})", "Done (${completedTasks.size})"),
            selectedIndex = if (showDone) 1 else 0,
            onSelect = { showDone = it == 1 }
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
            modifier = Modifier.weight(1f)
        ) {
            items(activeList, key = { it.id }) { task ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        when (value) {
                            SwipeToDismissBoxValue.StartToEnd -> {
                                if (showDone) onReopenTask(task) else onCompleteTask(task)
                                true
                            }
                            SwipeToDismissBoxValue.EndToStart -> {
                                onDeleteTask(task)
                                true
                            }
                            SwipeToDismissBoxValue.Settled -> false
                        }
                    }
                )
                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        val bg = when (dismissState.targetValue) {
                            SwipeToDismissBoxValue.StartToEnd -> colors.accentFill
                            SwipeToDismissBoxValue.EndToStart -> colors.danger
                            SwipeToDismissBoxValue.Settled -> colors.surfaceRaised
                        }
                        val label = when (dismissState.targetValue) {
                            SwipeToDismissBoxValue.StartToEnd -> if (showDone) "REOPEN" else "DONE"
                            SwipeToDismissBoxValue.EndToStart -> "DELETE"
                            SwipeToDismissBoxValue.Settled -> ""
                        }
                        val align = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                            Alignment.CenterEnd
                        } else {
                            Alignment.CenterStart
                        }
                        Box(
                            contentAlignment = align,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(bg, RatchetTheme.shapes.chip)
                                .padding(horizontal = spacing.lg)
                        ) {
                            Text(
                                text = label,
                                style = RatchetTheme.typography.labelLarge,
                                color = colors.ink
                            )
                        }
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surface, RatchetTheme.shapes.chip)
                            .border(spacing.borderWidth, colors.border, RatchetTheme.shapes.chip)
                            .padding(horizontal = spacing.md, vertical = spacing.sm)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clickable(role = Role.Checkbox) {
                                    if (showDone) onReopenTask(task) else onCompleteTask(task)
                                }
                        ) {
                            Icon(
                                imageVector = if (showDone) RatchetIcons.Undo else RatchetIcons.Check,
                                contentDescription = if (showDone) "Reopen ${task.title}" else "Complete ${task.title}",
                                tint = if (showDone) colors.info else colors.accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = RatchetTheme.typography.titleMedium,
                                color = if (showDone) colors.textSecondary else colors.textPrimary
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
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clickable(role = Role.Button) { onDeleteTask(task) }
                        ) {
                            Icon(
                                imageVector = RatchetIcons.Trash,
                                contentDescription = "Delete ${task.title}",
                                tint = colors.danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}
