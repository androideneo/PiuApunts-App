package com.example.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.example.ui.theme.MenuBook
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import com.example.ui.theme.Description
import com.example.ui.theme.Groups
import androidx.compose.material.icons.rounded.Home
import com.example.ui.theme.LocalFireDepartment
import com.example.ui.theme.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.cloud.attemptAutoGoogleSignIn
import com.example.data.cloud.launchInteractiveGoogleSignIn
import com.example.data.cloud.signOutFromGoogle
import com.example.data.db.UserProfileEntity
import com.example.data.model.CommercialDemoCatalog
import com.example.data.model.MascotCatalog
import com.example.notifications.PiuNotificationHelper
import com.example.ui.components.PiuBrandIcon
import com.example.ui.components.RemindersAndStreakDialog
import com.example.ui.screens.AboutProjectScreen
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ChallengesScreen
import com.example.ui.screens.CloudOnboardingDialog
import com.example.ui.screens.CommunicationScreen
import com.example.ui.screens.DailyQuizPlayScreen
import com.example.ui.screens.FriendChallengeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveCloudDuelScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MascotShopScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PlansScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialHubScreen
import com.example.ui.screens.SponsorsScreen
import com.example.ui.screens.StudyToolsScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SubjectsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.Stop
import com.example.ui.theme.Timer
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private data class MainTab(
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

private sealed interface SubScreen {
    data class SubjectDetail(val subjectId: String) : SubScreen
    data object Notes : SubScreen
    data class StudyTools(
        val subjectId: String = "math",
        val topicName: String = "General",
        val tabIndex: Int = 0
    ) : SubScreen
    data object Quiz : SubScreen
    data object Calendar : SubScreen
    data class Communication(val initialSubjectId: String? = null) : SubScreen
    data object Challenges : SubScreen
    data object FriendChallenge : SubScreen
    data object MascotShop : SubScreen
    data class Social(val initialTab: Int = 0) : SubScreen
    data object DailyQuizPlay : SubScreen
    data class LiveCloudDuel(val challengeId: String) : SubScreen
    data object Plans : SubScreen
    data object Sponsors : SubScreen
    data object Settings : SubScreen
    data object About : SubScreen
}

@Composable
fun PiuApuntsApp(
    vm: PiuApuntsViewModel,
    pendingOpenRoute: String? = null,
    pendingConversationId: String? = null,
    pendingChallengeId: String? = null,
    onConsumeOpenRoute: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val authInitialized by vm.authInitialized.collectAsStateWithLifecycle()
    val sessionEmail by vm.sessionEmail.collectAsStateWithLifecycle()
    val userProfile by vm.userProfile.collectAsStateWithLifecycle()
    val authError by vm.authError.collectAsStateWithLifecycle()
    val isEmailAuthLoading by vm.isEmailAuthLoading.collectAsStateWithLifecycle()
    val firstPasswordEmail by vm.needsFirstPasswordSetupEmail.collectAsStateWithLifecycle()
    val regDraft by vm.regDraft.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val currentAppLang = AppLanguage.fromCode(settings.languageCode)

    var firebaseUid by remember { mutableStateOf(Firebase.auth.currentUser?.uid) }
    var autoAuthChecked by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var googleError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUid = auth.currentUser?.uid
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoGoogleSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                firebaseUid = Firebase.auth.currentUser?.uid
                autoAuthChecked = true
            },
            onUnauthenticated = {
                autoAuthChecked = true
            }
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    fun triggerGoogleSignIn() {
        googleError = null
        vm.clearAuthError()
        isGoogleLoading = true
        launchInteractiveGoogleSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                isGoogleLoading = false
                firebaseUid = Firebase.auth.currentUser?.uid
            },
            onAuthError = { msg ->
                isGoogleLoading = false
                googleError = msg
            },
            onAuthCancelled = {
                isGoogleLoading = false
            }
        )
    }

    fun performFullLogout() {
        vm.setCloudProgressSyncListener(null)
        vm.setCloudLanguageSyncListener(null)
        vm.setCloudStudyAndMascotSyncListener(null)
        vm.setCloudAiSyncListeners(null, null)
        vm.setCloudWorkspaceSyncListeners(null, null, null, null, null, null, null, null, null, null, null)
        if (Firebase.auth.currentUser != null) {
            signOutFromGoogle(credentialManager, scope) {
                firebaseUid = null
                vm.clearLocalSessionOnSignOut()
            }
        } else {
            vm.logout()
        }
    }

    if (!authInitialized || !autoAuthChecked) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PiuBrandIcon(size = 72.dp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "PiuApunts",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(18.dp))
                CircularProgressIndicator(color = LocalPiuExtras.current.actionTeal)
            }
        }
        return
    }

    val activeUid = firebaseUid
    if (activeUid != null && !isEmailAuthLoading) {
        key(activeUid) {
            val cloudVm: CloudSocialViewModel = viewModel(
                key = "cloud_$activeUid",
                factory = CloudSocialViewModel.factory(context, activeUid)
            )
            val accountLoaded by cloudVm.accountLoaded.collectAsStateWithLifecycle()
            val needsOnboarding by cloudVm.needsOnboarding.collectAsStateWithLifecycle()
            val myAccount by cloudVm.myAccount.collectAsStateWithLifecycle()
            val isSavingOnboarding by cloudVm.isSavingOnboarding.collectAsStateWithLifecycle()
            val socialError by cloudVm.socialError.collectAsStateWithLifecycle()
            val socialToast by cloudVm.socialToast.collectAsStateWithLifecycle()
            val cloudAiMessages by cloudVm.cloudAiMessages.collectAsStateWithLifecycle()
            val cloudWorkspace by cloudVm.cloudWorkspace.collectAsStateWithLifecycle()

            LaunchedEffect(socialToast) {
                val msg = socialToast ?: return@LaunchedEffect
                snackbarHostState.showSnackbar(msg)
                cloudVm.clearToast()
            }

            LaunchedEffect(myAccount) {
                val acc = myAccount ?: return@LaunchedEffect
                vm.ensureLocalSessionForCloudUser(acc)
            }

            LaunchedEffect(cloudAiMessages, userProfile?.email) {
                if (userProfile != null && cloudAiMessages.isNotEmpty()) {
                    vm.hydrateCloudAiMessages(cloudAiMessages)
                }
            }

            LaunchedEffect(cloudWorkspace, userProfile?.email) {
                val bundle = cloudWorkspace ?: return@LaunchedEffect
                if (userProfile != null) {
                    vm.hydrateCloudWorkspace(bundle)
                }
            }

            DisposableEffect(cloudVm) {
                cloudVm.setDuelSettlementHandler { delta ->
                    vm.applyExternalCloudPointsDelta(delta)
                }
                vm.setCloudProgressSyncListener { points, streak, today, weeklyCsv, lastActiveDateKey ->
                    cloudVm.syncProgressFromLocal(points, streak, today, weeklyCsv, lastActiveDateKey)
                }
                vm.setCloudLanguageSyncListener { code ->
                    cloudVm.syncLanguageToCloud(code)
                }
                vm.setCloudStudyAndMascotSyncListener { mascotId, unlockedCsv, blendHex, purchasedColorsCsv, streakFreezers, dailyStudyMinutes, completedStudyDatesCsv, hiddenSubjectIdsCsv ->
                    val current = userProfile
                    if (current != null) {
                        cloudVm.syncStudyAndMascotToCloud(
                            mascotId = mascotId,
                            unlockedMascotIdsCsv = unlockedCsv,
                            blendHex = blendHex,
                            purchasedColorHexesCsv = purchasedColorsCsv,
                            streakFreezers = streakFreezers,
                            dailyStudyMinutes = dailyStudyMinutes,
                            completedStudyDatesCsv = completedStudyDatesCsv,
                            hiddenSubjectIdsCsv = hiddenSubjectIdsCsv,
                            displayName = current.fullName,
                            level = current.level,
                            school = current.school,
                            email = current.email
                        )
                    }
                }
                vm.setCloudAiSyncListeners(
                    onSave = { msgId, convId, convTitle, subjId, topic, role, content, srcDoc, deep, ts ->
                        cloudVm.saveCloudAiMessage(
                            messageId = msgId,
                            conversationId = convId,
                            conversationTitle = convTitle,
                            subjectId = subjId,
                            topicName = topic,
                            role = role,
                            content = content,
                            sourceDocName = srcDoc,
                            usedDeepThinking = deep,
                            createdAtMs = ts
                        )
                    },
                    onDelete = { convId ->
                        cloudVm.deleteCloudConversation(convId)
                    }
                )
                vm.setCloudWorkspaceSyncListeners(
                    onSaveNote = { note ->
                        cloudVm.syncNoteToCloud(
                            noteId = "note_${note.createdAt}",
                            subjectId = note.subjectId,
                            topicName = note.topicName,
                            fileName = note.fileName,
                            fileType = note.fileType,
                            extractedText = note.extractedText,
                            sizeBytes = note.sizeBytes,
                            isBookmarked = note.isBookmarked,
                            createdAtMs = note.createdAt
                        )
                    },
                    onDeleteNote = { noteId -> cloudVm.deleteNoteFromCloud(noteId) },
                    onSaveArtifact = { art ->
                        cloudVm.syncArtifactToCloud(
                            artifactId = art.cloudId,
                            subjectId = art.subjectId,
                            topicName = art.topicName,
                            artifactType = art.artifactType,
                            title = art.title,
                            contentJson = art.contentJson,
                            updatedAtMs = art.updatedAt
                        )
                    },
                    onDeleteArtifact = { artId -> cloudVm.deleteArtifactFromCloud(artId) },
                    onSaveSubject = { subj ->
                        cloudVm.syncCustomSubjectToCloud(
                            subjectId = subj.subjectId,
                            name = subj.name,
                            shortName = subj.shortName,
                            colorHex = subj.colorHex,
                            topicsCsv = subj.topicsCsv,
                            createdAtMs = subj.createdAt
                        )
                    },
                    onDeleteSubject = { subjId -> cloudVm.deleteCustomSubjectFromCloud(subjId) },
                    onSaveTask = { task ->
                        cloudVm.syncTaskToCloud(
                            taskId = "task_${task.createdAt}",
                            subjectId = task.subjectId,
                            title = task.title,
                            description = task.description,
                            dueDateMillis = task.dueDateMillis,
                            priority = task.priority,
                            status = task.status
                        )
                    },
                    onDeleteTask = { taskId -> cloudVm.deleteTaskFromCloud(taskId) },
                    onSaveEvent = { ev ->
                        cloudVm.syncEventToCloud(
                            eventId = "ev_${ev.dateMillis}_${ev.title.hashCode()}",
                            subjectId = ev.subjectId,
                            title = ev.title,
                            description = ev.description,
                            eventType = ev.type,
                            dateMillis = ev.dateMillis,
                            timeLabel = ev.timeLabel
                        )
                    },
                    onDeleteEvent = { evId -> cloudVm.deleteEventFromCloud(evId) },
                    onSaveTeacherMsg = { msgId, subjId, role, text, ts ->
                        cloudVm.syncTeacherMessageToCloud(
                            messageId = msgId,
                            subjectId = subjId,
                            senderRole = role,
                            text = text,
                            createdAtMs = ts
                        )
                    }
                )
                onDispose {
                    cloudVm.setDuelSettlementHandler(null)
                    vm.setCloudProgressSyncListener(null)
                    vm.setCloudLanguageSyncListener(null)
                    vm.setCloudStudyAndMascotSyncListener(null)
                    vm.setCloudAiSyncListeners(null, null)
                    vm.setCloudWorkspaceSyncListeners(null, null, null, null, null, null, null, null, null, null, null)
                }
            }

            val currentUser = userProfile
            when {
                !accountLoaded -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = LocalPiuExtras.current.actionTeal)
                            Spacer(Modifier.height(12.dp))
                            Text("Carregant el teu compte al núvol...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                needsOnboarding -> {
                    val fbUser = Firebase.auth.currentUser
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        CloudOnboardingDialog(
                            initialEmail = fbUser?.email.orEmpty(),
                            initialDisplayName = fbUser?.displayName.orEmpty(),
                            currentLanguage = currentAppLang,
                            onSelectLanguage = { vm.setLanguage(it.code) },
                            isSaving = isSavingOnboarding,
                            error = socialError,
                            onComplete = { fn, ln, level, school, schoolLoc, muni, comarca, subjects, dailyMinutes ->
                                cloudVm.completeOnboarding(
                                    email = fbUser?.email.orEmpty(),
                                    firstName = fn,
                                    lastName = ln,
                                    level = level,
                                    school = school,
                                    municipality = muni,
                                    comarca = comarca,
                                    schoolLocation = schoolLoc,
                                    languageCode = currentAppLang.code,
                                    selectedSubjects = subjects,
                                    dailyStudyMinutes = dailyMinutes
                                ) { createdAccount ->
                                    vm.ensureLocalSessionForCloudUser(createdAccount)
                                }
                            }
                        )
                    }
                }
                currentUser == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = LocalPiuExtras.current.actionTeal)
                    }
                }
                else -> {
                    AuthenticatedMainShell(
                        vm = vm,
                        cloudVm = cloudVm,
                        user = currentUser,
                        snackbarHostState = snackbarHostState,
                        pendingOpenRoute = pendingOpenRoute,
                        pendingConversationId = pendingConversationId,
                        pendingChallengeId = pendingChallengeId,
                        onConsumeOpenRoute = onConsumeOpenRoute,
                        onRequestGoogleSignIn = ::triggerGoogleSignIn,
                        onLogout = ::performFullLogout
                    )
                }
            }
        }
        return
    }

    var showRegister by rememberSaveable { mutableStateOf(false) }

    if (sessionEmail == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            AnimatedContent(
                targetState = showRegister,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "auth_switch"
            ) { isRegister ->
                if (isRegister) {
                    RegisterScreen(
                        draft = regDraft,
                        authError = authError,
                        isLoading = isEmailAuthLoading,
                        onUpdateDraft = vm::updateRegistrationDraft,
                        onValidateStep = vm::validateRegistrationStep,
                        onSendVerificationCode = vm::sendRegistrationVerificationCode,
                        onCompleteRegistration = {
                            vm.completeRegistration { showRegister = false }
                        },
                        onBackToLogin = {
                            vm.clearAuthError()
                            showRegister = false
                        }
                    )
                } else {
                    LoginScreen(
                        authError = googleError ?: authError,
                        isGoogleLoading = isGoogleLoading,
                        isEmailLoading = isEmailAuthLoading,
                        firstPasswordEmail = firstPasswordEmail,
                        currentLanguage = currentAppLang,
                        onSelectLanguage = { vm.setLanguage(it.code) },
                        onGoogleSignIn = ::triggerGoogleSignIn,
                        onLogin = vm::login,
                        onSendPasswordReset = vm::sendPasswordReset,
                        onSetFirstPassword = vm::completeFirstTimePassword,
                        onDismissFirstPassword = vm::dismissFirstPasswordSetup,
                        onClearError = {
                            googleError = null
                            vm.clearAuthError()
                        },
                        onNavigateToRegister = {
                            googleError = null
                            vm.clearAuthError()
                            showRegister = true
                        }
                    )
                }
            }
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
        return
    }

    val currentUser = userProfile
    if (currentUser == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = LocalPiuExtras.current.actionTeal)
        }
        return
    }

    AuthenticatedMainShell(
        vm = vm,
        cloudVm = null,
        user = currentUser,
        snackbarHostState = snackbarHostState,
        pendingOpenRoute = pendingOpenRoute,
        pendingConversationId = pendingConversationId,
        pendingChallengeId = pendingChallengeId,
        onConsumeOpenRoute = onConsumeOpenRoute,
        onRequestGoogleSignIn = ::triggerGoogleSignIn,
        onLogout = ::performFullLogout
    )
}

@Composable
private fun AuthenticatedMainShell(
    vm: PiuApuntsViewModel,
    cloudVm: CloudSocialViewModel?,
    user: UserProfileEntity,
    snackbarHostState: SnackbarHostState,
    pendingOpenRoute: String?,
    pendingConversationId: String?,
    pendingChallengeId: String?,
    onConsumeOpenRoute: () -> Unit,
    onRequestGoogleSignIn: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val notes by vm.notes.collectAsStateWithLifecycle()
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val events by vm.events.collectAsStateWithLifecycle()
    val quizResults by vm.quizResults.collectAsStateWithLifecycle()
    val aiMessages by vm.aiMessages.collectAsStateWithLifecycle()
    val teacherMessages by vm.teacherMessages.collectAsStateWithLifecycle()
    val challenges by vm.challenges.collectAsStateWithLifecycle()
    val achievements by vm.achievements.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val strings = LocalAppStrings.current
    val mainTabs = remember(strings) {
        listOf(
            MainTab(strings.navHome, Icons.Rounded.Home, "nav_home"),
            MainTab(strings.navSubjects, Icons.AutoMirrored.Rounded.MenuBook, "nav_subjects"),
            MainTab(strings.navTasks, Icons.Rounded.CheckCircle, "nav_tasks"),
            MainTab(strings.navAiStudio, Icons.Rounded.AutoAwesome, "nav_ai_studio"),
            MainTab(strings.navProfile, Icons.Rounded.Person, "nav_profile")
        )
    }

    val activeConversationId by vm.activeConversationId.collectAsStateWithLifecycle()
    val aiSelectedSubjectId by vm.aiSelectedSubjectId.collectAsStateWithLifecycle()
    val aiSelectedTopic by vm.aiSelectedTopic.collectAsStateWithLifecycle()
    val aiSelectedNoteIds by vm.aiSelectedNoteIds.collectAsStateWithLifecycle()
    val deepThinkingEnabled by vm.deepThinkingEnabled.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val activeQuiz by vm.activeQuiz.collectAsStateWithLifecycle()
    val isGeneratingAiQuiz by vm.isGeneratingAiQuiz.collectAsStateWithLifecycle()
    val studyArtifacts by vm.studyArtifacts.collectAsStateWithLifecycle()
    val customSubjects by vm.customSubjects.collectAsStateWithLifecycle()
    val typingTeacherSubjectIds by vm.typingTeacherSubjectIds.collectAsStateWithLifecycle()
    val activeOpenChallenge by vm.activeOpenChallenge.collectAsStateWithLifecycle()
    val isGeneratingOpenChallenge by vm.isGeneratingOpenChallenge.collectAsStateWithLifecycle()
    val isEvaluatingOpenChallenge by vm.isEvaluatingOpenChallenge.collectAsStateWithLifecycle()
    val lastOpenChallengeResult by vm.lastOpenChallengeResult.collectAsStateWithLifecycle()
    val isStudySessionActive by vm.isStudySessionActive.collectAsStateWithLifecycle()
    val focusTotalSeconds by vm.focusTotalSeconds.collectAsStateWithLifecycle()
    val focusRemainingSeconds by vm.focusRemainingSeconds.collectAsStateWithLifecycle()
    val showFocusDndDialog by vm.showFocusDndDialog.collectAsStateWithLifecycle()
    val focusCompletionSummary by vm.focusCompletionSummary.collectAsStateWithLifecycle()
    val isGeneratingArtifact by vm.isGeneratingArtifact.collectAsStateWithLifecycle()
    val isPlanningCalendarAi by vm.isPlanningCalendarAi.collectAsStateWithLifecycle()

    val publicProfiles = cloudVm?.publicProfiles?.collectAsStateWithLifecycle()?.value.orEmpty()
    val friendRequests = cloudVm?.friendRequests?.collectAsStateWithLifecycle()?.value.orEmpty()
    val chatRooms = cloudVm?.chatRooms?.collectAsStateWithLifecycle()?.value.orEmpty()
    val activeChatPeer = cloudVm?.activeChatPeer?.collectAsStateWithLifecycle()?.value
    val activeChatMessages = cloudVm?.activeChatMessages?.collectAsStateWithLifecycle()?.value.orEmpty()
    val dailyChallenge = cloudVm?.dailyChallenge?.collectAsStateWithLifecycle()?.value
    val dailySubmissions = cloudVm?.dailySubmissions?.collectAsStateWithLifecycle()?.value.orEmpty()
    val myCloudChallenges = cloudVm?.myChallenges?.collectAsStateWithLifecycle()?.value.orEmpty()
    val isGeneratingDaily = cloudVm?.isGeneratingDaily?.collectAsStateWithLifecycle()?.value ?: false
    val isSendingAttachment = cloudVm?.isSendingAttachment?.collectAsStateWithLifecycle()?.value ?: false
    val socialError = cloudVm?.socialError?.collectAsStateWithLifecycle()?.value

    val pendingSocialCount = if (cloudVm != null) {
        friendRequests.count { it.toUid == cloudVm.uid && it.status == "pending" } +
            myCloudChallenges.count { it.opponentId == cloudVm.uid && it.status == "pending" }
    } else 0

    var hasNotifPermission by remember {
        mutableStateOf(PiuNotificationHelper.hasNotificationPermission(context))
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            PiuNotificationHelper.scheduleDailyStreakReminder(context, settings.notifyDailyStudy, user.streakDays)
            vm.showToast("Notificacions activades!")
        } else {
            vm.showToast("Pots activar les notificacions més tard des de Configuració.")
        }
    }

    LaunchedEffect(settings.notifyDailyStudy, user.streakDays) {
        PiuNotificationHelper.scheduleDailyStreakReminder(context, settings.notifyDailyStudy, user.streakDays)
    }
    LaunchedEffect(settings.notifySocial, cloudVm) {
        cloudVm?.setNotifySocialEnabled(settings.notifySocial)
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { mainTabs.size })
    val scope = rememberCoroutineScope()
    var activeSubScreen by remember { mutableStateOf<SubScreen?>(null) }
    var showRemindersDialog by remember { mutableStateOf(false) }
    var showGoogleRequiredDialog by remember { mutableStateOf(false) }

    fun openSubScreenGuarded(target: SubScreen) {
        val isDistracting = when (target) {
            SubScreen.MascotShop,
            SubScreen.Settings,
            is SubScreen.Social,
            SubScreen.Plans,
            SubScreen.Sponsors,
            SubScreen.FriendChallenge -> true
            else -> false
        }
        if (isStudySessionActive && isDistracting) {
            vm.showToast("Mode estudi actiu: bloquejat fins acabar els ${user.dailyStudyMinutes} min")
            return
        }
        activeSubScreen = target
    }

    fun openSocial(tab: Int = 0) {
        if (isStudySessionActive) {
            vm.showToast("Mode estudi actiu: els xats i distraccions estan bloquejats fins acabar els ${user.dailyStudyMinutes} min")
            return
        }
        if (cloudVm == null) {
            showGoogleRequiredDialog = true
        } else {
            activeSubScreen = SubScreen.Social(tab)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppInForeground by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> isAppInForeground = true
                Lifecycle.Event.ON_STOP -> isAppInForeground = false
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            vm.setUiVisibility(appInForeground = false, aiStudioVisible = false)
        }
    }
    LaunchedEffect(isAppInForeground, pagerState.currentPage, activeSubScreen) {
        vm.setUiVisibility(
            appInForeground = isAppInForeground,
            aiStudioVisible = isAppInForeground && pagerState.currentPage == 3 && activeSubScreen == null
        )
    }

    LaunchedEffect(pendingOpenRoute, pendingConversationId, pendingChallengeId, cloudVm) {
        when (pendingOpenRoute) {
            "daily_challenge", "social_challenges" -> {
                openSocial(2)
                onConsumeOpenRoute()
            }
            "challenge_link" -> {
                val cid = pendingChallengeId
                if (cid.isNullOrBlank()) {
                    onConsumeOpenRoute()
                } else if (cloudVm == null) {
                    showGoogleRequiredDialog = true
                    onConsumeOpenRoute()
                } else {
                    cloudVm.joinChallengeById(cid, user.fullName) { joinedId ->
                        activeSubScreen = SubScreen.LiveCloudDuel(joinedId)
                    }
                    onConsumeOpenRoute()
                }
            }
            "social_friends" -> {
                openSocial(0)
                onConsumeOpenRoute()
            }
            "ai_studio" -> {
                if (!pendingConversationId.isNullOrBlank()) {
                    vm.openConversation(pendingConversationId)
                }
                activeSubScreen = null
                scope.launch { pagerState.animateScrollToPage(3) }
                onConsumeOpenRoute()
            }
            "ai_quiz" -> {
                if (activeQuiz != null) {
                    activeSubScreen = SubScreen.Quiz
                }
                onConsumeOpenRoute()
            }
        }
    }

    if (showGoogleRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showGoogleRequiredDialog = false },
            icon = { Icon(Icons.Rounded.Groups, contentDescription = null) },
            title = { Text("Connecta amb Google per al núvol") },
            text = {
                Text("Per afegir companys reals, enviar arxius pel xat, jugar al test diari amb IA i rebre invitacions en directe, inicia sessió amb qualsevol compte de Google.")
            },
            confirmButton = {
                Button(onClick = {
                    showGoogleRequiredDialog = false
                    onRequestGoogleSignIn()
                }) {
                    Text("Continua amb Google")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleRequiredDialog = false }) { Text("Ara no") }
            }
        )
    }

    fun navigateToTab(index: Int) {
        activeSubScreen = null
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    fun openAiStudio(subjectId: String?) {
        if (subjectId != null) vm.selectAiSubject(subjectId)
        activeSubScreen = null
        scope.launch { pagerState.animateScrollToPage(3) }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 600.dp

        val pagerContent: @Composable (Modifier) -> Unit = { mod ->
            Column(modifier = mod) {
                if (isStudySessionActive) {
                    val mins = focusRemainingSeconds / 60
                    val secs = focusRemainingSeconds % 60
                    val formattedTime = String.format("%02d:%02d", mins, secs)
                    Surface(
                        color = LocalPiuExtras.current.turquoiseSoft,
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = LocalPiuExtras.current.actionTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "Mode estudi actiu · $formattedTime restants",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = vm::stopStudySessionEarly) {
                                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(16.dp), tint = PiuCoral)
                                Spacer(Modifier.width(4.dp))
                                Text("Aturar", color = PiuCoral)
                            }
                        }
                    }
                }
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    userScrollEnabled = activeSubScreen == null
                ) { page ->
                    val currentPlan = CommercialDemoCatalog.planById(settings.selectedPlanId)
                    when (page) {
                        0 -> HomeScreen(
                            user = user,
                            notes = notes,
                            tasks = tasks,
                            events = events,
                            challenges = challenges,
                            customSubjects = customSubjects,
                            isStudySessionActive = isStudySessionActive,
                            focusTotalSeconds = focusTotalSeconds,
                            focusRemainingSeconds = focusRemainingSeconds,
                            showFocusDndDialog = showFocusDndDialog,
                            focusCompletionSummary = focusCompletionSummary,
                            onRequestStartFocus = vm::requestStartStudySession,
                            onDismissFocusDndDialog = vm::dismissFocusDndDialog,
                            onConfirmStartFocus = vm::confirmStartStudySession,
                            onStopFocusEarly = vm::stopStudySessionEarly,
                            onDismissFocusCompletion = vm::dismissFocusCompletion,
                            onOpenSubject = { subjectId -> activeSubScreen = SubScreen.SubjectDetail(subjectId) },
                            onOpenAllSubjects = { navigateToTab(1) },
                            onOpenNotes = { activeSubScreen = SubScreen.Notes },
                            onOpenAiStudio = { subjectId -> openAiStudio(subjectId) },
                            onStartQuiz = { subjectId ->
                                vm.startSubjectQuiz(subjectId)
                                activeSubScreen = SubScreen.Quiz
                            },
                            onOpenStudyTools = { activeSubScreen = SubScreen.StudyTools() },
                            onOpenCalendar = { activeSubScreen = SubScreen.Calendar },
                            onOpenTasks = { navigateToTab(2) },
                            onOpenCommunication = { activeSubScreen = SubScreen.Communication(null) },
                            onOpenChallenges = { activeSubScreen = SubScreen.Challenges },
                            onOpenSocial = { openSocial(0) },
                            onOpenReminders = { showRemindersDialog = true },
                            onOpenSponsors = { openSubScreenGuarded(SubScreen.Sponsors) },
                            showSponsorBanner = settings.showSponsorBanner,
                            onToggleTask = vm::toggleTaskCompleted
                        )
                        1 -> SubjectsScreen(
                            notes = notes,
                            tasks = tasks,
                            hiddenSubjectIds = user.hiddenSubjectIds,
                            customSubjects = customSubjects,
                            onToggleSubjectVisibility = vm::toggleSubjectVisibility,
                            onCreateCustomSubject = vm::createCustomSubject,
                            onSelectSubject = { subjectId -> activeSubScreen = SubScreen.SubjectDetail(subjectId) }
                        )
                        2 -> TasksScreen(
                            tasks = tasks,
                            customSubjects = customSubjects,
                            onAddTask = vm::addTask,
                            onUpdateTask = vm::updateTask,
                            onToggleCompleted = vm::toggleTaskCompleted,
                            onDeleteTask = vm::deleteTask
                        )
                        3 -> AiStudioScreen(
                            notes = notes,
                            allMessages = aiMessages,
                            activeConversationId = activeConversationId,
                            selectedSubjectId = aiSelectedSubjectId,
                            selectedTopic = aiSelectedTopic,
                            selectedNoteIds = aiSelectedNoteIds,
                            deepThinkingEnabled = deepThinkingEnabled,
                            aiState = aiState,
                            isGeneratingQuiz = isGeneratingAiQuiz,
                            isCloudSynced = cloudVm != null,
                            customSubjects = customSubjects,
                            onSelectSubject = vm::selectAiSubject,
                            onTopicChange = vm::setAiTopic,
                            onToggleNote = vm::toggleAiNoteSelection,
                            onClearNotes = vm::clearAiNotesSelection,
                            onImportNoteForAi = { uri, subjId, topic ->
                                vm.importNoteFromUri(uri, subjId, topic, selectForAi = true)
                            },
                            onToggleDeepThinking = vm::setDeepThinkingEnabled,
                            onSendPrompt = vm::askAiAssistant,
                            onNewConversation = vm::startNewConversation,
                            onOpenConversation = vm::openConversation,
                            onDeleteConversation = vm::deleteConversation,
                            onSaveToNotes = vm::saveAiSummaryToNotes,
                            onCopyFeedback = vm::showToast,
                            planName = currentPlan.name,
                            aiUsageToday = settings.aiUsageCountToday,
                            aiDailyLimit = currentPlan.simulatedAiDailyLimit,
                            onOpenPlans = { openSubScreenGuarded(SubScreen.Plans) },
                            onGenerateAiQuiz = { subjectId, selectedDocs ->
                                vm.generateAndStartAiQuiz(subjectId, selectedDocs) {
                                    activeSubScreen = SubScreen.Quiz
                                }
                            }
                        )
                        4 -> ProfileScreen(
                            user = user,
                            notesCount = notes.size,
                            completedQuizzesCount = quizResults.size,
                            currentPlanName = currentPlan.name,
                            showSponsorBanner = settings.showSponsorBanner,
                            equippedMascotId = settings.selectedMascotId,
                            mascotBlendColorArgb = settings.mascotBlendColorArgb,
                            onOpenSettings = { openSubScreenGuarded(SubScreen.Settings) },
                            onOpenNotes = { activeSubScreen = SubScreen.Notes },
                            onOpenStudyTools = { activeSubScreen = SubScreen.StudyTools() },
                            onOpenCalendar = { activeSubScreen = SubScreen.Calendar },
                            onOpenCommunication = { activeSubScreen = SubScreen.Communication(null) },
                            onOpenChallenges = { activeSubScreen = SubScreen.Challenges },
                            onOpenMascotShop = { openSubScreenGuarded(SubScreen.MascotShop) },
                            onOpenSocial = { openSocial(0) },
                            onOpenFriendChallenge = { openSubScreenGuarded(SubScreen.FriendChallenge) },
                            onOpenPlans = { openSubScreenGuarded(SubScreen.Plans) },
                            onOpenSponsors = { openSubScreenGuarded(SubScreen.Sponsors) },
                            onOpenAbout = { activeSubScreen = SubScreen.About },
                            onLogout = {
                                activeSubScreen = null
                                onLogout()
                            }
                        )
                    }
                }
            }
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surface,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                        ) {
                            PiuBrandIcon(size = 38.dp)
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = LocalPiuExtras.current.yellowSoft,
                                modifier = Modifier.clickable { activeSubScreen = SubScreen.Challenges }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = "Ratxa", tint = PiuCoral, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("${user.streakDays}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = LocalPiuExtras.current.onYellowSoft)
                                }
                            }
                        }
                    }
                ) {
                    mainTabs.forEachIndexed { idx, tab ->
                        val selected = pagerState.currentPage == idx && activeSubScreen == null
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(idx) },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationRailItemDefaults.colors(
                                indicatorColor = LocalPiuExtras.current.yellowSoft,
                                selectedIconColor = LocalPiuExtras.current.onYellowSoft,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.fillMaxHeight().width(1.dp), color = MaterialTheme.colorScheme.outlineVariant)
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    topBar = {
                        MainTopBar(
                            title = mainTabs[pagerState.currentPage].title,
                            streakDays = user.streakDays,
                            pendingTasksCount = tasks.count { it.status != "Completada" },
                            pendingSocialCount = pendingSocialCount,
                            showBrandIcon = false,
                            onOpenSocial = { openSocial(0) },
                            onOpenReminders = { showRemindersDialog = true },
                            onOpenNotes = { activeSubScreen = SubScreen.Notes },
                            onOpenCalendar = { activeSubScreen = SubScreen.Calendar },
                            onOpenChallenges = { activeSubScreen = SubScreen.Challenges }
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    pagerContent(Modifier.fillMaxSize().padding(innerPadding))
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    MainTopBar(
                        title = mainTabs[pagerState.currentPage].title,
                        streakDays = user.streakDays,
                        pendingTasksCount = tasks.count { it.status != "Completada" },
                        pendingSocialCount = pendingSocialCount,
                        showBrandIcon = true,
                        onOpenSocial = { openSocial(0) },
                        onOpenReminders = { showRemindersDialog = true },
                        onOpenNotes = { activeSubScreen = SubScreen.Notes },
                        onOpenCalendar = { activeSubScreen = SubScreen.Calendar },
                        onOpenChallenges = { activeSubScreen = SubScreen.Challenges }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        mainTabs.forEachIndexed { idx, tab ->
                            val selected = pagerState.currentPage == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(idx) },
                                icon = { Icon(tab.icon, contentDescription = tab.title) },
                                label = { Text(tab.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = LocalPiuExtras.current.yellowSoft,
                                    selectedIconColor = LocalPiuExtras.current.onYellowSoft,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                },
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { innerPadding ->
                pagerContent(Modifier.fillMaxSize().padding(innerPadding))
            }
        }

        // Secondary Sub-Screen Overlay
        val sub = activeSubScreen
        if (sub != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                when (sub) {
                    is SubScreen.SubjectDetail -> SubjectDetailScreen(
                        subjectId = sub.subjectId,
                        notes = notes,
                        tasks = tasks,
                        customSubject = customSubjects.firstOrNull { it.subjectId == sub.subjectId },
                        isHidden = sub.subjectId in user.hiddenSubjectIds,
                        onToggleVisibility = { vm.toggleSubjectVisibility(sub.subjectId) },
                        onAddCustomTopic = { topicTitle -> vm.addTopicToCustomSubject(sub.subjectId, topicTitle) },
                        onDeleteCustomSubject = {
                            vm.deleteCustomSubject(sub.subjectId)
                            activeSubScreen = null
                        },
                        onOpenStudyTools = { sId, topic, tabIdx ->
                            activeSubScreen = SubScreen.StudyTools(sId, topic, tabIdx)
                        },
                        onBack = { activeSubScreen = null },
                        onStartQuiz = { subjectId ->
                            vm.startSubjectQuiz(subjectId)
                            activeSubScreen = SubScreen.Quiz
                        },
                        onOpenAiForSubject = { subjectId -> openAiStudio(subjectId) },
                        onOpenTeacherChat = { subjectId -> activeSubScreen = SubScreen.Communication(subjectId) },
                        onOpenNotesScreen = { activeSubScreen = SubScreen.Notes },
                        onToggleTask = vm::toggleTaskCompleted
                    )
                    SubScreen.Notes -> NotesScreen(
                        notes = notes,
                        customSubjects = customSubjects,
                        onBack = { activeSubScreen = null },
                        onImportUri = { uri, subj, topic -> vm.importNoteFromUri(uri, subj, topic, selectForAi = false) },
                        onAddTextNote = vm::addTextNote,
                        onRenameNote = vm::renameNote,
                        onToggleBookmark = vm::toggleBookmarkNote,
                        onDeleteNote = vm::deleteNote,
                        onAskAiWithNote = { note, prompt ->
                            vm.selectAiSubject(note.subjectId)
                            vm.selectSingleAiNote(note.id)
                            activeSubScreen = null
                            scope.launch { pagerState.animateScrollToPage(3) }
                            vm.askAiAssistant(prompt)
                        },
                        onGenerateQuizFromNote = { note ->
                            vm.generateAndStartAiQuiz(note.subjectId, listOf(note)) {
                                activeSubScreen = SubScreen.Quiz
                            }
                        }
                    )
                    is SubScreen.StudyTools -> StudyToolsScreen(
                        initialSubjectId = sub.subjectId,
                        initialTopic = sub.topicName,
                        initialTabIndex = sub.tabIndex,
                        customSubjects = customSubjects,
                        notes = notes,
                        artifacts = studyArtifacts,
                        isGeneratingAi = isGeneratingArtifact,
                        onGenerateAiArtifact = vm::generateAiStudyArtifact,
                        onSaveArtifact = vm::saveStudyArtifact,
                        onDeleteArtifact = vm::deleteStudyArtifact,
                        onBack = { activeSubScreen = null }
                    )
                    SubScreen.Quiz -> {
                        val session = activeQuiz
                        if (session != null) {
                            QuizScreen(
                                session = session,
                                customSubjects = customSubjects,
                                onSelectOption = vm::selectQuizOption,
                                onCheckAnswer = vm::checkQuizAnswer,
                                onNextQuestion = vm::nextQuizQuestion,
                                onExit = { activeSubScreen = null },
                                onRetry = { vm.startSubjectQuiz(session.subjectId) },
                                onOpenSubjectNotes = { activeSubScreen = SubScreen.Notes }
                            )
                        } else {
                            activeSubScreen = null
                        }
                    }
                    SubScreen.Calendar -> CalendarScreen(
                        events = events,
                        tasks = tasks,
                        completedStudyDates = user.completedStudyDates,
                        customSubjects = customSubjects,
                        isPlanningWithAi = isPlanningCalendarAi,
                        onAiPlanCalendar = vm::generateCalendarEventsWithAi,
                        onBack = { activeSubScreen = null },
                        onAddEvent = vm::addEvent,
                        onUpdateEvent = vm::updateEvent,
                        onDeleteEvent = vm::deleteEvent,
                        onToggleTask = vm::toggleTaskCompleted
                    )
                    is SubScreen.Communication -> CommunicationScreen(
                        messages = teacherMessages,
                        initialSubjectId = sub.initialSubjectId,
                        customSubjects = customSubjects,
                        hiddenSubjectIds = user.hiddenSubjectIds,
                        typingSubjectIds = typingTeacherSubjectIds,
                        onBack = { activeSubScreen = null },
                        onMarkRead = vm::markTeacherConversationRead,
                        onSendMessage = vm::sendTeacherMessage
                    )
                    SubScreen.Challenges -> ChallengesScreen(
                        user = user,
                        challenges = challenges,
                        achievements = achievements,
                        notes = notes,
                        customSubjects = customSubjects,
                        activeOpenChallenge = activeOpenChallenge,
                        isGeneratingOpenChallenge = isGeneratingOpenChallenge,
                        isEvaluatingOpenChallenge = isEvaluatingOpenChallenge,
                        lastOpenChallengeResult = lastOpenChallengeResult,
                        streakShields = settings.streakShields,
                        onGenerateOpenChallenge = vm::generateOpenChallenge,
                        onSubmitOpenChallengeAnswer = vm::submitOpenChallengeAnswer,
                        onDismissOpenChallenge = vm::dismissOpenChallenge,
                        onOpenMascotShop = { openSubScreenGuarded(SubScreen.MascotShop) },
                        onOpenFriendChallenge = { openSubScreenGuarded(SubScreen.FriendChallenge) },
                        onOpenRealChallenges = { openSocial(2) },
                        onBack = { activeSubScreen = null }
                    )
                    SubScreen.FriendChallenge -> FriendChallengeScreen(
                        userName = user.firstName,
                        onChallengeCompleted = vm::applyExternalCloudPointsDelta,
                        onBack = { activeSubScreen = SubScreen.Challenges }
                    )
                    SubScreen.MascotShop -> MascotShopScreen(
                        points = user.points,
                        streakDays = user.streakDays,
                        streakShields = settings.streakShields,
                        selectedMascotId = settings.selectedMascotId,
                        unlockedMascotIds = MascotCatalog.parseUnlockedIds(settings.unlockedMascotIdsCsv),
                        blendColorArgb = settings.mascotBlendColorArgb,
                        purchasedColorHexesCsv = settings.purchasedColorHexesCsv,
                        selectedMascotFrame = settings.mascotFrame,
                        onSelectMascot = vm::selectMascot,
                        onUnlockMascot = vm::unlockMascot,
                        onSelectOrBuyColor = vm::selectOrBuyPaletteColor,
                        onSelectMascotFrame = vm::setMascotFrame,
                        onBuyStreakShield = vm::buyStreakShield,
                        onBack = { activeSubScreen = null }
                    )
                    is SubScreen.Social -> {
                        if (cloudVm == null) {
                            activeSubScreen = null
                        } else {
                            SocialHubScreen(
                                myUid = cloudVm.uid,
                                myDisplayName = user.fullName,
                                todayDateKey = cloudVm.todayDateKey,
                                initialTab = sub.initialTab,
                                publicProfiles = publicProfiles,
                                friendRequests = friendRequests,
                                chatRooms = chatRooms,
                                activeChatPeer = activeChatPeer,
                                activeChatMessages = activeChatMessages,
                                dailyChallenge = dailyChallenge,
                                dailySubmissions = dailySubmissions,
                                myChallenges = myCloudChallenges,
                                isGeneratingDaily = isGeneratingDaily,
                                isSendingAttachment = isSendingAttachment,
                                socialError = socialError,
                                onClearError = cloudVm::clearError,
                                onSendFriendRequest = { target -> cloudVm.sendFriendRequest(user.fullName, target) },
                                onAddFriendByEmail = { emailInput -> cloudVm.addFriendByEmail(user.fullName, emailInput) },
                                onStartChatByEmail = { emailInput ->
                                    cloudVm.findAndOpenChatByEmail(emailInput) { _, _, _ -> }
                                },
                                onRespondFriendRequest = cloudVm::respondFriendRequest,
                                onRemoveFriendship = cloudVm::removeFriendship,
                                onOpenChat = cloudVm::openChat,
                                onCloseChat = cloudVm::closeChat,
                                onSendTextMessage = { text -> cloudVm.sendTextMessage(user.fullName, text) },
                                onSendAttachmentUri = { uri -> cloudVm.sendAttachmentFromUri(user.fullName, uri) },
                                onOpenAttachment = cloudVm::openAttachment,
                                onGenerateDailyChallenge = { cloudVm.generateTodayDailyChallenge(settings.languageCode) },
                                onPlayDailyChallenge = {
                                    if (dailyChallenge != null) {
                                        activeSubScreen = SubScreen.DailyQuizPlay
                                    }
                                },
                                onCreateChallenge = { opp, subjId, useDaily ->
                                    cloudVm.createFriendChallenge(user.fullName, opp, subjId, useDaily) { newId ->
                                        activeSubScreen = SubScreen.LiveCloudDuel(newId)
                                    }
                                },
                                onCreateOpenChallengeLink = { subjId, useDaily ->
                                    cloudVm.createOpenChallengeWithLink(user.fullName, subjId, useDaily) { newId, topicTitle ->
                                        val shareMsg = MascotCatalog.buildChallengeShareMessage(newId, topicTitle, user.fullName)
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Repte PiuApunts: $topicTitle")
                                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Comparteix l'enllaç del repte"))
                                        activeSubScreen = SubScreen.LiveCloudDuel(newId)
                                    }
                                },
                                onRespondChallengeInvite = { ch, accept ->
                                    cloudVm.respondChallengeInvite(ch, accept)
                                    if (accept) {
                                        activeSubScreen = SubScreen.LiveCloudDuel(ch.id)
                                    }
                                },
                                onOpenLiveChallenge = { ch ->
                                    activeSubScreen = SubScreen.LiveCloudDuel(ch.id)
                                },
                                onBack = { activeSubScreen = null }
                            )
                        }
                    }
                    SubScreen.DailyQuizPlay -> {
                        val dc = dailyChallenge
                        if (cloudVm != null && dc != null) {
                            DailyQuizPlayScreen(
                                dailyChallenge = dc,
                                onSubmitResult = { score, total, timeSec ->
                                    cloudVm.submitDailyChallengeScore(
                                        displayName = user.fullName,
                                        score = score,
                                        total = total,
                                        timeSec = timeSec,
                                        onAwardLocalPoints = vm::applyExternalCloudPointsDelta
                                    )
                                },
                                onExit = { activeSubScreen = SubScreen.Social(2) }
                            )
                        } else {
                            activeSubScreen = SubScreen.Social(2)
                        }
                    }
                    is SubScreen.LiveCloudDuel -> {
                        val duel = myCloudChallenges.firstOrNull { it.id == sub.challengeId }
                        if (cloudVm != null && duel != null) {
                            LiveCloudDuelScreen(
                                myUid = cloudVm.uid,
                                challenge = duel,
                                onUpdateProgress = { completed, correct, timeSec, finished ->
                                    cloudVm.updateChallengeProgress(
                                        challenge = duel,
                                        myName = user.fullName,
                                        completed = completed,
                                        correct = correct,
                                        timeSec = timeSec,
                                        finished = finished
                                    )
                                },
                                onExit = { activeSubScreen = SubScreen.Social(2) }
                            )
                        } else {
                            activeSubScreen = SubScreen.Social(2)
                        }
                    }
                    SubScreen.Plans -> PlansScreen(
                        currentPlanId = settings.selectedPlanId,
                        aiUsageToday = settings.aiUsageCountToday,
                        onSelectPlan = vm::selectSubscriptionPlan,
                        onBack = { activeSubScreen = null }
                    )
                    SubScreen.Sponsors -> SponsorsScreen(
                        onBack = { activeSubScreen = null }
                    )
                    SubScreen.Settings -> SettingsScreen(
                        user = user,
                        settings = settings,
                        onBack = { activeSubScreen = null },
                        onThemeChange = vm::setThemeMode,
                        onAccentChange = vm::setAccentOption,
                        onMascotFrameChange = vm::setMascotFrame,
                        onTextScaleChange = vm::setTextScale,
                        onReducedAnimChange = vm::setReducedAnimations,
                        onHighContrastChange = vm::setHighContrast,
                        onNotificationChange = vm::setNotification,
                        onShowSponsorBannerChange = vm::setShowSponsorBanner,
                        onOpenPlans = { openSubScreenGuarded(SubScreen.Plans) },
                        onOpenSponsors = { openSubScreenGuarded(SubScreen.Sponsors) },
                        hasNotificationPermission = hasNotifPermission,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                hasNotifPermission = true
                            }
                        },
                        onTestStreakNotification = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                PiuNotificationHelper.showStreakReminder(context, user.streakDays)
                                vm.showToast("Recordatori de ratxa enviat!")
                            }
                        },
                        onLanguageChange = { vm.setLanguage(it.code) },
                        onUpdateDailyStudyMinutes = vm::updateDailyStudyMinutes,
                        onUpdateProfile = { fn, ln, lv, sch, loc, muni, com, subjs ->
                            vm.updateProfile(
                                firstName = fn,
                                lastName = ln,
                                level = lv,
                                school = sch,
                                municipality = muni,
                                comarca = com,
                                schoolLocation = loc,
                                subjects = subjs
                            )
                            cloudVm?.syncProfileDetails(
                                email = user.email,
                                firstName = fn,
                                lastName = ln,
                                level = lv,
                                school = sch,
                                municipality = muni,
                                comarca = com,
                                schoolLocation = loc,
                                languageCode = settings.languageCode,
                                lastActiveDateKey = user.lastActiveDateKey,
                                selectedSubjectsCsv = subjs.joinToString("|"),
                                hiddenSubjectIdsCsv = user.hiddenSubjectIdsCsv,
                                dailyStudyMinutes = user.dailyStudyMinutes,
                                completedStudyDatesCsv = user.completedStudyDatesCsv,
                                streakFreezers = settings.streakShields,
                                unlockedMascotIdsCsv = settings.unlockedMascotIdsCsv,
                                equippedMascotId = settings.selectedMascotId,
                                purchasedColorHexesCsv = settings.purchasedColorHexesCsv,
                                mascotBlendHex = MascotCatalog.argbToHex(settings.mascotBlendColorArgb),
                                points = user.points,
                                streakDays = user.streakDays,
                                completedActivitiesToday = user.completedActivitiesToday,
                                dailyGoalTarget = user.dailyGoalTarget,
                                weeklyActivityCsv = user.weeklyActivityCsv
                            )
                        },
                        onChangePassword = vm::changePassword,
                        onLogout = {
                            activeSubScreen = null
                            onLogout()
                        }
                    )
                    SubScreen.About -> AboutProjectScreen(
                        onBack = { activeSubScreen = null }
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                )
            }
        }
        if (showRemindersDialog) {
            RemindersAndStreakDialog(
                user = user,
                tasks = tasks,
                events = events,
                onDismiss = { showRemindersDialog = false },
                onToggleTask = vm::toggleTaskCompleted,
                onOpenAiStudio = { openAiStudio(null) },
                onOpenCalendar = { activeSubScreen = SubScreen.Calendar },
                onOpenTasks = { navigateToTab(2) }
            )
        }
    }
}

@Composable
private fun MainTopBar(
    title: String,
    streakDays: Int,
    pendingTasksCount: Int,
    pendingSocialCount: Int,
    showBrandIcon: Boolean,
    onOpenSocial: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenChallenges: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBrandIcon) {
                PiuBrandIcon(size = 32.dp)
                Spacer(Modifier.width(10.dp))
            }
            val strings = LocalAppStrings.current
            Text(
                text = if (showBrandIcon && title == strings.navHome) "PiuApunts" else title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onOpenSocial,
                modifier = Modifier.testTag("topbar_social_button")
            ) {
                if (pendingSocialCount > 0) {
                    BadgedBox(badge = { Badge { Text("$pendingSocialCount") } }) {
                        Icon(Icons.Rounded.Groups, contentDescription = "Companys i xat", tint = LocalPiuExtras.current.iconAccent)
                    }
                } else {
                    Icon(Icons.Rounded.Groups, contentDescription = "Companys i xat", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(
                onClick = onOpenReminders,
                modifier = Modifier.testTag("topbar_reminders_button")
            ) {
                Icon(
                    Icons.Rounded.NotificationsActive,
                    contentDescription = "Recordatoris i ratxa",
                    tint = if (pendingTasksCount > 0) PiuCoral else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onOpenNotes,
                modifier = Modifier.testTag("topbar_notes_button")
            ) {
                Icon(Icons.Rounded.Description, contentDescription = "Els meus apunts", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(
                onClick = onOpenCalendar,
                modifier = Modifier.testTag("topbar_calendar_button")
            ) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = "El meu calendari", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(2.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LocalPiuExtras.current.yellowSoft,
                modifier = Modifier
                    .clickable(onClick = onOpenChallenges)
                    .testTag("topbar_streak_chip")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = "Ratxa d'estudi", tint = PiuCoral, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$streakDays",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = LocalPiuExtras.current.onYellowSoft
                    )
                }
            }
        }
    }
}
