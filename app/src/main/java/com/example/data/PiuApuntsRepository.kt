package com.example.data

import com.example.data.db.AchievementEntity
import com.example.data.db.AiMessageEntity
import com.example.data.db.CalendarEventEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.PiuApuntsDao
import com.example.data.db.QuizResultEntity
import com.example.data.db.TaskEntity
import com.example.data.db.TeacherMessageEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.AllowedAccounts
import kotlinx.coroutines.flow.Flow

class PiuApuntsRepository(
    private val dao: PiuApuntsDao,
    val settingsStore: SettingsDataStore
) {
    suspend fun ensureReinaldoPreseeded() {
        val existing = dao.getUser(AllowedAccounts.REINALDO_EMAIL)
        if (existing == null) {
            dao.upsertUser(SeedData.reinaldoProfile())
            dao.insertNotes(SeedData.initialNotesForReinaldo())
            dao.insertTasks(SeedData.initialTasksForReinaldo())
            dao.insertEvents(SeedData.initialEventsForReinaldo())
            dao.insertQuizResults(SeedData.initialQuizResultsForReinaldo())
            dao.insertAiMessages(SeedData.initialAiMessagesForReinaldo())
            dao.insertTeacherMessages(SeedData.initialTeacherMessages(AllowedAccounts.REINALDO_EMAIL))
            dao.insertChallenges(SeedData.initialChallenges(AllowedAccounts.REINALDO_EMAIL, isReinaldo = true))
            dao.insertAchievements(SeedData.initialAchievements(AllowedAccounts.REINALDO_EMAIL, isReinaldo = true))
        }
    }

    suspend fun getUser(email: String): UserProfileEntity? = dao.getUser(email.trim().lowercase())
    fun observeUser(email: String): Flow<UserProfileEntity?> = dao.observeUser(email)
    suspend fun upsertUser(user: UserProfileEntity) = dao.upsertUser(user)
    suspend fun updateUser(user: UserProfileEntity) = dao.updateUser(user)

    suspend fun seedNewRegisteredUser(email: String) {
        val normalized = email.trim().lowercase()
        if (dao.countChallenges(normalized) == 0) {
            dao.insertTeacherMessages(SeedData.initialTeacherMessages(normalized))
            dao.insertChallenges(SeedData.initialChallenges(normalized, isReinaldo = false))
            dao.insertAchievements(SeedData.initialAchievements(normalized, isReinaldo = false))
        }
    }

    fun observeNotes(email: String): Flow<List<NoteDocumentEntity>> = dao.observeNotes(email)
    suspend fun insertNote(note: NoteDocumentEntity): Long = dao.insertNote(note)
    suspend fun updateNote(note: NoteDocumentEntity) = dao.updateNote(note)
    suspend fun deleteNote(id: Long) = dao.deleteNote(id)

    fun observeTasks(email: String): Flow<List<TaskEntity>> = dao.observeTasks(email)
    suspend fun insertTask(task: TaskEntity): Long = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(id: Long) = dao.deleteTask(id)

    fun observeEvents(email: String): Flow<List<CalendarEventEntity>> = dao.observeEvents(email)
    suspend fun insertEvent(event: CalendarEventEntity): Long = dao.insertEvent(event)
    suspend fun updateEvent(event: CalendarEventEntity) = dao.updateEvent(event)
    suspend fun deleteEvent(id: Long) = dao.deleteEvent(id)

    fun observeQuizResults(email: String): Flow<List<QuizResultEntity>> = dao.observeQuizResults(email)
    suspend fun insertQuizResult(result: QuizResultEntity) = dao.insertQuizResult(result)

    fun observeAiMessages(email: String): Flow<List<AiMessageEntity>> = dao.observeAiMessages(email)
    suspend fun insertAiMessage(message: AiMessageEntity) = dao.insertAiMessage(message)
    suspend fun getAiMessageByCloudId(email: String, cloudId: String): AiMessageEntity? = dao.getAiMessageByCloudId(email, cloudId)
    suspend fun deleteConversation(email: String, conversationId: String) = dao.deleteConversation(email, conversationId)

    fun observeTeacherMessages(email: String): Flow<List<TeacherMessageEntity>> = dao.observeTeacherMessages(email)
    suspend fun insertTeacherMessage(message: TeacherMessageEntity) = dao.insertTeacherMessage(message)
    suspend fun markSubjectMessagesRead(email: String, subjectId: String) = dao.markSubjectMessagesRead(email, subjectId)

    fun observeChallenges(email: String): Flow<List<ChallengeEntity>> = dao.observeChallenges(email)
    suspend fun updateChallenge(challenge: ChallengeEntity) = dao.updateChallenge(challenge)

    fun observeAchievements(email: String): Flow<List<AchievementEntity>> = dao.observeAchievements(email)
    suspend fun updateAchievement(achievement: AchievementEntity) = dao.updateAchievement(achievement)
}
