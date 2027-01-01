package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.db.CustomSubjectEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.TeacherMessageEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.data.model.OpenChallengeEvaluation
import com.example.data.model.OpenChallengePrompt
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuStatusChip
import com.example.ui.components.PiuSubjectBadge
import com.example.ui.components.ThreeDotsThinkingIndicator
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.EmojiEvents
import com.example.ui.theme.GroupAdd
import com.example.ui.theme.LocalFireDepartment
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuSuccess
import com.example.ui.theme.Quiz
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class TeacherChannelUi(
    val subjectId: String,
    val subjectName: String,
    val teacherName: String,
    val officeHoursLabel: String,
    val isAvailableNow: Boolean,
    val color: Color
)

@Composable
fun CommunicationScreen(
    messages: List<TeacherMessageEntity>,
    initialSubjectId: String?,
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    hiddenSubjectIds: Set<String> = emptySet(),
    typingSubjectIds: Set<String> = emptySet(),
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onSendMessage: (String, String) -> Unit
) {
    var activeSubjectId by rememberSaveable { mutableStateOf(initialSubjectId) }
    var draftText by rememberSaveable { mutableStateOf("") }
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }

    val channels = remember(customSubjects, hiddenSubjectIds, currentHour) {
        val builtIn = EducationCatalog.subjects
            .filter { it.id !in hiddenSubjectIds }
            .map { s ->
                TeacherChannelUi(
                    subjectId = s.id,
                    subjectName = s.name,
                    teacherName = s.teacherName,
                    officeHoursLabel = s.officeHoursLabel(),
                    isAvailableNow = s.isAvailableAtHour(currentHour),
                    color = s.color
                )
            }
        val custom = customSubjects
            .filter { it.subjectId !in hiddenSubjectIds }
            .map { cs ->
                TeacherChannelUi(
                    subjectId = cs.subjectId,
                    subjectName = cs.name,
                    teacherName = "Prof. de ${cs.name}",
                    officeHoursLabel = "16:00 – 18:00",
                    isAvailableNow = currentHour in 16 until 18,
                    color = Color(MascotCatalog.hexToArgb(cs.colorHex).toInt())
                )
            }
        builtIn + custom
    }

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

    val timeFmt = remember { SimpleDateFormat("d MMM · HH:mm", Locale.forLanguageTag("ca-ES")) }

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
                        Text("Professorat per assignatura", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Cada docent respon amb el seu horari d'atenció.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(channels, key = { it.subjectId }) { ch ->
                    val subjMsgs = messages.filter { it.subjectId == ch.subjectId }
                    val last = subjMsgs.lastOrNull()
                    val unreadCount = subjMsgs.count { it.isUnread }
                    PiuCard(onClick = { activeSubjectId = ch.subjectId }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PiuSubjectBadge(subjectId = ch.subjectId, color = ch.color, size = 46.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(ch.teacherName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (ch.isAvailableNow) PiuSuccess else MaterialTheme.colorScheme.outline)
                                    )
                                }
                                Text(
                                    "${ch.subjectName} · Horari ${ch.officeHoursLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ch.isAvailableNow) PiuSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    last?.text ?: "Escriu un dubte breu de l'assignatura.",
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
            val ch = channels.firstOrNull { it.subjectId == activeSubjectId } ?: TeacherChannelUi(
                subjectId = activeSubjectId!!,
                subjectName = activeSubjectId!!,
                teacherName = "Professorat",
                officeHoursLabel = "16:00 – 18:00",
                isAvailableNow = currentHour in 16 until 18,
                color = MaterialTheme.colorScheme.primary
            )
            val thread = messages.filter { it.subjectId == ch.subjectId }
            val isTyping = ch.subjectId in typingSubjectIds

            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (initialSubjectId != null) onBack() else activeSubjectId = null
                    }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar") }
                    PiuSubjectBadge(subjectId = ch.subjectId, color = ch.color, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ch.teacherName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            when {
                                isTyping -> "escrivint..."
                                ch.isAvailableNow -> "En línia · ${ch.subjectName} (${ch.officeHoursLabel})"
                                else -> "Fora d'horari · Atenció ${ch.officeHoursLabel}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ch.isAvailableNow || isTyping) PiuSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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
                if (isTyping) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                    ThreeDotsThinkingIndicator(
                                        dotSize = 7.dp,
                                        dotColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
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
                    val sendEnabled = draftText.isNotBlank() && !isTyping
                    val extras = LocalPiuExtras.current
                    Surface(
                        shape = CircleShape,
                        color = if (sendEnabled) extras.actionTeal else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = sendEnabled) {
                                onSendMessage(ch.subjectId, draftText)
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
    notes: List<NoteDocumentEntity> = emptyList(),
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    activeOpenChallenge: OpenChallengePrompt? = null,
    isGeneratingOpenChallenge: Boolean = false,
    isEvaluatingOpenChallenge: Boolean = false,
    lastOpenChallengeResult: OpenChallengeEvaluation? = null,
    streakShields: Int = 0,
    onGenerateOpenChallenge: (String, String, List<NoteDocumentEntity>) -> Unit = { _, _, _ -> },
    onSubmitOpenChallengeAnswer: (String) -> Unit = {},
    onDismissOpenChallenge: () -> Unit = {},
    onOpenMascotShop: () -> Unit = {},
    onOpenFriendChallenge: () -> Unit,
    onOpenRealChallenges: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current

    val subjectOptions = remember(customSubjects) {
        EducationCatalog.subjects.map { it.id to it.name } + customSubjects.map { it.subjectId to it.name }
    }
    var challengeSubjectId by rememberSaveable { mutableStateOf("math") }
    var challengeTopic by rememberSaveable { mutableStateOf("General") }
    var answerDraft by rememberSaveable(activeOpenChallenge?.prompt) { mutableStateOf("") }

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
                Text("Reptes, punts i assoliments", style = MaterialTheme.typography.titleLarge)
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
                            Text("Cada repte suma de veritat!", style = MaterialTheme.typography.titleMedium, color = extras.onYellowSoft)
                            Spacer(Modifier.height(4.dp))
                            Text("${user.points} punts · ${user.streakDays} dies seguits", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = extras.onYellowSoft)
                            Text(user.userLevelTitle, style = MaterialTheme.typography.bodySmall, color = extras.onYellowSoft.copy(alpha = 0.85f))
                            Spacer(Modifier.height(8.dp))
                            PiuProgressBar(progress = (user.points.toFloat() / user.nextLevelThreshold.toFloat()).coerceIn(0f, 1f), color = extras.actionTeal)
                        }
                    }
                }
            }

            // Open Written / Problem Challenge graded by AI
            item {
                PiuCard(
                    containerColor = MaterialTheme.colorScheme.surface,
                    borderColor = extras.actionTeal.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Repte obert amb IA (Redacció / Problema)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        PiuStatusChip(label = "5/10 = +20 pts")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "No és un test: la IA et proposa un problema o pregunta de desenvolupament i la corregeix. A partir d'un 5 sumes +20 a +40 punts; si suspens, en resta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))

                    if (activeOpenChallenge == null) {
                        PiuDropdown(
                            label = "Assignatura del repte",
                            selected = subjectOptions.firstOrNull { it.first == challengeSubjectId }?.second ?: "Matemàtiques",
                            options = subjectOptions.map { it.second },
                            onSelected = { name ->
                                challengeSubjectId = subjectOptions.firstOrNull { it.second == name }?.first ?: "math"
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = challengeTopic,
                            onValueChange = { challengeTopic = it },
                            label = { Text("Tema o focus del repte") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val matchingNotes = notes.filter { it.subjectId == challengeSubjectId && it.isAiReadable }
                                onGenerateOpenChallenge(challengeSubjectId, challengeTopic, matchingNotes)
                            },
                            enabled = !isGeneratingOpenChallenge,
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.fillMaxWidth().testTag("generate_open_challenge_button")
                        ) {
                            if (isGeneratingOpenChallenge) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = extras.onActionTeal)
                                Spacer(Modifier.width(8.dp))
                                Text("Preparant repte amb IA...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Generar repte d'avui")
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.skySoft.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(activeOpenChallenge.topic, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(activeOpenChallenge.prompt, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = answerDraft,
                            onValueChange = { answerDraft = it },
                            label = { Text("La teva resposta / resolució") },
                            minLines = 4,
                            maxLines = 8,
                            enabled = !isEvaluatingOpenChallenge && lastOpenChallengeResult == null,
                            modifier = Modifier.fillMaxWidth().testTag("open_challenge_answer_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        if (lastOpenChallengeResult == null) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = onDismissOpenChallenge,
                                    enabled = !isEvaluatingOpenChallenge,
                                    modifier = Modifier.weight(0.75f)
                                ) {
                                    Text("Canviar")
                                }
                                Button(
                                    onClick = { onSubmitOpenChallengeAnswer(answerDraft) },
                                    enabled = answerDraft.trim().length >= 5 && !isEvaluatingOpenChallenge,
                                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                                    modifier = Modifier.weight(1.25f).testTag("submit_open_challenge_button")
                                ) {
                                    if (isEvaluatingOpenChallenge) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = extras.onActionTeal)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Corregint...")
                                    } else {
                                        Text("Corregir amb IA")
                                    }
                                }
                            }
                        } else {
                            val pass = lastOpenChallengeResult.pointsDelta >= 0
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (pass) extras.turquoiseSoft else extras.coralSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Nota: ${lastOpenChallengeResult.gradeOutOf10}/10",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        PiuStatusChip(
                                            label = if (lastOpenChallengeResult.pointsDelta >= 0) "+${lastOpenChallengeResult.pointsDelta} pts" else "${lastOpenChallengeResult.pointsDelta} pts"
                                        )
                                    }
                                    Text(lastOpenChallengeResult.feedback, style = MaterialTheme.typography.bodySmall)
                                    Button(
                                        onClick = onDismissOpenChallenge,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Nou repte")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Scoring rules summary
            item {
                PiuCard(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                    Text("Com es guanyen i es perden punts", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "• Repte obert IA: +20 pts amb un 5 (fins a +40; resta si suspens)\n" +
                            "• Tests: +40 pts (100%), +20 pts (>=50%), -20 pts (<50%)\n" +
                            "• Pujar apunts: +10 pts per arxiu desat al núvol\n" +
                            "• Desafios multijugador: jugadors x 10 pts per guanyar / -10 pts si perds",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Mascot Shop CTA
            item {
                PiuCard {
                    Text("Botiga de mascotes, colors i escuts", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Congeladors de ratxa actius: $streakShields · Desbloqueja PiuSavi (100 pts), Borradog (500), Waka Paint (750), PlumaGrafica (1000) o GATIA (5000).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = onOpenMascotShop,
                        colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                        modifier = Modifier.fillMaxWidth().testTag("challenges_open_mascot_shop")
                    ) {
                        Text("Obrir botiga de mascotes i colors")
                    }
                }
            }

            if (achievements.isNotEmpty()) {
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
                    Text("Duels en temps real i rànquing")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenFriendChallenge,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.GroupAdd, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Mode pràctica 1v1")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
