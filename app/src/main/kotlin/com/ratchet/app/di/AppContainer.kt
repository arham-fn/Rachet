package com.ratchet.app.di

import android.content.Context
import com.ratchet.app.data.db.RatchetDatabase
import com.ratchet.app.data.db.dao.CalendarDao
import com.ratchet.app.data.db.dao.CourseworkDao
import com.ratchet.app.data.db.dao.HabitDao
import com.ratchet.app.data.db.dao.LifeLogDao
import com.ratchet.app.data.db.dao.TaskDao
import com.ratchet.app.data.prefs.UserPreferencesRepository
import com.ratchet.app.domain.calendar.SlotConflictResolver
import com.ratchet.app.domain.capacity.CrossDomainLoadRules
import com.ratchet.app.domain.habit.HabitConsistencyCalculator
import com.ratchet.app.domain.insight.RuleBasedInsightEngine
import com.ratchet.app.domain.parser.QuickAddParser
import com.ratchet.app.domain.persona.PersonaEngine
import com.ratchet.app.domain.recurrence.RecurrenceEngine

class AppContainer(context: Context) {
    val database: RatchetDatabase = RatchetDatabase.getInstance(context)
    val taskDao: TaskDao = database.taskDao()
    val habitDao: HabitDao = database.habitDao()
    val calendarDao: CalendarDao = database.calendarDao()
    val lifeLogDao: LifeLogDao = database.lifeLogDao()
    val courseworkDao: CourseworkDao = database.courseworkDao()
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(context)
    val quickAddParser: QuickAddParser = QuickAddParser()
    val recurrenceEngine: RecurrenceEngine = RecurrenceEngine()
    val habitCalculator: HabitConsistencyCalculator = HabitConsistencyCalculator()
    val slotConflictResolver: SlotConflictResolver = SlotConflictResolver()
    val crossDomainLoadRules: CrossDomainLoadRules = CrossDomainLoadRules()
    val insightEngine: RuleBasedInsightEngine = RuleBasedInsightEngine()
    val personaEngine: PersonaEngine = PersonaEngine()
}
