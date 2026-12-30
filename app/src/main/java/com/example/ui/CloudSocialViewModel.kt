package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.PiuAiService
import com.example.data.cloud.AttachmentResult
import com.example.data.cloud.ChatAttachmentHelper
import com.example.data.cloud.ChatMessageDoc
import com.example.data.cloud.ChatRoomDoc
import com.example.data.cloud.CloudAiMessageDoc
import com.example.data.cloud.CloudChallengeDoc
import com.example.data.cloud.CloudSocialRepository
import com.example.data.cloud.CloudUserAccount
import com.example.data.cloud.DailyChallengeDoc
import com.example.data.cloud.DailySubmissionDoc
import com.example.data.cloud.FriendRequestDoc
import com.example.data.cloud.PublicProfile
import com.example.data.cloud.buildChatId
import com.example.data.cloud.extractFirestoreError
import com.example.data.model.EducationCatalog
import com.example.notifications.PiuNotificationHelper
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val SOCIAL_VM_TAG = "CloudSocialVM"

data class ActiveChatPeer(
    val peerUid: String,
    val peerName: String,
    val chatId: String,
    val peerEmailHint: String = "",
    val peerMascotId: String = "pollibro",
    val peerBlendHex: String = "#FFFFFF"
)

@OptIn(ExperimentalCoroutinesApi::class)
class CloudSocialViewModel(
    private val appContext: Context,
    val uid: String,
    private val repo: CloudSocialRepository
) : ViewModel() {

    val todayDateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val _myAccount = MutableStateFlow<CloudUserAccount?>(null)
    val myAccount: StateFlow<CloudUserAccount?> = _myAccount.asStateFlow()

    private val _accountLoaded = MutableStateFlow(false)
    val accountLoaded: StateFlow<Boolean> = _accountLoaded.asStateFlow()

    private val _needsOnboarding = MutableStateFlow(false)
    val needsOnboarding: StateFlow<Boolean> = _needsOnboarding.asStateFlow()

    private val _socialError = MutableStateFlow<String?>(null)
    val socialError: StateFlow<String?> = _socialError.asStateFlow()

    private val _socialToast = MutableStateFlow<String?>(null)
    val socialToast: StateFlow<String?> = _socialToast.asStateFlow()

    private val _isGeneratingDaily = MutableStateFlow(false)
    val isGeneratingDaily: StateFlow<Boolean> = _isGeneratingDaily.asStateFlow()

    private val _isSendingAttachment = MutableStateFlow(false)
    val isSendingAttachment: StateFlow<Boolean> = _isSendingAttachment.asStateFlow()

    private val _isSavingOnboarding = MutableStateFlow(false)
    val isSavingOnboarding: StateFlow<Boolean> = _isSavingOnboarding.asStateFlow()

    @Volatile
    private var notifySocialEnabled: Boolean = true

    private val seenIncomingRequestIds = mutableSetOf<String>()
    private val seenIncomingChallengeIds = mutableSetOf<String>()
    private var requestsSeeded = false
    private var challengesSeeded = false

    val publicProfiles: StateFlow<List<PublicProfile>> = repo.observePublicProfiles()
        .catch { e ->
            val fs = extractFirestoreError(e)
            if (fs == null && e is CancellationException) throw e
            _socialError.value = "No s'ha pogut carregar el directori de companys: ${(fs ?: e).localizedMessage}"
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val friendRequests: StateFlow<List<FriendRequestDoc>> = repo.observeFriendRequests()
        .map { list ->
            handleFriendRequestNotifications(list)
            list
        }
        .catch { e ->
            val fs = extractFirestoreError(e)
            if (fs == null && e is CancellationException) throw e
            _socialError.value = "No s'han pogut carregar les sol·licituds: ${(fs ?: e).localizedMessage}"
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyChallenge: StateFlow<DailyChallengeDoc?> = repo.observeDailyChallenge(todayDateKey)
        .catch { e ->
            val fs = extractFirestoreError(e)
            if (fs == null && e is CancellationException) throw e
            _socialError.value = "No s'ha pogut carregar el repte diari: ${(fs ?: e).localizedMessage}"
            emit(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailySubmissions: StateFlow<List<DailySubmissionDoc>> = repo.observeDailySubmissions(todayDateKey)
        .catch { e ->
            val fs = extractFirestoreError(e)
            if (fs == null && e is CancellationException) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myChallenges: StateFlow<List<CloudChallengeDoc>> = repo.observeMyChallenges()
        .map { list ->
            handleChallengeNotifications(list)
            list
        }
        .catch { e ->
            val fs = extractFirestoreError(e)
            if (fs == null && e is CancellationException) throw e
            _socialError.value = "No s'han pogut carregar els reptes: ${(fs ?: e).localizedMessage}"
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatRooms: StateFlow<List<ChatRoomDoc>> = repo.observeMyChatRooms()
        .catch { e ->
            val fs = extractFirestoreError(e)
            if (fs == null && e is CancellationException) throw e
            _socialError.value = "No s'han pogut carregar els xats: ${(fs ?: e).localizedMessage}"
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeChatPeer = MutableStateFlow<ActiveChatPeer?>(null)
    val activeChatPeer: StateFlow<ActiveChatPeer?> = _activeChatPeer.asStateFlow()

    val activeChatMessages: StateFlow<List<ChatMessageDoc>> = _activeChatPeer
        .flatMapLatest { peer ->
            if (peer == null) {
                flowOf(emptyList())
            } else {
                repo.observeChatMessages(peer.chatId)
                    .catch { e ->
                        val fs = extractFirestoreError(e)
                        if (fs == null && e is CancellationException) throw e
                        _socialError.value = "Error carregant missatges: ${(fs ?: e).localizedMessage}"
                        emit(emptyList())
                    }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudAiMessages: StateFlow<List<CloudAiMessageDoc>> = repo.observeMyAiMessages()
        .catch { e ->
            val fs = extractFirestoreError(e)
            if (fs == null && e is CancellationException) throw e
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadMyAccount()
    }

    fun setNotifySocialEnabled(enabled: Boolean) {
        notifySocialEnabled = enabled
    }

    fun clearError() {
        _socialError.value = null
    }

    fun clearToast() {
        _socialToast.value = null
    }

    fun loadMyAccount() {
        viewModelScope.launch {
            repo.getMyAccount()
                .onSuccess { account ->
                    _myAccount.value = account
                    _needsOnboarding.value = account == null
                    _accountLoaded.value = true
                }
                .onFailure { err ->
                    Log.w(SOCIAL_VM_TAG, "Failed to load cloud account", err)
                    _socialError.value = "No s'ha pogut carregar el compte al núvol."
                    _accountLoaded.value = true
                }
        }
    }

    fun completeOnboarding(
        email: String,
        firstName: String,
        lastName: String,
        level: String,
        school: String,
        municipality: String,
        comarca: String,
        schoolLocation: String,
        languageCode: String,
        selectedSubjects: Set<String>,
        onSuccess: (CloudUserAccount) -> Unit
    ) {
        viewModelScope.launch {
            _isSavingOnboarding.value = true
            _socialError.value = null
            try {
                val cleanFirst = firstName.trim().ifBlank { "Estudiant" }
                val cleanLast = lastName.trim()
                val csv = selectedSubjects.joinToString("|")
                val result = repo.upsertUserAccountAndPublicProfile(
                    email = email,
                    firstName = cleanFirst,
                    lastName = cleanLast,
                    level = level,
                    school = school,
                    municipality = municipality,
                    comarca = comarca,
                    schoolLocation = schoolLocation,
                    languageCode = languageCode,
                    lastActiveDateKey = todayDateKey,
                    selectedSubjectsCsv = csv,
                    points = 50,
                    streakDays = 1,
                    completedActivitiesToday = 0,
                    dailyGoalTarget = 3,
                    weeklyActivityCsv = "0,0,0,0,0,0,1",
                    isNewAccount = true
                )
                result.onSuccess {
                    val fresh = CloudUserAccount(
                        id = uid,
                        userId = uid,
                        email = email,
                        firstName = cleanFirst,
                        lastName = cleanLast,
                        displayName = "$cleanFirst $cleanLast".trim(),
                        level = level,
                        school = school,
                        municipality = municipality,
                        comarca = comarca,
                        schoolLocation = schoolLocation,
                        languageCode = languageCode,
                        lastActiveDateKey = todayDateKey,
                        selectedSubjectsCsv = csv,
                        points = 50L,
                        streakDays = 1L,
                        completedActivitiesToday = 0L,
                        dailyGoalTarget = 3L,
                        weeklyActivityCsv = "0,0,0,0,0,0,1"
                    )
                    _myAccount.value = fresh
                    _needsOnboarding.value = false
                    _socialToast.value = "Perfil creat i sincronitzat al núvol!"
                    onSuccess(fresh)
                }.onFailure { e ->
                    _socialError.value = e.localizedMessage ?: "No s'ha pogut desar el perfil."
                }
            } finally {
                _isSavingOnboarding.value = false
            }
        }
    }

    fun syncProfileDetails(
        email: String,
        firstName: String,
        lastName: String,
        level: String,
        school: String,
        municipality: String,
        comarca: String,
        schoolLocation: String,
        languageCode: String,
        lastActiveDateKey: String,
        selectedSubjectsCsv: String,
        points: Int,
        streakDays: Int,
        completedActivitiesToday: Int,
        dailyGoalTarget: Int,
        weeklyActivityCsv: String
    ) {
        viewModelScope.launch {
            repo.upsertUserAccountAndPublicProfile(
                email = email,
                firstName = firstName,
                lastName = lastName,
                level = level,
                school = school,
                municipality = municipality,
                comarca = comarca,
                schoolLocation = schoolLocation,
                languageCode = languageCode,
                lastActiveDateKey = lastActiveDateKey.ifBlank { todayDateKey },
                selectedSubjectsCsv = selectedSubjectsCsv,
                points = points,
                streakDays = streakDays,
                completedActivitiesToday = completedActivitiesToday,
                dailyGoalTarget = dailyGoalTarget,
                weeklyActivityCsv = weeklyActivityCsv,
                isNewAccount = false
            ).onSuccess {
                _myAccount.value = _myAccount.value?.copy(
                    firstName = firstName,
                    lastName = lastName,
                    displayName = "$firstName $lastName".trim(),
                    level = level,
                    school = school,
                    municipality = municipality,
                    comarca = comarca,
                    schoolLocation = schoolLocation,
                    languageCode = languageCode,
                    lastActiveDateKey = lastActiveDateKey.ifBlank { todayDateKey },
                    selectedSubjectsCsv = selectedSubjectsCsv,
                    points = points.toLong(),
                    streakDays = streakDays.toLong(),
                    completedActivitiesToday = completedActivitiesToday.toLong(),
                    dailyGoalTarget = dailyGoalTarget.toLong(),
                    weeklyActivityCsv = weeklyActivityCsv
                )
            }
        }
    }

    fun syncProgressFromLocal(
        points: Int,
        streakDays: Int,
        completedActivitiesToday: Int,
        weeklyActivityCsv: String,
        lastActiveDateKey: String = todayDateKey
    ) {
        if (_myAccount.value == null) return
        viewModelScope.launch {
            repo.syncProgress(points, streakDays, completedActivitiesToday, weeklyActivityCsv, lastActiveDateKey)
                .onSuccess {
                    _myAccount.value = _myAccount.value?.copy(
                        points = points.toLong(),
                        streakDays = streakDays.toLong(),
                        completedActivitiesToday = completedActivitiesToday.toLong(),
                        weeklyActivityCsv = weeklyActivityCsv,
                        lastActiveDateKey = lastActiveDateKey
                    )
                }
        }
    }

    fun syncLanguageToCloud(languageCode: String) {
        if (_myAccount.value == null) return
        viewModelScope.launch {
            repo.syncLanguageCode(languageCode)
                .onSuccess {
                    _myAccount.value = _myAccount.value?.copy(languageCode = languageCode)
                }
        }
    }

    fun syncMascotToCloud(
        mascotId: String,
        blendHex: String,
        displayName: String,
        level: String,
        school: String,
        email: String
    ) {
        if (_myAccount.value == null) return
        viewModelScope.launch {
            repo.syncMascotLook(mascotId, blendHex, displayName, level, school, email)
        }
    }

    fun findAndOpenChatByEmail(
        emailInput: String,
        onFound: (peerUid: String, peerName: String, emailNormalized: String) -> Unit
    ) {
        val cleanEmail = emailInput.trim().lowercase()
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            _socialError.value = "Introdueix un correu electrònic vàlid (ex: nom@correu.com)."
            return
        }
        viewModelScope.launch {
            _socialError.value = null
            repo.findPeerByEmail(cleanEmail)
                .onSuccess { entry ->
                    if (entry == null) {
                        _socialError.value = "No hi ha cap compte de PiuApunts registrat amb «$cleanEmail» encara."
                    } else if (entry.userId == uid) {
                        _socialError.value = "Aquest és el teu propi correu electrònic!"
                    } else {
                        _activeChatPeer.value = ActiveChatPeer(
                            peerUid = entry.userId,
                            peerName = entry.displayName,
                            chatId = buildChatId(uid, entry.userId),
                            peerEmailHint = cleanEmail,
                            peerMascotId = entry.mascotId,
                            peerBlendHex = entry.mascotBlendHex
                        )
                        _socialToast.value = "Xat obert amb ${entry.displayName} ($cleanEmail)"
                        onFound(entry.userId, entry.displayName, cleanEmail)
                    }
                }
                .onFailure { err ->
                    _socialError.value = err.localizedMessage ?: "No s'ha pogut cercar el correu."
                }
        }
    }

    fun addFriendByEmail(myName: String, emailInput: String) {
        val cleanEmail = emailInput.trim().lowercase()
        if (!cleanEmail.contains("@") || cleanEmail.length < 5) {
            _socialError.value = "Introdueix un correu electrònic vàlid."
            return
        }
        viewModelScope.launch {
            _socialError.value = null
            repo.findPeerByEmail(cleanEmail)
                .onSuccess { entry ->
                    when {
                        entry == null -> _socialError.value = "No hem trobat cap company/a amb «$cleanEmail»."
                        entry.userId == uid -> _socialError.value = "No et pots afegir a tu mateix!"
                        else -> {
                            val target = PublicProfile(
                                userId = entry.userId,
                                displayName = entry.displayName,
                                initials = entry.initials,
                                level = entry.level,
                                school = entry.school,
                                mascotId = entry.mascotId,
                                mascotBlendHex = entry.mascotBlendHex
                            )
                            repo.sendFriendRequest(myName, target)
                                .onSuccess { _socialToast.value = "Sol·licitud enviada a ${entry.displayName}!" }
                                .onFailure { _socialError.value = it.localizedMessage ?: "No s'ha pogut enviar la sol·licitud." }
                        }
                    }
                }
                .onFailure { _socialError.value = it.localizedMessage ?: "Error cercant el correu." }
        }
    }

    fun saveCloudAiMessage(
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
    ) {
        if (_myAccount.value == null) return
        viewModelScope.launch {
            repo.saveCloudAiMessage(
                messageId = messageId,
                conversationId = conversationId,
                conversationTitle = conversationTitle,
                subjectId = subjectId,
                topicName = topicName,
                role = role,
                content = content,
                sourceDocName = sourceDocName,
                usedDeepThinking = usedDeepThinking,
                createdAtMs = createdAtMs
            )
        }
    }

    fun deleteCloudConversation(conversationId: String) {
        if (_myAccount.value == null) return
        viewModelScope.launch {
            repo.deleteCloudConversation(conversationId)
        }
    }

    // ---- Notifications Watcher ----
    private fun handleFriendRequestNotifications(list: List<FriendRequestDoc>) {
        val incomingPending = list.filter { it.toUid == uid && it.status == "pending" }
        if (!requestsSeeded) {
            seenIncomingRequestIds.addAll(incomingPending.map { it.id })
            requestsSeeded = true
            return
        }
        incomingPending.forEach { req ->
            if (seenIncomingRequestIds.add(req.id) && notifySocialEnabled) {
                PiuNotificationHelper.showFriendRequestNotification(
                    context = appContext,
                    requestId = req.id,
                    fromName = req.fromName
                )
            }
        }
    }

    private fun handleChallengeNotifications(list: List<CloudChallengeDoc>) {
        val incomingPending = list.filter { it.opponentId == uid && it.status == "pending" }
        if (!challengesSeeded) {
            seenIncomingChallengeIds.addAll(incomingPending.map { it.id })
            challengesSeeded = true
            return
        }
        incomingPending.forEach { ch ->
            if (seenIncomingChallengeIds.add(ch.id) && notifySocialEnabled) {
                PiuNotificationHelper.showChallengeInviteNotification(
                    context = appContext,
                    challengeId = ch.id,
                    fromName = ch.creatorName,
                    topicTitle = ch.topicTitle
                )
            }
        }
    }

    // ---- Daily AI Challenge ----
    private fun subjectForToday() = EducationCatalog.subjects.let { list ->
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        list[dayOfYear % list.size]
    }

    fun generateTodayDailyChallenge(languageCode: String = "ca") {
        if (_isGeneratingDaily.value) return
        if (dailyChallenge.value != null) return
        val subj = subjectForToday()
        val themeHint = subj.topics.getOrNull(Calendar.getInstance().get(Calendar.DAY_OF_MONTH) % subj.topics.size.coerceAtLeast(1))?.title
            ?: subj.name
        val langName = AppLanguage.fromCode(languageCode).aiLanguageName
        viewModelScope.launch {
            _isGeneratingDaily.value = true
            _socialError.value = null
            try {
                val questions = try {
                    PiuAiService.generateDailyChallengeQuiz(
                        dateKey = todayDateKey,
                        subjectName = subj.name,
                        themeHint = themeHint,
                        languageName = langName
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (PiuAiService.isQuotaError(e)) {
                        _socialToast.value = "Quota gratuïta superada: hem carregat el test diari base de ${subj.shortName} sense càrrecs."
                        subj.quizQuestions.take(5)
                    } else {
                        throw e
                    }
                }
                if (questions.isEmpty()) {
                    _socialError.value = "No s'han pogut generar preguntes per avui."
                    return@launch
                }
                repo.saveDailyChallenge(
                    dateKey = todayDateKey,
                    subjectId = subj.id,
                    topicTitle = "${subj.name}: $themeHint",
                    questions = questions
                ).onSuccess {
                    _socialToast.value = "Test diari d'avui llest! Bona sort!"
                }.onFailure { err ->
                    _socialError.value = err.localizedMessage ?: "No s'ha pogut desar el test diari."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(SOCIAL_VM_TAG, "Daily challenge generation failed", e)
                _socialError.value = "Error en generar el test diari amb IA: ${e.localizedMessage ?: "comprova la connexió"}"
            } finally {
                _isGeneratingDaily.value = false
            }
        }
    }

    fun submitDailyChallengeScore(
        displayName: String,
        score: Int,
        total: Int,
        timeSec: Int,
        onAwardLocalPoints: (Int) -> Unit
    ) {
        viewModelScope.launch {
            repo.submitDailyChallengeScore(
                dateKey = todayDateKey,
                displayName = displayName,
                score = score,
                total = total,
                timeSec = timeSec
            ).onSuccess {
                val reward = 20 + score * 10
                onAwardLocalPoints(reward)
                _socialToast.value = "Resultat enviat al rànquing diari! (+$reward punts)"
            }.onFailure { e ->
                _socialError.value = e.localizedMessage ?: "No s'ha pogut desar la puntuació diària."
            }
        }
    }

    // ---- Friends & Classmates ----
    fun sendFriendRequest(myName: String, target: PublicProfile) {
        viewModelScope.launch {
            repo.sendFriendRequest(myName, target)
                .onSuccess { _socialToast.value = "Sol·licitud enviada a ${target.displayName}!" }
                .onFailure { _socialError.value = it.localizedMessage ?: "No s'ha pogut enviar la sol·licitud." }
        }
    }

    fun respondFriendRequest(request: FriendRequestDoc, accept: Boolean) {
        viewModelScope.launch {
            repo.respondFriendRequest(request.id, accept)
                .onSuccess {
                    _socialToast.value = if (accept) {
                        "Ara tu i ${request.fromName} sou companys!"
                    } else {
                        "Sol·licitud rebutjada."
                    }
                }
                .onFailure { _socialError.value = it.localizedMessage ?: "Error responent la sol·licitud." }
        }
    }

    fun removeFriendship(requestId: String) {
        viewModelScope.launch {
            repo.removeFriendship(requestId)
                .onSuccess { _socialToast.value = "Contacte eliminat de la llista de companys." }
                .onFailure { _socialError.value = it.localizedMessage ?: "No s'ha pogut eliminar el contacte." }
        }
    }

    // ---- Real Multiplayer Friend Challenges ----
    fun createFriendChallenge(
        myName: String,
        opponent: PublicProfile,
        subjectId: String,
        useDailyQuiz: Boolean,
        onCreated: (String) -> Unit
    ) {
        val daily = dailyChallenge.value
        val subject = EducationCatalog.subjectById(subjectId) ?: EducationCatalog.subjects.first()
        val questions = if (useDailyQuiz && daily != null && daily.questions.isNotEmpty()) {
            daily.toQuizQuestions()
        } else {
            subject.quizQuestions.take(5)
        }
        val topicTitle = if (useDailyQuiz && daily != null) daily.topicTitle else subject.name
        val dateKey = if (useDailyQuiz && daily != null) daily.dateKey else ""

        viewModelScope.launch {
            repo.createFriendChallenge(
                creatorName = myName,
                opponent = opponent,
                subjectId = subject.id,
                topicTitle = topicTitle,
                questions = questions,
                challengeDateKey = dateKey
            ).onSuccess { challengeId ->
                // Also post an interactive invite message inside their 1:1 chat
                repo.sendChatMessage(
                    myName = myName,
                    peerUid = opponent.userId,
                    peerName = opponent.displayName,
                    text = topicTitle,
                    messageType = "challenge_invite",
                    challengeId = challengeId
                )
                _socialToast.value = "Invitació enviada a ${opponent.displayName}!"
                onCreated(challengeId)
            }.onFailure { err ->
                _socialError.value = err.localizedMessage ?: "No s'ha pogut crear el repte."
            }
        }
    }

    fun createOpenChallengeWithLink(
        myName: String,
        subjectId: String,
        useDailyQuiz: Boolean,
        onCreated: (challengeId: String, topicTitle: String) -> Unit
    ) {
        val daily = dailyChallenge.value
        val subject = EducationCatalog.subjectById(subjectId) ?: EducationCatalog.subjects.first()
        val questions = if (useDailyQuiz && daily != null && daily.questions.isNotEmpty()) {
            daily.toQuizQuestions()
        } else {
            subject.quizQuestions.take(5)
        }
        val topicTitle = if (useDailyQuiz && daily != null) daily.topicTitle else subject.name
        val dateKey = if (useDailyQuiz && daily != null) daily.dateKey else ""

        viewModelScope.launch {
            repo.createOpenInviteChallenge(
                creatorName = myName,
                subjectId = subject.id,
                topicTitle = topicTitle,
                questions = questions,
                challengeDateKey = dateKey
            ).onSuccess { challengeId ->
                _socialToast.value = "Enllaç de repte creat! Comparteix-lo amb qui vulguis."
                onCreated(challengeId, topicTitle)
            }.onFailure { err ->
                _socialError.value = err.localizedMessage ?: "No s'ha pogut crear l'enllaç de repte."
            }
        }
    }

    fun joinChallengeById(
        challengeId: String,
        myName: String,
        onReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            repo.joinOrFetchChallengeById(challengeId, myName)
                .onSuccess { ch ->
                    _socialToast.value = "T'has unit al duel: ${ch.topicTitle}!"
                    onReady(ch.id)
                }
                .onFailure { err ->
                    _socialError.value = err.localizedMessage ?: "No s'ha pogut obrir el repte de l'enllaç."
                }
        }
    }

    fun respondChallengeInvite(challenge: CloudChallengeDoc, accept: Boolean) {
        viewModelScope.launch {
            repo.respondToChallengeInvite(challenge.id, accept)
                .onSuccess {
                    _socialToast.value = if (accept) "Repte acceptat! A jugar!" else "Invitació rebutjada."
                }
                .onFailure { _socialError.value = it.localizedMessage ?: "Error actualitzant el repte." }
        }
    }

    fun updateChallengeProgress(
        challenge: CloudChallengeDoc,
        completed: Int,
        correct: Int,
        timeSec: Int,
        finished: Boolean,
        onAwardFinishedPoints: ((Int) -> Unit)? = null
    ) {
        viewModelScope.launch {
            repo.updateMyChallengeProgress(challenge, completed, correct, timeSec, finished)
                .onSuccess {
                    if (finished && onAwardFinishedPoints != null) {
                        val pts = 25 + correct * 10
                        onAwardFinishedPoints(pts)
                    }
                }
                .onFailure { err ->
                    _socialError.value = err.localizedMessage ?: "No s'ha pogut actualitzar el progrés."
                }
        }
    }

    // ---- Chat & File Sharing ----
    fun openChat(peerUid: String, peerName: String) {
        val profile = publicProfiles.value.firstOrNull { it.userId == peerUid }
        _activeChatPeer.value = ActiveChatPeer(
            peerUid = peerUid,
            peerName = peerName,
            chatId = buildChatId(uid, peerUid),
            peerMascotId = profile?.mascotId ?: com.example.data.model.MascotCatalog.fallbackMascotForUid(peerUid),
            peerBlendHex = profile?.mascotBlendHex ?: "#FFFFFF"
        )
    }

    fun closeChat() {
        _activeChatPeer.value = null
    }

    fun sendTextMessage(myName: String, text: String) {
        val peer = _activeChatPeer.value ?: return
        val clean = text.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            repo.sendChatMessage(
                myName = myName,
                peerUid = peer.peerUid,
                peerName = peer.peerName,
                text = clean,
                messageType = "text"
            ).onFailure { err ->
                _socialError.value = err.localizedMessage ?: "No s'ha pogut enviar el missatge."
            }
        }
    }

    fun sendAttachmentFromUri(myName: String, uri: Uri, caption: String = "") {
        val peer = _activeChatPeer.value ?: return
        if (_isSendingAttachment.value) return
        viewModelScope.launch {
            _isSendingAttachment.value = true
            try {
                when (val encoded = ChatAttachmentHelper.encodeFromUri(appContext, uri)) {
                    is AttachmentResult.Error -> _socialError.value = encoded.message
                    is AttachmentResult.Success -> {
                        val att = encoded.attachment
                        repo.sendChatMessage(
                            myName = myName,
                            peerUid = peer.peerUid,
                            peerName = peer.peerName,
                            text = caption.trim(),
                            messageType = if (att.isImage) "image" else "file",
                            attachmentName = att.fileName,
                            attachmentMimeType = att.mimeType,
                            attachmentSizeBytes = att.sizeBytes,
                            attachmentDataBase64 = att.base64
                        ).onSuccess {
                            _socialToast.value = "Fitxer «${att.fileName}» enviat!"
                        }.onFailure { err ->
                            _socialError.value = err.localizedMessage ?: "No s'ha pogut enviar el fitxer."
                        }
                    }
                }
            } finally {
                _isSendingAttachment.value = false
            }
        }
    }

    fun openAttachment(msg: ChatMessageDoc) {
        if (msg.attachmentDataBase64.isBlank()) {
            _socialError.value = "Aquest fitxer no té contingut disponible."
            return
        }
        ChatAttachmentHelper.openAttachment(
            context = appContext,
            fileName = msg.attachmentName.ifBlank { "document" },
            mimeType = msg.attachmentMimeType,
            base64 = msg.attachmentDataBase64
        ).onFailure {
            _socialError.value = "No hi ha cap aplicació instal·lada per obrir aquest tipus de fitxer."
        }
    }

    companion object {
        fun factory(context: Context, uid: String): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val appCtx = context.applicationContext
                    return CloudSocialViewModel(
                        appContext = appCtx,
                        uid = uid,
                        repo = CloudSocialRepository(appCtx)
                    ) as T
                }
            }
    }
}
