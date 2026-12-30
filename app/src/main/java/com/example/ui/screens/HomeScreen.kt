package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.CalendarEventEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.EducationCatalog
import com.example.ui.components.HomeworkCalendarWidgetCard
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuSectionHeader
import com.example.ui.components.PiuStatusChip
import com.example.ui.components.PiuSubjectBadge
import com.example.ui.components.PiuWeeklyActivityChart
import com.example.ui.components.priorityColor
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuNavy
import com.example.ui.theme.PiuTurquoise
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    user: UserProfileEntity,
    notes: List<NoteDocumentEntity>,
    tasks: List<TaskEntity>,
    events: List<CalendarEventEntity>,
    challenges: List<ChallengeEntity>,
    onOpenSubject: (String) -> Unit,
    onOpenAllSubjects: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenAiStudio: (String?) -> Unit,
    onStartQuiz: (String) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenCommunication: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenSocial: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSponsors: () -> Unit,
    showSponsorBanner: Boolean,
    onToggleTask: (TaskEntity) -> Unit,
    onClaimOrAdvanceChallenge: (ChallengeEntity) -> Unit
) {
    val extras = LocalPiuExtras.current
    val dailyChallenge = challenges.firstOrNull { it.period == "Diari" && !it.isClaimed } ?: challenges.firstOrNull()
    val pendingTasks = tasks.filter { it.status != "Completada" }.take(3)
    val dateFmt = SimpleDateFormat("d MMM", Locale.forLanguageTag("ca-ES"))

    val greetingLine = "Bon dia, ${user.firstName}!"

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting + Mascot Hero Card
            item {
                PiuCard(
                    containerColor = extras.yellowSoft,
                    borderColor = extras.yellowAccent.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (user.isPreseededSample) {
                                PiuStatusChip(label = "Dades de mostra")
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(
                                text = greetingLine,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Preparat/da per continuar aprenent?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatPill(icon = Icons.Rounded.LocalFireDepartment, text = "${user.streakDays} dies", tint = PiuCoral)
                                StatPill(icon = Icons.Rounded.Stars, text = "${user.points} pts", tint = extras.iconAccent)
                            }
                        }
                        PiuMascot(
                            mood = if (user.completedActivitiesToday >= user.dailyGoalTarget) MascotMood.CELEBRATING else MascotMood.NEUTRAL,
                            size = 86.dp
                        )
                    }
                }
            }

            // Progress + Daily Challenge side by side on landscape/tablet
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DailyProgressCard(user = user, modifier = Modifier.weight(1f))
                        if (dailyChallenge != null) {
                            DailyChallengeCard(
                                challenge = dailyChallenge,
                                onAction = { onClaimOrAdvanceChallenge(dailyChallenge) },
                                onOpenAll = onOpenChallenges,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        DailyProgressCard(user = user, modifier = Modifier.fillMaxWidth())
                        if (dailyChallenge != null) {
                            DailyChallengeCard(
                                challenge = dailyChallenge,
                                onAction = { onClaimOrAdvanceChallenge(dailyChallenge) },
                                onOpenAll = onOpenChallenges,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Quick Access Shortcuts
            item {
                PiuSectionHeader(title = "Accés ràpid")
                Spacer(Modifier.height(8.dp))
                val quickItems = listOf(
                    QuickAction("Companys", Icons.Rounded.Groups, extras.yellowSoft, onOpenSocial),
                    QuickAction("Pujar apunts", Icons.Rounded.UploadFile, extras.skySoft, onOpenNotes),
                    QuickAction("Estudi IA", Icons.Rounded.AutoAwesome, extras.yellowSoft) { onOpenAiStudio("math") },
                    QuickAction("Recordatoris", Icons.Rounded.NotificationsActive, extras.coralSoft, onOpenReminders),
                    QuickAction("Practicar test", Icons.Rounded.Quiz, extras.turquoiseSoft) { onStartQuiz("math") },
                    QuickAction("Calendari", Icons.Rounded.CalendarMonth, extras.skySoft, onOpenCalendar),
                    QuickAction("Professors", Icons.Rounded.Forum, extras.turquoiseSoft, onOpenCommunication),
                    QuickAction("Reptes", Icons.Rounded.EmojiEvents, extras.yellowSoft, onOpenChallenges)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(quickItems) { action ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = action.bg,
                            modifier = Modifier
                                .width(116.dp)
                                .clickable(onClick = action.onClick)
                                .testTag("quick_${action.label.lowercase().replace(" ", "_")}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(action.icon, contentDescription = action.label, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = action.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Subjects Overview
            item {
                PiuSectionHeader(
                    title = "Les meves assignatures",
                    actionLabel = "Veure totes",
                    onActionClick = onOpenAllSubjects
                )
                Spacer(Modifier.height(8.dp))
                val subjectList = EducationCatalog.subjects
                val rows = if (isWide) subjectList.chunked(2) else subjectList.take(4).chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { subj ->
                                val noteCount = notes.count { it.subjectId == subj.id }
                                val pendingCount = tasks.count { it.subjectId == subj.id && it.status != "Completada" }
                                val avgProgress = subj.topics.map { it.progressPercent }.average().toInt()
                                PiuCard(
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenSubject(subj.id) }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        PiuSubjectBadge(subjectId = subj.id, color = subj.color, size = 38.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                subj.shortName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "$noteCount apunts · $pendingCount pend.",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    PiuProgressBar(progress = avgProgress / 100f, color = subj.color, height = 7.dp)
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Homework Calendar Widget Card
            item {
                HomeworkCalendarWidgetCard(
                    tasks = tasks,
                    events = events,
                    onOpenCalendar = onOpenCalendar,
                    onToggleTask = onToggleTask,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Upcoming Tasks + Weekly Activity Chart
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        UpcomingTasksCard(pendingTasks, dateFmt, onOpenTasks, onToggleTask, Modifier.weight(1f))
                        WeeklyStatsCard(user, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        UpcomingTasksCard(pendingTasks, dateFmt, onOpenTasks, onToggleTask, Modifier.fillMaxWidth())
                        WeeklyStatsCard(user, Modifier.fillMaxWidth())
                    }
                }
            }
            if (showSponsorBanner) {
                item {
                    DiscreetSponsorCard(onOpenAllSponsors = onOpenSponsors)
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

private data class QuickAction(
    val label: String,
    val icon: ImageVector,
    val bg: Color,
    val onClick: () -> Unit
)

@Composable
private fun StatPill(icon: ImageVector, text: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun DailyProgressCard(user: UserProfileEntity, modifier: Modifier = Modifier) {
    val done = user.completedActivitiesToday.coerceAtMost(user.dailyGoalTarget)
    val ratio = if (user.dailyGoalTarget > 0) done.toFloat() / user.dailyGoalTarget.toFloat() else 0f
    PiuCard(modifier = modifier) {
        Text("El teu progrés", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Nivell: ${user.userLevelTitle}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        PiuProgressBar(progress = ratio, color = PiuTurquoise)
        Spacer(Modifier.height(8.dp))
        Text(
            "Objectiu diari: $done de ${user.dailyGoalTarget} activitats completades",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DailyChallengeCard(
    challenge: ChallengeEntity,
    onAction: () -> Unit,
    onOpenAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val readyToClaim = challenge.currentProgress >= challenge.targetProgress && !challenge.isClaimed
    PiuCard(
        modifier = modifier,
        containerColor = LocalPiuExtras.current.turquoiseSoft.copy(alpha = 0.7f),
        borderColor = PiuTurquoise.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Repte d'avui", style = MaterialTheme.typography.titleMedium)
            PiuStatusChip(label = "+${challenge.rewardPoints} punts")
        }
        Spacer(Modifier.height(6.dp))
        Text(challenge.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LocalPiuExtras.current.actionTeal,
                    contentColor = LocalPiuExtras.current.onActionTeal
                ),
                modifier = Modifier.testTag("home_daily_challenge_button")
            ) {
                Text(if (readyToClaim) "Reclama recompensa" else "Comença el repte")
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenAll)
            ) {
                Text(
                    "Més",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun UpcomingTasksCard(
    tasks: List<TaskEntity>,
    dateFmt: SimpleDateFormat,
    onOpenTasks: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    PiuCard(modifier = modifier) {
        PiuSectionHeader(
            title = "Tasques pendents",
            actionLabel = "Veure totes",
            onActionClick = onOpenTasks
        )
        Spacer(Modifier.height(6.dp))
        if (tasks.isEmpty()) {
            Text("Genial! No tens tasques pendents ara mateix.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tasks.forEach { task ->
                    val subj = EducationCatalog.subjectById(task.subjectId)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(end = 10.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = task.status == "Completada", onCheckedChange = { onToggleTask(task) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${subj?.shortName ?: "General"} · ${dateFmt.format(Date(task.dueDateMillis))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(50))
                                .background(priorityColor(task.priority))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyStatsCard(user: UserProfileEntity, modifier: Modifier = Modifier) {
    PiuCard(modifier = modifier) {
        Text("La teva activitat", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Total setmanal: ${user.weeklyActivity.sum()} activitats completades",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        PiuWeeklyActivityChart(values = user.weeklyActivity)
    }
}
