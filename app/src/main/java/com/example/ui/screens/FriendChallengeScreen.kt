package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import com.example.ui.theme.EmojiEvents
import com.example.ui.theme.ErrorOutline
import com.example.ui.theme.Group
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import com.example.ui.theme.Replay
import com.example.ui.theme.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DemoFriendProfile
import com.example.data.model.EducationCatalog
import com.example.data.model.FriendChallengeCatalog
import com.example.data.model.FriendChallengeWinner
import com.example.data.model.QuizQuestion
import com.example.data.model.MascotCatalog
import com.example.ui.components.MascotAvatar
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuStatusChip
import com.example.ui.components.PiuSubjectBadge
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import kotlinx.coroutines.delay
import kotlin.random.Random

private enum class ChallengePhase { SETUP, PLAYING, RESULTS }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FriendChallengeScreen(
    userName: String,
    onChallengeCompleted: (Int) -> Unit,
    onBack: () -> Unit
) {
    val extras = LocalPiuExtras.current
    var phase by remember { mutableStateOf(ChallengePhase.SETUP) }
    var selectedFriend by remember { mutableStateOf(FriendChallengeCatalog.demoFriends.first()) }
    var selectedSubjectId by remember { mutableStateOf("math") }
    var questionCount by remember { mutableIntStateOf(5) }

    // Active duel state
    var questions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var checked by remember { mutableStateOf(false) }
    var userCorrect by remember { mutableIntStateOf(0) }
    var userCompleted by remember { mutableIntStateOf(0) }
    var userElapsedSec by remember { mutableIntStateOf(0) }

    var friendCorrect by remember { mutableIntStateOf(0) }
    var friendCompleted by remember { mutableIntStateOf(0) }
    var friendElapsedSec by remember { mutableIntStateOf(0) }
    var friendFinished by remember { mutableStateOf(false) }
    var friendSchedule by remember { mutableStateOf<List<Pair<Int, Boolean>>>(emptyList()) }
    var userFinished by remember { mutableStateOf(false) }
    var rewardGranted by remember { mutableStateOf(false) }

    BackHandler {
        if (phase == ChallengePhase.PLAYING) phase = ChallengePhase.SETUP else onBack()
    }

    fun startNewDuel() {
        val subj = EducationCatalog.subjectById(selectedSubjectId) ?: EducationCatalog.subjects.first()
        val chosen = subj.quizQuestions.shuffled().take(questionCount.coerceAtMost(subj.quizQuestions.size))
        questions = chosen
        currentIndex = 0
        selectedOption = null
        checked = false
        userCorrect = 0
        userCompleted = 0
        userElapsedSec = 0
        userFinished = false

        friendCorrect = 0
        friendCompleted = 0
        friendElapsedSec = 0
        friendFinished = false
        rewardGranted = false

        // Build balanced demo opponent schedule (realistic timing and accuracy)
        var cumSec = 0
        friendSchedule = chosen.map {
            val step = Random.nextInt(selectedFriend.minSecPerQuestion, selectedFriend.maxSecPerQuestion + 1)
            cumSec += step
            val ok = Random.nextFloat() < selectedFriend.baseAccuracy
            cumSec to ok
        }
        phase = ChallengePhase.PLAYING
    }

    // Live timer during challenge (ticks for both participants until both finish)
    LaunchedEffect(phase, userFinished, friendFinished) {
        if (phase == ChallengePhase.PLAYING && (!userFinished || !friendFinished)) {
            while (phase == ChallengePhase.PLAYING && (!userFinished || !friendFinished)) {
                delay(1000L)
                if (!userFinished) userElapsedSec += 1
                if (!friendFinished) {
                    friendElapsedSec += 1
                    val doneList = friendSchedule.filter { it.first <= friendElapsedSec }
                    friendCompleted = doneList.size
                    friendCorrect = doneList.count { it.second }
                    if (friendCompleted >= questions.size) {
                        friendFinished = true
                    }
                }
            }
        }
    }

    // If user finishes before demo friend, jump friend forward cleanly to final results
    LaunchedEffect(phase, userFinished) {
        if (phase == ChallengePhase.PLAYING && userFinished) {
            if (!friendFinished && friendSchedule.isNotEmpty()) {
                // Let the user watch briefly or finalize after 1s so results are instant and smooth
                delay(900L)
                friendCompleted = questions.size
                friendCorrect = friendSchedule.count { it.second }
                friendElapsedSec = friendSchedule.lastOrNull()?.first ?: friendElapsedSec
                friendFinished = true
            }
            if (!rewardGranted) {
                val outcome = FriendChallengeCatalog.determineOutcome(
                    userCorrect = userCorrect,
                    userTimeSeconds = userElapsedSec,
                    friendCorrect = friendCorrect,
                    friendTimeSeconds = friendElapsedSec,
                    friendName = selectedFriend.displayName
                )
                val pts = when (outcome.winner) {
                    FriendChallengeWinner.USER -> MascotCatalog.duelWinReward(2)
                    FriendChallengeWinner.TIE -> 0
                    FriendChallengeWinner.FRIEND -> -MascotCatalog.DUEL_LOSS_PENALTY
                }
                onChallengeCompleted(pts)
                rewardGranted = true
            }
            phase = ChallengePhase.RESULTS
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (phase == ChallengePhase.PLAYING) phase = ChallengePhase.SETUP else onBack() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reptes amb amics", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Participants de demostració locals",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (phase == ChallengePhase.PLAYING) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extras.yellowSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = extras.onYellowSoft, modifier = Modifier.size(16.dp))
                            Text(
                                FriendChallengeCatalog.formatDuration(userElapsedSec),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = extras.onYellowSoft
                            )
                        }
                    }
                }
            }
        }

        when (phase) {
            ChallengePhase.SETUP -> {
                val subject = EducationCatalog.subjectById(selectedSubjectId) ?: EducationCatalog.subjects.first()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = extras.skySoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Info, contentDescription = null, tint = extras.onSkySoft)
                                Text(
                                    "Aquest repte utilitza comptes de demostració locals per provar la mecànica. Guanya qui aconsegueix més encerts; el temps només decideix en cas d'empat!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.onSkySoft
                                )
                            }
                        }
                    }

                    item {
                        Text("1. Tria un amic/a (demo local)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    items(FriendChallengeCatalog.demoFriends, key = { it.id }) { friend ->
                        val active = friend.id == selectedFriend.id
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) extras.turquoiseSoft else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) extras.actionTeal else extras.cardBorder.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFriend = friend }
                                .testTag("pick_friend_${friend.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MascotAvatar(
                                    mascotId = "",
                                    blendColorArgb = MascotCatalog.DEFAULT_BLEND_ARGB,
                                    size = 44.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(friend.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Text(friend.courseLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                PiuStatusChip(label = if (active) "Seleccionat" else "Demo local")
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text("2. Tria assignatura i qüestionari", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            EducationCatalog.subjects.forEach { subj ->
                                FilterChip(
                                    selected = subj.id == selectedSubjectId,
                                    onClick = { selectedSubjectId = subj.id },
                                    label = { Text(subj.shortName) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(3, 5).forEach { count ->
                                val available = subject.quizQuestions.size
                                val label = "${count.coerceAtMost(available)} preguntes"
                                FilterChip(
                                    selected = questionCount == count,
                                    onClick = { questionCount = count },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    item {
                        PiuCard(containerColor = extras.yellowSoft) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PiuSubjectBadge(subjectId = subject.id, color = subject.color, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Invitació preparada",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = extras.onYellowSoft
                                    )
                                    Text(
                                        "$userName vs ${selectedFriend.displayName}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = extras.onYellowSoft
                                    )
                                    Text(
                                        "${subject.name} · ${questionCount.coerceAtMost(subject.quizQuestions.size)} preguntes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = extras.onYellowSoft.copy(alpha = 0.85f)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { startNewDuel() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extras.actionTeal,
                                    contentColor = extras.onActionTeal
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("start_friend_challenge_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Convidar i començar repte")
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }

            ChallengePhase.PLAYING -> {
                val total = questions.size.coerceAtLeast(1)
                val q = questions.getOrNull(currentIndex) ?: return

                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Dual progress card (two separate progress bars: questions completed + correct answers!)
                    item {
                        PiuCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Progrés en directe", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                PiuStatusChip(label = "Prioritat: encerts")
                            }
                            Spacer(Modifier.height(10.dp))
                            ParticipantProgressRow(
                                label = "Tu ($userName)",
                                completed = userCompleted,
                                correct = userCorrect,
                                total = total,
                                barColor = extras.actionTeal
                            )
                            Spacer(Modifier.height(10.dp))
                            ParticipantProgressRow(
                                label = selectedFriend.displayName,
                                completed = friendCompleted,
                                correct = friendCorrect,
                                total = total,
                                barColor = selectedFriend.avatarColor
                            )
                        }
                    }

                    // Question Card
                    item {
                        PiuCard {
                            Text(
                                "Pregunta ${currentIndex + 1} de $total · ${q.concept}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(q.question, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    // Options
                    items(q.options.size) { idx ->
                        val isSelected = selectedOption == idx
                        val isCorrect = idx == q.correctIndex
                        val bg = when {
                            checked && isCorrect -> extras.turquoiseSoft
                            checked && isSelected && !isCorrect -> extras.coralSoft
                            isSelected -> extras.yellowSoft
                            else -> MaterialTheme.colorScheme.surface
                        }
                        val fg = when {
                            checked && isCorrect -> extras.onTurquoiseSoft
                            checked && isSelected && !isCorrect -> extras.onCoralSoft
                            isSelected -> extras.onYellowSoft
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        val border = when {
                            checked && isCorrect -> extras.actionTeal
                            checked && isSelected && !isCorrect -> PiuCoral
                            isSelected -> extras.yellowAccent
                            else -> extras.cardBorder.copy(alpha = 0.7f)
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(if (isSelected || (checked && isCorrect)) 2.dp else 1.dp, border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !checked && !userFinished) { selectedOption = idx }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = fg
                                )
                                Text(q.options[idx], style = MaterialTheme.typography.bodyMedium, color = fg, modifier = Modifier.weight(1f))
                                if (checked && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Correcta", tint = fg)
                                } else if (checked && isSelected && !isCorrect) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = "Incorrecta", tint = fg)
                                }
                            }
                        }
                    }

                    if (checked) {
                        item {
                            val ok = selectedOption == q.correctIndex
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (ok) extras.turquoiseSoft else extras.coralSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (ok) "Correcte! ${q.explanation}" else "No passa res! ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (ok) extras.onTurquoiseSoft else extras.onCoralSoft,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom action button
                Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            enabled = (!checked && selectedOption != null) || (checked && !userFinished),
                            onClick = {
                                if (!checked) {
                                    checked = true
                                    userCompleted += 1
                                    if (selectedOption == q.correctIndex) userCorrect += 1
                                } else {
                                    if (currentIndex + 1 >= total) {
                                        userFinished = true
                                    } else {
                                        currentIndex += 1
                                        selectedOption = null
                                        checked = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.actionTeal,
                                contentColor = extras.onActionTeal
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                when {
                                    !checked -> "Comprovar resposta"
                                    currentIndex + 1 >= total -> "Acabar i veure resultats"
                                    else -> "Següent pregunta"
                                }
                            )
                        }
                    }
                }
            }

            ChallengePhase.RESULTS -> {
                val total = questions.size.coerceAtLeast(1)
                val outcome = FriendChallengeCatalog.determineOutcome(
                    userCorrect = userCorrect,
                    userTimeSeconds = userElapsedSec,
                    friendCorrect = friendCorrect,
                    friendTimeSeconds = friendElapsedSec,
                    friendName = selectedFriend.displayName
                )
                val title = when (outcome.winner) {
                    FriendChallengeWinner.USER -> "Enhorabona! Has guanyat!"
                    FriendChallengeWinner.TIE -> "Empat espectacular!"
                    FriendChallengeWinner.FRIEND -> "Gran esforç! Ha guanyat ${selectedFriend.displayName}"
                }
                val bonusPts = when (outcome.winner) {
                    FriendChallengeWinner.USER -> MascotCatalog.duelWinReward(2)
                    FriendChallengeWinner.TIE -> 0
                    FriendChallengeWinner.FRIEND -> -MascotCatalog.DUEL_LOSS_PENALTY
                }
                val bonusLabel = if (bonusPts > 0) "+$bonusPts punts aconseguits" else if (bonusPts < 0) "$bonusPts punts" else "Empat (0 punts)"

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    item {
                        PiuMascot(
                            mood = if (outcome.winner == FriendChallengeWinner.FRIEND) MascotMood.ENCOURAGING else MascotMood.CELEBRATING,
                            size = 112.dp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(title, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            outcome.reasonText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        PiuStatusChip(
                            label = bonusLabel,
                            containerColor = if (bonusPts < 0) MaterialTheme.colorScheme.errorContainer else extras.turquoiseSoft,
                            contentColor = if (bonusPts < 0) MaterialTheme.colorScheme.onErrorContainer else extras.onTurquoiseSoft
                        )
                    }

                    item {
                        PiuCard(containerColor = extras.yellowSoft.copy(alpha = 0.7f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = extras.onYellowSoft)
                                Text("Classificació final", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = extras.onYellowSoft)
                            }
                            Spacer(Modifier.height(10.dp))
                            ResultRow(
                                name = "Tu ($userName)",
                                correct = userCorrect,
                                total = total,
                                timeSec = userElapsedSec,
                                isWinner = outcome.winner == FriendChallengeWinner.USER || outcome.winner == FriendChallengeWinner.TIE
                            )
                            Spacer(Modifier.height(8.dp))
                            ResultRow(
                                name = selectedFriend.displayName,
                                correct = friendCorrect,
                                total = total,
                                timeSec = friendElapsedSec,
                                isWinner = outcome.winner == FriendChallengeWinner.FRIEND || outcome.winner == FriendChallengeWinner.TIE
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Regla del repte: el guanyador es decideix primer pel nombre d'encerts. El temps només s'utilitza per desempatar.",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.onYellowSoft.copy(alpha = 0.85f)
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { phase = ChallengePhase.SETUP },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extras.actionTeal,
                                    contentColor = extras.onActionTeal
                                ),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("new_friend_challenge_button")
                            ) {
                                Icon(Icons.Rounded.Replay, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Fer un altre repte")
                            }
                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Tornar a reptes")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParticipantProgressRow(
    label: String,
    completed: Int,
    correct: Int,
    total: Int,
    barColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "$completed/$total resp. · $correct encerts",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        PiuProgressBar(
            progress = completed.toFloat() / total.coerceAtLeast(1).toFloat(),
            color = barColor,
            height = 8.dp
        )
    }
}

@Composable
private fun ResultRow(
    name: String,
    correct: Int,
    total: Int,
    timeSec: Int,
    isWinner: Boolean
) {
    val extras = LocalPiuExtras.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        border = if (isWinner) BorderStroke(1.5.dp, extras.actionTeal) else null,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = if (isWinner) Icons.Rounded.EmojiEvents else Icons.Rounded.Group,
                    contentDescription = null,
                    tint = if (isWinner) extras.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Text(
                        "Temps: ${FriendChallengeCatalog.formatDuration(timeSec)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                "$correct/$total encerts",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isWinner) extras.iconAccent else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
