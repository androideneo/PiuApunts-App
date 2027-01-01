package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import com.example.ui.theme.LocalFireDepartment
import com.example.ui.theme.NotificationsActive
import com.example.ui.theme.Stars
import com.example.ui.theme.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.db.CalendarEventEntity
import com.example.data.db.TaskEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.EducationCatalog
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuInfo
import com.example.ui.theme.PiuNavy
import com.example.ui.theme.PiuTurquoise
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun sameCalendarDay(msA: Long, calB: Calendar): Boolean {
    val a = Calendar.getInstance().apply { timeInMillis = msA }
    return a.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
}

/**
 * Interactive 7-day homework & exam calendar strip widget usable inside HomeScreen or the floating panel.
 */
@Composable
fun HomeworkCalendarWidgetCard(
    tasks: List<TaskEntity>,
    events: List<CalendarEventEntity>,
    onOpenCalendar: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    modifier: Modifier = Modifier,
    completedStudyDates: Set<String> = emptySet()
) {
    val extras = LocalPiuExtras.current
    var selectedDayOffset by remember { mutableIntStateOf(0) }
    val baseCal = remember { Calendar.getInstance() }
    val dayShortFmt = remember { SimpleDateFormat("EE", Locale.forLanguageTag("ca-ES")) }
    val dateFmt = remember { SimpleDateFormat("EEE d MMM", Locale.forLanguageTag("ca-ES")) }
    val dateKeyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    val selectedCal = remember(selectedDayOffset) {
        (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, selectedDayOffset) }
    }
    val dayTasks = remember(tasks, selectedCal) {
        tasks.filter { sameCalendarDay(it.dueDateMillis, selectedCal) }
    }
    val dayEvents = remember(events, selectedCal) {
        events.filter { sameCalendarDay(it.dateMillis, selectedCal) }
    }

    PiuCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = extras.yellowAccent.copy(alpha = 0.55f)
    ) {
        PiuSectionHeader(
            title = "Calendari de deures",
            actionLabel = "Obrir",
            onActionClick = onOpenCalendar
        )
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(7) { offset ->
                val c = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
                val hasExam = events.any { it.type == "Examen" && sameCalendarDay(it.dateMillis, c) }
                val hasTask = tasks.any { it.status != "Completada" && sameCalendarDay(it.dueDateMillis, c) } ||
                    events.any { it.type == "Entrega" && sameCalendarDay(it.dateMillis, c) }
                val hasStudyFire = dateKeyFmt.format(c.time) in completedStudyDates
                val selected = offset == selectedDayOffset

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        selected -> extras.yellowSoft
                        offset == 0 -> extras.turquoiseSoft.copy(alpha = 0.45f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedDayOffset = offset }
                        .padding(vertical = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dayShortFmt.format(c.time).take(2).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) extras.onYellowSoft else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            text = "${c.get(Calendar.DAY_OF_MONTH)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) extras.onYellowSoft else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasStudyFire) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Ratxa completada",
                                    tint = Color(0xFFFF6D00),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            if (hasExam) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(PiuCoral))
                            }
                            if (hasTask) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(PiuInfo))
                            }
                            if (!hasStudyFire && !hasExam && !hasTask) {
                                Box(Modifier.size(6.dp).clip(CircleShape).background(Color.Transparent))
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = if (selectedDayOffset == 0) "Avui · ${dateFmt.format(selectedCal.time)}" else dateFmt.format(selectedCal.time),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))

        if (dayTasks.isEmpty() && dayEvents.isEmpty()) {
            val nextPending = tasks.filter { it.status != "Completada" }.minByOrNull { it.dueDateMillis }
            Text(
                text = if (nextPending != null) {
                    "Cap entrega aquest dia. Proper deure: «${nextPending.title}» (${dateFmt.format(Date(nextPending.dueDateMillis))})."
                } else {
                    "Dia lliure! Bon moment per repassar amb Estudi IA."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                dayEvents.forEach { ev ->
                    val subj = EducationCatalog.subjectById(ev.subjectId)?.shortName ?: "General"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (ev.type == "Examen") extras.coralSoft.copy(alpha = 0.6f) else extras.skySoft.copy(alpha = 0.6f))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("$subj · ${ev.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        PiuStatusChip(label = ev.type)
                    }
                }
                dayTasks.forEach { task ->
                    val subj = EducationCatalog.subjectById(task.subjectId)?.shortName ?: "General"
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = task.status == "Completada", onCheckedChange = { onToggleTask(task) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("$subj · Prioritat ${task.priority}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating reminders, homework calendar & streak popup window accessible from the top bar.
 */
@Composable
fun RemindersAndStreakDialog(
    user: UserProfileEntity,
    tasks: List<TaskEntity>,
    events: List<CalendarEventEntity>,
    onDismiss: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenTasks: () -> Unit
) {
    val extras = LocalPiuExtras.current
    val dateFmt = remember { SimpleDateFormat("EEE d MMM", Locale.forLanguageTag("ca-ES")) }
    val pendingTasks = remember(tasks) { tasks.filter { it.status != "Completada" }.sortedBy { it.dueDateMillis }.take(4) }
    val upcomingEvents = remember(events) { events.filter { it.dateMillis >= System.currentTimeMillis() - 86_400_000L }.sortedBy { it.dateMillis }.take(3) }
    val goalDone = user.completedActivitiesToday.coerceAtMost(user.dailyGoalTarget)
    val goalRatio = if (user.dailyGoalTarget > 0) goalDone.toFloat() / user.dailyGoalTarget.toFloat() else 0f

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Surface(color = extras.yellowSoft) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PiuMascot(mood = MascotMood.ENCOURAGING, size = 48.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Recordatoris i ratxa",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = extras.onYellowSoft
                            )
                            Text(
                                "La teva finestreta ràpida d'estudi",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.onYellowSoft.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tancar finestreta", tint = extras.onYellowSoft)
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Streak & Goal Widget Summary
                    PiuCard(containerColor = extras.turquoiseSoft.copy(alpha = 0.45f), borderColor = PiuTurquoise.copy(alpha = 0.35f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = PiuCoral, modifier = Modifier.size(22.dp))
                                Text(
                                    if (user.streakDays == 1) "1 dia seguit" else "${user.streakDays} dies seguits",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Stars, contentDescription = null, tint = extras.iconAccent, modifier = Modifier.size(18.dp))
                                Text("${user.points} pts", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        PiuProgressBar(progress = goalRatio, color = extras.actionTeal)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Objectiu d'avui: $goalDone de ${user.dailyGoalTarget} activitats completades",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Homework & reminders
                    Text("Properes entregues i recordatoris", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    if (pendingTasks.isEmpty() && upcomingEvents.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = PiuTurquoise)
                            Text("No tens recordatoris urgents. Genial feina!", style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        upcomingEvents.forEach { ev ->
                            val subj = EducationCatalog.subjectById(ev.subjectId)?.shortName ?: "General"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (ev.type == "Examen") extras.coralSoft.copy(alpha = 0.55f) else extras.skySoft.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ev.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("$subj · ${dateFmt.format(Date(ev.dateMillis))} · ${ev.timeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    PiuStatusChip(label = ev.type)
                                }
                            }
                        }
                        pendingTasks.forEach { task ->
                            val subj = EducationCatalog.subjectById(task.subjectId)?.shortName ?: "General"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = task.status == "Completada", onCheckedChange = { onToggleTask(task) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("$subj · ${dateFmt.format(Date(task.dueDateMillis))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Box(Modifier.size(8.dp).clip(CircleShape).background(priorityColor(task.priority)))
                            }
                        }
                    }

                    // Tip about home screen widgets
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extras.yellowSoft.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Widgets, contentDescription = null, tint = extras.onYellowSoft, modifier = Modifier.size(20.dp))
                            Text(
                                "També pots afegir els widgets de PiuApunts (Ratxa i Calendari de deures) a la pantalla d'inici del teu mòbil.",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.onYellowSoft
                            )
                        }
                    }

                    // Quick navigation buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onDismiss(); onOpenCalendar() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Calendari", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { onDismiss(); onOpenAiStudio() },
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.weight(1f).testTag("reminders_open_ai_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Estudi IA", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedButton(
                        onClick = { onDismiss(); onOpenTasks() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Veure totes les tasques")
                    }
                }
            }
        }
    }
}
