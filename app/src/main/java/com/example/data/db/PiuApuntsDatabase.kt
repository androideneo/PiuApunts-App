package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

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
    version = 1,
    exportSchema = false
)
abstract class PiuApuntsDatabase : RoomDatabase() {
    abstract fun dao(): PiuApuntsDao

    companion object {
        @Volatile
        private var INSTANCE: PiuApuntsDatabase? = null

        fun getInstance(context: Context): PiuApuntsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PiuApuntsDatabase::class.java,
                    "piuapunts_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    INSTANCE = it
                }
            }
        }
    }
}
