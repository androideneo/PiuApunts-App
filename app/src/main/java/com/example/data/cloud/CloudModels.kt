package com.example.data.cloud

import androidx.annotation.Keep
import com.example.data.model.MascotCatalog
import com.example.data.model.QuizQuestion
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val displayName: String = "",
    val level: String = "4t d'ESO",
    val school: String = "Institut Salvador Vilaseca (Reus)",
    val municipality: String = "Reus",
    val comarca: String = "Baix Camp",
    val schoolLocation: String = "",
    val languageCode: String = "ca",
    val lastActiveDateKey: String = "",
    val selectedSubjectsCsv: String = "",
    val hiddenSubjectIdsCsv: String = "",
    val dailyStudyMinutes: Long = 15L,
    val completedStudyDatesCsv: String = "",
    val streakFreezers: Long = 0L,
    val unlockedMascotIdsCsv: String = "",
    val equippedMascotId: String = "",
    val purchasedColorHexesCsv: String = "#FFFFFF",
    val mascotBlendHex: String = "#FFFFFF",
    val points: Long = 0L,
    val streakDays: Long = 0L,
    val completedActivitiesToday: Long = 0L,
    val dailyGoalTarget: Long = 3L,
    val weeklyActivityCsv: String = "0,0,0,0,0,0,0",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudAiMessageDoc(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val conversationTitle: String = "",
    val subjectId: String = "math",
    val topicName: String = "General",
    val role: String = "user",
    val content: String = "",
    val sourceDocName: String = "",
    val usedDeepThinking: Boolean = false,
    val createdAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudNoteDoc(
    @DocumentId val id: String = "",
    val subjectId: String = "math",
    val topicName: String = "General",
    val fileName: String = "",
    val fileType: String = "TXT",
    val extractedText: String = "",
    val sizeBytes: Long = 0L,
    val isBookmarked: Boolean = false,
    val createdAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudStudyArtifactDoc(
    @DocumentId val id: String = "",
    val subjectId: String = "math",
    val topicName: String = "General",
    val artifactType: String = "FLASHCARDS",
    val title: String = "",
    val contentJson: String = "[]",
    val updatedAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCustomSubjectDoc(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val name: String = "",
    val shortName: String = "",
    val colorHex: String = "#55B8A7",
    val topicsCsv: String = "",
    val createdAtMs: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTaskDoc(
    @DocumentId val id: String = "",
    val subjectId: String = "math",
    val title: String = "",
    val description: String = "",
    val dueDateMillis: Long = 0L,
    val priority: String = "Mitjana",
    val status: String = "Pendent",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudCalendarEventDoc(
    @DocumentId val id: String = "",
    val subjectId: String = "math",
    val title: String = "",
    val description: String = "",
    val eventType: String = "Estudi",
    val dateMillis: Long = 0L,
    val timeLabel: String = "17:00",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudTeacherMessageDoc(
    @DocumentId val id: String = "",
    val subjectId: String = "math",
    val senderRole: String = "teacher",
    val text: String = "",
    val createdAtMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val initials: String = "PA",
    val level: String = "4t d'ESO",
    val school: String = "",
    val mascotId: String = MascotCatalog.DEFAULT_MASCOT_ID,
    val mascotBlendHex: String = "#FFFFFF",
    val points: Long = 0L,
    val streakDays: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EmailDirectoryDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val initials: String = "PA",
    val level: String = "4t d'ESO",
    val school: String = "",
    val mascotId: String = MascotCatalog.DEFAULT_MASCOT_ID,
    val mascotBlendHex: String = "#FFFFFF",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendRequestDoc(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val fromName: String = "",
    val toUid: String = "",
    val toName: String = "",
    val memberUids: List<String> = emptyList(),
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyChallengeDoc(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val subjectId: String = "mix",
    val topicTitle: String = "",
    val createdByUid: String = "",
    val questions: List<Map<String, Any?>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toQuizQuestions(): List<QuizQuestion> = questions.mapIndexedNotNull { idx, raw ->
        val questionText = raw["question"] as? String ?: return@mapIndexedNotNull null
        val optionsRaw = raw["options"] as? List<*> ?: return@mapIndexedNotNull null
        val options = optionsRaw.mapNotNull { it as? String }
        if (options.size < 2) return@mapIndexedNotNull null
        val correctIdx = ((raw["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, options.size - 1)
        QuizQuestion(
            id = (raw["id"] as? String)?.ifBlank { "d_${dateKey}_$idx" } ?: "d_${dateKey}_$idx",
            concept = (raw["concept"] as? String).orEmpty().ifBlank { topicTitle },
            question = questionText,
            options = options,
            correctIndex = correctIdx,
            explanation = (raw["explanation"] as? String).orEmpty()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class DailySubmissionDoc(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val userId: String = "",
    val displayName: String = "",
    val score: Long = 0L,
    val total: Long = 5L,
    val timeSec: Long = 0L,
    @ServerTimestamp val submittedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudChallengeDoc(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val opponentId: String = "",
    val opponentName: String = "",
    val memberUids: List<String> = emptyList(),
    val participantStates: Map<String, Map<String, Any?>> = emptyMap(),
    val subjectId: String = "math",
    val topicTitle: String = "",
    val challengeDateKey: String = "",
    val isOpenInvite: Boolean = false,
    val questions: List<Map<String, Any?>> = emptyList(),
    val status: String = "pending",
    val creatorCompleted: Long = 0L,
    val creatorCorrect: Long = 0L,
    val creatorTimeSec: Long = 0L,
    val creatorFinished: Boolean = false,
    val opponentCompleted: Long = 0L,
    val opponentCorrect: Long = 0L,
    val opponentTimeSec: Long = 0L,
    val opponentFinished: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toQuizQuestions(): List<QuizQuestion> = questions.mapIndexedNotNull { idx, raw ->
        val questionText = raw["question"] as? String ?: return@mapIndexedNotNull null
        val optionsRaw = raw["options"] as? List<*> ?: return@mapIndexedNotNull null
        val options = optionsRaw.mapNotNull { it as? String }
        if (options.size < 2) return@mapIndexedNotNull null
        val correctIdx = ((raw["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, options.size - 1)
        QuizQuestion(
            id = (raw["id"] as? String)?.ifBlank { "c_${id}_$idx" } ?: "c_${id}_$idx",
            concept = (raw["concept"] as? String).orEmpty().ifBlank { topicTitle },
            question = questionText,
            options = options,
            correctIndex = correctIdx,
            explanation = (raw["explanation"] as? String).orEmpty()
        )
    }

    fun realParticipantUids(): List<String> =
        memberUids.filter { it.isNotBlank() && it != "open" }.distinct()

    fun allParticipantsFinished(): Boolean {
        val participants = realParticipantUids()
        if (participants.size < 2) return false
        if (participantStates.isNotEmpty()) {
            return participants.all { uid ->
                val state = participantStates[uid]
                (state?.get("finished") as? Boolean) == true
            }
        }
        return creatorFinished && opponentFinished
    }
}

@Keep
@IgnoreExtraProperties
data class ChatRoomDoc(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageDoc(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageType: String = "text",
    val attachmentName: String = "",
    val attachmentMimeType: String = "",
    val attachmentSizeBytes: Long = 0L,
    val attachmentDataBase64: String = "",
    val challengeId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

fun QuizQuestion.toFirestoreMap(): Map<String, Any> = mapOf(
    "id" to id,
    "concept" to concept.take(80),
    "question" to question.take(400),
    "options" to options.take(4).map { it.take(200) },
    "correctIndex" to correctIndex,
    "explanation" to explanation.take(360)
)

fun computeInitials(displayName: String): String {
    val parts = displayName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val raw = when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
        parts.size == 1 -> parts[0].take(2)
        else -> "PA"
    }
    return raw.uppercase().take(4).ifBlank { "PA" }
}

fun buildChatId(uidA: String, uidB: String): String =
    listOf(uidA.trim(), uidB.trim()).sorted().joinToString("_")

fun buildFriendRequestId(uidA: String, uidB: String): String =
    listOf(uidA.trim(), uidB.trim()).sorted().joinToString("__")
