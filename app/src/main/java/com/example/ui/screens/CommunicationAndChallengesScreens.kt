package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.AchievementEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.TeacherMessageEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.EducationCatalog
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuStatusChip
import com.example.ui.components.PiuSubjectBadge
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.MascotFrameOption
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuTurquoise
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommunicationScreen(
    messages: List<TeacherMessageEntity>,
    initialSubjectId: String?,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onSendMessage: (String, String) -> Unit
) {
    var activeSubjectId by rememberSaveable { mutableStateOf(initialSubjectId) }
    var draftText by rememberSaveable { mutableStateOf("") }

    BackHandler {
        if (activeSubjectId != null && initialSubjectId == null) {
            activeSubjectId = null
        } else {
            onBack()
        }
    }

    LaunchedEffect(activeSubjectId) {
        activeSubjectId?.let { onMarkRead(it) }
    }

    val timeFmt = SimpleDateFormat("d MMM · HH:mm", Locale.forLanguageTag("ca-ES"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (activeSubjectId == null) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar") }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Comunicació", style = MaterialTheme.typography.titleLarge)
                        Text("Canal amb el professorat (vista de demostració)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(EducationCatalog.subjects) { subj ->
                    val subjMsgs = messages.filter { it.subjectId == subj.id }
                    val last = subjMsgs.lastOrNull()
                    val unreadCount = subjMsgs.count { it.isUnread }
                    PiuCard(onClick = { activeSubjectId = subj.id }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PiuSubjectBadge(subjectId = subj.id, color = subj.color, size = 46.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(subj.teacherRole, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    last?.text ?: "Encara no hi ha missatges.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                if (last != null) {
                                    Text(
                                        timeFmt.format(Date(last.createdAt)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (unreadCount > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier.size(22.dp).clip(CircleShape).background(LocalPiuExtras.current.actionTeal),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$unreadCount", style = MaterialTheme.typography.labelSmall, color = LocalPiuExtras.current.onActionTeal, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val subject = EducationCatalog.subjectById(activeSubjectId!!) ?: return
            val thread = messages.filter { it.subjectId == subject.id }

            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (initialSubjectId != null) onBack() else activeSubjectId = null
                    }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar") }
                    PiuSubjectBadge(subjectId = subject.id, color = subject.color, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subject.teacherRole, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Dades de demostració locals", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(thread, key = { it.id }) { msg ->
                    val isStudent = msg.senderRole == "student"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isStudent) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isStudent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            tonalElevation = if (isStudent) 0.dp else 1.dp,
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isStudent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    timeFmt.format(Date(msg.createdAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isStudent) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { draftText = it },
                        placeholder = { Text("Escriu un missatge...") },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.weight(1f)
                    )
                    val sendEnabled = draftText.isNotBlank()
                    val extras = LocalPiuExtras.current
                    Surface(
                        shape = CircleShape,
                        color = if (sendEnabled) extras.actionTeal else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = sendEnabled) {
                                onSendMessage(subject.id, draftText)
                                draftText = ""
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Enviar",
                                tint = if (sendEnabled) extras.onActionTeal else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChallengesScreen(
    user: UserProfileEntity,
    challenges: List<ChallengeEntity>,
    achievements: List<AchievementEntity>,
    selectedMascotFrame: MascotFrameOption,
    streakShields: Int = 0,
    onSelectMascotFrame: (MascotFrameOption) -> Unit,
    onOpenMascotShop: () -> Unit = {},
    onClaimChallenge: (ChallengeEntity) -> Unit,
    onAdvanceChallenge: (ChallengeEntity) -> Unit,
    onOpenFriendChallenge: () -> Unit,
    onOpenRealChallenges: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current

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
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar") }
                Text("Reptes i assoliments", style = MaterialTheme.typography.titleLarge)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PiuCard(containerColor = extras.yellowSoft) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        PiuMascot(mood = MascotMood.CELEBRATING, size = 86.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cada dia és una nova oportunitat!", style = MaterialTheme.typography.titleMedium, color = extras.onYellowSoft)
                            Spacer(Modifier.height(6.dp))
                            Text("${user.points} punts · ${user.streakDays} dies seguits", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = extras.onYellowSoft)
                            Text(user.userLevelTitle, style = MaterialTheme.typography.bodySmall, color = extras.onYellowSoft.copy(alpha = 0.85f))
                            Spacer(Modifier.height(8.dp))
                            PiuProgressBar(progress = (user.points.toFloat() / user.nextLevelThreshold.toFloat()).coerceIn(0f, 1f), color = extras.actionTeal)
                        }
                    }
                }
            }

            // Mascot Shop & Frame Customization
            item {
                PiuCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Personalitza la mascota", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Escuts de ratxa actius: $streakShields · Fes servir punts per desbloquejar mascotes!",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onOpenMascotShop,
                        colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                        modifier = Modifier.fillMaxWidth().testTag("challenges_open_mascot_shop")
                    ) {
                        Text("Obrir botiga de mascotes i colors")
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(MascotFrameOption.entries) { opt ->
                            val selected = opt == selectedMascotFrame
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectMascotFrame(opt) }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(opt.color)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) PiuTurquoise else extras.cardBorder, CircleShape)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(opt.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }

            listOf("Diari" to "Reptes diaris", "Setmanal" to "Reptes setmanals", "Mensual" to "Objectius mensuals").forEach { (period, heading) ->
                val list = challenges.filter { it.period == period }
                if (list.isNotEmpty()) {
                    item { Text(heading, style = MaterialTheme.typography.titleMedium) }
                    items(list, key = { it.id }) { ch ->
                        val ready = ch.currentProgress >= ch.targetProgress && !ch.isClaimed
                        PiuCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(ch.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                PiuStatusChip(label = if (ch.isClaimed) "Completada" else "+${ch.rewardPoints} pts")
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(ch.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PiuProgressBar(progress = ch.currentProgress.toFloat() / ch.targetProgress.coerceAtLeast(1).toFloat(), modifier = Modifier.weight(1f))
                                Text("${ch.currentProgress}/${ch.targetProgress}", style = MaterialTheme.typography.labelSmall)
                            }
                            if (!ch.isClaimed) {
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { if (ready) onClaimChallenge(ch) else onAdvanceChallenge(ch) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (ready) extras.actionTeal else MaterialTheme.colorScheme.primary,
                                        contentColor = if (ready) extras.onActionTeal else MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text(if (ready) "Reclama recompensa" else "Registra progrés")
                                }
                            }
                        }
                    }
                }
            }

            item { Text("Assoliments", style = MaterialTheme.typography.titleMedium) }
            items(achievements, key = { it.id }) { ach ->
                val icon = when (ach.iconKey) {
                    "fire" -> Icons.Rounded.LocalFireDepartment
                    "quiz" -> Icons.Rounded.Quiz
                    "check" -> Icons.Rounded.CheckCircle
                    "star" -> Icons.Rounded.Star
                    else -> Icons.Rounded.EmojiEvents
                }
                PiuCard(containerColor = if (ach.isUnlocked) extras.turquoiseSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(if (ach.isUnlocked) extras.actionTeal else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = if (ach.isUnlocked) extras.onActionTeal else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ach.title, style = MaterialTheme.typography.titleSmall)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        PiuStatusChip(label = if (ach.isUnlocked) "Desbloquejat" else "Pendent")
                    }
                }
            }

            item {
                Button(
                    onClick = onOpenRealChallenges,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.actionTeal,
                        contentColor = extras.onActionTeal
                    ),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_real_challenges_button")
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Test diari amb IA i duels reals")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenFriendChallenge,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.GroupAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Duet ràpid local (demo)")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
