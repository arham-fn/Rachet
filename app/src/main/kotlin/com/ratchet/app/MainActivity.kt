package com.ratchet.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ratchet.app.ui.components.HardButtonVariant
import com.ratchet.app.ui.components.HardShadowButton
import com.ratchet.app.ui.components.RatchetBottomNavBar
import com.ratchet.app.ui.components.RatchetIcons
import com.ratchet.app.ui.components.RatchetNavItem
import com.ratchet.app.ui.feature.calendar.CalendarScreen
import com.ratchet.app.ui.feature.calendar.CalendarViewModel
import com.ratchet.app.ui.feature.gallery.ComponentGalleryScreen
import com.ratchet.app.ui.feature.habits.HabitsScreen
import com.ratchet.app.ui.feature.habits.HabitsViewModel
import com.ratchet.app.ui.feature.hub.HubScreen
import com.ratchet.app.ui.feature.lifelog.LifeLogScreen
import com.ratchet.app.ui.feature.lifelog.LifeLogViewModel
import com.ratchet.app.ui.feature.quickadd.QuickAddSheet
import com.ratchet.app.ui.feature.splash.RatchetSplashScreen
import com.ratchet.app.ui.feature.tasks.TasksScreen
import com.ratchet.app.ui.feature.tasks.TasksViewModel
import com.ratchet.app.ui.feature.today.TodayScreen
import com.ratchet.app.ui.theme.CornerStyle
import com.ratchet.app.ui.theme.RatchetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as RatchetApplication).container

        setContent {
            var darkTheme by remember { mutableStateOf(true) }
            var cornerStyle by remember { mutableStateOf(CornerStyle.CLIPPED) }
            var selectedTab by remember { mutableStateOf("today") }
            var showQuickAdd by remember { mutableStateOf(false) }
            var showHub by remember { mutableStateOf(false) }
            var showSplash by remember { mutableStateOf(true) }

            val tasksVm: TasksViewModel = viewModel(
                factory = TasksViewModel.Factory(container.taskDao, container.quickAddParser)
            )
            val habitsVm: HabitsViewModel = viewModel(
                factory = HabitsViewModel.Factory(container.habitDao, container.habitCalculator)
            )
            val habits by habitsVm.habits.collectAsState()
            val calendarVm: CalendarViewModel = viewModel(
                factory = CalendarViewModel.Factory(container.calendarDao, container.slotConflictResolver)
            )
            val calDate by calendarVm.selectedDate.collectAsState()
            val calMode by calendarVm.viewMode.collectAsState()
            val calEvents by calendarVm.events.collectAsState()
            val calConflict by calendarVm.lastConflict.collectAsState()
            val lifeLogVm: LifeLogViewModel = viewModel(
                factory = LifeLogViewModel.Factory(
                    container.lifeLogDao,
                    container.crossDomainLoadRules,
                    container.insightEngine
                )
            )
            val todayLog by lifeLogVm.todayEntry.collectAsState()
            val recentLogs by lifeLogVm.recentEntries.collectAsState()
            val loadAdjustment by lifeLogVm.loadAdjustment.collectAsState()
            val insight by lifeLogVm.insight.collectAsState()
            val todayTasks by tasksVm.todayTasks.collectAsState()
            val allOpenTasks by tasksVm.allOpenTasks.collectAsState()
            val completedTasks by tasksVm.completedTasks.collectAsState()
            val totalCompleted by tasksVm.totalCompletedCount.collectAsState()
            val searchQuery by tasksVm.searchQuery.collectAsState()
            val draftText by tasksVm.draftText.collectAsState()
            val parsedPreview by tasksVm.parsedPreview.collectAsState()
            val latestUndo by tasksVm.latestUndo.collectAsState()

            RatchetTheme(
                darkTheme = darkTheme,
                cornerStyle = cornerStyle
            ) {
                if (showSplash) {
                    RatchetSplashScreen(onFinished = { showSplash = false })
                    return@RatchetTheme
                }
                val colors = RatchetTheme.colors
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.ink)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (showHub) {
                            HubScreen(
                                openTasks = allOpenTasks,
                                completedCount = totalCompleted,
                                onClose = { showHub = false },
                                onDeleteTask = tasksVm::deleteTask
                            )
                        } else when (selectedTab) {
                            "today" -> TodayScreen(
                                todayTasks = todayTasks,
                                totalCompletedCount = totalCompleted,
                                onCompleteTask = tasksVm::completeTask,
                                onOpenQuickAdd = { showQuickAdd = true }
                            )

                            "tasks" -> TasksScreen(
                                openTasks = allOpenTasks,
                                completedTasks = completedTasks,
                                searchQuery = searchQuery,
                                onSearchChange = { tasksVm.searchQuery.value = it },
                                onCompleteTask = tasksVm::completeTask,
                                onReopenTask = tasksVm::reopenTask,
                                onDeleteTask = tasksVm::deleteTask
                            )

                            "habits" -> HabitsScreen(
                                habits = habits,
                                onAddHabit = habitsVm::addHabit,
                                onLogToday = habitsVm::logToday,
                                onClearToday = habitsVm::clearToday,
                                onDeleteHabit = habitsVm::deleteHabit
                            )

                            "calendar" -> CalendarScreen(
                                selectedDate = calDate,
                                viewMode = calMode,
                                events = calEvents,
                                lastConflict = calConflict,
                                onChangeViewMode = { calendarVm.viewMode.value = it },
                                onShiftDate = { delta -> calendarVm.selectedDate.value = calDate.plusDays(delta) },
                                onAddEvent = calendarVm::addEvent,
                                onAcceptProposal = { title -> calendarVm.acceptProposedSlot(title, true, false) },
                                onShiftEvent = calendarVm::shiftEvent,
                                onMoveNextDay = calendarVm::moveToNextDay,
                                onDeleteEvent = calendarVm::deleteEvent
                            )

                            "lifelog" -> LifeLogScreen(
                                todayEntry = todayLog,
                                recentEntries = recentLogs,
                                loadAdjustment = loadAdjustment,
                                insight = insight,
                                onSetMood = lifeLogVm::setMood,
                                onSetEnergy = lifeLogVm::setEnergy,
                                onAdjustSleep = lifeLogVm::adjustSleep,
                                onSetJournalNote = lifeLogVm::setJournalNote
                            )

                            else -> ComponentGalleryScreen(
                                darkTheme = darkTheme,
                                onToggleTheme = { darkTheme = !darkTheme },
                                cornerStyle = cornerStyle,
                                onCycleCornerStyle = {
                                    cornerStyle = when (cornerStyle) {
                                        CornerStyle.CLIPPED -> CornerStyle.SHARP
                                        CornerStyle.SHARP -> CornerStyle.CHAMFERED
                                        CornerStyle.CHAMFERED -> CornerStyle.CLIPPED
                                    }
                                }
                            )
                        }

                        // Persistent Undo bar
                        latestUndo?.let { undo ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 72.dp)
                                    .background(colors.surfaceRaised)
                                    .border(2.dp, colors.accent)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = undo.label,
                                    style = RatchetTheme.typography.bodyMedium,
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                HardShadowButton(
                                    label = "Undo",
                                    leadingIcon = RatchetIcons.Undo,
                                    variant = HardButtonVariant.SECONDARY,
                                    onClick = tasksVm::undoLatest
                                )
                            }
                        }

                        // Persistent Quick-Add trigger (thumb-reach bottom right)
                        if (!showHub && selectedTab != "gallery") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(16.dp)
                            ) {
                                HardShadowButton(
                                    label = "Hub",
                                    variant = HardButtonVariant.SECONDARY,
                                    onClick = { showHub = true }
                                )
                                HardShadowButton(
                                    label = "Add",
                                    leadingIcon = RatchetIcons.Plus,
                                    onClick = { showQuickAdd = true }
                                )
                            }
                        }
                    }

                    RatchetBottomNavBar(
                        items = listOf(
                            RatchetNavItem("today", "Today", RatchetIcons.Today),
                            RatchetNavItem("tasks", "Tasks", RatchetIcons.Tasks),
                            RatchetNavItem("habits", "Habits", RatchetIcons.Habits),
                            RatchetNavItem("calendar", "Cal", RatchetIcons.Calendar),
                            RatchetNavItem("lifelog", "Log", RatchetIcons.Timer)
                        ),
                        selectedId = selectedTab,
                        onSelect = { selectedTab = it }
                    )
                }

                if (showQuickAdd) {
                    QuickAddSheet(
                        draftText = draftText,
                        parsed = parsedPreview,
                        onDraftChange = tasksVm::onDraftChanged,
                        onDismissChip = tasksVm::dismissChip,
                        onSave = {
                            if (tasksVm.saveQuickAdd()) showQuickAdd = false
                        },
                        onDismissRequest = { showQuickAdd = false }
                    )
                }
            }
        }
    }
}
