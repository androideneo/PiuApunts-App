package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import com.example.ui.theme.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.db.CustomSubjectEntity
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.ui.ActiveQuizSession
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuTurquoise

@Composable
fun QuizScreen(
    session: ActiveQuizSession,
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    onSelectOption: (Int) -> Unit,
    onCheckAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onExit: () -> Unit,
    onRetry: () -> Unit,
    onOpenSubjectNotes: (String) -> Unit
) {
    BackHandler(onBack = onExit)
    val subject = EducationCatalog.subjectById(session.subjectId)
    val customSubj = customSubjects.firstOrNull { it.subjectId == session.subjectId }
    val resolvedName = subject?.name ?: customSubj?.name ?: "Assignatura"
    val extras = LocalPiuExtras.current

    if (session.isFinished) {
        QuizResultsScreen(
            session = session,
            subjectName = resolvedName,
            onRetry = onRetry,
            onViewNotes = { onOpenSubjectNotes(session.subjectId) },
            onGoHome = onExit
        )
        return
    }

    val currentQ = session.questions[session.currentIndex]
    val progress = (session.currentIndex + 1).toFloat() / session.questions.size.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onExit) {
                        Icon(Icons.Rounded.Close, contentDescription = "Sortir del test")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Posa't a prova", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "$resolvedName · Pregunta ${session.currentIndex + 1} de ${session.questions.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (session.isGeneratedByAi) {
                        PiuStatusChip(label = "Personalitzat")
                    }
                }
                Spacer(Modifier.height(8.dp))
                PiuProgressBar(progress = progress, color = subject?.color ?: PiuTurquoise)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                PiuCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                    PiuStatusChip(label = currentQ.concept, containerColor = extras.skySoft)
                    Spacer(Modifier.height(10.dp))
                    Text(currentQ.question, style = MaterialTheme.typography.titleLarge)
                }
            }

            item {
                Column(
                    modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val letters = listOf("A", "B", "C", "D")
                    currentQ.options.forEachIndexed { idx, optText ->
                        val isSelected = session.selectedOption == idx
                        val isCorrect = idx == currentQ.correctIndex
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                session.checked && isCorrect -> extras.turquoiseSoft
                                session.checked && isSelected && !isCorrect -> extras.coralSoft
                                isSelected -> extras.yellowSoft
                                else -> MaterialTheme.colorScheme.surface
                            },
                            label = "optBg"
                        )
                        val borderColor = when {
                            session.checked && isCorrect -> PiuTurquoise
                            session.checked && isSelected && !isCorrect -> PiuCoral
                            isSelected -> extras.yellowAccent
                            else -> extras.cardBorder
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            border = BorderStroke(if (isSelected || (session.checked && isCorrect)) 2.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !session.checked) { onSelectOption(idx) }
                                .testTag("quiz_option_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    letters.getOrElse(idx) { "${idx + 1}" },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    optText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (session.checked && isCorrect) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Correcta", tint = PiuTurquoise)
                                } else if (session.checked && isSelected && !isCorrect) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = "Incorrecta", tint = PiuCoral)
                                }
                            }
                        }
                    }
                }
            }

            if (session.checked) {
                item {
                    val lastCorrect = session.answers.lastOrNull() == true
                    PiuCard(
                        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                        containerColor = if (lastCorrect) extras.turquoiseSoft else extras.coralSoft.copy(alpha = 0.7f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PiuMascot(mood = if (lastCorrect) MascotMood.HAPPY else MascotMood.ENCOURAGING, size = 56.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (lastCorrect) "Molt bé! Resposta correcta." else "Cap problema! Repassem-ho:",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (currentQ.explanation.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(currentQ.explanation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onExit, modifier = Modifier.weight(0.7f).height(50.dp)) {
                    Text("Sortir", maxLines = 1)
                }
                Button(
                    onClick = { if (!session.checked) onCheckAnswer() else onNextQuestion() },
                    enabled = session.checked || session.selectedOption != null,
                    modifier = Modifier.weight(1.3f).height(50.dp).testTag("quiz_action_button")
                ) {
                    Text(
                        if (!session.checked) "Comprovar resposta"
                        else if (session.currentIndex + 1 == session.questions.size) "Veure resultats"
                        else "Següent pregunta"
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizResultsScreen(
    session: ActiveQuizSession,
    subjectName: String,
    onRetry: () -> Unit,
    onViewNotes: () -> Unit,
    onGoHome: () -> Unit
) {
    val total = session.questions.size
    val score = session.score
    val mastered = session.questions.filterIndexed { i, _ -> session.answers.getOrNull(i) == true }.map { it.concept }.distinct()
    val weak = session.questions.filterIndexed { i, _ -> session.answers.getOrNull(i) != true }.map { it.concept }.distinct()
    val extras = LocalPiuExtras.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            val delta = MascotCatalog.quizPointsDelta(score, total)
            val deltaLabel = if (delta >= 0) "+$delta punts guanyats" else "$delta punts"
            PiuMascot(mood = if (score * 2 >= total) MascotMood.CELEBRATING else MascotMood.ENCOURAGING, size = 112.dp)
            Spacer(Modifier.height(10.dp))
            Text("$score de $total respostes correctes", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(
                when {
                    score == total -> "Ple absolut en $subjectName! (+40 punts)"
                    score * 2 >= total -> "Aprovat en $subjectName! (+20 punts). Si ho fas tot bé guanyaràs +40."
                    else -> "Has suspès aquest intent ($delta punts). Repassa els conceptes clau abans de reintentar."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            PiuStatusChip(
                label = deltaLabel,
                containerColor = if (delta < 0) MaterialTheme.colorScheme.errorContainer else extras.turquoiseSoft,
                contentColor = if (delta < 0) MaterialTheme.colorScheme.onErrorContainer else extras.onTurquoiseSoft
            )
        }

        if (mastered.isNotEmpty()) {
            item {
                PiuCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(), containerColor = extras.turquoiseSoft.copy(alpha = 0.7f)) {
                    Text("El que ja domines", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    mastered.forEach { c -> Text("✓ $c", style = MaterialTheme.typography.bodyMedium) }
                }
            }
        }

        if (weak.isNotEmpty()) {
            item {
                PiuCard(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(), containerColor = extras.yellowSoft) {
                    Text("Cal repassar", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    weak.forEach { c -> Text("• $c", style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Recomanació personalitzada: et recomanem repassar ${weak.joinToString(", ")} abans del pròxim intent.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Tornar a practicar") }
                OutlinedButton(onClick = onViewNotes, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Veure els apunts")
                }
                OutlinedButton(onClick = onGoHome, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Anar a l'inici")
                }
            }
        }
    }
}
