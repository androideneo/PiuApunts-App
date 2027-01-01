package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        NoteDocumentEntity::class,
        TaskEntity::class,
        CalendarEventEntity::class,
        QuizResultEntity::class,
        AiMessageEntity::class,
        TeacherMessageEntity::class,
        ChallengeEntity::class,
        AchievementEntity::class,
        StudyArtifactEntity::class,
        CustomSubjectEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PiuApuntsDatabase : RoomDatabase() {
    abstract fun dao(): PiuApuntsDao

    companion object {
        @Volatile
        private var INSTANCE: PiuApuntsDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN schoolLocation TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN lastActiveDateKey TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE ai_messages ADD COLUMN topicName TEXT NOT NULL DEFAULT 'General'")
                db.execSQL("ALTER TABLE ai_messages ADD COLUMN cloudId TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN dailyStudyMinutes INTEGER NOT NULL DEFAULT 15")
                db.execSQL("ALTER TABLE users ADD COLUMN completedStudyDatesCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE users ADD COLUMN hiddenSubjectIdsCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS study_artifacts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        userEmail TEXT NOT NULL,
                        cloudId TEXT NOT NULL,
                        subjectId TEXT NOT NULL,
                        topicName TEXT NOT NULL,
                        artifactType TEXT NOT NULL,
                        title TEXT NOT NULL,
                        contentJson TEXT NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS custom_subjects (
                        subjectId TEXT PRIMARY KEY NOT NULL,
                        userEmail TEXT NOT NULL,
                        name TEXT NOT NULL,
                        shortName TEXT NOT NULL,
                        colorHex TEXT NOT NULL,
                        topicsCsv TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): PiuApuntsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PiuApuntsDatabase::class.java,
                    "piuapunts_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
