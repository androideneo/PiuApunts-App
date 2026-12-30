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
        AchievementEntity::class
    ],
    version = 2,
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

        fun getInstance(context: Context): PiuApuntsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PiuApuntsDatabase::class.java,
                    "piuapunts_local.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
