package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserProfileEntity(
    @PrimaryKey val email: String,
    val firstName: String,
    val lastName: String,
    val birthDate: String,
    val stage: String,
    val level: String,
    val school: String,
    val schoolType: String,
    val community: String,
    val province: String,
    val comarca: String,
    val municipality: String,
    val selectedSubjectsCsv: String,
    val passwordHash: String,
    val passwordSalt: String,
    val streakDays: Int,
    val points: Int,
    val completedActivitiesToday: Int,
    val dailyGoalTarget: Int,
    val weeklyActivityCsv: String,
    val isPreseededSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val schoolLocation: String = "",
    val lastActiveDateKey: String = "",
    val dailyStudyMinutes: Int = 15,
    val completedStudyDatesCsv: String = "",
    val hiddenSubjectIdsCsv: String = ""
) {
    val fullName: String get() = "$firstName $lastName".trim()
    val selectedSubjects: List<String>
        get() = selectedSubjectsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    val hiddenSubjectIds: Set<String>
        get() = hiddenSubjectIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    val completedStudyDates: Set<String>
        get() = completedStudyDatesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    val weeklyActivity: List<Int>
        get() = weeklyActivityCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.ifEmpty { listOf(0, 0, 0, 0, 0, 0, 0) }
    val userLevelTitle: String
        get() = when {
            points < 150 -> "Closca Novella"
            points < 350 -> "Pollet Curiós"
            points < 650 -> "Ploma Expert"
            points < 1100 -> "Ocell Estratègic"
            points < 1800 -> "Mestre PiuApunts"
            else -> "Llegenda PiuApunts"
        }
    val nextLevelThreshold: Int
        get() = when {
            points < 150 -> 150
            points < 350 -> 350
            points < 650 -> 650
            points < 1100 -> 1100
            points < 1800 -> 1800
            else -> 3000
        }
}

@Entity(tableName = "notes")
data class NoteDocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val subjectId: String,
    val topicName: String,
    val fileName: String,
    val fileType: String,
    val localPath: String?,
    val extractedText: String,
    val sizeBytes: Long,
    val isAiReadable: Boolean,
    val isSampleData: Boolean,
    val isBookmarked: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val subjectId: String,
    val title: String,
    val description: String,
    val dueDateMillis: Long,
    val priority: String, // "Alta", "Mitjana", "Baixa"
    val status: String,   // "Pendent", "En curs", "Completada"
    val isSampleData: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val subjectId: String,
    val title: String,
    val description: String,
    val type: String, // "Examen", "Entrega", "Estudi", "Completada"
    val dateMillis: Long,
    val timeLabel: String,
    val isSampleData: Boolean = false
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val subjectId: String,
    val topicTitle: String,
    val score: Int,
    val total: Int,
    val masteredConceptsCsv: String,
    val weakConceptsCsv: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val conversationId: String,
    val conversationTitle: String,
    val role: String, // "user" or "assistant"
    val content: String,
    val subjectId: String?,
    val sourceDocName: String?,
    val usedDeepThinking: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val topicName: String = "General",
    val cloudId: String? = null
)

@Entity(tableName = "teacher_messages")
data class TeacherMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val subjectId: String,
    val senderRole: String, // "student" or "teacher"
    val text: String,
    val isUnread: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val period: String, // "Diari", "Setmanal", "Mensual"
    val title: String,
    val description: String,
    val rewardPoints: Int,
    val currentProgress: Int,
    val targetProgress: Int,
    val isClaimed: Boolean = false
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val code: String,
    val title: String,
    val description: String,
    val iconKey: String,
    val isUnlocked: Boolean
)

@Entity(tableName = "study_artifacts")
data class StudyArtifactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val cloudId: String,
    val subjectId: String,
    val topicName: String,
    val artifactType: String, // "FLASHCARDS", "OUTLINE", "CONCEPT_MAP"
    val title: String,
    val contentJson: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_subjects")
data class CustomSubjectEntity(
    @PrimaryKey val subjectId: String,
    val userEmail: String,
    val name: String,
    val shortName: String,
    val colorHex: String,
    val topicsCsv: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    val topicsList: List<String>
        get() = topicsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}
