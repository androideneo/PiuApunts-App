package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PiuApuntsDao {
    // Users
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUser(email: String): UserProfileEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    fun observeUser(email: String): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserProfileEntity)

    @Update
    suspend fun updateUser(user: UserProfileEntity)

    // Notes
    @Query("SELECT * FROM notes WHERE LOWER(userEmail) = LOWER(:email) ORDER BY createdAt DESC")
    fun observeNotes(email: String): Flow<List<NoteDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteDocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<NoteDocumentEntity>)

    @Update
    suspend fun updateNote(note: NoteDocumentEntity)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    // Tasks
    @Query("SELECT * FROM tasks WHERE LOWER(userEmail) = LOWER(:email) ORDER BY dueDateMillis ASC")
    fun observeTasks(email: String): Flow<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    // Calendar Events
    @Query("SELECT * FROM calendar_events WHERE LOWER(userEmail) = LOWER(:email) ORDER BY dateMillis ASC")
    fun observeEvents(email: String): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CalendarEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<CalendarEventEntity>)

    @Update
    suspend fun updateEvent(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEvent(id: Long)

    // Quiz Results
    @Query("SELECT * FROM quiz_results WHERE LOWER(userEmail) = LOWER(:email) ORDER BY createdAt DESC")
    fun observeQuizResults(email: String): Flow<List<QuizResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResult(result: QuizResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizResults(results: List<QuizResultEntity>)

    // AI Chat Messages
    @Query("SELECT * FROM ai_messages WHERE LOWER(userEmail) = LOWER(:email) ORDER BY createdAt ASC")
    fun observeAiMessages(email: String): Flow<List<AiMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiMessage(message: AiMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiMessages(messages: List<AiMessageEntity>)

    @Query("SELECT * FROM ai_messages WHERE LOWER(userEmail) = LOWER(:email) AND cloudId = :cloudId LIMIT 1")
    suspend fun getAiMessageByCloudId(email: String, cloudId: String): AiMessageEntity?

    @Query("DELETE FROM ai_messages WHERE LOWER(userEmail) = LOWER(:email) AND conversationId = :conversationId")
    suspend fun deleteConversation(email: String, conversationId: String)

    // Teacher Communication
    @Query("SELECT * FROM teacher_messages WHERE LOWER(userEmail) = LOWER(:email) ORDER BY createdAt ASC")
    fun observeTeacherMessages(email: String): Flow<List<TeacherMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherMessage(message: TeacherMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacherMessages(messages: List<TeacherMessageEntity>)

    @Query("UPDATE teacher_messages SET isUnread = 0 WHERE LOWER(userEmail) = LOWER(:email) AND subjectId = :subjectId")
    suspend fun markSubjectMessagesRead(email: String, subjectId: String)

    // Challenges
    @Query("SELECT * FROM challenges WHERE LOWER(userEmail) = LOWER(:email) ORDER BY id ASC")
    fun observeChallenges(email: String): Flow<List<ChallengeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<ChallengeEntity>)

    @Update
    suspend fun updateChallenge(challenge: ChallengeEntity)

    // Achievements
    @Query("SELECT * FROM achievements WHERE LOWER(userEmail) = LOWER(:email) ORDER BY id ASC")
    fun observeAchievements(email: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(achievement: AchievementEntity)

    @Query("SELECT COUNT(*) FROM challenges WHERE LOWER(userEmail) = LOWER(:email)")
    suspend fun countChallenges(email: String): Int

    // Study Artifacts (Flashcards, Outlines, Concept Maps)
    @Query("SELECT * FROM study_artifacts WHERE LOWER(userEmail) = LOWER(:email) ORDER BY updatedAt DESC")
    fun observeStudyArtifacts(email: String): Flow<List<StudyArtifactEntity>>

    @Query("SELECT * FROM study_artifacts WHERE LOWER(userEmail) = LOWER(:email) AND cloudId = :cloudId LIMIT 1")
    suspend fun getStudyArtifactByCloudId(email: String, cloudId: String): StudyArtifactEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudyArtifact(artifact: StudyArtifactEntity): Long

    @Query("DELETE FROM study_artifacts WHERE id = :id")
    suspend fun deleteStudyArtifact(id: Long)

    // Custom Subjects & Topics
    @Query("SELECT * FROM custom_subjects WHERE LOWER(userEmail) = LOWER(:email) ORDER BY createdAt ASC")
    fun observeCustomSubjects(email: String): Flow<List<CustomSubjectEntity>>

    @Query("SELECT * FROM custom_subjects WHERE LOWER(userEmail) = LOWER(:email) AND subjectId = :subjectId LIMIT 1")
    suspend fun getCustomSubject(email: String, subjectId: String): CustomSubjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomSubject(subject: CustomSubjectEntity)

    @Query("DELETE FROM custom_subjects WHERE LOWER(userEmail) = LOWER(:email) AND subjectId = :subjectId")
    suspend fun deleteCustomSubject(email: String, subjectId: String)
}
