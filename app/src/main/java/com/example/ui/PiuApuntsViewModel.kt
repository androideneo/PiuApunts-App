package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiCalendarEventDraft
import com.example.ai.AiSourceDocument
import com.example.ai.PiuAiService
import com.example.data.AppSettings
import com.example.data.DocumentTextExtractor
import com.example.data.PasswordHasher
import com.example.data.PiuApuntsRepository
import com.example.data.SettingsDataStore
import com.example.data.cloud.CloudAiMessageDoc
import com.example.data.cloud.CloudEmailAuthException
import com.example.data.cloud.CloudSocialRepository
import com.example.data.cloud.CloudUserAccount
import com.example.data.cloud.RegistrationEmailService
import com.example.data.cloud.changeCloudPassword
import com.example.data.cloud.registerWithCloudEmail
import com.example.data.cloud.sendCloudPasswordReset
import com.example.data.cloud.signInOrProvisionSchoolAccount
import com.example.data.cloud.signInWithCloudEmail
import com.example.data.db.AchievementEntity
import com.example.data.db.AiMessageEntity
import com.example.data.db.CalendarEventEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.CustomSubjectEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.PiuApuntsDatabase
import com.example.data.db.QuizResultEntity
import com.example.data.db.StudyArtifactEntity
import com.example.data.db.TaskEntity
import com.example.data.db.TeacherMessageEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.AllowedAccounts
import com.example.data.model.CommercialDemoCatalog
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.data.model.MascotSpec
import com.example.data.model.OpenChallengeEvaluation
import com.example.data.model.OpenChallengePrompt
import com.example.data.model.QuizQuestion
import com.example.data.model.classifyNoteSubjectAndTopic
import com.example.notifications.PiuNotificationHelper
import com.example.ui.i18n.AppLanguage
import com.example.ui.theme.AccentOption
import com.example.ui.theme.MascotFrameOption
import com.example.ui.theme.ThemeMode
import com.example.widget.WidgetSyncHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String, val usedDeepThinking: Boolean) : AiUiState
    data class Success(val text: String, val usedDeepThinking: Boolean) : AiUiState
    data class Error(val message: String) : AiUiState
}

data class ActiveQuizSession(
    val subjectId: String,
    val topicTitle: String,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOption: Int? = null,
    val checked: Boolean = false,
    val answers: List<Boolean> = emptyList(),
    val isGeneratedByAi: Boolean = false
) {
    val isFinished: Boolean get() = currentIndex >= questions.size
    val score: Int get() = answers.count { it }
}

data class FocusCompletionSummary(
    val minutesCompleted: Int,
    val pointsAwarded: Int,
    val newStreakDays: Int
)

data class RegistrationDraft(
    val step: Int = 0,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val birthDate: String = "",
    val stage: String = "ESO",
    val level: String = "4t d'ESO",
    val school: String = "Institut Salvador Vilaseca (Reus)",
    val customSchool: String = "",
    val schoolType: String = "Públic",
    val community: String = "Catalunya",
    val province: String = "Tarragona",
    val comarca: String = "Baix Camp",
    val municipality: String = "Reus",
    val schoolLocation: String = "",
    val dailyStudyMinutes: Int = 15,
    val selectedSubjects: Set<String> = EducationCatalog.subjects.filter { !it.isOptative }.map { it.name }.toSet(),
    val verificationCodeSent: Boolean = false,
    val expectedVerificationCode: String = "",
    val enteredVerificationCode: String = "",
    val verificationInfoMessage: String = "",
    val usingFirebaseLinkVerification: Boolean = false
)

private fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun computeNextStreakWithShield(
    previousDateKey: String,
    currentStreak: Int,
    today: String,
    availableShields: Int
): Pair<Int, Boolean> {
    if (previousDateKey.isBlank()) return 1 to false
    if (previousDateKey == today) return currentStreak.coerceAtLeast(1) to false
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val prev = fmt.parse(previousDateKey) ?: return 1 to false
        val now = fmt.parse(today) ?: return 1 to false
        val diffDays = ((now.time - prev.time) / (1000L * 60L * 24 * 60)).toInt()
        when (diffDays) {
            1 -> (currentStreak.coerceAtLeast(0) + 1) to false
            0 -> currentStreak.coerceAtLeast(1) to false
            2 -> if (availableShields > 0) (currentStreak.coerceAtLeast(1) + 1) to true else 1 to false
            else -> 1 to false
        }
    } catch (_: Exception) {
        currentStreak.coerceAtLeast(1) to false
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PiuApuntsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = PiuApuntsDatabase.getInstance(application)
    private val settingsStore = SettingsDataStore(application)
    val repo = PiuApuntsRepository(db.dao(), settingsStore)

    val settings: StateFlow<AppSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _sessionEmail = MutableStateFlow<String?>(null)
    val sessionEmail: StateFlow<String?> = _sessionEmail.asStateFlow()

    private val _authInitialized = MutableStateFlow(false)
    val authInitialized: StateFlow<Boolean> = _authInitialized.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isEmailAuthLoading = MutableStateFlow(false)
    val isEmailAuthLoading: StateFlow<Boolean> = _isEmailAuthLoading.asStateFlow()

    @Volatile
    private var isAppInForeground: Boolean = true
    @Volatile
    private var isAiStudioVisible: Boolean = false
    private val _aiBusyConversations = MutableStateFlow<Set<String>>(emptySet())
    val aiBusyConversations: StateFlow<Set<String>> = _aiBusyConversations.asStateFlow()

    fun setUiVisibility(appInForeground: Boolean, aiStudioVisible: Boolean) {
        isAppInForeground = appInForeground
        isAiStudioVisible = aiStudioVisible
    }

    private val _needsFirstPasswordSetupEmail = MutableStateFlow<String?>(null)
    val needsFirstPasswordSetupEmail: StateFlow<String?> = _needsFirstPasswordSetupEmail.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _regDraft = MutableStateFlow(RegistrationDraft())
    val regDraft: StateFlow<RegistrationDraft> = _regDraft.asStateFlow()

    // Reactive user-scoped streams
    val userProfile: StateFlow<UserProfileEntity?> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(null) else repo.observeUser(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val notes: StateFlow<List<NoteDocumentEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeNotes(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeTasks(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<CalendarEventEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeEvents(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizResults: StateFlow<List<QuizResultEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeQuizResults(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val aiMessages: StateFlow<List<AiMessageEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeAiMessages(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teacherMessages: StateFlow<List<TeacherMessageEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeTeacherMessages(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val challenges: StateFlow<List<ChallengeEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeChallenges(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeAchievements(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studyArtifacts: StateFlow<List<StudyArtifactEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeStudyArtifacts(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customSubjects: StateFlow<List<CustomSubjectEntity>> = _sessionEmail
        .flatMapLatest { email -> if (email == null) flowOf(emptyList()) else repo.observeCustomSubjects(email) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Studio State
    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _activeConversationId = MutableStateFlow("conv_${UUID.randomUUID().toString().take(8)}")
    val activeConversationId: StateFlow<String> = _activeConversationId.asStateFlow()

    private val _aiSelectedSubjectId = MutableStateFlow("math")
    val aiSelectedSubjectId: StateFlow<String> = _aiSelectedSubjectId.asStateFlow()

    private val _aiSelectedTopic = MutableStateFlow("General")
    val aiSelectedTopic: StateFlow<String> = _aiSelectedTopic.asStateFlow()

    private val _aiSelectedNoteIds = MutableStateFlow<Set<Long>>(emptySet())
    val aiSelectedNoteIds: StateFlow<Set<Long>> = _aiSelectedNoteIds.asStateFlow()

    private val _deepThinkingEnabled = MutableStateFlow(false)
    val deepThinkingEnabled: StateFlow<Boolean> = _deepThinkingEnabled.asStateFlow()

    // Teacher typing indicator
    private val _typingTeacherSubjectIds = MutableStateFlow<Set<String>>(emptySet())
    val typingTeacherSubjectIds: StateFlow<Set<String>> = _typingTeacherSubjectIds.asStateFlow()

    // Active Quiz State
    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _isGeneratingAiQuiz = MutableStateFlow(false)
    val isGeneratingAiQuiz: StateFlow<Boolean> = _isGeneratingAiQuiz.asStateFlow()

    // Open Written / Problem Challenge ("Repte")
    private val _activeOpenChallenge = MutableStateFlow<OpenChallengePrompt?>(null)
    val activeOpenChallenge: StateFlow<OpenChallengePrompt?> = _activeOpenChallenge.asStateFlow()

    private val _isGeneratingOpenChallenge = MutableStateFlow(false)
    val isGeneratingOpenChallenge: StateFlow<Boolean> = _isGeneratingOpenChallenge.asStateFlow()

    private val _isEvaluatingOpenChallenge = MutableStateFlow(false)
    val isEvaluatingOpenChallenge: StateFlow<Boolean> = _isEvaluatingOpenChallenge.asStateFlow()

    private val _lastOpenChallengeResult = MutableStateFlow<OpenChallengeEvaluation?>(null)
    val lastOpenChallengeResult: StateFlow<OpenChallengeEvaluation?> = _lastOpenChallengeResult.asStateFlow()

    // Study Focus Timer & Notification Lock
    private val _isStudySessionActive = MutableStateFlow(false)
    val isStudySessionActive: StateFlow<Boolean> = _isStudySessionActive.asStateFlow()

    private val _focusTotalSeconds = MutableStateFlow(15 * 60)
    val focusTotalSeconds: StateFlow<Int> = _focusTotalSeconds.asStateFlow()

    private val _focusRemainingSeconds = MutableStateFlow(15 * 60)
    val focusRemainingSeconds: StateFlow<Int> = _focusRemainingSeconds.asStateFlow()

    private val _showFocusDndDialog = MutableStateFlow(false)
    val showFocusDndDialog: StateFlow<Boolean> = _showFocusDndDialog.asStateFlow()

    private val _focusCompletionSummary = MutableStateFlow<FocusCompletionSummary?>(null)
    val focusCompletionSummary: StateFlow<FocusCompletionSummary?> = _focusCompletionSummary.asStateFlow()

    private var focusTimerJob: Job? = null

    // AI Study Artifact Generation & Calendar Sidekick
    private val _isGeneratingArtifact = MutableStateFlow(false)
    val isGeneratingArtifact: StateFlow<Boolean> = _isGeneratingArtifact.asStateFlow()

    private val _isPlanningCalendarAi = MutableStateFlow(false)
    val isPlanningCalendarAi: StateFlow<Boolean> = _isPlanningCalendarAi.asStateFlow()

    // Cloud Sync Callbacks (wired from MainShell)
    private var cloudProgressSyncListener: ((points: Int, streakDays: Int, completedToday: Int, weeklyCsv: String, lastActiveDateKey: String) -> Unit)? = null
    private var cloudLanguageSyncListener: ((languageCode: String) -> Unit)? = null
    private var cloudStudyAndMascotSyncListener: ((
        mascotId: String,
        unlockedMascotIdsCsv: String,
        blendHex: String,
        purchasedColorHexesCsv: String,
        streakFreezers: Int,
        dailyStudyMinutes: Int,
        completedStudyDatesCsv: String,
        hiddenSubjectIdsCsv: String
    ) -> Unit)? = null
    private var cloudAiSaveListener: ((String, String, String, String, String, String, String, String?, Boolean, Long) -> Unit)? = null
    private var cloudAiDeleteListener: ((String) -> Unit)? = null
    private var cloudNoteSaveListener: ((NoteDocumentEntity) -> Unit)? = null
    private var cloudNoteDeleteListener: ((String) -> Unit)? = null
    private var cloudArtifactSaveListener: ((StudyArtifactEntity) -> Unit)? = null
    private var cloudArtifactDeleteListener: ((String) -> Unit)? = null
    private var cloudSubjectSaveListener: ((CustomSubjectEntity) -> Unit)? = null
    private var cloudSubjectDeleteListener: ((String) -> Unit)? = null
    private var cloudTaskSaveListener: ((TaskEntity) -> Unit)? = null
    private var cloudTaskDeleteListener: ((String) -> Unit)? = null
    private var cloudEventSaveListener: ((CalendarEventEntity) -> Unit)? = null
    private var cloudEventDeleteListener: ((String) -> Unit)? = null
    private var cloudTeacherSaveListener: ((String, String, String, String, Long) -> Unit)? = null

    init {
        viewModelScope.launch {
            repo.ensureSchoolAccountSeeded(AllowedAccounts.REINALDO_EMAIL)
            settingsStore.settingsFlow.collect { s ->
                if (!_authInitialized.value) {
                    if (s.rememberMe && !s.activeUserEmail.isNullOrBlank()) {
                        val user = repo.getUser(s.activeUserEmail)
                        if (user != null) {
                            _sessionEmail.value = user.email
                        }
                    }
                    _authInitialized.value = true
                }
            }
        }
        viewModelScope.launch {
            combine(userProfile, tasks, events) { u, t, e -> Triple(u, t, e) }
                .collect { (u, t, e) ->
                    runCatching {
                        WidgetSyncHelper.syncAndRefresh(getApplication(), u, t, e)
                    }.onFailure { err ->
                        Log.w("PiuApuntsVM", "Widget sync skipped", err)
                    }
                }
        }
    }

    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }
    fun clearAuthError() { _authError.value = null }
    fun dismissFirstPasswordSetup() { _needsFirstPasswordSetupEmail.value = null }
    fun dismissFocusCompletion() { _focusCompletionSummary.value = null }

    fun setCloudProgressSyncListener(listener: ((Int, Int, Int, String, String) -> Unit)?) {
        cloudProgressSyncListener = listener
    }

    fun setCloudLanguageSyncListener(listener: ((String) -> Unit)?) {
        cloudLanguageSyncListener = listener
    }

    fun setCloudStudyAndMascotSyncListener(
        listener: ((String, String, String, String, Int, Int, String, String) -> Unit)?
    ) {
        cloudStudyAndMascotSyncListener = listener
    }

    fun setCloudAiSyncListeners(
        onSave: ((String, String, String, String, String, String, String, String?, Boolean, Long) -> Unit)?,
        onDelete: ((String) -> Unit)?
    ) {
        cloudAiSaveListener = onSave
        cloudAiDeleteListener = onDelete
    }

    fun setCloudWorkspaceSyncListeners(
        onSaveNote: ((NoteDocumentEntity) -> Unit)?,
        onDeleteNote: ((String) -> Unit)?,
        onSaveArtifact: ((StudyArtifactEntity) -> Unit)?,
        onDeleteArtifact: ((String) -> Unit)?,
        onSaveSubject: ((CustomSubjectEntity) -> Unit)?,
        onDeleteSubject: ((String) -> Unit)?,
        onSaveTask: ((TaskEntity) -> Unit)?,
        onDeleteTask: ((String) -> Unit)?,
        onSaveEvent: ((CalendarEventEntity) -> Unit)?,
        onDeleteEvent: ((String) -> Unit)?,
        onSaveTeacherMsg: ((String, String, String, String, Long) -> Unit)?
    ) {
        cloudNoteSaveListener = onSaveNote
        cloudNoteDeleteListener = onDeleteNote
        cloudArtifactSaveListener = onSaveArtifact
        cloudArtifactDeleteListener = onDeleteArtifact
        cloudSubjectSaveListener = onSaveSubject
        cloudSubjectDeleteListener = onDeleteSubject
        cloudTaskSaveListener = onSaveTask
        cloudTaskDeleteListener = onDeleteTask
        cloudEventSaveListener = onSaveEvent
        cloudEventDeleteListener = onDeleteEvent
        cloudTeacherSaveListener = onSaveTeacherMsg
    }

    private fun triggerStudyAndMascotCloudSync(userOverride: UserProfileEntity? = null) {
        val u = userOverride ?: userProfile.value ?: return
        val s = settings.value
        val hex = MascotCatalog.argbToHex(s.mascotBlendColorArgb)
        cloudStudyAndMascotSyncListener?.invoke(
            s.selectedMascotId,
            s.unlockedMascotIdsCsv,
            hex,
            s.purchasedColorHexesCsv,
            s.streakShields,
            u.dailyStudyMinutes,
            u.completedStudyDatesCsv,
            u.hiddenSubjectIdsCsv
        )
    }

    fun hydrateCloudAiMessages(cloudMessages: List<CloudAiMessageDoc>) {
        val email = _sessionEmail.value ?: return
        if (cloudMessages.isEmpty()) return
        viewModelScope.launch {
            cloudMessages.forEach { doc ->
                val cid = doc.id.ifBlank { return@forEach }
                if (repo.getAiMessageByCloudId(email, cid) == null) {
                    repo.insertAiMessage(
                        AiMessageEntity(
                            userEmail = email,
                            conversationId = doc.conversationId.ifBlank { "conv_cloud" },
                            conversationTitle = doc.conversationTitle.ifBlank { "Conversa" },
                            role = if (doc.role == "assistant") "assistant" else "user",
                            content = doc.content,
                            subjectId = doc.subjectId.ifBlank { "math" },
                            topicName = doc.topicName.ifBlank { "General" },
                            sourceDocName = doc.sourceDocName.ifBlank { null },
                            usedDeepThinking = doc.usedDeepThinking,
                            createdAt = if (doc.createdAtMs > 0L) doc.createdAtMs else (doc.createdAt?.toDate()?.time ?: System.currentTimeMillis()),
                            cloudId = cid
                        )
                    )
                }
            }
        }
    }

    fun hydrateCloudWorkspace(bundle: CloudWorkspaceBundle) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch {
            bundle.customSubjects.forEach { cs ->
                if (cs.subjectId.isNotBlank() && repo.getCustomSubject(email, cs.subjectId) == null) {
                    repo.upsertCustomSubject(
                        CustomSubjectEntity(
                            subjectId = cs.subjectId,
                            userEmail = email,
                            name = cs.name,
                            shortName = cs.shortName,
                            colorHex = cs.colorHex,
                            topicsCsv = cs.topicsCsv,
                            createdAt = cs.createdAtMs.coerceAtLeast(1L)
                        )
                    )
                }
            }
            bundle.studyArtifacts.forEach { sa ->
                if (sa.id.isNotBlank() && repo.getStudyArtifactByCloudId(email, sa.id) == null) {
                    repo.upsertStudyArtifact(
                        StudyArtifactEntity(
                            userEmail = email,
                            cloudId = sa.id,
                            subjectId = sa.subjectId,
                            topicName = sa.topicName,
                            artifactType = sa.artifactType,
                            title = sa.title,
                            contentJson = sa.contentJson,
                            updatedAt = sa.updatedAtMs.coerceAtLeast(1L)
                        )
                    )
                }
            }
            val currentNotes = notes.value
            bundle.notes.forEach { cn ->
                val exists = currentNotes.any { it.fileName == cn.fileName && it.subjectId == cn.subjectId }
                if (!exists && cn.fileName.isNotBlank()) {
                    repo.insertNote(
                        NoteDocumentEntity(
                            userEmail = email,
                            subjectId = cn.subjectId,
                            topicName = cn.topicName.ifBlank { "General" },
                            fileName = cn.fileName,
                            fileType = cn.fileType.ifBlank { "TXT" },
                            localPath = null,
                            extractedText = cn.extractedText,
                            sizeBytes = cn.sizeBytes,
                            isAiReadable = cn.extractedText.isNotBlank(),
                            isSampleData = false,
                            isBookmarked = cn.isBookmarked,
                            createdAt = cn.createdAtMs.coerceAtLeast(1L)
                        )
                    )
                }
            }
            val currentTasks = tasks.value
            bundle.tasks.forEach { ct ->
                if (ct.title.isNotBlank() && currentTasks.none { it.title == ct.title && it.subjectId == ct.subjectId }) {
                    repo.insertTask(
                        TaskEntity(
                            userEmail = email,
                            subjectId = ct.subjectId,
                            title = ct.title,
                            description = ct.description,
                            dueDateMillis = ct.dueDateMillis,
                            priority = ct.priority,
                            status = ct.status
                        )
                    )
                }
            }
            val currentEvents = events.value
            bundle.calendarEvents.forEach { ce ->
                if (ce.title.isNotBlank() && currentEvents.none { it.title == ce.title && it.dateMillis == ce.dateMillis }) {
                    repo.insertEvent(
                        CalendarEventEntity(
                            userEmail = email,
                            subjectId = ce.subjectId,
                            title = ce.title,
                            description = ce.description,
                            type = ce.eventType,
                            dateMillis = ce.dateMillis,
                            timeLabel = ce.timeLabel
                        )
                    )
                }
            }
            val currentTeacherMsgs = teacherMessages.value
            bundle.teacherMessages.forEach { tm ->
                if (tm.text.isNotBlank() && currentTeacherMsgs.none { it.subjectId == tm.subjectId && it.text == tm.text && it.senderRole == tm.senderRole }) {
                    repo.insertTeacherMessage(
                        TeacherMessageEntity(
                            userEmail = email,
                            subjectId = tm.subjectId,
                            senderRole = tm.senderRole,
                            text = tm.text,
                            isUnread = false,
                            createdAt = tm.createdAtMs.coerceAtLeast(1L)
                        )
                    )
                }
            }
        }
    }

    fun ensureLocalSessionForCloudUser(account: CloudUserAccount) {
        val email = account.email.trim().lowercase()
        if (email.isBlank()) return
        viewModelScope.launch {
            val today = todayDateKey()
            val existing = repo.getUser(email)
            val resolvedPoints = if (existing != null) maxOf(existing.points, account.points.toInt()) else account.points.toInt()
            val resolvedStreak = if (existing != null) maxOf(existing.streakDays, account.streakDays.toInt()) else account.streakDays.toInt()
            val resolvedToday = if (account.lastActiveDateKey == today) {
                maxOf(existing?.completedActivitiesToday ?: 0, account.completedActivitiesToday.toInt())
            } else 0
            val resolvedWeekly = account.weeklyActivityCsv.ifBlank { existing?.weeklyActivityCsv ?: "0,0,0,0,0,0,0" }
            val mergedDates = ((existing?.completedStudyDates.orEmpty()) + account.completedStudyDatesCsv.split(",").filter { it.isNotBlank() })
                .distinct().sorted().joinToString(",")
            val resolvedStudyMin = account.dailyStudyMinutes.toInt().takeIf { it >= 5 } ?: existing?.dailyStudyMinutes ?: 15

            if (account.languageCode.isNotBlank() && account.languageCode != settings.value.languageCode) {
                settingsStore.updateLanguage(account.languageCode)
            }

            settingsStore.restoreFromCloudLook(
                equippedMascotId = account.equippedMascotId,
                unlockedMascotIdsCsv = account.unlockedMascotIdsCsv,
                mascotBlendHex = account.mascotBlendHex,
                purchasedColorHexesCsv = account.purchasedColorHexesCsv,
                streakFreezers = account.streakFreezers.toInt()
            )

            val entity = if (existing != null) {
                existing.copy(
                    firstName = account.firstName.ifBlank { existing.firstName },
                    lastName = account.lastName.ifBlank { existing.lastName },
                    level = account.level.ifBlank { existing.level },
                    school = account.school.ifBlank { existing.school },
                    municipality = account.municipality.ifBlank { existing.municipality },
                    comarca = account.comarca.ifBlank { existing.comarca },
                    schoolLocation = account.schoolLocation.ifBlank { existing.schoolLocation },
                    lastActiveDateKey = account.lastActiveDateKey.ifBlank { existing.lastActiveDateKey.ifBlank { today } },
                    selectedSubjectsCsv = account.selectedSubjectsCsv.ifBlank { existing.selectedSubjectsCsv },
                    points = resolvedPoints,
                    streakDays = resolvedStreak,
                    completedActivitiesToday = resolvedToday,
                    dailyGoalTarget = account.dailyGoalTarget.toInt().coerceAtLeast(1),
                    weeklyActivityCsv = resolvedWeekly,
                    dailyStudyMinutes = resolvedStudyMin,
                    completedStudyDatesCsv = mergedDates,
                    hiddenSubjectIdsCsv = account.hiddenSubjectIdsCsv.ifBlank { existing.hiddenSubjectIdsCsv }
                )
            } else {
                val preset = AllowedAccounts.presetFor(email)
                UserProfileEntity(
                    email = email,
                    firstName = account.firstName.ifBlank { preset?.firstName ?: "Estudiant" },
                    lastName = account.lastName.ifBlank { preset?.lastName.orEmpty() },
                    birthDate = "",
                    stage = if (account.level.contains("Batx", true)) "Batxillerat" else "ESO",
                    level = account.level.ifBlank { preset?.level ?: "4t d'ESO" },
                    school = account.school.ifBlank { preset?.school ?: "Institut Salvador Vilaseca (Reus)" },
                    schoolType = "Públic",
                    community = "Catalunya",
                    province = "Tarragona",
                    comarca = account.comarca.ifBlank { "Baix Camp" },
                    municipality = account.municipality.ifBlank { "Reus" },
                    schoolLocation = account.schoolLocation,
                    lastActiveDateKey = account.lastActiveDateKey,
                    selectedSubjectsCsv = account.selectedSubjectsCsv.ifBlank {
                        EducationCatalog.subjects.filter { !it.isOptative }.joinToString("|") { it.name }
                    },
                    passwordSalt = "",
                    passwordHash = "",
                    streakDays = resolvedStreak,
                    points = resolvedPoints,
                    completedActivitiesToday = resolvedToday,
                    dailyGoalTarget = account.dailyGoalTarget.toInt().coerceAtLeast(1),
                    weeklyActivityCsv = resolvedWeekly,
                    isPreseededSample = false,
                    dailyStudyMinutes = resolvedStudyMin,
                    completedStudyDatesCsv = mergedDates,
                    hiddenSubjectIdsCsv = account.hiddenSubjectIdsCsv
                )
            }
            repo.upsertUser(entity)
            if (AllowedAccounts.isAuthorized(email)) {
                repo.ensureSchoolAccountSeeded(email)
            } else {
                repo.seedNewRegisteredUser(email)
            }
            settingsStore.setActiveSession(email, true)
            _sessionEmail.value = email
        }
    }

    fun clearLocalSessionOnSignOut() {
        stopStudySessionInternal(restoreDnd = true)
        viewModelScope.launch {
            settingsStore.resetAccountCosmetics()
            settingsStore.setActiveSession(null, false)
            _sessionEmail.value = null
            _activeQuiz.value = null
            _activeOpenChallenge.value = null
            _aiState.value = AiUiState.Idle
        }
    }

    // AUTHENTICATION (@savi.cat institutional provisioning + Firebase Email/Password + Google)
    fun login(emailRaw: String, passwordRaw: String, rememberMe: Boolean) {
        val email = emailRaw.trim().lowercase()
        val password = passwordRaw
        _authError.value = null

        if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
            _authError.value = "Introdueix un correu electrònic vàlid."
            return
        }
        if (password.isBlank()) {
            _authError.value = "Introdueix la teva contrasenya de PiuApunts."
            return
        }

        viewModelScope.launch {
            _isEmailAuthLoading.value = true
            try {
                if (AllowedAccounts.isAuthorized(email)) {
                    val schoolRes = signInOrProvisionSchoolAccount(email, password)
                    if (schoolRes.isSuccess) {
                        repo.ensureSchoolAccountSeeded(email)
                        val existingProfile = repo.getUser(email)
                        val cloudRepo = CloudSocialRepository(getApplication())
                        val cloudAcc = cloudRepo.getMyAccount().getOrNull()
                        if (cloudAcc == null && existingProfile != null) {
                            cloudRepo.upsertUserAccountAndPublicProfile(
                                email = email,
                                firstName = existingProfile.firstName,
                                lastName = existingProfile.lastName,
                                level = existingProfile.level,
                                school = existingProfile.school,
                                municipality = existingProfile.municipality,
                                comarca = existingProfile.comarca,
                                schoolLocation = existingProfile.schoolLocation,
                                languageCode = settings.value.languageCode,
                                lastActiveDateKey = todayDateKey(),
                                selectedSubjectsCsv = existingProfile.selectedSubjectsCsv,
                                dailyStudyMinutes = existingProfile.dailyStudyMinutes,
                                points = 0,
                                streakDays = 0,
                                completedActivitiesToday = 0,
                                dailyGoalTarget = 3,
                                weeklyActivityCsv = "0,0,0,0,0,0,0",
                                isNewAccount = true
                            )
                        }
                        settingsStore.setActiveSession(email, rememberMe)
                        _sessionEmail.value = email
                        _toastMessage.value = "Sessió @savi.cat connectada al núvol!"
                        return@launch
                    } else {
                        val err = schoolRes.exceptionOrNull() as? CloudEmailAuthException
                        _authError.value = err?.userMessage ?: "Contrasenya incorrecta per al compte @savi.cat."
                        return@launch
                    }
                }

                val cloudRes = signInWithCloudEmail(email, password)
                if (cloudRes.isSuccess) {
                    settingsStore.setActiveSession(email, rememberMe)
                    _sessionEmail.value = email
                    _toastMessage.value = "Sessió iniciada al núvol!"
                    return@launch
                }

                val err = cloudRes.exceptionOrNull() as? CloudEmailAuthException
                val localUser = repo.getUser(email)
                if (localUser != null && localUser.passwordHash.isNotBlank() &&
                    PasswordHasher.verify(password, localUser.passwordSalt, localUser.passwordHash)
                ) {
                    settingsStore.setActiveSession(localUser.email, rememberMe)
                    _sessionEmail.value = localUser.email
                    _toastMessage.value = "Benvingut/da de nou, ${localUser.firstName}! (accés local)"
                    return@launch
                }

                val isGoogleEmail = email.endsWith("@gmail.com") || email.endsWith("@googlemail.com")
                _authError.value = when {
                    err?.errorCode == "ERROR_OPERATION_NOT_ALLOWED" -> err.userMessage
                    err?.errorCode == "NETWORK_ERROR" || err?.errorCode == "ERROR_TOO_MANY_REQUESTS" || err?.errorCode == "ERROR_USER_DISABLED" ->
                        err.userMessage
                    isGoogleEmail ->
                        "Correu o contrasenya de PiuApunts incorrectes. Si entres amb Google, prem «Continua amb Google»."
                    else ->
                        err?.userMessage ?: "Correu o contrasenya incorrectes. Prem «Registra't» per crear un compte."
                }
            } finally {
                _isEmailAuthLoading.value = false
            }
        }
    }

    fun sendPasswordReset(emailRaw: String) {
        val email = emailRaw.trim().lowercase()
        if (email.isBlank() || !email.contains("@") || !email.contains(".")) {
            _authError.value = "Introdueix un correu electrònic vàlid per recuperar la contrasenya."
            return
        }
        viewModelScope.launch {
            _isEmailAuthLoading.value = true
            try {
                val res = sendCloudPasswordReset(email)
                if (res.isSuccess) {
                    _authError.value = null
                    _toastMessage.value = "T'hem enviat un correu per restablir la contrasenya."
                } else {
                    val err = res.exceptionOrNull() as? CloudEmailAuthException
                    _authError.value = err?.userMessage ?: "No s'ha pogut enviar el correu de recuperació."
                }
            } finally {
                _isEmailAuthLoading.value = false
            }
        }
    }

    fun completeFirstTimePassword(email: String, newPassword: String, rememberMe: Boolean) {
        if (newPassword.length < 6) {
            _authError.value = "La contrasenya ha de tenir almenys 6 caràcters."
            return
        }
        viewModelScope.launch {
            val user = repo.getUser(email) ?: return@launch
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hash(newPassword, salt)
            repo.updateUser(user.copy(passwordSalt = salt, passwordHash = hash))
            _needsFirstPasswordSetupEmail.value = null
            _authError.value = null
            settingsStore.setActiveSession(user.email, rememberMe)
            _sessionEmail.value = user.email
            _toastMessage.value = "Contrasenya configurada!"
        }
    }

    fun updateRegistrationDraft(transform: (RegistrationDraft) -> RegistrationDraft) {
        _regDraft.value = transform(_regDraft.value)
        _authError.value = null
    }

    fun validateRegistrationStep(step: Int): Boolean {
        val d = _regDraft.value
        _authError.value = null
        return when (step) {
            0 -> {
                val email = d.email.trim().lowercase()
                when {
                    d.firstName.isBlank() || d.lastName.isBlank() -> {
                        _authError.value = "Introdueix el teu nom i cognoms."; false
                    }
                    !email.contains("@") || !email.contains(".") -> {
                        _authError.value = "Introdueix un correu electrònic vàlid."; false
                    }
                    d.password.length < 6 -> {
                        _authError.value = "La contrasenya ha de tenir almenys 6 caràcters."; false
                    }
                    d.password != d.confirmPassword -> {
                        _authError.value = "Les contrasenyes no coincideixen."; false
                    }
                    else -> true
                }
            }
            1 -> {
                val chosenSchool = d.customSchool.ifBlank { d.school }
                if (chosenSchool.isBlank()) {
                    _authError.value = "Selecciona o escriu el teu centre educatiu."; false
                } else true
            }
            2 -> true
            3 -> {
                if (d.selectedSubjects.isEmpty()) {
                    _authError.value = "Tria almenys una assignatura."; false
                } else true
            }
            4 -> {
                if (d.dailyStudyMinutes < 5) {
                    _authError.value = "Tria almenys 5 minuts d'estudi al dia."; false
                } else true
            }
            else -> true
        }
    }

    fun sendRegistrationVerificationCode() {
        val d = _regDraft.value
        val email = d.email.trim().lowercase()
        if (!email.contains("@") || !email.contains(".")) {
            _authError.value = "Introdueix un correu electrònic vàlid."
            return
        }
        viewModelScope.launch {
            _isEmailAuthLoading.value = true
            _authError.value = null
            try {
                val code = RegistrationEmailService.generateSixDigitCode()
                val fullName = "${d.firstName.trim()} ${d.lastName.trim()}".trim()
                if (RegistrationEmailService.hasCustomCodeMailer()) {
                    val res = RegistrationEmailService.sendVerificationCode(email, fullName, code)
                    if (res.isSuccess) {
                        val info = res.getOrThrow()
                        _regDraft.value = _regDraft.value.copy(
                            verificationCodeSent = true,
                            expectedVerificationCode = code,
                            verificationInfoMessage = info.deliveryInfoMessage,
                            usingFirebaseLinkVerification = false
                        )
                        _toastMessage.value = "Codi de verificació enviat des de PiuApunts!"
                    } else {
                        _authError.value = "No s'ha pogut enviar el correu de verificació."
                    }
                } else {
                    // Provision Firebase Auth account if not yet created and dispatch Firebase email verification link
                    if (Firebase.auth.currentUser == null || Firebase.auth.currentUser?.email?.equals(email, true) != true) {
                        val reg = registerWithCloudEmail(email, d.password)
                        if (reg.isFailure) {
                            val err = reg.exceptionOrNull() as? CloudEmailAuthException
                            _authError.value = err?.userMessage ?: "No s'ha pogut registrar aquest correu."
                            return@launch
                        }
                    }
                    RegistrationEmailService.sendFirebaseVerificationLink()
                    _regDraft.value = _regDraft.value.copy(
                        verificationCodeSent = true,
                        expectedVerificationCode = "",
                        verificationInfoMessage = "Hem enviat un correu de confirmació de PiuApunts a $email. Obre l'enllaç rebut i prem «Verificar i entrar».",
                        usingFirebaseLinkVerification = true
                    )
                    _toastMessage.value = "Correu de confirmació enviat a $email"
                }
            } finally {
                _isEmailAuthLoading.value = false
            }
        }
    }

    fun completeRegistration(onSuccess: () -> Unit) {
        val d = _regDraft.value
        val email = d.email.trim().lowercase()
        if (!email.contains("@") || !email.contains(".")) {
            _authError.value = "Introdueix un correu electrònic vàlid."
            return
        }
        viewModelScope.launch {
            _isEmailAuthLoading.value = true
            _authError.value = null
            try {
                if (d.verificationCodeSent && !d.usingFirebaseLinkVerification) {
                    if (d.enteredVerificationCode.trim() != d.expectedVerificationCode) {
                        _authError.value = "El codi de 6 dígits no coincideix. Revisa el teu correu."
                        return@launch
                    }
                    val cloudRes = registerWithCloudEmail(email, d.password)
                    if (cloudRes.isFailure) {
                        val err = cloudRes.exceptionOrNull() as? CloudEmailAuthException
                        _authError.value = err?.userMessage ?: "No s'ha pogut crear el compte al núvol."
                        return@launch
                    }
                } else {
                    val fbUser = Firebase.auth.currentUser
                    if (fbUser == null || !fbUser.email.equals(email, true)) {
                        val cloudRes = registerWithCloudEmail(email, d.password)
                        if (cloudRes.isFailure) {
                            val err = cloudRes.exceptionOrNull() as? CloudEmailAuthException
                            _authError.value = err?.userMessage ?: "No s'ha pogut crear el compte al núvol."
                            return@launch
                        }
                    } else if (d.usingFirebaseLinkVerification) {
                        runCatching { fbUser.reload().await() }
                        if (Firebase.auth.currentUser?.isEmailVerified != true) {
                            _authError.value = "Encara no s'ha confirmat l'enllaç al teu correu ($email). Obre el correu i torna a prémer el botó."
                            return@launch
                        }
                    }
                }

                val salt = PasswordHasher.generateSalt()
                val hash = PasswordHasher.hash(d.password, salt)
                val chosenSchool = d.customSchool.ifBlank { d.school }
                val subjectsCsv = d.selectedSubjects.joinToString("|")
                val safeMinutes = d.dailyStudyMinutes.coerceIn(5, 240)
                val entity = UserProfileEntity(
                    email = email,
                    firstName = d.firstName.trim(),
                    lastName = d.lastName.trim(),
                    birthDate = d.birthDate.trim(),
                    stage = d.stage,
                    level = d.level,
                    school = chosenSchool,
                    schoolType = d.schoolType,
                    community = d.community,
                    province = d.province,
                    comarca = d.comarca,
                    municipality = d.municipality,
                    schoolLocation = d.schoolLocation.trim(),
                    lastActiveDateKey = "",
                    selectedSubjectsCsv = subjectsCsv,
                    passwordSalt = salt,
                    passwordHash = hash,
                    streakDays = 0,
                    points = 0,
                    completedActivitiesToday = 0,
                    dailyGoalTarget = 3,
                    weeklyActivityCsv = "0,0,0,0,0,0,0",
                    isPreseededSample = false,
                    dailyStudyMinutes = safeMinutes,
                    completedStudyDatesCsv = "",
                    hiddenSubjectIdsCsv = ""
                )

                settingsStore.resetAccountCosmetics()
                repo.upsertUser(entity)
                repo.seedNewRegisteredUser(email)

                val cloudRepo = CloudSocialRepository(getApplication())
                cloudRepo.upsertUserAccountAndPublicProfile(
                    email = email,
                    firstName = entity.firstName,
                    lastName = entity.lastName,
                    level = entity.level,
                    school = entity.school,
                    municipality = entity.municipality,
                    comarca = entity.comarca,
                    schoolLocation = entity.schoolLocation,
                    languageCode = settings.value.languageCode,
                    lastActiveDateKey = "",
                    selectedSubjectsCsv = subjectsCsv,
                    dailyStudyMinutes = safeMinutes,
                    equippedMascotId = MascotCatalog.DEFAULT_MASCOT_ID,
                    purchasedColorHexesCsv = "#FFFFFF",
                    mascotBlendHex = "#FFFFFF",
                    points = 0,
                    streakDays = 0,
                    completedActivitiesToday = 0,
                    dailyGoalTarget = 3,
                    weeklyActivityCsv = "0,0,0,0,0,0,0",
                    isNewAccount = true
                )
                cloudRepo.ensureDefaultSaviPeersLinked(email, entity.fullName)

                settingsStore.setActiveSession(email, true)
                _sessionEmail.value = email
                _regDraft.value = RegistrationDraft()
                _toastMessage.value = "Compte creat! Comences amb 0 punts i objectiu de $safeMinutes min/dia."
                onSuccess()
            } finally {
                _isEmailAuthLoading.value = false
            }
        }
    }

    fun logout() {
        stopStudySessionInternal(restoreDnd = true)
        viewModelScope.launch {
            settingsStore.resetAccountCosmetics()
            settingsStore.setActiveSession(null, false)
            _sessionEmail.value = null
            _activeQuiz.value = null
            _activeOpenChallenge.value = null
            _aiState.value = AiUiState.Idle
        }
    }

    // PROFILE, STUDY GOAL & SETTINGS
    fun updateProfile(
        firstName: String,
        lastName: String,
        level: String,
        school: String,
        municipality: String,
        comarca: String,
        schoolLocation: String,
        subjects: Set<String>
    ) {
        val current = userProfile.value ?: return
        viewModelScope.launch {
            repo.updateUser(
                current.copy(
                    firstName = firstName.trim().ifBlank { current.firstName },
                    lastName = lastName.trim().ifBlank { current.lastName },
                    level = level,
                    school = school.trim().ifBlank { current.school },
                    municipality = municipality,
                    comarca = comarca,
                    schoolLocation = schoolLocation.trim(),
                    selectedSubjectsCsv = subjects.joinToString("|").ifBlank { current.selectedSubjectsCsv }
                )
            )
            _toastMessage.value = "Perfil actualitzat!"
        }
    }

    fun updateDailyStudyMinutes(minutes: Int) {
        val current = userProfile.value ?: return
        val safeMin = minutes.coerceIn(5, 240)
        viewModelScope.launch {
            val updated = current.copy(dailyStudyMinutes = safeMin)
            repo.updateUser(updated)
            triggerStudyAndMascotCloudSync(updated)
            _toastMessage.value = "Objectiu diari d'estudi: $safeMin min/dia"
        }
    }

    fun toggleSubjectVisibility(subjectId: String) {
        val current = userProfile.value ?: return
        viewModelScope.launch {
            val hidden = current.hiddenSubjectIds.toMutableSet()
            val added = if (subjectId in hidden) {
                hidden.remove(subjectId)
                false
            } else {
                hidden.add(subjectId)
                true
            }
            val updated = current.copy(hiddenSubjectIdsCsv = hidden.joinToString(","))
            repo.updateUser(updated)
            triggerStudyAndMascotCloudSync(updated)
            _toastMessage.value = if (added) "Assignatura ocultada del teu curs." else "Assignatura activada de nou."
        }
    }

    fun createCustomSubject(name: String, shortName: String, colorHex: String, initialTopics: List<String>) {
        val email = _sessionEmail.value ?: return
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val topicsCsv = initialTopics.map { it.trim() }.filter { it.isNotBlank() }.ifEmpty { listOf("Tema 1") }.joinToString("|")
        val entity = CustomSubjectEntity(
            subjectId = id,
            userEmail = email,
            name = cleanName,
            shortName = shortName.trim().ifBlank { cleanName.take(12) },
            colorHex = colorHex.ifBlank { "#55B8A7" },
            topicsCsv = topicsCsv,
            createdAt = now
        )
        viewModelScope.launch {
            repo.upsertCustomSubject(entity)
            cloudSubjectSaveListener?.invoke(entity)
            _toastMessage.value = "Assignatura «$cleanName» creada al núvol!"
        }
    }

    fun addTopicToCustomSubject(subjectId: String, topicTitle: String) {
        val email = _sessionEmail.value ?: return
        val cleanTopic = topicTitle.trim()
        if (cleanTopic.isBlank()) return
        viewModelScope.launch {
            val existing = repo.getCustomSubject(email, subjectId) ?: return@launch
            val updatedTopics = (existing.topicsList + cleanTopic).distinct().joinToString("|")
            val updated = existing.copy(topicsCsv = updatedTopics)
            repo.upsertCustomSubject(updated)
            cloudSubjectSaveListener?.invoke(updated)
            _toastMessage.value = "Tema «$cleanTopic» afegit!"
        }
    }

    fun deleteCustomSubject(subjectId: String) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch {
            repo.deleteCustomSubject(email, subjectId)
            cloudSubjectDeleteListener?.invoke(subjectId)
            _toastMessage.value = "Assignatura eliminada."
        }
    }

    fun changePassword(currentPass: String, newPass: String, onDone: (Boolean, String) -> Unit) {
        val user = userProfile.value ?: return
        if (newPass.length < 6) {
            onDone(false, "La nova contrasenya ha de tenir almenys 6 caràcters.")
            return
        }
        viewModelScope.launch {
            val fbUser = Firebase.auth.currentUser
            if (fbUser != null) {
                val res = changeCloudPassword(currentPass, newPass)
                if (res.isSuccess) {
                    val salt = PasswordHasher.generateSalt()
                    val hash = PasswordHasher.hash(newPass, salt)
                    repo.updateUser(user.copy(passwordSalt = salt, passwordHash = hash))
                    val msg = res.getOrNull() ?: "Contrasenya actualitzada correctament!"
                    _toastMessage.value = msg
                    onDone(true, msg)
                } else {
                    val err = res.exceptionOrNull() as? CloudEmailAuthException
                    onDone(false, err?.userMessage ?: "No s'ha pogut actualitzar la contrasenya.")
                }
            } else {
                if (!PasswordHasher.verify(currentPass, user.passwordSalt, user.passwordHash)) {
                    onDone(false, "La contrasenya actual no és correcta.")
                    return@launch
                }
                val salt = PasswordHasher.generateSalt()
                val hash = PasswordHasher.hash(newPass, salt)
                repo.updateUser(user.copy(passwordSalt = salt, passwordHash = hash))
                _toastMessage.value = "Contrasenya canviada correctament."
                onDone(true, "Contrasenya canviada correctament.")
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsStore.updateTheme(mode) }
    fun setAccentOption(option: AccentOption) = viewModelScope.launch { settingsStore.updateAccent(option) }
    fun setMascotFrame(option: MascotFrameOption) = viewModelScope.launch { settingsStore.updateMascotFrame(option) }
    fun setTextScale(scale: Float) = viewModelScope.launch { settingsStore.updateTextScale(scale) }
    fun setReducedAnimations(enabled: Boolean) = viewModelScope.launch { settingsStore.updateReducedAnimations(enabled) }
    fun setHighContrast(enabled: Boolean) = viewModelScope.launch { settingsStore.updateHighContrast(enabled) }
    fun setNotification(key: String, enabled: Boolean) = viewModelScope.launch { settingsStore.updateNotification(key, enabled) }

    fun setLanguage(languageCode: String) = viewModelScope.launch {
        settingsStore.updateLanguage(languageCode)
        cloudLanguageSyncListener?.invoke(languageCode)
    }

    fun selectMascot(mascotId: String) = viewModelScope.launch {
        val cleanId = MascotCatalog.normalizeId(mascotId)
        settingsStore.updateSelectedMascot(cleanId)
        triggerStudyAndMascotCloudSync()
        _toastMessage.value = if (cleanId.isBlank()) {
            "Sense mascota equipada."
        } else {
            "${MascotCatalog.byId(cleanId).name} ara és la teva mascota activa!"
        }
    }

    fun unlockMascot(spec: MascotSpec) = viewModelScope.launch {
        val u = userProfile.value ?: return@launch
        val unlocked = MascotCatalog.parseUnlockedIds(settings.value.unlockedMascotIdsCsv)
        if (spec.id in unlocked) {
            selectMascot(spec.id)
            return@launch
        }
        if (u.points < spec.costPoints) {
            _toastMessage.value = "Necessites ${spec.costPoints} punts per desbloquejar ${spec.name}."
            return@launch
        }
        val nextPoints = (u.points - spec.costPoints).coerceAtLeast(0)
        val updatedUser = u.copy(points = nextPoints)
        repo.updateUser(updatedUser)
        settingsStore.addUnlockedMascot(spec.id)
        settingsStore.updateSelectedMascot(spec.id)
        cloudProgressSyncListener?.invoke(nextPoints, u.streakDays, u.completedActivitiesToday, u.weeklyActivityCsv, u.lastActiveDateKey)
        triggerStudyAndMascotCloudSync(updatedUser)
        _toastMessage.value = "Has desbloquejat ${spec.name}! (-${spec.costPoints} punts)"
    }

    fun selectOrBuyPaletteColor(argb: Long) = viewModelScope.launch {
        val hex = MascotCatalog.argbToHex(argb)
        val purchased = MascotCatalog.parsePurchasedColors(settings.value.purchasedColorHexesCsv)
        if (hex in purchased) {
            settingsStore.updateMascotBlendColor(argb)
            triggerStudyAndMascotCloudSync()
            return@launch
        }
        val u = userProfile.value ?: return@launch
        val cost = MascotCatalog.COLOR_UNLOCK_COST
        if (u.points < cost) {
            _toastMessage.value = "Cada color nou costa $cost punts."
            return@launch
        }
        val nextPoints = (u.points - cost).coerceAtLeast(0)
        val updatedUser = u.copy(points = nextPoints)
        repo.updateUser(updatedUser)
        settingsStore.addPurchasedColorHex(hex)
        settingsStore.updateMascotBlendColor(argb)
        cloudProgressSyncListener?.invoke(nextPoints, u.streakDays, u.completedActivitiesToday, u.weeklyActivityCsv, u.lastActiveDateKey)
        triggerStudyAndMascotCloudSync(updatedUser)
        _toastMessage.value = "Color $hex afegit a la teva paleta! (-$cost punts)"
    }

    fun buyStreakShield() = viewModelScope.launch {
        val u = userProfile.value ?: return@launch
        val cost = MascotCatalog.STREAK_SHIELD_COST
        if (u.points < cost) {
            _toastMessage.value = "Necessites $cost punts per comprar un congelador de ratxa."
            return@launch
        }
        val currentShields = settings.value.streakShields
        if (currentShields >= 10) {
            _toastMessage.value = "Ja tens el màxim de congeladors de ratxa (10)."
            return@launch
        }
        val nextPoints = (u.points - cost).coerceAtLeast(0)
        val updatedUser = u.copy(points = nextPoints)
        repo.updateUser(updatedUser)
        settingsStore.updateStreakShields(currentShields + 1)
        cloudProgressSyncListener?.invoke(nextPoints, u.streakDays, u.completedActivitiesToday, u.weeklyActivityCsv, u.lastActiveDateKey)
        triggerStudyAndMascotCloudSync(updatedUser)
        _toastMessage.value = "Congelador de ratxa comprat! Ara en tens ${currentShields + 1}."
    }

    fun selectSubscriptionPlan(planId: String) = viewModelScope.launch {
        settingsStore.updateSelectedPlan(planId)
        val plan = CommercialDemoCatalog.planById(planId)
        _toastMessage.value = "Pla simulat activat: ${plan.name} (sense cobrament real)."
    }

    fun setShowSponsorBanner(enabled: Boolean) = viewModelScope.launch {
        settingsStore.updateShowSponsorBanner(enabled)
    }

    // ---- STRICT POINT RULES (clamped >= 0) ----
    private suspend fun applyStrictPointsDelta(delta: Int, markStudyDayCompleted: Boolean = false) {
        val u = userProfile.value ?: return
        val today = todayDateKey()
        val nextPoints = (u.points + delta).coerceAtLeast(0)
        var nextStreak = u.streakDays
        var nextCompletedDatesCsv = u.completedStudyDatesCsv
        var nextLastActive = u.lastActiveDateKey
        val weekly = u.weeklyActivity.toMutableList()

        if (markStudyDayCompleted) {
            val shields = settings.value.streakShields
            val alreadyCompletedToday = today in u.completedStudyDates
            if (!alreadyCompletedToday) {
                val (computedStreak, usedShield) = computeNextStreakWithShield(u.lastActiveDateKey, u.streakDays, today, shields)
                if (usedShield) {
                    settingsStore.updateStreakShields((shields - 1).coerceAtLeast(0))
                }
                nextStreak = computedStreak
                nextCompletedDatesCsv = (u.completedStudyDates + today).sorted().joinToString(",")
                nextLastActive = today
            }
            if (weekly.isNotEmpty()) weekly[weekly.lastIndex] = weekly.last() + 1
        }

        val prevToday = if (u.lastActiveDateKey == today) u.completedActivitiesToday else 0
        val nextToday = if (markStudyDayCompleted || delta > 0) prevToday + 1 else prevToday
        val nextWeeklyCsv = weekly.joinToString(",")
        val updated = u.copy(
            points = nextPoints,
            streakDays = nextStreak,
            completedActivitiesToday = nextToday,
            weeklyActivityCsv = nextWeeklyCsv,
            lastActiveDateKey = if (nextLastActive.isBlank() && delta != 0) today else nextLastActive,
            completedStudyDatesCsv = nextCompletedDatesCsv
        )
        repo.updateUser(updated)
        cloudProgressSyncListener?.invoke(nextPoints, nextStreak, nextToday, nextWeeklyCsv, updated.lastActiveDateKey)
        if (markStudyDayCompleted) {
            triggerStudyAndMascotCloudSync(updated)
        }
    }

    fun applyExternalCloudPointsDelta(delta: Int) {
        viewModelScope.launch {
            applyStrictPointsDelta(delta, markStudyDayCompleted = false)
        }
    }

    // ---- STUDY FOCUS SESSION & STREAK FIRE CALENDAR ----
    fun requestStartStudySession() {
        if (_isStudySessionActive.value) return
        _showFocusDndDialog.value = true
    }

    fun dismissFocusDndDialog() {
        _showFocusDndDialog.value = false
    }

    fun confirmStartStudySession(enableExternalDnd: Boolean) {
        _showFocusDndDialog.value = false
        val minutes = (userProfile.value?.dailyStudyMinutes ?: 15).coerceIn(5, 240)
        val totalSec = minutes * 60
        if (enableExternalDnd) {
            PiuNotificationHelper.setFocusDndEnabled(getApplication(), true)
        }
        _focusTotalSeconds.value = totalSec
        _focusRemainingSeconds.value = totalSec
        _isStudySessionActive.value = true
        focusTimerJob?.cancel()
        focusTimerJob = viewModelScope.launch {
            while (_focusRemainingSeconds.value > 0 && _isStudySessionActive.value) {
                delay(1000L)
                _focusRemainingSeconds.value = (_focusRemainingSeconds.value - 1).coerceAtLeast(0)
            }
            if (_isStudySessionActive.value && _focusRemainingSeconds.value == 0) {
                completeStudySession(minutes)
            }
        }
    }

    fun stopStudySessionEarly() {
        stopStudySessionInternal(restoreDnd = true)
        _toastMessage.value = "Sessió d'estudi aturada."
    }

    private fun stopStudySessionInternal(restoreDnd: Boolean) {
        focusTimerJob?.cancel()
        focusTimerJob = null
        _isStudySessionActive.value = false
        if (restoreDnd) {
            PiuNotificationHelper.setFocusDndEnabled(getApplication(), false)
        }
    }

    private suspend fun completeStudySession(minutesCompleted: Int) {
        stopStudySessionInternal(restoreDnd = true)
        val reward = MascotCatalog.DAILY_STUDY_STREAK_REWARD
        applyStrictPointsDelta(reward, markStudyDayCompleted = true)
        val newStreak = userProfile.value?.streakDays ?: 1
        _focusCompletionSummary.value = FocusCompletionSummary(
            minutesCompleted = minutesCompleted,
            pointsAwarded = reward,
            newStreakDays = newStreak
        )
        PiuNotificationHelper.showStudySessionCompletedNotification(getApplication(), minutesCompleted, newStreak)
    }

    // ---- AI OPEN CHALLENGE ("Reptes" = problem / written, NO test) ----
    fun generateOpenChallenge(subjectId: String, topicName: String, selectedNotes: List<NoteDocumentEntity>) {
        if (_isGeneratingOpenChallenge.value) return
        val subjName = subjectDisplayName(subjectId)
        val lang = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
        viewModelScope.launch {
            _isGeneratingOpenChallenge.value = true
            _lastOpenChallengeResult.value = null
            try {
                val sources = buildAiSources(selectedNotes.filter { it.isAiReadable })
                val prompt = PiuAiService.generateOpenChallenge(
                    subjectId = subjectId,
                    subjectName = subjName,
                    topicName = topicName.ifBlank { subjName },
                    sources = sources,
                    languageName = lang
                )
                _activeOpenChallenge.value = prompt
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = "No s'ha pogut generar el repte: ${e.localizedMessage ?: "revisa la connexió"}"
            } finally {
                _isGeneratingOpenChallenge.value = false
            }
        }
    }

    fun submitOpenChallengeAnswer(answerText: String) {
        val current = _activeOpenChallenge.value ?: return
        if (answerText.trim().length < 5) {
            _toastMessage.value = "Escriu una resposta una mica més completa abans d'enviar."
            return
        }
        val subjName = subjectDisplayName(current.subjectId)
        val lang = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
        viewModelScope.launch {
            _isEvaluatingOpenChallenge.value = true
            try {
                val eval = PiuAiService.evaluateOpenChallenge(
                    promptText = current.prompt,
                    studentAnswer = answerText.trim(),
                    rubricHint = current.rubricHint,
                    subjectName = subjName,
                    languageName = lang
                )
                _lastOpenChallengeResult.value = eval
                applyStrictPointsDelta(eval.pointsDelta, markStudyDayCompleted = false)
                val deltaTxt = if (eval.pointsDelta >= 0) "+${eval.pointsDelta}" else "${eval.pointsDelta}"
                _toastMessage.value = "Repte avaluat: ${eval.gradeOutOf10}/10 ($deltaTxt punts)"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = "Error avaluant el repte: ${e.localizedMessage ?: "torna-ho a provar"}"
            } finally {
                _isEvaluatingOpenChallenge.value = false
            }
        }
    }

    fun dismissOpenChallenge() {
        _activeOpenChallenge.value = null
        _lastOpenChallengeResult.value = null
    }

    fun subjectDisplayName(subjectId: String): String {
        EducationCatalog.subjectById(subjectId)?.let { return it.name }
        customSubjects.value.firstOrNull { it.subjectId == subjectId }?.let { return it.name }
        return subjectId
    }

    // NOTES & DOCUMENTS (+10 pts per uploaded file saved to cloud)
    fun importNoteFromUri(uri: Uri, subjectId: String, topicName: String, selectForAi: Boolean = false) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch {
            try {
                val imported = DocumentTextExtractor.importDocument(getApplication(), uri)
                val autoCat = if (selectForAi) {
                    classifyNoteSubjectAndTopic(
                        fileName = imported.fileName,
                        extractedText = imported.extractedText,
                        fallbackSubjectId = subjectId,
                        fallbackTopic = topicName
                    )
                } else {
                    com.example.data.model.AutoCategoryResult(subjectId, topicName.ifBlank { "General" }, false)
                }
                val now = System.currentTimeMillis()
                val noteEntity = NoteDocumentEntity(
                    userEmail = email,
                    subjectId = autoCat.subjectId,
                    topicName = autoCat.topicName,
                    fileName = imported.fileName,
                    fileType = imported.fileType,
                    localPath = imported.localPath,
                    extractedText = imported.extractedText,
                    sizeBytes = imported.sizeBytes,
                    isAiReadable = imported.isAiReadable,
                    isSampleData = false,
                    createdAt = now
                )
                val newId = repo.insertNote(noteEntity)
                cloudNoteSaveListener?.invoke(noteEntity.copy(id = newId))
                if (selectForAi && newId > 0L) {
                    val updated = (_aiSelectedNoteIds.value + newId).toList().takeLast(3).toSet()
                    _aiSelectedNoteIds.value = updated
                    _aiSelectedSubjectId.value = autoCat.subjectId
                    _aiSelectedTopic.value = autoCat.topicName
                }
                applyStrictPointsDelta(MascotCatalog.NOTE_UPLOAD_REWARD, markStudyDayCompleted = false)
                val subjName = subjectDisplayName(autoCat.subjectId)
                _toastMessage.value = if (autoCat.wasAutoDetected) {
                    "«${imported.fileName}» organitzat a $subjName · ${autoCat.topicName}! (+10 pts)"
                } else {
                    "Fitxer «${imported.fileName}» pujat al núvol! (+10 pts)"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PiuApuntsVM", "Failed to import document", e)
                _toastMessage.value = "No s'ha pogut importar el fitxer."
            }
        }
    }

    fun addTextNote(subjectId: String, topicName: String, title: String, content: String) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val noteEntity = NoteDocumentEntity(
                userEmail = email,
                subjectId = subjectId,
                topicName = topicName.ifBlank { "General" },
                fileName = title.ifBlank { "Apunts.txt" },
                fileType = "TXT",
                localPath = null,
                extractedText = content,
                sizeBytes = content.toByteArray().size.toLong(),
                isAiReadable = content.isNotBlank(),
                isSampleData = false,
                createdAt = now
            )
            val newId = repo.insertNote(noteEntity)
            cloudNoteSaveListener?.invoke(noteEntity.copy(id = newId))
            _toastMessage.value = "Nota desada al núvol."
        }
    }

    fun renameNote(note: NoteDocumentEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            val updated = note.copy(fileName = newName.trim())
            repo.updateNote(updated)
            cloudNoteSaveListener?.invoke(updated)
            _toastMessage.value = "Nom del document actualitzat."
        }
    }

    fun toggleBookmarkNote(note: NoteDocumentEntity) {
        viewModelScope.launch {
            val updated = note.copy(isBookmarked = !note.isBookmarked)
            repo.updateNote(updated)
            cloudNoteSaveListener?.invoke(updated)
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            val existing = notes.value.firstOrNull { it.id == id }
            repo.deleteNote(id)
            if (existing != null) {
                cloudNoteDeleteListener?.invoke("note_${existing.createdAt}")
            }
            _aiSelectedNoteIds.value = _aiSelectedNoteIds.value - id
            _toastMessage.value = "Document eliminat."
        }
    }

    // STUDY ARTIFACTS (Flashcards, Outlines & Concept Maps)
    fun saveStudyArtifact(
        existingId: Long = 0L,
        existingCloudId: String? = null,
        subjectId: String,
        topicName: String,
        artifactType: String,
        title: String,
        contentJson: String
    ) {
        val email = _sessionEmail.value ?: return
        val now = System.currentTimeMillis()
        val cid = existingCloudId?.ifBlank { null } ?: "${artifactType.lowercase()}_${UUID.randomUUID().toString().take(8)}"
        val entity = StudyArtifactEntity(
            id = existingId,
            userEmail = email,
            cloudId = cid,
            subjectId = subjectId,
            topicName = topicName.ifBlank { "General" },
            artifactType = artifactType,
            title = title.ifBlank { "Recurs d'estudi" },
            contentJson = contentJson,
            updatedAt = now
        )
        viewModelScope.launch {
            repo.upsertStudyArtifact(entity)
            cloudArtifactSaveListener?.invoke(entity)
            _toastMessage.value = "Desat al núvol!"
        }
    }

    fun deleteStudyArtifact(artifact: StudyArtifactEntity) {
        viewModelScope.launch {
            repo.deleteStudyArtifact(artifact.id)
            cloudArtifactDeleteListener?.invoke(artifact.cloudId)
            _toastMessage.value = "Eliminat."
        }
    }

    fun generateAiStudyArtifact(
        subjectId: String,
        topicName: String,
        artifactType: String,
        selectedNotes: List<NoteDocumentEntity>,
        onGenerated: (StudyArtifactEntity) -> Unit
    ) {
        val email = _sessionEmail.value ?: return
        if (_isGeneratingArtifact.value) return
        val subjName = subjectDisplayName(subjectId)
        val lang = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
        viewModelScope.launch {
            _isGeneratingArtifact.value = true
            try {
                val sources = buildAiSources(selectedNotes.filter { it.isAiReadable })
                val topicLabel = topicName.ifBlank { subjName }
                val json = when (artifactType) {
                    "FLASHCARDS" -> {
                        val cards = PiuAiService.generateFlashcards(subjName, topicLabel, sources, lang)
                        val arr = JSONArray()
                        cards.forEach { c ->
                            arr.put(JSONObject().apply {
                                put("id", c.id)
                                put("front", c.front)
                                put("back", c.back)
                            })
                        }
                        arr.toString()
                    }
                    "OUTLINE" -> {
                        val items = PiuAiService.generateOutline(subjName, topicLabel, sources, lang)
                        val arr = JSONArray()
                        items.forEach { it ->
                            arr.put(JSONObject().apply {
                                put("id", it.id)
                                put("level", it.level)
                                put("title", it.title)
                                put("detail", it.detail)
                            })
                        }
                        arr.toString()
                    }
                    else -> {
                        val map = PiuAiService.generateConceptMap(subjName, topicLabel, sources, lang)
                        val obj = JSONObject().apply {
                            put("nodes", JSONArray().apply {
                                map.nodes.forEach { n ->
                                    put(JSONObject().apply {
                                        put("id", n.id)
                                        put("label", n.label)
                                        put("x", n.xFraction.toDouble())
                                        put("y", n.yFraction.toDouble())
                                    })
                                }
                            })
                            put("edges", JSONArray().apply {
                                map.edges.forEach { e ->
                                    put(JSONObject().apply {
                                        put("id", e.id)
                                        put("fromId", e.fromId)
                                        put("toId", e.toId)
                                        put("label", e.label)
                                    })
                                }
                            })
                        }
                        obj.toString()
                    }
                }
                val now = System.currentTimeMillis()
                val cid = "${artifactType.lowercase()}_${UUID.randomUUID().toString().take(8)}"
                val labelType = when (artifactType) {
                    "FLASHCARDS" -> "Flashcards"
                    "OUTLINE" -> "Esquema"
                    else -> "Mapa conceptual"
                }
                val entity = StudyArtifactEntity(
                    userEmail = email,
                    cloudId = cid,
                    subjectId = subjectId,
                    topicName = topicLabel,
                    artifactType = artifactType,
                    title = "$labelType · $topicLabel",
                    contentJson = json,
                    updatedAt = now
                )
                val newId = repo.upsertStudyArtifact(entity)
                val saved = entity.copy(id = newId)
                cloudArtifactSaveListener?.invoke(saved)
                _toastMessage.value = "$labelType generat amb IA!"
                onGenerated(saved)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = "Error generant recurs: ${e.localizedMessage ?: "revisa la connexió"}"
            } finally {
                _isGeneratingArtifact.value = false
            }
        }
    }

    // TASKS (No arbitrary points for toggling tasks)
    fun addTask(subjectId: String, title: String, description: String, dueDateMillis: Long, priority: String) {
        val email = _sessionEmail.value ?: return
        val now = System.currentTimeMillis()
        val task = TaskEntity(
            userEmail = email,
            subjectId = subjectId,
            title = title.trim(),
            description = description.trim(),
            dueDateMillis = dueDateMillis,
            priority = priority,
            status = "Pendent",
            createdAt = now
        )
        viewModelScope.launch {
            val id = repo.insertTask(task)
            cloudTaskSaveListener?.invoke(task.copy(id = id))
            _toastMessage.value = "Tasca afegida."
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repo.updateTask(task)
            cloudTaskSaveListener?.invoke(task)
            _toastMessage.value = "Tasca actualitzada."
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        val newStatus = if (task.status == "Completada") "Pendent" else "Completada"
        viewModelScope.launch {
            val updated = task.copy(status = newStatus)
            repo.updateTask(updated)
            cloudTaskSaveListener?.invoke(updated)
            if (newStatus == "Completada") {
                _toastMessage.value = "Tasca marcada com a completada."
            }
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            val existing = tasks.value.firstOrNull { it.id == id }
            repo.deleteTask(id)
            if (existing != null) cloudTaskDeleteListener?.invoke("task_${existing.createdAt}")
            _toastMessage.value = "Tasca eliminada."
        }
    }

    // CALENDAR EVENTS & AI CALENDAR SIDEKICK
    fun addEvent(subjectId: String, title: String, description: String, type: String, dateMillis: Long, timeLabel: String) {
        val email = _sessionEmail.value ?: return
        val event = CalendarEventEntity(
            userEmail = email,
            subjectId = subjectId,
            title = title.trim(),
            description = description.trim(),
            type = type,
            dateMillis = dateMillis,
            timeLabel = timeLabel.ifBlank { "17:00" }
        )
        viewModelScope.launch {
            val id = repo.insertEvent(event)
            cloudEventSaveListener?.invoke(event.copy(id = id))
            _toastMessage.value = "Esdeveniment afegit al calendari."
        }
    }

    fun updateEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repo.updateEvent(event)
            cloudEventSaveListener?.invoke(event)
            _toastMessage.value = "Esdeveniment actualitzat."
        }
    }

    fun deleteEvent(id: Long) {
        viewModelScope.launch {
            val existing = events.value.firstOrNull { it.id == id }
            repo.deleteEvent(id)
            if (existing != null) cloudEventDeleteListener?.invoke("ev_${existing.dateMillis}_${existing.title.hashCode()}")
            _toastMessage.value = "Esdeveniment eliminat."
        }
    }

    fun generateCalendarEventsWithAi(promptText: String) {
        val email = _sessionEmail.value ?: return
        if (promptText.isBlank() || _isPlanningCalendarAi.value) return
        val lang = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
        val builtInSummary = EducationCatalog.subjects.joinToString(", ") { "${it.id}=${it.name}" }
        val customSummary = customSubjects.value.joinToString(", ") { "${it.subjectId}=${it.name}" }
        val allSummary = listOf(builtInSummary, customSummary).filter { it.isNotBlank() }.joinToString(", ")
        viewModelScope.launch {
            _isPlanningCalendarAi.value = true
            try {
                val drafts: List<AiCalendarEventDraft> = PiuAiService.parseCalendarEventsFromPrompt(
                    promptText = promptText.trim(),
                    todayDateKey = todayDateKey(),
                    availableSubjectsSummary = allSummary,
                    languageName = lang
                )
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                drafts.forEach { d ->
                    val dateMs = runCatching { fmt.parse(d.dateKey)?.time }.getOrNull() ?: System.currentTimeMillis()
                    val ev = CalendarEventEntity(
                        userEmail = email,
                        subjectId = d.subjectId,
                        title = d.title,
                        description = d.description,
                        type = d.type,
                        dateMillis = dateMs,
                        timeLabel = d.timeLabel
                    )
                    val id = repo.insertEvent(ev)
                    cloudEventSaveListener?.invoke(ev.copy(id = id))
                }
                _toastMessage.value = if (drafts.isEmpty()) {
                    "La IA no ha detectat cap esdeveniment concret."
                } else {
                    "IA: afegits ${drafts.size} esdeveniments al teu calendari!"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = "Error organitzant el calendari amb IA: ${e.localizedMessage ?: "revisa la connexió"}"
            } finally {
                _isPlanningCalendarAi.value = false
            }
        }
    }

    // TEACHER COMMUNICATION (AI Subject Teachers with Office Hours, Typing Bubble & ZERO emojis)
    fun sendTeacherMessage(subjectId: String, text: String) {
        val email = _sessionEmail.value ?: return
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        val builtInSubj = EducationCatalog.subjectById(subjectId)
        val customSubj = customSubjects.value.firstOrNull { it.subjectId == subjectId }
        val subjectName = builtInSubj?.name ?: customSubj?.name ?: subjectId
        val teacherName = builtInSubj?.teacherName ?: "Prof. de $subjectName"
        val officeHoursLabel = builtInSubj?.officeHoursLabel() ?: "16:00 – 18:00"
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val isWithinHours = builtInSubj?.isAvailableAtHour(currentHour) ?: (currentHour in 16 until 18)
        val lang = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName

        val history = teacherMessages.value
            .filter { it.subjectId == subjectId }
            .takeLast(8)
            .map { it.senderRole to it.text }

        viewModelScope.launch {
            val nowStudent = System.currentTimeMillis()
            repo.insertTeacherMessage(
                TeacherMessageEntity(
                    userEmail = email,
                    subjectId = subjectId,
                    senderRole = "student",
                    text = trimmed,
                    isUnread = false,
                    createdAt = nowStudent
                )
            )
            cloudTeacherSaveListener?.invoke("tm_$nowStudent", subjectId, "student", trimmed, nowStudent)

            _typingTeacherSubjectIds.value = _typingTeacherSubjectIds.value + subjectId
            try {
                delay(900L)
                val reply = PiuAiService.askSubjectTeacher(
                    subjectName = subjectName,
                    teacherName = teacherName,
                    officeHoursLabel = officeHoursLabel,
                    isWithinHours = isWithinHours,
                    question = trimmed,
                    historyPairs = history,
                    languageName = lang
                )
                if (reply.isNotBlank()) {
                    val nowTeacher = System.currentTimeMillis()
                    repo.insertTeacherMessage(
                        TeacherMessageEntity(
                            userEmail = email,
                            subjectId = subjectId,
                            senderRole = "teacher",
                            text = reply,
                            isUnread = false,
                            createdAt = nowTeacher
                        )
                    )
                    cloudTeacherSaveListener?.invoke("tm_$nowTeacher", subjectId, "teacher", reply, nowTeacher)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallback = if (isWithinHours) {
                    "Disculpa, ara mateix no puc respondre per un problema de connexió. Torna-ho a provar en uns segons."
                } else {
                    "Hola. Ara mateix soc fora del meu horari d'atenció ($officeHoursLabel). Reviso el teu dubte de seguida que sigui dins la franja."
                }
                val nowTeacher = System.currentTimeMillis()
                repo.insertTeacherMessage(
                    TeacherMessageEntity(
                        userEmail = email,
                        subjectId = subjectId,
                        senderRole = "teacher",
                        text = fallback,
                        isUnread = false,
                        createdAt = nowTeacher
                    )
                )
            } finally {
                _typingTeacherSubjectIds.value = _typingTeacherSubjectIds.value - subjectId
            }
        }
    }

    fun markTeacherConversationRead(subjectId: String) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch { repo.markSubjectMessagesRead(email, subjectId) }
    }

    // QUIZZES (Strict scoring: +40 perfect, +20 pass >=50%, -20 fail <50%)
    fun startSubjectQuiz(subjectId: String) {
        val subject = EducationCatalog.subjectById(subjectId) ?: return
        _activeQuiz.value = ActiveQuizSession(
            subjectId = subjectId,
            topicTitle = subject.summary.title.removePrefix("Resum: "),
            questions = subject.quizQuestions,
            isGeneratedByAi = false
        )
    }

    fun generateAndStartAiQuiz(subjectId: String, selectedNotes: List<NoteDocumentEntity>, onReady: () -> Unit) {
        val subject = EducationCatalog.subjectById(subjectId)
        val subjName = subject?.name ?: subjectDisplayName(subjectId)
        viewModelScope.launch {
            _isGeneratingAiQuiz.value = true
            try {
                val sources = buildAiSources(selectedNotes.filter { it.isAiReadable })
                val topicLabel = selectedNotes.firstOrNull()?.topicName?.ifBlank { subjName }
                    ?: subject?.topics?.firstOrNull()?.title
                    ?: subjName
                val activeLangName = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
                val questions = PiuAiService.generateQuizQuestions(
                    subjectName = subjName,
                    topicName = topicLabel,
                    sources = sources,
                    languageName = activeLangName
                )
                if (questions.isNotEmpty()) {
                    _activeQuiz.value = ActiveQuizSession(
                        subjectId = subjectId,
                        topicTitle = selectedNotes.firstOrNull()?.fileName?.substringBeforeLast('.') ?: topicLabel,
                        questions = questions,
                        isGeneratedByAi = true
                    )
                    if (!isAppInForeground || !isAiStudioVisible) {
                        PiuNotificationHelper.showAiQuizReadyNotification(
                            context = getApplication(),
                            subjectName = subjName,
                            topicTitle = topicLabel
                        )
                        if (isAppInForeground) {
                            _toastMessage.value = "El test IA de $subjName ja està preparat!"
                        }
                    } else {
                        onReady()
                    }
                } else {
                    _toastMessage.value = "No s'han pogut generar preguntes. Torna-ho a provar."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PiuApuntsVM", "AI quiz generation failed", e)
                _toastMessage.value = "Error en generar el test: ${e.localizedMessage ?: "comprova la connexió"}"
            } finally {
                _isGeneratingAiQuiz.value = false
            }
        }
    }

    private suspend fun buildAiSources(selectedNotes: List<NoteDocumentEntity>): List<AiSourceDocument> {
        return selectedNotes.take(3).map { note ->
            val pdf = if (note.fileType.equals("PDF", ignoreCase = true)) {
                DocumentTextExtractor.loadPdfAttachmentIfAvailable(note.localPath, note.fileName)
            } else null
            val bitmap = if (pdf == null) {
                DocumentTextExtractor.loadImageBitmapIfAvailable(note.localPath)
            } else null
            AiSourceDocument(
                fileName = note.fileName,
                fileType = note.fileType,
                textContent = if (pdf == null && bitmap == null) note.extractedText else null,
                bitmap = bitmap,
                pdfAttachment = pdf
            )
        }
    }

    fun selectQuizOption(index: Int) {
        val q = _activeQuiz.value ?: return
        if (q.checked) return
        _activeQuiz.value = q.copy(selectedOption = index)
    }

    fun checkQuizAnswer() {
        val q = _activeQuiz.value ?: return
        val selected = q.selectedOption ?: return
        if (q.checked) return
        val correct = selected == q.questions[q.currentIndex].correctIndex
        _activeQuiz.value = q.copy(checked = true, answers = q.answers + correct)
    }

    fun nextQuizQuestion() {
        val q = _activeQuiz.value ?: return
        val nextIndex = q.currentIndex + 1
        _activeQuiz.value = q.copy(
            currentIndex = nextIndex,
            selectedOption = null,
            checked = false
        )
        if (nextIndex >= q.questions.size) {
            saveFinishedQuizResult(_activeQuiz.value!!)
        }
    }

    private fun saveFinishedQuizResult(session: ActiveQuizSession) {
        val email = _sessionEmail.value ?: return
        val mastered = mutableListOf<String>()
        val weak = mutableListOf<String>()
        session.questions.forEachIndexed { idx, qq ->
            if (session.answers.getOrNull(idx) == true) mastered.add(qq.concept) else weak.add(qq.concept)
        }
        viewModelScope.launch {
            repo.insertQuizResult(
                QuizResultEntity(
                    userEmail = email,
                    subjectId = session.subjectId,
                    topicTitle = session.topicTitle,
                    score = session.score,
                    total = session.questions.size,
                    masteredConceptsCsv = mastered.distinct().joinToString("|"),
                    weakConceptsCsv = weak.distinct().joinToString("|")
                )
            )
            val delta = MascotCatalog.quizPointsDelta(session.score, session.questions.size)
            applyStrictPointsDelta(delta, markStudyDayCompleted = false)
            val label = if (delta >= 0) "+$delta punts" else "$delta punts"
            _toastMessage.value = "Test completat (${session.score}/${session.questions.size}) · $label"
        }
    }

    // AI STUDY ASSISTANT (with mascot quirk; NO unearned chat points)
    fun selectAiSubject(subjectId: String) {
        _aiSelectedSubjectId.value = subjectId
        val builtInTopic = EducationCatalog.subjectById(subjectId)?.topics?.firstOrNull()?.title
        val customTopic = customSubjects.value.firstOrNull { it.subjectId == subjectId }?.topicsList?.firstOrNull()
        _aiSelectedTopic.value = builtInTopic ?: customTopic ?: "General"
    }

    fun setAiTopic(topic: String) {
        _aiSelectedTopic.value = topic.ifBlank { "General" }
    }

    fun selectSingleAiNote(noteId: Long?) {
        _aiSelectedNoteIds.value = if (noteId == null) emptySet() else setOf(noteId)
    }

    fun toggleAiNoteSelection(noteId: Long) {
        val current = _aiSelectedNoteIds.value
        _aiSelectedNoteIds.value = when {
            noteId in current -> current - noteId
            current.size >= 3 -> {
                _toastMessage.value = "Pots seleccionar fins a 3 documents alhora."
                current
            }
            else -> current + noteId
        }
    }

    fun clearAiNotesSelection() {
        _aiSelectedNoteIds.value = emptySet()
    }

    fun setDeepThinkingEnabled(enabled: Boolean) {
        _deepThinkingEnabled.value = enabled
    }

    fun startNewConversation() {
        _activeConversationId.value = "conv_${UUID.randomUUID().toString().take(8)}"
        _aiState.value = AiUiState.Idle
    }

    fun openConversation(conversationId: String) {
        _activeConversationId.value = conversationId
        val lastMsg = aiMessages.value.lastOrNull { it.conversationId == conversationId }
        if (lastMsg != null) {
            if (!lastMsg.subjectId.isNullOrBlank()) _aiSelectedSubjectId.value = lastMsg.subjectId
            _aiSelectedTopic.value = lastMsg.topicName.ifBlank { "General" }
        }
        _aiState.value = if (_aiBusyConversations.value.contains(conversationId)) {
            AiUiState.Loading
        } else {
            AiUiState.Idle
        }
    }

    fun deleteConversation(conversationId: String) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch {
            repo.deleteConversation(email, conversationId)
            cloudAiDeleteListener?.invoke(conversationId)
            if (_activeConversationId.value == conversationId) {
                startNewConversation()
            }
            _toastMessage.value = "Conversa eliminada."
        }
    }

    private suspend fun persistAiMessage(
        email: String,
        convId: String,
        convTitle: String,
        role: String,
        content: String,
        subjectId: String,
        topicName: String,
        sourceDocName: String?,
        usedDeepThinking: Boolean
    ) {
        val msgId = "msg_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val ts = System.currentTimeMillis()
        repo.insertAiMessage(
            AiMessageEntity(
                userEmail = email,
                conversationId = convId,
                conversationTitle = convTitle,
                role = role,
                content = content,
                subjectId = subjectId,
                sourceDocName = sourceDocName,
                usedDeepThinking = usedDeepThinking,
                createdAt = ts,
                topicName = topicName,
                cloudId = msgId
            )
        )
        cloudAiSaveListener?.invoke(
            msgId,
            convId,
            convTitle,
            subjectId,
            topicName,
            role,
            content,
            sourceDocName,
            usedDeepThinking,
            ts
        )
    }

    fun askAiAssistant(promptText: String) {
        val email = _sessionEmail.value ?: return
        val trimmed = promptText.trim()
        if (trimmed.isBlank()) return
        if (_aiState.value is AiUiState.Loading || _aiState.value is AiUiState.Streaming) return

        val subjId = _aiSelectedSubjectId.value.ifBlank { "math" }
        val subjectNameSafe = subjectDisplayName(subjId)
        val topicSafe = _aiSelectedTopic.value.trim().ifBlank { "General" }
        val activeLangName = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
        val mascotQuirk = MascotCatalog.byIdOrNull(settings.value.selectedMascotId)?.aiPromptQuirk
        val selectedNotes = notes.value.filter { it.id in _aiSelectedNoteIds.value }
        val readableNotes = selectedNotes.filter { it.isAiReadable }
        val sourceLabel = when {
            selectedNotes.isEmpty() -> null
            selectedNotes.size == 1 -> selectedNotes.first().fileName
            else -> "${selectedNotes.size} documents (${selectedNotes.joinToString(", ") { it.fileName.take(14) }})"
        }
        val deepMode = _deepThinkingEnabled.value
        val convId = _activeConversationId.value
        val existingTitle = aiMessages.value.firstOrNull { it.conversationId == convId }?.conversationTitle
        val convTitle = existingTitle?.ifBlank { trimmed.take(48) } ?: trimmed.take(48)

        val currentHistory = aiMessages.value
            .filter { it.conversationId == convId }
            .map { it.role to it.content }

        val activePlan = CommercialDemoCatalog.planById(settings.value.selectedPlanId)
        val usedToday = settings.value.aiUsageCountToday
        val demoFallbackAllowed = usedToday >= activePlan.simulatedAiDailyLimit

        if (_aiBusyConversations.value.contains(convId)) return

        viewModelScope.launch {
            _aiBusyConversations.value = _aiBusyConversations.value + convId
            persistAiMessage(
                email = email,
                convId = convId,
                convTitle = convTitle,
                role = "user",
                content = trimmed,
                subjectId = subjId,
                topicName = topicSafe,
                sourceDocName = sourceLabel,
                usedDeepThinking = deepMode
            )
            if (_activeConversationId.value == convId) {
                _aiState.value = AiUiState.Loading
            }
            try {
                if (demoFallbackAllowed) {
                    val demoReply = PiuAiService.buildQuotaDemoFallback(
                        question = trimmed,
                        subjectName = subjectNameSafe,
                        sources = selectedNotes.map { it.fileName }
                    )
                    persistAiMessage(
                        email = email,
                        convId = convId,
                        convTitle = convTitle,
                        role = "assistant",
                        content = demoReply,
                        subjectId = subjId,
                        topicName = topicSafe,
                        sourceDocName = sourceLabel,
                        usedDeepThinking = false
                    )
                    if (_activeConversationId.value == convId) {
                        _aiState.value = AiUiState.Success(demoReply, false)
                    }
                    if (!isAppInForeground || !isAiStudioVisible || _activeConversationId.value != convId) {
                        PiuNotificationHelper.showAiResponseReadyNotification(
                            context = getApplication(),
                            conversationId = convId,
                            conversationTitle = convTitle,
                            subjectName = subjectNameSafe,
                            previewText = demoReply
                        )
                    }
                    return@launch
                }

                val sources = buildAiSources(readableNotes)
                val reply = PiuAiService.streamStudyAnswer(
                    question = trimmed,
                    subjectName = subjectNameSafe,
                    topicName = topicSafe,
                    sources = sources,
                    deepThinking = deepMode,
                    historyPairs = currentHistory,
                    languageName = activeLangName,
                    mascotQuirk = mascotQuirk,
                    onChunk = { partial ->
                        if (_activeConversationId.value == convId) {
                            _aiState.value = AiUiState.Streaming(partial, deepMode)
                        }
                    }
                )
                if (reply.isNotBlank()) {
                    settingsStore.incrementAiUsageToday()
                    persistAiMessage(
                        email = email,
                        convId = convId,
                        convTitle = convTitle,
                        role = "assistant",
                        content = reply,
                        subjectId = subjId,
                        topicName = topicSafe,
                        sourceDocName = sourceLabel,
                        usedDeepThinking = deepMode
                    )
                    val userAway = !isAppInForeground || !isAiStudioVisible || _activeConversationId.value != convId
                    if (_activeConversationId.value == convId) {
                        _aiState.value = AiUiState.Success(reply, deepMode)
                    }
                    if (userAway) {
                        PiuNotificationHelper.showAiResponseReadyNotification(
                            context = getApplication(),
                            conversationId = convId,
                            conversationTitle = convTitle,
                            subjectName = subjectNameSafe,
                            previewText = reply
                        )
                        if (isAppInForeground) {
                            _toastMessage.value = "Estudi IA ha acabat la resposta de $subjectNameSafe!"
                        }
                    }
                } else {
                    if (_activeConversationId.value == convId) {
                        _aiState.value = AiUiState.Error("L'assistent ha retornat una resposta buida. Torna-ho a provar.")
                    }
                }
            } catch (e: TimeoutCancellationException) {
                if (_activeConversationId.value == convId) {
                    _aiState.value = AiUiState.Error("La resposta ha trigat massa. Torna-ho a intentar.")
                }
                if (!isAppInForeground || !isAiStudioVisible || _activeConversationId.value != convId) {
                    PiuNotificationHelper.showAiResponseReadyNotification(
                        context = getApplication(),
                        conversationId = convId,
                        conversationTitle = convTitle,
                        subjectName = subjectNameSafe,
                        previewText = "La petició ha trigat massa. Entra per tornar-ho a provar."
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("PiuApuntsVM", "AI request failed", e)
                if (PiuAiService.isQuotaError(e)) {
                    val demoReply = PiuAiService.buildQuotaDemoFallback(
                        question = trimmed,
                        subjectName = subjectNameSafe,
                        sources = selectedNotes.map { it.fileName }
                    )
                    persistAiMessage(
                        email = email,
                        convId = convId,
                        convTitle = convTitle,
                        role = "assistant",
                        content = demoReply,
                        subjectId = subjId,
                        topicName = topicSafe,
                        sourceDocName = sourceLabel,
                        usedDeepThinking = false
                    )
                    if (_activeConversationId.value == convId) {
                        _aiState.value = AiUiState.Success(demoReply, false)
                    }
                } else {
                    if (_activeConversationId.value == convId) {
                        _aiState.value = AiUiState.Error(
                            e.localizedMessage ?: "No s'ha pogut connectar amb l'assistent d'estudi."
                        )
                    }
                }
            } finally {
                _aiBusyConversations.value = _aiBusyConversations.value - convId
            }
        }
    }

    fun saveAiSummaryToNotes(subjectId: String, title: String, content: String) {
        val clean = title
            .replace(Regex("[^a-zA-Z0-9À-ÿ_\\- ]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(32)
            .ifBlank { "Resum_Estudi_IA" }
        val finalName = if (clean.endsWith(".txt", ignoreCase = true)) clean else "$clean.txt"
        addTextNote(
            subjectId = subjectId,
            topicName = "Resum Estudi IA",
            title = finalName,
            content = content
        )
    }
}
