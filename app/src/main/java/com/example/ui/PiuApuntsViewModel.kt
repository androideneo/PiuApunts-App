package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiSourceDocument
import com.example.ai.PiuAiService
import com.example.data.AppSettings
import com.example.data.DocumentTextExtractor
import com.example.widget.WidgetSyncHelper
import com.example.data.PasswordHasher
import com.example.data.PiuApuntsRepository
import com.example.data.SettingsDataStore
import com.example.data.cloud.CloudAiMessageDoc
import com.example.data.cloud.CloudEmailAuthException
import com.example.data.cloud.CloudSocialRepository
import com.example.data.cloud.CloudUserAccount
import com.example.data.cloud.changeCloudPassword
import com.example.data.cloud.registerWithCloudEmail
import com.example.data.cloud.sendCloudPasswordReset
import com.example.data.cloud.signInWithCloudEmail
import com.example.notifications.PiuNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.data.db.AchievementEntity
import com.example.data.db.AiMessageEntity
import com.example.data.db.CalendarEventEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.PiuApuntsDatabase
import com.example.data.db.QuizResultEntity
import com.example.data.db.TaskEntity
import com.example.data.db.TeacherMessageEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.AllowedAccounts
import com.example.data.model.CommercialDemoCatalog
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.data.model.MascotSpec
import com.example.data.model.QuizQuestion
import com.example.data.model.classifyNoteSubjectAndTopic
import com.example.ui.theme.AccentOption
import com.example.ui.theme.MascotFrameOption
import com.example.ui.theme.ThemeMode
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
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
    val selectedSubjects: Set<String> = EducationCatalog.subjects.map { it.name }.toSet()
)

private fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun computeNextStreakWithShield(
    previousDateKey: String,
    currentStreak: Int,
    today: String,
    availableShields: Int
): Pair<Int, Boolean> {
    if (previousDateKey.isBlank()) return currentStreak.coerceAtLeast(1) to false
    if (previousDateKey == today) return currentStreak.coerceAtLeast(1) to false
    return try {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val prev = fmt.parse(previousDateKey) ?: return 1 to false
        val now = fmt.parse(today) ?: return 1 to false
        val diffDays = ((now.time - prev.time) / (1000L * 60 * 60 * 24)).toInt()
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

private fun computeNextStreak(previousDateKey: String, currentStreak: Int, today: String): Int =
    computeNextStreakWithShield(previousDateKey, currentStreak, today, 0).first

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

    // Active Quiz State
    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _isGeneratingAiQuiz = MutableStateFlow(false)
    val isGeneratingAiQuiz: StateFlow<Boolean> = _isGeneratingAiQuiz.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureReinaldoPreseeded()
            settingsStore.settingsFlow.collect { s ->
                if (!_authInitialized.value) {
                    if (s.rememberMe && !s.activeUserEmail.isNullOrBlank()) {
                        val user = repo.getUser(s.activeUserEmail)
                        if (user != null && user.passwordHash.isNotBlank()) {
                            _sessionEmail.value = user.email
                        }
                    }
                    _authInitialized.value = true
                }
            }
        }
        // Keep Android home screen widgets synchronized with live profile, tasks, and calendar events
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

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun dismissFirstPasswordSetup() {
        _needsFirstPasswordSetupEmail.value = null
    }

    private var cloudProgressSyncListener: ((points: Int, streakDays: Int, completedToday: Int, weeklyCsv: String, lastActiveDateKey: String) -> Unit)? = null
    private var cloudLanguageSyncListener: ((languageCode: String) -> Unit)? = null
    private var cloudMascotSyncListener: ((mascotId: String, blendHex: String) -> Unit)? = null
    private var cloudAiSaveListener: ((
        messageId: String,
        conversationId: String,
        conversationTitle: String,
        subjectId: String,
        topicName: String,
        role: String,
        content: String,
        sourceDocName: String?,
        usedDeepThinking: Boolean,
        createdAtMs: Long
    ) -> Unit)? = null
    private var cloudAiDeleteListener: ((conversationId: String) -> Unit)? = null

    fun setCloudProgressSyncListener(
        listener: ((points: Int, streakDays: Int, completedToday: Int, weeklyCsv: String, lastActiveDateKey: String) -> Unit)?
    ) {
        cloudProgressSyncListener = listener
    }

    fun setCloudLanguageSyncListener(listener: ((languageCode: String) -> Unit)?) {
        cloudLanguageSyncListener = listener
    }

    fun setCloudMascotSyncListener(listener: ((mascotId: String, blendHex: String) -> Unit)?) {
        cloudMascotSyncListener = listener
    }

    fun setCloudAiSyncListeners(
        onSave: ((String, String, String, String, String, String, String, String?, Boolean, Long) -> Unit)?,
        onDelete: ((String) -> Unit)?
    ) {
        cloudAiSaveListener = onSave
        cloudAiDeleteListener = onDelete
    }

    fun hydrateCloudAiMessages(cloudMessages: List<CloudAiMessageDoc>) {
        val email = _sessionEmail.value ?: return
        if (cloudMessages.isEmpty()) return
        viewModelScope.launch {
            cloudMessages.forEach { doc ->
                val cid = doc.id.ifBlank { return@forEach }
                val existing = repo.getAiMessageByCloudId(email, cid)
                if (existing == null) {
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

    fun ensureLocalSessionForCloudUser(account: CloudUserAccount) {
        val email = account.email.trim().lowercase()
        if (email.isBlank()) return
        viewModelScope.launch {
            val today = todayDateKey()
            val existing = repo.getUser(email)
            val resolvedPoints = maxOf(existing?.points ?: 0, account.points.toInt())
            val prevDateKey = listOf(existing?.lastActiveDateKey.orEmpty(), account.lastActiveDateKey).maxOrNull().orEmpty()
            val baseStreak = maxOf(existing?.streakDays ?: 1, account.streakDays.toInt())
            val resolvedStreak = if (prevDateKey.isNotBlank() && prevDateKey != today) {
                computeNextStreak(prevDateKey, baseStreak, today)
            } else {
                baseStreak.coerceAtLeast(1)
            }
            val resolvedToday = if (prevDateKey == today) {
                maxOf(existing?.completedActivitiesToday ?: 0, account.completedActivitiesToday.toInt())
            } else 0
            val resolvedWeekly = if ((existing?.points ?: 0) >= account.points.toInt() && existing != null) {
                existing.weeklyActivityCsv
            } else {
                account.weeklyActivityCsv.ifBlank { "0,0,0,0,0,0,1" }
            }
            val resolvedSchoolLoc = account.schoolLocation.ifBlank { existing?.schoolLocation.orEmpty() }
            if (account.languageCode.isNotBlank() && account.languageCode != settings.value.languageCode) {
                settingsStore.updateLanguage(account.languageCode)
            }
            val entity = if (existing != null) {
                existing.copy(
                    firstName = account.firstName.ifBlank { existing.firstName },
                    lastName = account.lastName.ifBlank { existing.lastName },
                    level = account.level.ifBlank { existing.level },
                    school = account.school.ifBlank { existing.school },
                    municipality = account.municipality.ifBlank { existing.municipality },
                    comarca = account.comarca.ifBlank { existing.comarca },
                    schoolLocation = resolvedSchoolLoc,
                    lastActiveDateKey = today,
                    selectedSubjectsCsv = account.selectedSubjectsCsv.ifBlank { existing.selectedSubjectsCsv },
                    points = resolvedPoints,
                    streakDays = resolvedStreak,
                    completedActivitiesToday = resolvedToday,
                    dailyGoalTarget = account.dailyGoalTarget.toInt().coerceAtLeast(1),
                    weeklyActivityCsv = resolvedWeekly
                )
            } else {
                UserProfileEntity(
                    email = email,
                    firstName = account.firstName.ifBlank { "Estudiant" },
                    lastName = account.lastName,
                    birthDate = "",
                    stage = if (account.level.contains("Batx", true)) "Batxillerat" else "ESO",
                    level = account.level.ifBlank { "4t d'ESO" },
                    school = account.school.ifBlank { "Institut Salvador Vilaseca (Reus)" },
                    schoolType = "Públic",
                    community = "Catalunya",
                    province = "Tarragona",
                    comarca = account.comarca.ifBlank { "Baix Camp" },
                    municipality = account.municipality.ifBlank { "Reus" },
                    schoolLocation = resolvedSchoolLoc,
                    lastActiveDateKey = today,
                    selectedSubjectsCsv = account.selectedSubjectsCsv.ifBlank {
                        EducationCatalog.subjects.joinToString("|") { it.name }
                    },
                    passwordSalt = "",
                    passwordHash = "",
                    streakDays = resolvedStreak,
                    points = resolvedPoints,
                    completedActivitiesToday = resolvedToday,
                    dailyGoalTarget = account.dailyGoalTarget.toInt().coerceAtLeast(1),
                    weeklyActivityCsv = resolvedWeekly,
                    isPreseededSample = false
                )
            }
            repo.upsertUser(entity)
            repo.seedNewRegisteredUser(email)
            settingsStore.setActiveSession(email, true)
            _sessionEmail.value = email
        }
    }

    fun clearLocalSessionOnSignOut() {
        viewModelScope.launch {
            settingsStore.setActiveSession(null, false)
            _sessionEmail.value = null
            _activeQuiz.value = null
            _aiState.value = AiUiState.Idle
        }
    }

    // AUTHENTICATION (Local fallback allows any valid email; Google Sign-In handles cloud accounts)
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
                val localUser = repo.getUser(email)
                if (localUser != null && localUser.passwordHash.isBlank()) {
                    _needsFirstPasswordSetupEmail.value = localUser.email
                    return@launch
                }

                val cloudRes = signInWithCloudEmail(email, password)
                if (cloudRes.isSuccess) {
                    settingsStore.setActiveSession(email, rememberMe)
                    _sessionEmail.value = email
                    _toastMessage.value = "Sessió iniciada al núvol!"
                    return@launch
                }

                val err = cloudRes.exceptionOrNull() as? CloudEmailAuthException
                // Local-only fallback for existing offline Room accounts created before cloud sync
                if (localUser != null && localUser.passwordHash.isNotBlank() &&
                    PasswordHasher.verify(password, localUser.passwordSalt, localUser.passwordHash)
                ) {
                    settingsStore.setActiveSession(localUser.email, rememberMe)
                    _sessionEmail.value = localUser.email
                    _toastMessage.value = if (err?.errorCode == "ERROR_OPERATION_NOT_ALLOWED") {
                        "Accés local iniciat. Activa Email/Password a Firebase per sincronitzar al núvol."
                    } else {
                        "Benvingut/da de nou, ${localUser.firstName}! (accés local)"
                    }
                    return@launch
                }

                val isGoogleEmail = email.endsWith("@gmail.com") || email.endsWith("@googlemail.com")
                _authError.value = when {
                    err?.errorCode == "ERROR_OPERATION_NOT_ALLOWED" -> err.userMessage
                    err?.errorCode == "NETWORK_ERROR" || err?.errorCode == "ERROR_TOO_MANY_REQUESTS" || err?.errorCode == "ERROR_USER_DISABLED" ->
                        err.userMessage
                    isGoogleEmail ->
                        "Correu o contrasenya de PiuApunts incorrectes. Si entres amb el teu compte de Google, prem «Continua amb Google» (o registra una contrasenya pròpia a «Registra't»)."
                    else ->
                        err?.userMessage ?: "Correu o contrasenya incorrectes. Prem «Registra't» per crear un compte o «Continua amb Google»."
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
                    _toastMessage.value = "T'hem enviat un correu per restablir la contrasenya (revisa també correu brossa)."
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
            _toastMessage.value = "Contrasenya configurada! Bon dia, ${user.firstName}!"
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
            else -> true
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
                val existing = repo.getUser(email)
                if (existing != null && existing.passwordHash.isNotBlank()) {
                    _authError.value = "Aquest correu electrònic ja està registrat. Inicia la sessió."
                    return@launch
                }

                val cloudRes = registerWithCloudEmail(email, d.password)
                if (cloudRes.isFailure) {
                    val err = cloudRes.exceptionOrNull() as? CloudEmailAuthException
                    _authError.value = err?.userMessage ?: "No s'ha pogut crear el compte al núvol."
                    return@launch
                }

                val salt = PasswordHasher.generateSalt()
                val hash = PasswordHasher.hash(d.password, salt)
                val chosenSchool = d.customSchool.ifBlank { d.school }
                val today = todayDateKey()
                val subjectsCsv = d.selectedSubjects.joinToString("|")
                val entity = if (existing != null) {
                    existing.copy(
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
                        lastActiveDateKey = today,
                        selectedSubjectsCsv = subjectsCsv,
                        passwordSalt = salt,
                        passwordHash = hash
                    )
                } else {
                    UserProfileEntity(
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
                        lastActiveDateKey = today,
                        selectedSubjectsCsv = subjectsCsv,
                        passwordSalt = salt,
                        passwordHash = hash,
                        streakDays = 1,
                        points = 50,
                        completedActivitiesToday = 0,
                        dailyGoalTarget = 3,
                        weeklyActivityCsv = "0,0,0,0,0,0,1",
                        isPreseededSample = false
                    )
                }

                repo.upsertUser(entity)
                repo.seedNewRegisteredUser(email)

                // Immediately persist Firestore user profile before releasing isEmailAuthLoading so MainShell doesn't flash onboarding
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
                    lastActiveDateKey = today,
                    selectedSubjectsCsv = subjectsCsv,
                    points = entity.points,
                    streakDays = entity.streakDays,
                    completedActivitiesToday = entity.completedActivitiesToday,
                    dailyGoalTarget = entity.dailyGoalTarget,
                    weeklyActivityCsv = entity.weeklyActivityCsv,
                    isNewAccount = true
                )

                settingsStore.setActiveSession(email, true)
                _sessionEmail.value = email
                _regDraft.value = RegistrationDraft()
                _toastMessage.value = "Compte creat i sincronitzat al núvol! Benvingut/da a PiuApunts!"
                onSuccess()
            } finally {
                _isEmailAuthLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            settingsStore.setActiveSession(null, false)
            _sessionEmail.value = null
            _activeQuiz.value = null
            _aiState.value = AiUiState.Idle
        }
    }

    // PROFILE & SETTINGS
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
            _toastMessage.value = "Perfil actualitzat correctament."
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
                _toastMessage.value = "Contrasenya local canviada correctament."
                onDone(true, "Contrasenya local canviada correctament.")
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
        val cleanId = MascotCatalog.byId(mascotId).id
        settingsStore.updateSelectedMascot(cleanId)
        val hex = MascotCatalog.argbToHex(settings.value.mascotBlendColorArgb)
        cloudMascotSyncListener?.invoke(cleanId, hex)
        _toastMessage.value = "${MascotCatalog.byId(cleanId).name} ara és la teva mascota activa!"
    }

    fun unlockMascot(spec: MascotSpec) = viewModelScope.launch {
        val u = userProfile.value ?: return@launch
        val unlocked = MascotCatalog.parseUnlockedIds(settings.value.unlockedMascotIdsCsv)
        if (spec.id in unlocked || spec.costPoints == 0) {
            selectMascot(spec.id)
            return@launch
        }
        if (u.points < spec.costPoints) {
            _toastMessage.value = "Necessites ${spec.costPoints} punts per desbloquejar ${spec.name}."
            return@launch
        }
        val nextPoints = (u.points - spec.costPoints).coerceAtLeast(0)
        repo.updateUser(u.copy(points = nextPoints))
        settingsStore.addUnlockedMascot(spec.id)
        settingsStore.updateSelectedMascot(spec.id)
        val hex = MascotCatalog.argbToHex(settings.value.mascotBlendColorArgb)
        cloudProgressSyncListener?.invoke(nextPoints, u.streakDays, u.completedActivitiesToday, u.weeklyActivityCsv, u.lastActiveDateKey)
        cloudMascotSyncListener?.invoke(spec.id, hex)
        _toastMessage.value = "Has desbloquejat ${spec.name}! (-${spec.costPoints} punts)"
    }

    fun setMascotBlendColor(argb: Long) = viewModelScope.launch {
        settingsStore.updateMascotBlendColor(argb)
        val hex = MascotCatalog.argbToHex(argb)
        cloudMascotSyncListener?.invoke(settings.value.selectedMascotId, hex)
    }

    fun buyStreakShield() = viewModelScope.launch {
        val u = userProfile.value ?: return@launch
        val cost = MascotCatalog.STREAK_SHIELD_COST
        if (u.points < cost) {
            _toastMessage.value = "Necessites $cost punts per comprar un escut de ratxa."
            return@launch
        }
        val currentShields = settings.value.streakShields
        if (currentShields >= 10) {
            _toastMessage.value = "Ja tens el màxim d'escuts de ratxa (10)."
            return@launch
        }
        val nextPoints = (u.points - cost).coerceAtLeast(0)
        repo.updateUser(u.copy(points = nextPoints))
        settingsStore.updateStreakShields(currentShields + 1)
        cloudProgressSyncListener?.invoke(nextPoints, u.streakDays, u.completedActivitiesToday, u.weeklyActivityCsv, u.lastActiveDateKey)
        _toastMessage.value = "Escut de ratxa activat! Ara en tens ${currentShields + 1}."
    }

    fun selectSubscriptionPlan(planId: String) = viewModelScope.launch {
        settingsStore.updateSelectedPlan(planId)
        val plan = CommercialDemoCatalog.planById(planId)
        _toastMessage.value = "Pla simulat activat: ${plan.name} (sense cobrament real)."
    }

    fun setShowSponsorBanner(enabled: Boolean) = viewModelScope.launch {
        settingsStore.updateShowSponsorBanner(enabled)
    }

    fun recordFriendChallengeReward(points: Int) = viewModelScope.launch {
        awardPointsAndActivity(points)
        _toastMessage.value = "Repte amb amic completat! (+$points punts)"
    }

    // GAMIFICATION HELPERS (enhanced streaks, milestone bonuses, daily goal bonus, streak shields)
    private suspend fun awardPointsAndActivity(pointsToAdd: Int) {
        val u = userProfile.value ?: return
        val today = todayDateKey()
        val currentShields = settings.value.streakShields
        val (nextStreak, usedShield) = computeNextStreakWithShield(u.lastActiveDateKey, u.streakDays, today, currentShields)
        if (usedShield) {
            settingsStore.updateStreakShields((currentShields - 1).coerceAtLeast(0))
        }
        val weekly = u.weeklyActivity.toMutableList()
        if (weekly.isNotEmpty()) weekly[weekly.lastIndex] = weekly.last() + 1
        val prevToday = if (u.lastActiveDateKey == today) u.completedActivitiesToday else 0
        val nextToday = prevToday + 1

        var bonusPoints = 0
        val bonusNotes = mutableListOf<String>()
        if (usedShield) {
            bonusNotes.add("Escut utilitzat: ratxa salvada!")
        }
        if (prevToday < u.dailyGoalTarget && nextToday >= u.dailyGoalTarget) {
            bonusPoints += 25
            bonusNotes.add("Objectiu diari completat (+25 pts)")
        }
        if (nextStreak > u.streakDays) {
            when (nextStreak) {
                3 -> { bonusPoints += 30; bonusNotes.add("Ratxa de 3 dies (+30 pts)") }
                7 -> {
                    bonusPoints += 75
                    settingsStore.updateStreakShields((settings.value.streakShields + 1).coerceAtMost(10))
                    bonusNotes.add("Ratxa de 7 dies (+75 pts + 1 escut!)")
                }
                14 -> { bonusPoints += 150; bonusNotes.add("Ratxa de 14 dies (+150 pts)") }
                30 -> { bonusPoints += 300; bonusNotes.add("Ratxa de 30 dies (+300 pts)") }
            }
        }

        val nextPoints = u.points + pointsToAdd + bonusPoints
        val nextWeeklyCsv = weekly.joinToString(",")
        repo.updateUser(
            u.copy(
                points = nextPoints,
                streakDays = nextStreak,
                completedActivitiesToday = nextToday,
                weeklyActivityCsv = nextWeeklyCsv,
                lastActiveDateKey = today
            )
        )
        cloudProgressSyncListener?.invoke(nextPoints, nextStreak, nextToday, nextWeeklyCsv, today)
        if (bonusNotes.isNotEmpty()) {
            _toastMessage.value = bonusNotes.joinToString(" · ")
        }
    }

    fun awardExternalCloudPoints(pointsToAdd: Int) {
        viewModelScope.launch {
            awardPointsAndActivity(pointsToAdd)
        }
    }

    fun claimChallenge(challenge: ChallengeEntity) {
        if (challenge.isClaimed || challenge.currentProgress < challenge.targetProgress) return
        viewModelScope.launch {
            repo.updateChallenge(challenge.copy(isClaimed = true))
            awardPointsAndActivity(challenge.rewardPoints)
            _toastMessage.value = "Recompensa aconseguida: +${challenge.rewardPoints} punts!"
        }
    }

    fun advanceDailyChallenge(challenge: ChallengeEntity) {
        if (challenge.isClaimed) return
        viewModelScope.launch {
            val next = (challenge.currentProgress + 1).coerceAtMost(challenge.targetProgress)
            repo.updateChallenge(challenge.copy(currentProgress = next))
            if (next >= challenge.targetProgress) {
                _toastMessage.value = "Repte completat! Ja pots reclamar +${challenge.rewardPoints} punts."
            }
        }
    }

    // NOTES & DOCUMENTS (with automatic subject/topic organization by context!)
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
                val newId = repo.insertNote(
                    NoteDocumentEntity(
                        userEmail = email,
                        subjectId = autoCat.subjectId,
                        topicName = autoCat.topicName,
                        fileName = imported.fileName,
                        fileType = imported.fileType,
                        localPath = imported.localPath,
                        extractedText = imported.extractedText,
                        sizeBytes = imported.sizeBytes,
                        isAiReadable = imported.isAiReadable,
                        isSampleData = false
                    )
                )
                if (selectForAi && newId > 0L) {
                    val updated = (_aiSelectedNoteIds.value + newId).toList().takeLast(3).toSet()
                    _aiSelectedNoteIds.value = updated
                    _aiSelectedSubjectId.value = autoCat.subjectId
                    _aiSelectedTopic.value = autoCat.topicName
                }
                awardPointsAndActivity(15)
                val subjName = EducationCatalog.subjectById(autoCat.subjectId)?.name ?: autoCat.subjectId
                _toastMessage.value = if (autoCat.wasAutoDetected) {
                    "«${imported.fileName}» organitzat automàticament a $subjName · ${autoCat.topicName}! (+15 pts)"
                } else {
                    val msgExtra = if (selectForAi) " i adjuntat al xat IA" else ""
                    "Document «${imported.fileName}» afegit$msgExtra! (+15 punts)"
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
            repo.insertNote(
                NoteDocumentEntity(
                    userEmail = email,
                    subjectId = subjectId,
                    topicName = topicName.ifBlank { "General" },
                    fileName = title.ifBlank { "Apunts.txt" },
                    fileType = "TXT",
                    localPath = null,
                    extractedText = content,
                    sizeBytes = content.toByteArray().size.toLong(),
                    isAiReadable = content.isNotBlank(),
                    isSampleData = false
                )
            )
            awardPointsAndActivity(10)
            _toastMessage.value = "Apunts desats correctament! (+10 punts)"
        }
    }

    fun renameNote(note: NoteDocumentEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repo.updateNote(note.copy(fileName = newName.trim()))
            _toastMessage.value = "Nom del document actualitzat."
        }
    }

    fun toggleBookmarkNote(note: NoteDocumentEntity) {
        viewModelScope.launch { repo.updateNote(note.copy(isBookmarked = !note.isBookmarked)) }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            repo.deleteNote(id)
            _aiSelectedNoteIds.value = _aiSelectedNoteIds.value - id
            _toastMessage.value = "Document eliminat."
        }
    }

    // TASKS
    fun addTask(subjectId: String, title: String, description: String, dueDateMillis: Long, priority: String) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch {
            repo.insertTask(
                TaskEntity(
                    userEmail = email,
                    subjectId = subjectId,
                    title = title.trim(),
                    description = description.trim(),
                    dueDateMillis = dueDateMillis,
                    priority = priority,
                    status = "Pendent"
                )
            )
            _toastMessage.value = "Tasca afegida."
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repo.updateTask(task)
            _toastMessage.value = "Tasca actualitzada."
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        val newStatus = if (task.status == "Completada") "Pendent" else "Completada"
        viewModelScope.launch {
            repo.updateTask(task.copy(status = newStatus))
            if (newStatus == "Completada") {
                awardPointsAndActivity(20)
                _toastMessage.value = "Tasca completada! (+20 punts)"
            }
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repo.deleteTask(id)
            _toastMessage.value = "Tasca eliminada."
        }
    }

    // CALENDAR EVENTS
    fun addEvent(subjectId: String, title: String, description: String, type: String, dateMillis: Long, timeLabel: String) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch {
            repo.insertEvent(
                CalendarEventEntity(
                    userEmail = email,
                    subjectId = subjectId,
                    title = title.trim(),
                    description = description.trim(),
                    type = type,
                    dateMillis = dateMillis,
                    timeLabel = timeLabel.ifBlank { "09:00" }
                )
            )
            _toastMessage.value = "Esdeveniment afegit al calendari."
        }
    }

    fun updateEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repo.updateEvent(event)
            _toastMessage.value = "Esdeveniment actualitzat."
        }
    }

    fun deleteEvent(id: Long) {
        viewModelScope.launch {
            repo.deleteEvent(id)
            _toastMessage.value = "Esdeveniment eliminat."
        }
    }

    // TEACHER COMMUNICATION
    fun sendTeacherMessage(subjectId: String, text: String) {
        val email = _sessionEmail.value ?: return
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            repo.insertTeacherMessage(
                TeacherMessageEntity(
                    userEmail = email,
                    subjectId = subjectId,
                    senderRole = "student",
                    text = trimmed,
                    isUnread = false
                )
            )
            _toastMessage.value = "Missatge enviat (vista de demostració local)."
        }
    }

    fun markTeacherConversationRead(subjectId: String) {
        val email = _sessionEmail.value ?: return
        viewModelScope.launch { repo.markSubjectMessagesRead(email, subjectId) }
    }

    // QUIZZES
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
        val subject = EducationCatalog.subjectById(subjectId) ?: return
        viewModelScope.launch {
            _isGeneratingAiQuiz.value = true
            try {
                val sources = buildAiSources(selectedNotes.filter { it.isAiReadable })
                val topicLabel = selectedNotes.firstOrNull()?.topicName?.ifBlank { subject.name }
                    ?: subject.topics.firstOrNull()?.title
                    ?: subject.name
                val activeLangName = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
                val questions = PiuAiService.generateQuizQuestions(
                    subjectName = subject.name,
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
                            subjectName = subject.name,
                            topicTitle = topicLabel
                        )
                        if (isAppInForeground) {
                            _toastMessage.value = "El test IA de ${subject.name} ja està preparat!"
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
            val bonus = 15 + session.score * 5
            awardPointsAndActivity(bonus)
        }
    }

    // AI STUDY ASSISTANT
    fun selectAiSubject(subjectId: String) {
        _aiSelectedSubjectId.value = subjectId
        val firstTopic = EducationCatalog.subjectById(subjectId)?.topics?.firstOrNull()?.title ?: "General"
        _aiSelectedTopic.value = firstTopic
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

        val subject = EducationCatalog.subjectById(_aiSelectedSubjectId.value)
        val subjectIdSafe = subject?.id ?: "math"
        val topicSafe = _aiSelectedTopic.value.trim().ifBlank { "General" }
        val activeLangName = AppLanguage.fromCode(settings.value.languageCode).aiLanguageName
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
                subjectId = subjectIdSafe,
                topicName = topicSafe,
                sourceDocName = sourceLabel,
                usedDeepThinking = deepMode
            )
            if (_activeConversationId.value == convId) {
                _aiState.value = AiUiState.Loading
            }
            val subjectNameSafe = subject?.name ?: "Estudi IA"
            try {
                if (demoFallbackAllowed) {
                    val demoReply = PiuAiService.buildQuotaDemoFallback(
                        question = trimmed,
                        subjectName = subject?.name,
                        sources = selectedNotes.map { it.fileName }
                    )
                    persistAiMessage(
                        email = email,
                        convId = convId,
                        convTitle = convTitle,
                        role = "assistant",
                        content = demoReply,
                        subjectId = subjectIdSafe,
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
                    _toastMessage.value = "Límit simulat del pla ${activePlan.name} assolit (${activePlan.simulatedAiDailyLimit}/dia). S'ha mostrat una demostració local."
                    return@launch
                }

                val sources = buildAiSources(readableNotes)

                val reply = PiuAiService.streamStudyAnswer(
                    question = trimmed,
                    subjectName = subject?.name,
                    topicName = topicSafe,
                    sources = sources,
                    deepThinking = deepMode,
                    historyPairs = currentHistory,
                    languageName = activeLangName,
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
                        subjectId = subjectIdSafe,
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
                    awardPointsAndActivity(5)
                } else {
                    if (_activeConversationId.value == convId) {
                        _aiState.value = AiUiState.Error("L'assistent ha retornat una resposta buida. Torna-ho a provar.")
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e("PiuApuntsVM", "AI request timed out", e)
                if (_activeConversationId.value == convId) {
                    _aiState.value = AiUiState.Error("La resposta ha trigat massa. Torna-ho a intentar o desactiva el pensament profund.")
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
                        subjectName = subject?.name,
                        sources = selectedNotes.map { it.fileName }
                    )
                    persistAiMessage(
                        email = email,
                        convId = convId,
                        convTitle = convTitle,
                        role = "assistant",
                        content = demoReply,
                        subjectId = subjectIdSafe,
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
                    _toastMessage.value = "Quota gratuïta superada: no s'ha activat cap model de pagament. Mostrant demostració local."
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
