package com.ratchet.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.ratchet.app.data.db.dao.CalendarDao
import com.ratchet.app.data.db.dao.CourseworkDao
import com.ratchet.app.data.db.dao.HabitDao
import com.ratchet.app.data.db.dao.LifeLogDao
import com.ratchet.app.data.db.dao.TaskDao
import com.ratchet.app.data.db.entity.CalendarEventEntity
import com.ratchet.app.data.db.entity.CourseworkEntity
import com.ratchet.app.data.db.entity.HabitEntity
import com.ratchet.app.data.db.entity.HabitLogEntity
import com.ratchet.app.data.db.entity.LifeLogEntryEntity
import com.ratchet.app.data.db.entity.QuickAddDraftEntity
import com.ratchet.app.data.db.entity.ReminderEntity
import com.ratchet.app.data.db.entity.TaskEntity
import com.ratchet.app.data.db.entity.UndoJournalEntity

@Database(
    entities = [
        TaskEntity::class,
        QuickAddDraftEntity::class,
        UndoJournalEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        CalendarEventEntity::class,
        ReminderEntity::class,
        LifeLogEntryEntity::class,
        CourseworkEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class RatchetDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun habitDao(): HabitDao
    abstract fun calendarDao(): CalendarDao
    abstract fun lifeLogDao(): LifeLogDao
    abstract fun courseworkDao(): CourseworkDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habits` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `cadence_type` TEXT NOT NULL,
                        `weekly_target` INTEGER NOT NULL,
                        `minimum_version_label` TEXT NOT NULL,
                        `start_date_epoch_day` INTEGER NOT NULL,
                        `is_archived` INTEGER NOT NULL,
                        `sort_order` INTEGER NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_habits_active` ON `habits` (`deleted_at`, `is_archived`, `sort_order`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habit_logs` (
                        `id` TEXT NOT NULL,
                        `habit_id` TEXT NOT NULL,
                        `date_epoch_day` INTEGER NOT NULL,
                        `completion_level` TEXT NOT NULL,
                        `note` TEXT,
                        `logged_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`habit_id`) REFERENCES `habits`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `idx_habit_logs_unique` ON `habit_logs` (`habit_id`, `date_epoch_day`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_habit_logs_date` ON `habit_logs` (`date_epoch_day`, `completion_level`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `calendar_events` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `date_epoch_day` INTEGER NOT NULL,
                        `start_minute` INTEGER NOT NULL,
                        `end_minute` INTEGER NOT NULL,
                        `is_time_block` INTEGER NOT NULL,
                        `is_habit_reserved` INTEGER NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_events_day` ON `calendar_events` (`deleted_at`, `date_epoch_day`, `start_minute`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reminders` (
                        `id` TEXT NOT NULL,
                        `target_type` TEXT NOT NULL,
                        `target_id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `trigger_epoch_millis` INTEGER NOT NULL,
                        `snooze_count` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_reminders_schedule` ON `reminders` (`status`, `trigger_epoch_millis`)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `life_log_entries` (
                        `date_epoch_day` INTEGER NOT NULL,
                        `mood` INTEGER,
                        `energy` INTEGER,
                        `sleep_minutes` INTEGER,
                        `journal_note` TEXT NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        PRIMARY KEY(`date_epoch_day`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `coursework` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `course` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `deadline_epoch_day` INTEGER NOT NULL,
                        `deadline_minute` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `checklist_lines` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `attachments_csv` TEXT NOT NULL,
                        `created_at` INTEGER NOT NULL,
                        `updated_at` INTEGER NOT NULL,
                        `deleted_at` INTEGER,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `idx_coursework_deadline` ON `coursework` (`deleted_at`, `status`, `deadline_epoch_day`)")
            }
        }

        @Volatile
        private var INSTANCE: RatchetDatabase? = null

        fun getInstance(context: Context): RatchetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RatchetDatabase::class.java,
                    "ratchet.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
