package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import com.example.ui.theme.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import com.example.ui.theme.AttachFile
import com.example.ui.theme.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import com.example.ui.theme.ContentCopy
import com.example.ui.theme.DeleteOutline
import com.example.ui.theme.Description
import com.example.ui.theme.DoneAll
import androidx.compose.material.icons.rounded.Email
import com.example.ui.theme.EmojiEvents
import com.example.ui.theme.Forum
import com.example.ui.theme.Groups
import com.example.ui.theme.Image
import com.example.ui.theme.Link
import com.example.ui.theme.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import com.example.ui.theme.Leaderboard
import com.example.ui.theme.LocalFireDepartment
import com.example.ui.theme.SportsEsports
import com.example.ui.theme.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.ChatAttachmentHelper
import com.example.data.cloud.ChatMessageDoc
import com.example.data.cloud.ChatRoomDoc
import com.example.data.cloud.CloudChallengeDoc
import com.example.data.cloud.DailyChallengeDoc
import com.example.data.cloud.DailySubmissionDoc
import com.example.data.cloud.FriendRequestDoc
import com.example.data.cloud.PublicProfile
import com.example.data.cloud.computeInitials
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.ui.ActiveChatPeer
import com.example.ui.components.MascotAvatar
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuTurquoise
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SocialHubScreen(
    myUid: String,
    myDisplayName: String,
    todayDateKey: String,
    initialTab: Int = 0,
    publicProfiles: List<PublicProfile>,
    friendRequests: List<FriendRequestDoc>,
    chatRooms: List<ChatRoomDoc>,
    activeChatPeer: ActiveChatPeer?,
    activeChatMessages: List<ChatMessageDoc>,
    dailyChallenge: DailyChallengeDoc?,
    dailySubmissions: List<DailySubmissionDoc>,
    myChallenges: List<CloudChallengeDoc>,
    isGeneratingDaily: Boolean,
    isSendingAttachment: Boolean,
    socialError: String?,
    onClearError: () -> Unit,
    onSendFriendRequest: (PublicProfile) -> Unit,
    onAddFriendByEmail: (String) -> Unit = {},
    onStartChatByEmail: (String) -> Unit = {},
    onRespondFriendRequest: (FriendRequestDoc, Boolean) -> Unit,
    onRemoveFriendship: (String) -> Unit,
    onOpenChat: (peerUid: String, peerName: String) -> Unit,
    onCloseChat: () -> Unit,
    onSendTextMessage: (String) -> Unit,
    onSendAttachmentUri: (Uri) -> Unit,
    onOpenAttachment: (ChatMessageDoc) -> Unit,
    onGenerateDailyChallenge: () -> Unit,
    onPlayDailyChallenge: () -> Unit,
    onCreateChallenge: (opponent: PublicProfile, subjectId: String, useDailyQuiz: Boolean) -> Unit,
    onCreateOpenChallengeLink: (subjectId: String, useDailyQuiz: Boolean) -> Unit = { _, _ -> },
    onRespondChallengeInvite: (CloudChallengeDoc, Boolean) -> Unit,
    onOpenLiveChallenge: (CloudChallengeDoc) -> Unit,
    onBack: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var challengeOpponentTarget by remember { mutableStateOf<PublicProfile?>(null) }
    var showCreateChallengePicker by remember { mutableStateOf(false) }
    var showOpenLinkDialog by remember { mutableStateOf(false) }
    var showEmailChatDialog by remember { mutableStateOf(false) }
    var emailDialogMode by remember { mutableStateOf("chat") }

    BackHandler {
        if (activeChatPeer != null) {
            onCloseChat()
        } else {
            onBack()
        }
    }

    val incomingRequests = friendRequests.filter { it.toUid == myUid && it.status == "pending" }
    val outgoingRequests = friendRequests.filter { it.fromUid == myUid && it.status == "pending" }
    val acceptedLinks = friendRequests.filter { it.status == "accepted" }
    val acceptedPeerIds = acceptedLinks.map { if (it.fromUid == myUid) it.toUid else it.fromUid }.toSet()
    val pendingPeerIds = (incomingRequests.map { it.fromUid } + outgoingRequests.map { it.toUid }).toSet()
    val incomingChallengeInvites = myChallenges.filter { it.opponentId == myUid && it.status == "pending" }

    if (challengeOpponentTarget != null || showCreateChallengePicker) {
        val opponents = publicProfiles.filter { it.userId != myUid }
        CreateCloudChallengeDialog(
            preselectedOpponent = challengeOpponentTarget,
            availableOpponents = opponents,
            acceptedPeerIds = acceptedPeerIds,
            hasDailyQuiz = dailyChallenge != null && dailyChallenge.questions.isNotEmpty(),
            dailyTitle = dailyChallenge?.topicTitle.orEmpty(),
            onDismiss = {
                challengeOpponentTarget = null
                showCreateChallengePicker = false
            },
            onConfirm = { opp, subjId, useDaily ->
                challengeOpponentTarget = null
                showCreateChallengePicker = false
                onCreateChallenge(opp, subjId, useDaily)
            }
        )
    }

    if (showOpenLinkDialog) {
        CreateOpenLinkChallengeDialog(
            hasDailyQuiz = dailyChallenge != null && dailyChallenge.questions.isNotEmpty(),
            dailyTitle = dailyChallenge?.topicTitle.orEmpty(),
            onDismiss = { showOpenLinkDialog = false },
            onConfirm = { subjId, useDaily ->
                showOpenLinkDialog = false
                onCreateOpenChallengeLink(subjId, useDaily)
            }
        )
    }

    if (showEmailChatDialog) {
        EmailContactLookupDialog(
            isChatMode = emailDialogMode == "chat",
            onDismiss = { showEmailChatDialog = false },
            onConfirm = { email ->
                showEmailChatDialog = false
                if (emailDialogMode == "chat") {
                    onStartChatByEmail(email)
                } else {
                    onAddFriendByEmail(email)
                }
            }
        )
    }

    if (activeChatPeer != null) {
        ChatConversationView(
            myUid = myUid,
            peer = activeChatPeer,
            messages = activeChatMessages,
            isSendingAttachment = isSendingAttachment,
            socialError = socialError,
            onClearError = onClearError,
            onBack = onCloseChat,
            onSendText = onSendTextMessage,
            onSendAttachmentUri = onSendAttachmentUri,
            onOpenAttachment = onOpenAttachment,
            onOpenChallengeFromInvite = { challengeId ->
                val target = myChallenges.firstOrNull { it.id == challengeId }
                onCloseChat()
                if (target != null && target.status != "declined") {
                    if (target.status == "pending" && target.opponentId == myUid) {
                        selectedTab = 2
                    } else {
                        onOpenLiveChallenge(target)
                    }
                } else {
                    selectedTab = 2
                }
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("social_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Companys, xat i reptes", style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "Connectat/da com a $myDisplayName",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                if (incomingRequests.isNotEmpty()) "Companys (${incomingRequests.size})" else "Companys",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("social_tab_friends")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Xats", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("social_tab_chats")
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = {
                            Text(
                                if (incomingChallengeInvites.isNotEmpty()) "Reptes (${incomingChallengeInvites.size})" else "Reptes",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier.testTag("social_tab_challenges")
                    )
                    Tab(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        text = { Text("Rànquing", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("social_tab_ranking")
                    )
                }
            }
        }

        if (!socialError.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        socialError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onClearError) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tancar avís", tint = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> FriendsTabContent(
                myUid = myUid,
                publicProfiles = publicProfiles,
                incomingRequests = incomingRequests,
                outgoingRequests = outgoingRequests,
                acceptedLinks = acceptedLinks,
                acceptedPeerIds = acceptedPeerIds,
                pendingPeerIds = pendingPeerIds,
                onSendFriendRequest = onSendFriendRequest,
                onOpenAddByEmail = {
                    emailDialogMode = "friend"
                    showEmailChatDialog = true
                },
                onRespondFriendRequest = onRespondFriendRequest,
                onRemoveFriendship = onRemoveFriendship,
                onOpenChat = { uid, name ->
                    onOpenChat(uid, name)
                },
                onChallengePeer = { profile ->
                    challengeOpponentTarget = profile
                }
            )
            1 -> ChatsListTabContent(
                myUid = myUid,
                publicProfiles = publicProfiles,
                chatRooms = chatRooms,
                acceptedLinks = acceptedLinks,
                onOpenChat = onOpenChat,
                onNewChatByEmail = {
                    emailDialogMode = "chat"
                    showEmailChatDialog = true
                },
                onGoToFriends = { selectedTab = 0 }
            )
            2 -> RealChallengesTabContent(
                myUid = myUid,
                myDisplayName = myDisplayName,
                publicProfiles = publicProfiles,
                todayDateKey = todayDateKey,
                dailyChallenge = dailyChallenge,
                dailySubmissions = dailySubmissions,
                myChallenges = myChallenges,
                isGeneratingDaily = isGeneratingDaily,
                onGenerateDailyChallenge = onGenerateDailyChallenge,
                onPlayDailyChallenge = onPlayDailyChallenge,
                onOpenCreateChallenge = { showCreateChallengePicker = true },
                onOpenCreateLinkChallenge = { showOpenLinkDialog = true },
                onRespondChallengeInvite = onRespondChallengeInvite,
                onOpenLiveChallenge = onOpenLiveChallenge
            )
            3 -> GlobalRankingTabContent(
                myUid = myUid,
                publicProfiles = publicProfiles
            )
        }
    }
}

@Composable
private fun FriendsTabContent(
    myUid: String,
    publicProfiles: List<PublicProfile>,
    incomingRequests: List<FriendRequestDoc>,
    outgoingRequests: List<FriendRequestDoc>,
    acceptedLinks: List<FriendRequestDoc>,
    acceptedPeerIds: Set<String>,
    pendingPeerIds: Set<String>,
    onSendFriendRequest: (PublicProfile) -> Unit,
    onOpenAddByEmail: () -> Unit,
    onRespondFriendRequest: (FriendRequestDoc, Boolean) -> Unit,
    onRemoveFriendship: (String) -> Unit,
    onOpenChat: (String, String) -> Unit,
    onChallengePeer: (PublicProfile) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val extras = LocalPiuExtras.current
    val others = publicProfiles.filter { it.userId != myUid }.filter {
        searchQuery.isBlank() ||
            it.displayName.contains(searchQuery, ignoreCase = true) ||
            it.school.contains(searchQuery, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PiuCard(containerColor = extras.turquoiseSoft.copy(alpha = 0.7f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, tint = extras.onTurquoiseSoft)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Afegir company per correu", style = MaterialTheme.typography.titleSmall, color = extras.onTurquoiseSoft)
                        Text(
                            "Com WhatsApp, però fent servir el correu electrònic en lloc del telèfon.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onTurquoiseSoft.copy(alpha = 0.85f)
                        )
                    }
                    Button(
                        onClick = onOpenAddByEmail,
                        colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                        modifier = Modifier.testTag("add_friend_by_email_button")
                    ) {
                        Text("Cercar")
                    }
                }
            }
        }
        if (incomingRequests.isNotEmpty()) {
            item {
                Text("Sol·licituds rebudes", style = MaterialTheme.typography.titleMedium)
            }
            items(incomingRequests, key = { it.id }) { req ->
                val reqProfile = publicProfiles.firstOrNull { it.userId == req.fromUid }
                PiuCard(containerColor = extras.yellowSoft.copy(alpha = 0.85f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PeerMascotAvatar(uid = req.fromUid, profile = reqProfile)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(req.fromName, style = MaterialTheme.typography.titleSmall, color = extras.onYellowSoft)
                            Text("Vol afegir-te com a company/a", style = MaterialTheme.typography.bodySmall, color = extras.onYellowSoft.copy(alpha = 0.85f))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onRespondFriendRequest(req, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.weight(1f).testTag("accept_friend_${req.id}")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Accepta")
                        }
                        OutlinedButton(
                            onClick = { onRespondFriendRequest(req, false) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Rebutja")
                        }
                    }
                }
            }
        }

        item {
            Text("Els meus companys (${acceptedLinks.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (acceptedLinks.isEmpty()) {
            item {
                PiuCard {
                    Text(
                        "Encara no tens companys afegits. Busca companys al directori d'aquí sota i envia'ls una sol·licitud!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(acceptedLinks, key = { it.id }) { link ->
                val peerUid = if (link.fromUid == myUid) link.toUid else link.fromUid
                val peerName = if (link.fromUid == myUid) link.toName else link.fromName
                val peerProfile = publicProfiles.firstOrNull { it.userId == peerUid }
                    ?: PublicProfile(userId = peerUid, displayName = peerName, initials = computeInitials(peerName))

                PiuCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PeerMascotAvatar(uid = peerUid, profile = peerProfile)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(peerName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${peerProfile.level} · ${peerProfile.points} pts · ${peerProfile.streakDays}d ratxa",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onRemoveFriendship(link.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar contacte", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onOpenChat(peerUid, peerName) },
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Xat")
                        }
                        OutlinedButton(
                            onClick = { onChallengePeer(peerProfile) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Repte")
                        }
                    }
                }
            }
        }

        if (outgoingRequests.isNotEmpty()) {
            item {
                Text("Sol·licituds enviades pendents", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(outgoingRequests, key = { it.id }) { req ->
                PiuCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            PeerMascotAvatar(uid = req.toUid, profile = publicProfiles.firstOrNull { it.userId == req.toUid })
                            Text(req.toName, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        PiuStatusChip(label = "Pendent")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text("Directori de companys", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cerca per nom o institut...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().testTag("friends_search_input")
            )
        }

        if (others.isEmpty()) {
            item {
                PiuCard {
                    Text(
                        "Els companys per defecte (@savi.cat) i la resta d'estudiants apareixeran aquí així que sincronitzin al núvol.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(others, key = { it.userId }) { profile ->
                val isFriend = profile.userId in acceptedPeerIds
                val isPending = profile.userId in pendingPeerIds
                PiuCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PeerMascotAvatar(uid = profile.userId, profile = profile)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${profile.level} · ${profile.school}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${profile.points} pts · ${profile.streakDays}d ratxa",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.iconAccent
                            )
                        }
                        when {
                            isFriend -> PiuStatusChip(label = "Company/a", containerColor = extras.turquoiseSoft, contentColor = extras.onTurquoiseSoft)
                            isPending -> PiuStatusChip(label = "Pendent")
                            else -> Button(
                                onClick = { onSendFriendRequest(profile) },
                                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Afegir")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ChatsListTabContent(
    myUid: String,
    publicProfiles: List<PublicProfile>,
    chatRooms: List<ChatRoomDoc>,
    acceptedLinks: List<FriendRequestDoc>,
    onOpenChat: (String, String) -> Unit,
    onNewChatByEmail: () -> Unit,
    onGoToFriends: () -> Unit
) {
    val timeFmt = remember { SimpleDateFormat("d MMM · HH:mm", Locale.forLanguageTag("ca-ES")) }
    val extras = LocalPiuExtras.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onNewChatByEmail,
                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("new_chat_by_email_button")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Nou xat per correu (estil WhatsApp)")
            }
        }
        if (chatRooms.isEmpty()) {
            item {
                PiuCard {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        PiuMascot(mood = MascotMood.NEUTRAL, size = 76.dp)
                        Spacer(Modifier.height(10.dp))
                        Text("Cap conversa oberta encara", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Comença un xat amb un company per compartir dubtes, fotos d'apunts i documents (fins a 450 KB).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        if (acceptedLinks.isNotEmpty()) {
                            val first = acceptedLinks.first()
                            val pUid = if (first.fromUid == myUid) first.toUid else first.fromUid
                            val pName = if (first.fromUid == myUid) first.toName else first.fromName
                            Button(
                                onClick = { onOpenChat(pUid, pName) },
                                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                            ) {
                                Text("Escriure a $pName")
                            }
                        } else {
                            Button(
                                onClick = onGoToFriends,
                                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Veure companys")
                            }
                        }
                    }
                }
            }
        } else {
            items(chatRooms, key = { it.id }) { room ->
                val peerUid = room.memberUids.firstOrNull { it != myUid }.orEmpty()
                val peerName = room.memberNames[peerUid] ?: "Company/a"
                val timeLabel = room.updatedAt?.toDate()?.let { timeFmt.format(it) }.orEmpty()
                val peerProfile = publicProfiles.firstOrNull { it.userId == peerUid }
                PiuCard(onClick = { if (peerUid.isNotBlank()) onOpenChat(peerUid, peerName) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PeerMascotAvatar(uid = peerUid, profile = peerProfile)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(peerName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                if (timeLabel.isNotBlank()) {
                                    Text(timeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                room.lastMessage.ifBlank { "Sense missatges" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ChatConversationView(
    myUid: String,
    peer: ActiveChatPeer,
    messages: List<ChatMessageDoc>,
    isSendingAttachment: Boolean,
    socialError: String?,
    onClearError: () -> Unit,
    onBack: () -> Unit,
    onSendText: (String) -> Unit,
    onSendAttachmentUri: (Uri) -> Unit,
    onOpenAttachment: (ChatMessageDoc) -> Unit,
    onOpenChallengeFromInvite: (String) -> Unit
) {
    var draft by rememberSaveable { mutableStateOf("") }
    val extras = LocalPiuExtras.current
    val listState = rememberLazyListState()
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.forLanguageTag("ca-ES")) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSendAttachmentUri(uri)
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onSendAttachmentUri(uri)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar als xats")
                }
                MascotAvatar(
                    mascotId = peer.peerMascotId,
                    blendColorArgb = MascotCatalog.hexToArgb(peer.peerBlendHex),
                    size = 42.dp
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(peer.peerName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        if (peer.peerEmailHint.isNotBlank()) "${peer.peerEmailHint} · Xat en directe"
                        else "Xat per correu · fotos i fitxers fins a 450 KB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (!socialError.isNullOrBlank()) {
            Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(socialError, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClearError) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tancar", tint = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Envia el primer missatge, una foto d'apunts o un PDF lleuger a ${peer.peerName}!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                val isMine = msg.senderId == myUid
                val timeLabel = msg.createdAt?.toDate()?.let { timeFmt.format(it) }.orEmpty()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isMine) 18.dp else 4.dp,
                            bottomEnd = if (isMine) 4.dp else 18.dp
                        ),
                        color = if (isMine) extras.actionTeal else MaterialTheme.colorScheme.surface,
                        tonalElevation = if (isMine) 0.dp else 1.5.dp,
                        border = if (isMine) null else BorderStroke(0.5.dp, extras.cardBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.widthIn(max = 298.dp)
                    ) {
                        val contentColor = if (isMine) extras.onActionTeal else MaterialTheme.colorScheme.onSurface
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            when (msg.messageType) {
                                "image" -> {
                                    val bmp = remember(msg.id, msg.attachmentDataBase64) {
                                        ChatAttachmentHelper.decodeImageBitmap(msg.attachmentDataBase64)
                                    }
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = msg.attachmentName.ifBlank { "Imatge enviada" },
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(175.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onOpenAttachment(msg) }
                                        )
                                    }
                                    Text(
                                        msg.attachmentName.ifBlank { "Imatge adjunta" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = contentColor.copy(alpha = 0.85f)
                                    )
                                }
                                "file" -> {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isMine) 0.25f else 0.7f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(Icons.Rounded.Description, contentDescription = null, tint = contentColor)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    msg.attachmentName.ifBlank { "Document" },
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = contentColor,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    ChatAttachmentHelper.formatSize(msg.attachmentSizeBytes.toInt()),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = contentColor.copy(alpha = 0.75f)
                                                )
                                            }
                                            IconButton(onClick = { onOpenAttachment(msg) }) {
                                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Obrir fitxer", tint = contentColor)
                                            }
                                        }
                                    }
                                }
                                "challenge_invite" -> {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = extras.yellowSoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Rounded.SportsEsports, contentDescription = null, tint = extras.onYellowSoft, modifier = Modifier.size(18.dp))
                                                Text("Invitació a un repte real", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = extras.onYellowSoft)
                                            }
                                            Text(msg.text, style = MaterialTheme.typography.bodySmall, color = extras.onYellowSoft)
                                            Button(
                                                onClick = { onOpenChallengeFromInvite(msg.challengeId) },
                                                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                                            ) {
                                                Text("Veure repte")
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = contentColor)
                                }
                            }
                            if (msg.messageType != "text" && msg.messageType != "challenge_invite" && msg.text.isNotBlank()) {
                                Text(msg.text, style = MaterialTheme.typography.bodySmall, color = contentColor)
                            }
                            if (timeLabel.isNotBlank() || isMine) {
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (timeLabel.isNotBlank()) {
                                        Text(
                                            timeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = contentColor.copy(alpha = 0.72f)
                                        )
                                    }
                                    if (isMine) {
                                        Icon(
                                            Icons.Rounded.DoneAll,
                                            contentDescription = "Enviat",
                                            tint = contentColor.copy(alpha = 0.85f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isSendingAttachment) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Text("Preparant i enviant el fitxer...", style = MaterialTheme.typography.labelSmall)
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = !isSendingAttachment,
                    modifier = Modifier.testTag("chat_pick_image_button")
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = "Enviar imatge", tint = extras.iconAccent)
                }
                IconButton(
                    onClick = {
                        filePicker.launch(arrayOf("*/*"))
                    },
                    enabled = !isSendingAttachment,
                    modifier = Modifier.testTag("chat_pick_file_button")
                ) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = "Adjuntar fitxer", tint = extras.iconAccent)
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Escriu un missatge...") },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f).testTag("chat_message_input")
                )
                Spacer(Modifier.width(4.dp))
                val canSend = draft.isNotBlank()
                Surface(
                    shape = CircleShape,
                    color = if (canSend) extras.actionTeal else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = canSend) {
                            onSendText(draft)
                            draft = ""
                        }
                        .testTag("chat_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Enviar missatge",
                            tint = if (canSend) extras.onActionTeal else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RealChallengesTabContent(
    myUid: String,
    myDisplayName: String,
    publicProfiles: List<PublicProfile>,
    todayDateKey: String,
    dailyChallenge: DailyChallengeDoc?,
    dailySubmissions: List<DailySubmissionDoc>,
    myChallenges: List<CloudChallengeDoc>,
    isGeneratingDaily: Boolean,
    onGenerateDailyChallenge: () -> Unit,
    onPlayDailyChallenge: () -> Unit,
    onOpenCreateChallenge: () -> Unit,
    onOpenCreateLinkChallenge: () -> Unit,
    onRespondChallengeInvite: (CloudChallengeDoc, Boolean) -> Unit,
    onOpenLiveChallenge: (CloudChallengeDoc) -> Unit
) {
    val extras = LocalPiuExtras.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val mySubmission = dailySubmissions.firstOrNull { it.userId == myUid }
    val pendingInvites = myChallenges.filter { it.opponentId == myUid && it.status == "pending" }
    val otherChallenges = myChallenges.filterNot { it.opponentId == myUid && it.status == "pending" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily AI Test Card
        item {
            PiuCard(containerColor = extras.yellowSoft) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = extras.onYellowSoft)
                        Text("Test diari amb IA", style = MaterialTheme.typography.titleMedium, color = extras.onYellowSoft)
                    }
                    PiuStatusChip(label = todayDateKey)
                }
                Spacer(Modifier.height(6.dp))
                when {
                    dailyChallenge == null -> {
                        Text(
                            "El repte diari d'avui encara no s'ha generat. Sigues el primer a crear-lo amb la IA gratuïta de PiuApunts perquè tots els companys hi juguin!",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onYellowSoft.copy(alpha = 0.9f)
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onGenerateDailyChallenge,
                            enabled = !isGeneratingDaily,
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.fillMaxWidth().testTag("generate_daily_ai_quiz_button")
                        ) {
                            if (isGeneratingDaily) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = extras.onActionTeal)
                                Spacer(Modifier.width(8.dp))
                                Text("Generant amb IA...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Generar el test d'avui amb IA")
                            }
                        }
                    }
                    else -> {
                        Text(dailyChallenge.topicTitle, style = MaterialTheme.typography.titleSmall, color = extras.onYellowSoft)
                        Text(
                            "${dailyChallenge.questions.size} preguntes · ${dailySubmissions.size} participants avui",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onYellowSoft.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(10.dp))
                        if (mySubmission != null) {
                            PiuStatusChip(
                                label = "Completat: ${mySubmission.score}/${mySubmission.total} en ${mySubmission.timeSec}s",
                                containerColor = extras.turquoiseSoft,
                                contentColor = extras.onTurquoiseSoft
                            )
                        } else {
                            Button(
                                onClick = onPlayDailyChallenge,
                                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                                modifier = Modifier.fillMaxWidth().testTag("play_daily_ai_quiz_button")
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Jugar el test d'avui")
                            }
                        }
                    }
                }
            }
        }

        // Daily Leaderboard
        if (dailySubmissions.isNotEmpty()) {
            item {
                PiuCard {
                    Text("Rànquing d'avui", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    dailySubmissions.take(10).forEachIndexed { idx, sub ->
                        val isMe = sub.userId == myUid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isMe) extras.turquoiseSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "#${idx + 1}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (idx == 0) PiuCoral else MaterialTheme.colorScheme.onSurface
                            )
                            PeerMascotAvatar(
                                uid = sub.userId,
                                profile = publicProfiles.firstOrNull { it.userId == sub.userId },
                                size = 32.dp
                            )
                            Text(
                                if (isMe) "${sub.displayName} (Tu)" else sub.displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (isMe) FontWeight.Bold else FontWeight.Normal),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${sub.score}/${sub.total} · ${sub.timeSec}s",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = extras.iconAccent
                            )
                        }
                        if (idx < dailySubmissions.lastIndex && idx < 9) Spacer(Modifier.height(6.dp))
                    }
                }
            }
        }

        // Create Real Duel & Shareable Link CTA
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Duels reals (app o web)", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenCreateChallenge,
                        colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                        modifier = Modifier.weight(1f).testTag("create_cloud_challenge_button")
                    ) {
                        Icon(Icons.Rounded.SportsEsports, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Desafia company", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = onOpenCreateLinkChallenge,
                        modifier = Modifier.weight(1f).testTag("create_open_link_challenge_button")
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Crear enllaç", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        if (pendingInvites.isNotEmpty()) {
            items(pendingInvites, key = { it.id }) { ch ->
                PiuCard(containerColor = extras.coralSoft) {
                    Text("${ch.creatorName} t'invita a un duel!", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${ch.topicTitle} · ${ch.questions.size} preguntes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onRespondChallengeInvite(ch, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.weight(1f)
                        ) { Text("Accepta i juga") }
                        OutlinedButton(
                            onClick = { onRespondChallengeInvite(ch, false) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Rebutja") }
                    }
                }
            }
        }

        if (otherChallenges.isEmpty() && pendingInvites.isEmpty()) {
            item {
                PiuCard {
                    Text(
                        "Encara no tens duels actius. Prem «Desafia» per reptar un company en temps real!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(otherChallenges, key = { it.id }) { ch ->
                val participants = ch.realParticipantUids()
                val winReward = MascotCatalog.duelWinReward(participants.size)
                val statusLabel = when (ch.status) {
                    "pending" -> "Esperant resposta"
                    "active" -> "En curs"
                    "finished" -> "Finalitzat"
                    else -> "Rebutjat"
                }
                val titleText = if (participants.size > 2) {
                    "Duel (${participants.size} jugadors)"
                } else {
                    val opp = if (ch.creatorId == myUid) ch.opponentName else ch.creatorName
                    if (opp.isBlank() || opp == "Per definir (enllaç)") "Duel obert per enllaç" else "vs $opp"
                }
                val scoreboardText = if (ch.participantStates.isNotEmpty()) {
                    participants.joinToString(" · ") { pUid ->
                        val st = ch.participantStates[pUid].orEmpty()
                        val name = (st["name"] as? String).orEmpty().ifBlank {
                            if (pUid == myUid) "Tu" else publicProfiles.firstOrNull { it.userId == pUid }?.displayName ?: "Jugador"
                        }
                        val corr = (st["correct"] as? Number)?.toInt() ?: 0
                        "$name $corr/${ch.questions.size}"
                    }
                } else {
                    val oppName = if (ch.creatorId == myUid) ch.opponentName else ch.creatorName
                    val myScore = if (ch.creatorId == myUid) ch.creatorCorrect else ch.opponentCorrect
                    val oppScore = if (ch.creatorId == myUid) ch.opponentCorrect else ch.creatorCorrect
                    "Tu $myScore — $oppScore $oppName (${ch.questions.size} preguntes)"
                }
                PiuCard(onClick = { if (ch.status != "declined") onOpenLiveChallenge(ch) }) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(titleText, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        PiuStatusChip(label = statusLabel)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${ch.topicTitle} · Premi guanyador: +$winReward pts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        scoreboardText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val msg = MascotCatalog.buildChallengeShareMessage(ch.id, ch.topicTitle, myDisplayName)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, msg)
                                }
                                runCatching { context.startActivity(Intent.createChooser(sendIntent, "Compartir enllaç del repte")) }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Enviar enllaç")
                        }
                        IconButton(onClick = {
                            clipboard.setText(AnnotatedString(MascotCatalog.buildChallengeWebLink(ch.id)))
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copiar enllaç del repte")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun GlobalRankingTabContent(
    myUid: String,
    publicProfiles: List<PublicProfile>
) {
    val extras = LocalPiuExtras.current
    val ranked = remember(publicProfiles) {
        publicProfiles.sortedWith(
            compareByDescending<PublicProfile> { it.points }
                .thenByDescending { it.streakDays }
                .thenBy { it.displayName }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            PiuCard(containerColor = extras.yellowSoft.copy(alpha = 0.85f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Leaderboard, contentDescription = null, tint = extras.onYellowSoft)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Rànquing general PiuApunts", style = MaterialTheme.typography.titleMedium, color = extras.onYellowSoft)
                        Text(
                            "Actualitzat en directe entre app i web. Guanya punts amb tests, reptes oberts, apunts pujats, sessions de ratxa i duels.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onYellowSoft.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        if (ranked.isEmpty()) {
            item {
                PiuCard {
                    Text(
                        "Encara no hi ha comptes al rànquing del núvol.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(ranked.size, key = { ranked[it].userId }) { idx ->
                val profile = ranked[idx]
                val isMe = profile.userId == myUid
                PiuCard(
                    containerColor = if (isMe) extras.turquoiseSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "#${idx + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (idx < 3) PiuCoral else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(34.dp)
                        )
                        PeerMascotAvatar(uid = profile.userId, profile = profile, size = 44.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isMe) "${profile.displayName} (Tu)" else profile.displayName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${profile.level} · ${profile.school}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${profile.points} pts",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = extras.iconAccent
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = PiuCoral, modifier = Modifier.size(14.dp))
                                Text("${profile.streakDays} d", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun CreateCloudChallengeDialog(
    preselectedOpponent: PublicProfile?,
    availableOpponents: List<PublicProfile>,
    acceptedPeerIds: Set<String>,
    hasDailyQuiz: Boolean,
    dailyTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (opponent: PublicProfile, subjectId: String, useDailyQuiz: Boolean) -> Unit
) {
    val prioritized = remember(availableOpponents, acceptedPeerIds) {
        availableOpponents.sortedByDescending { it.userId in acceptedPeerIds }
    }
    var selectedOpp by remember { mutableStateOf(preselectedOpponent ?: prioritized.firstOrNull()) }
    var selectedSubjectId by remember { mutableStateOf("math") }
    var useDaily by remember { mutableStateOf(hasDailyQuiz) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Desafiar un company/a") },
        text = {
            if (prioritized.isEmpty()) {
                Text("Encara no hi ha altres companys registrats al núvol per desafiar.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tria rival:", style = MaterialTheme.typography.labelMedium)
                    prioritized.take(6).forEach { opp ->
                        FilterChip(
                            selected = selectedOpp?.userId == opp.userId,
                            onClick = { selectedOpp = opp },
                            label = { Text(opp.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (hasDailyQuiz) {
                        FilterChip(
                            selected = useDaily,
                            onClick = { useDaily = !useDaily },
                            label = { Text("Usar test diari: $dailyTitle", maxLines = 2, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                    if (!useDaily) {
                        Text("O tria assignatura:", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            EducationCatalog.subjects.take(3).forEach { subj ->
                                FilterChip(
                                    selected = selectedSubjectId == subj.id,
                                    onClick = { selectedSubjectId = subj.id },
                                    label = { Text(subj.shortName, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val opp = selectedOpp ?: return@Button
                    onConfirm(opp, selectedSubjectId, useDaily)
                },
                enabled = selectedOpp != null
            ) { Text("Enviar invitació") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        }
    )
}

@Composable
fun DailyQuizPlayScreen(
    dailyChallenge: DailyChallengeDoc,
    onSubmitResult: (score: Int, total: Int, timeSec: Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler(onBack = onExit)
    val questions = remember(dailyChallenge.dateKey, dailyChallenge.questions) { dailyChallenge.toQuizQuestions() }
    var currentIdx by rememberSaveable { mutableIntStateOf(0) }
    var selectedOption by rememberSaveable { mutableStateOf<Int?>(null) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableIntStateOf(0) }
    var elapsedSec by rememberSaveable { mutableIntStateOf(0) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val extras = LocalPiuExtras.current

    val finished = currentIdx >= questions.size

    LaunchedEffect(finished) {
        while (!finished) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    LaunchedEffect(finished) {
        if (finished && !submitted && questions.isNotEmpty()) {
            submitted = true
            onSubmitResult(score, questions.size, elapsedSec)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Sortir") }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Test diari · ${dailyChallenge.dateKey}", style = MaterialTheme.typography.titleMedium)
                    Text(dailyChallenge.topicTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                PiuStatusChip(label = "${elapsedSec}s")
            }
        }

        if (finished) {
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                PiuCard(containerColor = extras.yellowSoft, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        PiuMascot(mood = if (score >= questions.size / 2) MascotMood.CELEBRATING else MascotMood.NEUTRAL, size = 96.dp)
                        Spacer(Modifier.height(12.dp))
                        Text("Test diari completat!", style = MaterialTheme.typography.headlineSmall, color = extras.onYellowSoft)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "$score / ${questions.size} encerts en ${elapsedSec}s",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = extras.onYellowSoft
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "El teu resultat ja s'ha enviat al rànquing diari de PiuApunts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onYellowSoft.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onExit,
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                        ) {
                            Text("Veure rànquing")
                        }
                    }
                }
            }
            return
        }

        val q = questions[currentIdx]
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PiuProgressBar(progress = (currentIdx + 1).toFloat() / questions.size.coerceAtLeast(1).toFloat(), color = PiuTurquoise)
                Spacer(Modifier.height(4.dp))
                Text("Pregunta ${currentIdx + 1} de ${questions.size} · ${q.concept}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            item {
                PiuCard {
                    Text(q.question, style = MaterialTheme.typography.titleMedium)
                }
            }
            items(q.options.size) { idx ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bg = when {
                    checked && isCorrect -> extras.turquoiseSoft
                    checked && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                    isSelected -> extras.yellowSoft
                    else -> MaterialTheme.colorScheme.surface
                }
                PiuCard(
                    containerColor = bg,
                    onClick = { if (!checked) selectedOption = idx }
                ) {
                    Text(q.options[idx], style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (checked && q.explanation.isNotBlank()) {
                item {
                    PiuCard(containerColor = extras.skySoft) {
                        Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        if (!checked) {
                            if (selectedOption == null) return@Button
                            checked = true
                            if (selectedOption == q.correctIndex) score += 1
                        } else {
                            currentIdx += 1
                            selectedOption = null
                            checked = false
                        }
                    },
                    enabled = selectedOption != null,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (!checked) "Comprova la resposta" else if (currentIdx < questions.lastIndex) "Següent pregunta" else "Finalitzar i enviar")
                }
            }
        }
    }
}

@Composable
fun LiveCloudDuelScreen(
    myUid: String,
    challenge: CloudChallengeDoc,
    onUpdateProgress: (completed: Int, correct: Int, timeSec: Int, finished: Boolean) -> Unit,
    onExit: () -> Unit
) {
    BackHandler(onBack = onExit)
    val questions = remember(challenge.id) { challenge.toQuizQuestions() }
    val isCreator = challenge.creatorId == myUid
    val myName = if (isCreator) challenge.creatorName else challenge.opponentName
    val oppName = if (isCreator) challenge.opponentName else challenge.creatorName
    val oppCompleted = (if (isCreator) challenge.opponentCompleted else challenge.creatorCompleted).toInt()
    val oppCorrect = (if (isCreator) challenge.opponentCorrect else challenge.creatorCorrect).toInt()
    val oppTimeSec = (if (isCreator) challenge.opponentTimeSec else challenge.creatorTimeSec).toInt()
    val oppFinished = if (isCreator) challenge.opponentFinished else challenge.creatorFinished

    var currentIdx by rememberSaveable(challenge.id) {
        mutableIntStateOf((if (isCreator) challenge.creatorCompleted else challenge.opponentCompleted).toInt())
    }
    var score by rememberSaveable(challenge.id) {
        mutableIntStateOf((if (isCreator) challenge.creatorCorrect else challenge.opponentCorrect).toInt())
    }
    var selectedOption by rememberSaveable { mutableStateOf<Int?>(null) }
    var checked by rememberSaveable { mutableStateOf(false) }
    var elapsedSec by rememberSaveable(challenge.id) {
        mutableIntStateOf((if (isCreator) challenge.creatorTimeSec else challenge.opponentTimeSec).toInt())
    }
    val extras = LocalPiuExtras.current
    val myFinished = currentIdx >= questions.size || (if (isCreator) challenge.creatorFinished else challenge.opponentFinished)

    LaunchedEffect(myFinished) {
        while (!myFinished) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Sortir") }
                Column(modifier = Modifier.weight(1f)) {
                    Text("$myName vs $oppName", style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(challenge.topicTitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                val duelCtx = LocalContext.current
                IconButton(onClick = {
                    val shareText = MascotCatalog.buildChallengeShareMessage(challenge.id, challenge.topicTitle, myName)
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching { duelCtx.startActivity(Intent.createChooser(shareIntent, "Convidar rival al duel")) }
                }) {
                    Icon(Icons.Rounded.Share, contentDescription = "Compartir enllaç del duel", tint = extras.iconAccent)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp), tint = extras.iconAccent)
                    Text("${elapsedSec}s", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Live Multi-Participant Progress Header
        Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), modifier = Modifier.fillMaxWidth()) {
            val participants = challenge.realParticipantUids()
            val totalQ = questions.size.coerceAtLeast(1)
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tu ($score)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.width(86.dp))
                    PiuProgressBar(progress = currentIdx.coerceAtMost(totalQ).toFloat() / totalQ, color = extras.actionTeal, modifier = Modifier.weight(1f), height = 8.dp)
                }
                if (challenge.participantStates.isNotEmpty() && participants.any { it != myUid }) {
                    participants.filter { it != myUid }.forEach { pUid ->
                        val st = challenge.participantStates[pUid].orEmpty()
                        val pName = (st["name"] as? String).orEmpty().ifBlank { "Rival" }
                        val pComp = (st["completed"] as? Number)?.toInt() ?: 0
                        val pCorr = (st["correct"] as? Number)?.toInt() ?: 0
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("$pName ($pCorr)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(86.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            PiuProgressBar(progress = pComp.coerceAtMost(totalQ).toFloat() / totalQ, color = PiuCoral, modifier = Modifier.weight(1f), height = 8.dp)
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("$oppName ($oppCorrect)", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(86.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        PiuProgressBar(progress = oppCompleted.coerceAtMost(totalQ).toFloat() / totalQ, color = PiuCoral, modifier = Modifier.weight(1f), height = 8.dp)
                    }
                }
            }
        }

        if (myFinished) {
            val allDone = challenge.allParticipantsFinished() || challenge.status == "finished"
            val winReward = MascotCatalog.duelWinReward(challenge.realParticipantUids().size)
            val resultTitle = when {
                !allDone -> "Esperant que acabin la resta de participants..."
                score > oppCorrect -> "Has guanyat el duel! (+$winReward pts)"
                score < oppCorrect -> "$oppName ha guanyat (-10 pts)"
                elapsedSec < oppTimeSec -> "Empat a encerts, guanyes per temps! (+$winReward pts)"
                elapsedSec > oppTimeSec -> "Empat a encerts, $oppName més ràpid! (-10 pts)"
                else -> "Empat!"
            }
            Box(modifier = Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                PiuCard(containerColor = if (allDone && score >= oppCorrect) extras.yellowSoft else MaterialTheme.colorScheme.surface) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        PiuMascot(mood = if (allDone && score >= oppCorrect) MascotMood.CELEBRATING else MascotMood.NEUTRAL, size = 90.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(resultTitle, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text("Tu: $score/${questions.size} en ${elapsedSec}s", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                        val others = challenge.realParticipantUids().filter { it != myUid }
                        if (challenge.participantStates.isNotEmpty() && others.isNotEmpty()) {
                            others.forEach { pUid ->
                                val st = challenge.participantStates[pUid].orEmpty()
                                val pName = (st["name"] as? String).orEmpty().ifBlank { "Rival" }
                                val pComp = (st["completed"] as? Number)?.toInt() ?: 0
                                val pCorr = (st["correct"] as? Number)?.toInt() ?: 0
                                val pTime = (st["timeSec"] as? Number)?.toInt() ?: 0
                                val pDone = (st["finished"] as? Boolean) == true
                                Text(
                                    if (pDone) "$pName: $pCorr/${questions.size} en ${pTime}s" else "$pName: $pComp/${questions.size} respostes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                if (allDone) "$oppName: $oppCorrect/${questions.size} en ${oppTimeSec}s" else "$oppName porta $oppCompleted/${questions.size} respostes en directe.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onExit, colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)) {
                            Text("Tornar als reptes")
                        }
                    }
                }
            }
            return
        }

        val q = questions[currentIdx]
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Pregunta ${currentIdx + 1} de ${questions.size} · ${q.concept}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                PiuCard { Text(q.question, style = MaterialTheme.typography.titleMedium) }
            }
            items(q.options.size) { idx ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bg = when {
                    checked && isCorrect -> extras.turquoiseSoft
                    checked && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                    isSelected -> extras.yellowSoft
                    else -> MaterialTheme.colorScheme.surface
                }
                PiuCard(containerColor = bg, onClick = { if (!checked) selectedOption = idx }) {
                    Text(q.options[idx], style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (checked && q.explanation.isNotBlank()) {
                item { PiuCard(containerColor = extras.skySoft) { Text(q.explanation, style = MaterialTheme.typography.bodySmall) } }
            }
            item {
                Button(
                    onClick = {
                        if (!checked) {
                            if (selectedOption == null) return@Button
                            checked = true
                            val gotIt = selectedOption == q.correctIndex
                            if (gotIt) score += 1
                            onUpdateProgress(currentIdx + 1, score, elapsedSec, (currentIdx + 1) >= questions.size)
                        } else {
                            currentIdx += 1
                            selectedOption = null
                            checked = false
                        }
                    },
                    enabled = selectedOption != null,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(if (!checked) "Enviar resposta" else if (currentIdx < questions.lastIndex) "Següent" else "Veure resultat")
                }
            }
        }
    }
}

@Composable
private fun PeerMascotAvatar(
    uid: String,
    profile: PublicProfile?,
    size: androidx.compose.ui.unit.Dp = 44.dp
) {
    val resolvedId = MascotCatalog.normalizeId(profile?.mascotId)
    val resolvedBlend = MascotCatalog.hexToArgb(profile?.mascotBlendHex)
    MascotAvatar(
        mascotId = resolvedId,
        blendColorArgb = resolvedBlend,
        size = size
    )
}

@Composable
private fun EmailContactLookupDialog(
    isChatMode: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var emailInput by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Email, contentDescription = null) },
        title = {
            Text(if (isChatMode) "Nou xat per correu" else "Afegir company per correu")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (isChatMode) {
                        "Escriu el correu electrònic del company/a de PiuApunts per obrir una conversa directa (com WhatsApp, però amb correus)."
                    } else {
                        "Introdueix el correu electrònic del company/a per enviar-li una sol·licitud d'amistat."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    placeholder = { Text("company@correu.com") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("email_lookup_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(emailInput.trim()) },
                enabled = emailInput.contains("@") && emailInput.trim().length >= 5,
                modifier = Modifier.testTag("email_lookup_confirm")
            ) {
                Text(if (isChatMode) "Obrir xat" else "Enviar sol·licitud")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        }
    )
}

@Composable
private fun CreateOpenLinkChallengeDialog(
    hasDailyQuiz: Boolean,
    dailyTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (subjectId: String, useDailyQuiz: Boolean) -> Unit
) {
    var selectedSubjectId by remember { mutableStateOf("math") }
    var useDaily by remember { mutableStateOf(hasDailyQuiz) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Link, contentDescription = null) },
        title = { Text("Crear repte amb enllaç") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Genera un enllaç que qualsevol company podrà obrir des de l'app PiuApunts o des de la web per competir en directe!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (hasDailyQuiz) {
                    FilterChip(
                        selected = useDaily,
                        onClick = { useDaily = !useDaily },
                        label = { Text("Usar test diari: $dailyTitle", maxLines = 2, overflow = TextOverflow.Ellipsis) }
                    )
                }
                if (!useDaily) {
                    Text("Tria assignatura:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        EducationCatalog.subjects.take(3).forEach { subj ->
                            FilterChip(
                                selected = selectedSubjectId == subj.id,
                                onClick = { selectedSubjectId = subj.id },
                                label = { Text(subj.shortName, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(selectedSubjectId, useDaily) }) {
                Text("Crear i compartir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        }
    )
}

