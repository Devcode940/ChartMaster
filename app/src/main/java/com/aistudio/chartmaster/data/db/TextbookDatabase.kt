package com.aistudio.chartmaster.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TextbookLessonEntity::class,
        LessonProgressEntity::class,
        JournalEntryEntity::class,
        QuizResultEntity::class,
        CustomStrategyEntity::class,
        ChartAnnotationEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class TextbookDatabase : RoomDatabase() {
    abstract fun textbookDao(): TextbookDao
    abstract fun academyDao(): AcademyDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS journal_entries (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        journalType TEXT NOT NULL,
                        pair TEXT NOT NULL,
                        timeframe TEXT NOT NULL,
                        strategy TEXT NOT NULL,
                        direction TEXT NOT NULL,
                        riskPercent REAL NOT NULL,
                        plannedRR REAL NOT NULL,
                        outcome TEXT NOT NULL,
                        rMultiple REAL NOT NULL,
                        notes TEXT NOT NULL,
                        accuracyTag TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS quiz_results (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        quizType TEXT NOT NULL,
                        score INTEGER NOT NULL,
                        total INTEGER NOT NULL,
                        takenAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS index_lessons_category ON lessons(category)
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_strategies (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        marketDirection TEXT NOT NULL,
                        structureRule TEXT NOT NULL,
                        liquidityRule TEXT NOT NULL,
                        zoneRule TEXT NOT NULL,
                        fibRule TEXT NOT NULL,
                        confirmationRule TEXT NOT NULL,
                        indicatorRule TEXT NOT NULL,
                        timeframeRule TEXT NOT NULL,
                        entryRules TEXT NOT NULL,
                        exitRules TEXT NOT NULL,
                        invalidationRules TEXT NOT NULL,
                        riskPercent REAL NOT NULL,
                        minRR REAL NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS chart_annotations (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        scenarioId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        toolType TEXT NOT NULL,
                        x1 REAL NOT NULL,
                        y1 REAL NOT NULL,
                        x2 REAL NOT NULL,
                        y2 REAL NOT NULL,
                        label TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: TextbookDatabase? = null

        fun getInstance(context: Context): TextbookDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TextbookDatabase::class.java,
                    "beyond_the_candles.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    // Deliberately NOT using fallbackToDestructiveMigration: a missed
                    // migration must fail loudly instead of silently wiping user data
                    // (progress, bookmarks, journal, strategies, annotations).
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
