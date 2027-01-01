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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.CalendarEventEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.CustomSubjectEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.notifications.PiuNotificationHelper
import com.example.ui.FocusCompletionSummary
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
import com.example.ui.theme.AccountTree
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.CalendarMonth
import com.example.ui.theme.EmojiEvents
import com.example.ui.theme.Forum
import com.example.ui.theme.Groups
import com.example.ui.theme.LocalFireDepartment
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.NotificationsActive
import com.example.ui.theme.NotificationsOff
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuTurquoise
import com.example.ui.theme.PlayArrow
import com.example.ui.theme.Quiz
import com.example.ui.theme.Stars
import com.example.ui.theme.Stop
import com.example.ui.theme.Timer
import com.example.ui.theme.UploadFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class HomeSubjectTile(
    val id: String,
    val shortName: String,
    val color: Color,
    val avgProgress: Int
)

@Composable
fun HomeScreen(
    user: UserProfileEntity,
    notes: List<NoteDocumentEntity>,
    tasks: List<TaskEntity>,
    events: List<CalendarEventEntity>,
    challenges: List<ChallengeEntity>,
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    isStudySessionActive: Boolean = false,
    focusTotalSeconds: Int = 900,
    focusRemainingSeconds: Int = 900,
    showFocusDndDialog: Boolean = false,
    focusCompletionSummary: FocusCompletionSummary? = null,
    onRequestStartFocus: () -> Unit = {},
    onDismissFocusDndDialog: () -> Unit = {},
    onConfirmStartFocus: (Boolean) -> Unit = {},
    onStopFocusEarly: () -> Unit = {},
    onDismissFocusCompletion: () -> Unit = {},
    onOpenSubject: (String) -> Unit,
    onOpenAllSubjects: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenAiStudio: (String?) -> Unit,
    onStartQuiz: (String) -> Unit,
    onOpenStudyTools: () -> Unit = {},
    onOpenCalendar: () -> Unit,
    onOpenTasks: () -> Unit,
    onOpenCommunication: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenSocial: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenSponsors: () -> Unit,
    showSponsorBanner: Boolean,
    onToggleTask: (TaskEntity) -> Unit
) {
    val extras = LocalPiuExtras.current
    val context = LocalContext.current
    val pendingTasks = tasks.filter { it.status != "Completada" }.take(3)
    val dateFmt = remember { SimpleDateFormat("d MMM", Locale.forLanguageTag("ca-ES")) }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val studiedToday = todayKey in user.completedStudyDates
    val greetingLine = "Bon dia, ${user.firstName}!"

    val visibleSubjects = remember(user.hiddenSubjectIdsCsv, customSubjects) {
        val hidden = user.hiddenSubjectIds
        val builtIn = EducationCatalog.subjects
            .filter { it.id !in hidden }
            .map { s ->
                HomeSubjectTile(
                    id = s.id,
                    shortName = s.shortName,
                    color = s.color,
                    avgProgress = s.topics.map { it.progressPercent }.average().toInt()
                )
            }
        val custom = customSubjects
            .filter { it.subjectId !in hidden }
            .map { cs ->
                HomeSubjectTile(
                    id = cs.subjectId,
                    shortName = cs.shortName,
                    color = Color(MascotCatalog.hexToArgb(cs.colorHex).toInt()),
                    avgProgress = 0
                )
            }
        builtIn + custom
    }

    if (showFocusDndDialog) {
        val hasDnd = PiuNotificationHelper.hasDndPolicyAccess(context)
        AlertDialog(
            onDismissRequest = onDismissFocusDndDialog,
            icon = { Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = extras.actionTeal) },
            title = { Text("Silenciar notificacions d'altres apps?") },
            text = {
                Text(
                    "Durant la sessió d'estudi de ${user.dailyStudyMinutes} min bloquejarem les distraccions dins de PiuApunts (botiga, xats, rànquing i ajustos).\n\n" +
                        if (hasDnd) {
                            "Estàs d'acord que silenciïm també les notificacions d'altres apps fins que acabis?"
                        } else {
                            "Vols activar el mode No Molestar per silenciar també altres apps, o prefereixes començar només bloquejant les distraccions de PiuApunts?"
                        }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!hasDnd) {
                            runCatching { context.startActivity(PiuNotificationHelper.buildDndPermissionIntent()) }
                        }
                        onConfirmStartFocus(hasDnd)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                ) {
                    Text(if (hasDnd) "Silenciar i començar" else "Donar permís i començar")
                }
            },
            dismissButton = {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(onClick = { onConfirmStartFocus(false) }) {
                        Text("No fa falta, només bloquejar dins l'app")
                    }
                    TextButton(onClick = onDismissFocusDndDialog) {
                        Text("Cancel·lar")
                    }
                }
            }
        )
    }

    focusCompletionSummary?.let { summary ->
        AlertDialog(
            onDismissRequest = onDismissFocusCompletion,
            icon = { PiuMascot(mood = MascotMood.CELEBRATING, size = 72.dp) },
            title = { Text("Sessió d'estudi completada!") },
            text = {
                Text(
                    "Has acabat els teus ${summary.minutesCompleted} minuts d'estudi! " +
                        "S'ha activat el foc de la ratxa d'avui al calendari.\n\n" +
                        "Ratxa actual: ${summary.newStreakDays} dies seguits (+${summary.pointsAwarded} punts)."
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissFocusCompletion,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                ) {
                    Text("Genial!")
                }
            }
        )
    }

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
                            Text(
                                text = greetingLine,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (studiedToday) {
                                    "Ratxa d'avui completada! Continua repassant al teu ritme."
                                } else {
                                    "Dedica ${user.dailyStudyMinutes} minuts avui per encendre el foc de la ratxa."
                                },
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
                            mood = if (studiedToday) MascotMood.CELEBRATING else MascotMood.NEUTRAL,
                            size = 86.dp
                        )
                    }
                }
            }

            // Focus Study Session Card
            item {
                FocusStudySessionCard(
                    dailyStudyMinutes = user.dailyStudyMinutes,
                    studiedToday = studiedToday,
                    isActive = isStudySessionActive,
                    totalSeconds = focusTotalSeconds,
                    remainingSeconds = focusRemainingSeconds,
                    onStart = onRequestStartFocus,
                    onStop = onStopFocusEarly
                )
            }

            // Progress + Open AI Challenge side by side on landscape/tablet
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DailyProgressCard(user = user, studiedToday = studiedToday, modifier = Modifier.weight(1f))
                        OpenAiChallengeSpotlightCard(
                            onOpenChallenge = onOpenChallenges,
                            onStartQuickQuiz = { onStartQuiz("math") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        DailyProgressCard(user = user, studiedToday = studiedToday, modifier = Modifier.fillMaxWidth())
                        OpenAiChallengeSpotlightCard(
                            onOpenChallenge = onOpenChallenges,
                            onStartQuickQuiz = { onStartQuiz("math") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Quick Access Shortcuts
            item {
                PiuSectionHeader(title = "Accés ràpid")
                Spacer(Modifier.height(8.dp))
                val quickItems = listOf(
                    QuickAction("Esquemes i mapes", Icons.Rounded.AccountTree, extras.coralSoft, onOpenStudyTools),
                    QuickAction("Estudi IA", Icons.Rounded.AutoAwesome, extras.yellowSoft) { onOpenAiStudio("math") },
                    QuickAction("Pujar apunts", Icons.Rounded.UploadFile, extras.skySoft, onOpenNotes),
                    QuickAction("Practicar test", Icons.Rounded.Quiz, extras.turquoiseSoft) { onStartQuiz("math") },
                    QuickAction("Companys i rànquing", Icons.Rounded.Groups, extras.yellowSoft, onOpenSocial),
                    QuickAction("Calendari", Icons.Rounded.CalendarMonth, extras.skySoft, onOpenCalendar),
                    QuickAction("Professors", Icons.Rounded.Forum, extras.turquoiseSoft, onOpenCommunication),
                    QuickAction("Reptes i botiga", Icons.Rounded.EmojiEvents, extras.yellowSoft, onOpenChallenges),
                    QuickAction("Recordatoris", Icons.Rounded.NotificationsActive, extras.coralSoft, onOpenReminders)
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
                val rows = if (isWide) visibleSubjects.chunked(2) else visibleSubjects.take(4).chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { subj ->
                                val noteCount = notes.count { it.subjectId == subj.id }
                                val pendingCount = tasks.count { it.subjectId == subj.id && it.status != "Completada" }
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
                                    PiuProgressBar(progress = subj.avgProgress / 100f, color = subj.color, height = 7.dp)
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Homework & Streak Fire Calendar Widget Card
            item {
                HomeworkCalendarWidgetCard(
                    tasks = tasks,
                    events = events,
                    completedStudyDates = user.completedStudyDates,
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

@Composable
private fun FocusStudySessionCard(
    dailyStudyMinutes: Int,
    studiedToday: Boolean,
    isActive: Boolean,
    totalSeconds: Int,
    remainingSeconds: Int,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    val extras = LocalPiuExtras.current
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedClock = String.format(Locale.US, "%02d:%02d", mins, secs)
    val progress = if (totalSeconds > 0) (totalSeconds - remainingSeconds).toFloat() / totalSeconds.toFloat() else 0f

    PiuCard(
        containerColor = if (isActive) extras.turquoiseSoft else MaterialTheme.colorScheme.surface,
        borderColor = if (isActive) PiuTurquoise else extras.cardBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Timer, contentDescription = null, tint = if (isActive) PiuTurquoise else extras.iconAccent)
                Text(
                    if (isActive) "Sessió d'estudi en curs" else "Sessió d'estudi diària",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            PiuStatusChip(label = if (isActive) formattedClock else if (studiedToday) "Fet avui" else "$dailyStudyMinutes min")
        }
        Spacer(Modifier.height(6.dp))
        Text(
            if (isActive) {
                "Botiga, xats i ajustos bloquejats per evitar distraccions. Pots estudiar amb el llibre en paper, fer consultes a Estudi IA, tests o esquemes!"
            } else {
                "Prem començar per activar el temporitzador (${dailyStudyMinutes} min). Bloqueja distraccions de l'app mentre estudies amb el teu llibre o apunts."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (isActive) {
            Spacer(Modifier.height(10.dp))
            PiuProgressBar(progress = progress, color = PiuTurquoise)
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onStop,
                modifier = Modifier.fillMaxWidth().testTag("stop_focus_session_button")
            ) {
                Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Aturar sessió")
            }
        } else {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                modifier = Modifier.fillMaxWidth().testTag("start_focus_session_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Començar sessió de $dailyStudyMinutes min")
            }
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
private fun DailyProgressCard(user: UserProfileEntity, studiedToday: Boolean, modifier: Modifier = Modifier) {
    val ratio = if (studiedToday) 1f else (user.completedActivitiesToday.toFloat() / user.dailyGoalTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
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
            if (studiedToday) {
                "Sessió de ${user.dailyStudyMinutes} min completada avui!"
            } else {
                "Objectiu diari: ${user.dailyStudyMinutes} min d'estudi per activar la ratxa."
            },
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun OpenAiChallengeSpotlightCard(
    onOpenChallenge: () -> Unit,
    onStartQuickQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalPiuExtras.current
    PiuCard(
        modifier = modifier,
        containerColor = extras.turquoiseSoft.copy(alpha = 0.7f),
        borderColor = PiuTurquoise.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Repte escrit amb IA", style = MaterialTheme.typography.titleMedium)
            PiuStatusChip(label = "+20 a +40 pts")
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Resol un problema o pregunta de redactar. La IA ho corregeix del 0 al 10 i et dona punts reals (o en resta si suspens).",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onOpenChallenge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extras.actionTeal,
                    contentColor = extras.onActionTeal
                ),
                modifier = Modifier.testTag("home_daily_challenge_button")
            ) {
                Text("Fer repte")
            }
            OutlinedButton(onClick = onStartQuickQuiz) {
                Text("Test ràpid")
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
