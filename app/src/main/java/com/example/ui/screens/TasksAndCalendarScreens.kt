package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.CalendarEventEntity
import com.example.data.db.CustomSubjectEntity
import com.example.data.db.TaskEntity
import com.example.data.model.EducationCatalog
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuEmptyState
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.LocalFireDepartment
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuInfo
import com.example.ui.theme.PiuTurquoise
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val DAY_MS = 24L * 60L * 60L * 1000L

private data class TaskCalendarSubj(
    val id: String,
    val name: String,
    val shortName: String
)

private fun mergeSubjectsForTaskCalendar(customSubjects: List<CustomSubjectEntity>): List<TaskCalendarSubj> =
    EducationCatalog.subjects.map { TaskCalendarSubj(it.id, it.name, it.shortName) } +
        customSubjects.map { TaskCalendarSubj(it.subjectId, it.name, it.shortName) }

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    onAddTask: (String, String, String, Long, String) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onToggleCompleted: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit
) {
    var statusFilter by rememberSaveable { mutableStateOf("Totes") }
    var subjectFilter by rememberSaveable { mutableStateOf("all") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val allSubj = remember(customSubjects) { mergeSubjectsForTaskCalendar(customSubjects) }
    val statusOptions = listOf("Totes", "Pendents", "En curs", "Completades")
    val filtered = remember(tasks, statusFilter, subjectFilter) {
        tasks.filter { t ->
            val matchStatus = when (statusFilter) {
                "Pendents" -> t.status == "Pendent"
                "En curs" -> t.status == "En curs"
                "Completades" -> t.status == "Completada"
                else -> true
            }
            val matchSubject = subjectFilter == "all" || t.subjectId == subjectFilter
            matchStatus && matchSubject
        }.sortedBy { it.dueDateMillis }
    }
    val dateFmt = SimpleDateFormat("EEE d MMM", Locale.forLanguageTag("ca-ES"))

    if (showCreateDialog) {
        TaskEditorDialog(
            initial = null,
            subjectOptions = allSubj,
            onDismiss = { showCreateDialog = false },
            onSave = { subj, title, desc, daysOffset, prio, _ ->
                onAddTask(subj, title, desc, System.currentTimeMillis() + daysOffset * DAY_MS, prio)
                showCreateDialog = false
            }
        )
    }

    editingTask?.let { task ->
        TaskEditorDialog(
            initial = task,
            subjectOptions = allSubj,
            onDismiss = { editingTask = null },
            onSave = { subj, title, desc, daysOffset, prio, status ->
                onUpdateTask(
                    task.copy(
                        subjectId = subj,
                        title = title,
                        description = desc,
                        dueDateMillis = if (daysOffset == 0) task.dueDateMillis else System.currentTimeMillis() + daysOffset * DAY_MS,
                        priority = prio,
                        status = status
                    )
                )
                editingTask = null
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = LocalPiuExtras.current.actionTeal,
                contentColor = LocalPiuExtras.current.onActionTeal,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Afegir tasca")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Tasques i deures", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text("Organitza les entregues per assignatura, prioritat i estat.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(statusOptions) { opt ->
                        FilterChip(
                            selected = statusFilter == opt,
                            onClick = { statusFilter = opt },
                            label = { Text(opt) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(selected = subjectFilter == "all", onClick = { subjectFilter = "all" }, label = { Text("Totes mat.") })
                    }
                    items(allSubj) { subj ->
                        FilterChip(selected = subjectFilter == subj.id, onClick = { subjectFilter = subj.id }, label = { Text(subj.shortName) })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    PiuEmptyState(
                        title = "Sense tasques amb aquest filtre",
                        subtitle = "Prem el botó + per afegir una nova activitat o canvia el filtre."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { task ->
                    val subj = allSubj.firstOrNull { it.id == task.subjectId }
                    val isDone = task.status == "Completada"
                    PiuCard(onClick = { editingTask = task }) {
                        Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                            Checkbox(checked = isDone, onCheckedChange = { onToggleCompleted(task) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    task.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                )
                                if (task.description.isNotBlank()) {
                                    Text(task.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                Spacer(Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    PiuStatusChip(label = task.status)
                                    PiuStatusChip(label = task.priority)
                                    Text(
                                        "${subj?.shortName ?: "General"} · ${dateFmt.format(Date(task.dueDateMillis))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Eliminar tasca", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun TaskEditorDialog(
    initial: TaskEntity?,
    subjectOptions: List<TaskCalendarSubj>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, String, String) -> Unit
) {
    var subjectId by remember(initial?.id) { mutableStateOf(initial?.subjectId ?: "math") }
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var desc by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var priority by remember(initial?.id) { mutableStateOf(initial?.priority ?: "Mitjana") }
    var status by remember(initial?.id) { mutableStateOf(initial?.status ?: "Pendent") }
    var daysAhead by remember(initial?.id) { mutableStateOf(if (initial == null) 2 else 0) }

    val dateOptions = listOf(
        0 to if (initial == null) "Avui" else "Mantenir data actual",
        1 to "Demà (1 dia)",
        2 to "D'aquí a 2 dies",
        3 to "D'aquí a 3 dies",
        5 to "D'aquí a 5 dies",
        7 to "D'aquí a 7 dies"
    )
    val selectedDateLabel = dateOptions.firstOrNull { it.first == daysAhead }?.second ?: "D'aquí a $daysAhead dies"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nova tasca" else "Editar tasca") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Títol") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripció") }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                PiuDropdown(
                    label = "Assignatura",
                    selected = subjectOptions.firstOrNull { it.id == subjectId }?.name ?: "Matemàtiques",
                    options = subjectOptions.map { it.name },
                    onSelected = { name -> subjectId = subjectOptions.find { it.name == name }?.id ?: "math" }
                )
                PiuDropdown(
                    label = "Prioritat",
                    selected = priority,
                    options = listOf("Alta", "Mitjana", "Baixa"),
                    onSelected = { priority = it }
                )
                if (initial != null) {
                    PiuDropdown(
                        label = "Estat",
                        selected = status,
                        options = listOf("Pendent", "En curs", "Completada"),
                        onSelected = { status = it }
                    )
                }
                PiuDropdown(
                    label = "Termini",
                    selected = selectedDateLabel,
                    options = dateOptions.map { it.second },
                    onSelected = { chosen ->
                        daysAhead = dateOptions.firstOrNull { it.second == chosen }?.first ?: 2
                    }
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onSave(subjectId, title, desc, daysAhead, priority, status) }) {
                Text("Desar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel·lar") } }
    )
}

@Composable
fun CalendarScreen(
    events: List<CalendarEventEntity>,
    tasks: List<TaskEntity>,
    completedStudyDates: Set<String> = emptySet(),
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    isPlanningWithAi: Boolean = false,
    onAiPlanCalendar: (String) -> Unit = {},
    onBack: () -> Unit,
    onAddEvent: (String, String, String, String, Long, String) -> Unit,
    onUpdateEvent: (CalendarEventEntity) -> Unit,
    onDeleteEvent: (Long) -> Unit,
    onToggleTask: (TaskEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current
    var viewMode by rememberSaveable { mutableStateOf("Setmana") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventEntity?>(null) }
    var aiPrompt by rememberSaveable { mutableStateOf("") }

    val allSubj = remember(customSubjects) { mergeSubjectsForTaskCalendar(customSubjects) }
    val now = remember { System.currentTimeMillis() }
    val filteredEvents = remember(events, viewMode, now) {
        when (viewMode) {
            "Dia" -> events.filter { kotlin.math.abs(it.dateMillis - now) < DAY_MS }
            "Setmana" -> events.filter { it.dateMillis in (now - DAY_MS)..(now + 7 * DAY_MS) }
            else -> events
        }.sortedBy { it.dateMillis }
    }
    val filteredTasks = remember(tasks, viewMode, now) {
        when (viewMode) {
            "Dia" -> tasks.filter { it.status != "Completada" && kotlin.math.abs(it.dueDateMillis - now) < DAY_MS }
            "Setmana" -> tasks.filter { it.status != "Completada" && it.dueDateMillis in (now - DAY_MS)..(now + 7 * DAY_MS) }
            else -> tasks.filter { it.status != "Completada" }
        }.sortedBy { it.dueDateMillis }
    }
    val dateFmt = SimpleDateFormat("EEE d MMM", Locale.forLanguageTag("ca-ES"))
    val monthFmt = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("ca-ES"))
    val keyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }

    if (showAddDialog) {
        EventEditorDialog(
            initial = null,
            subjectOptions = allSubj,
            onDismiss = { showAddDialog = false },
            onSave = { subj, title, desc, type, daysOffset, time ->
                onAddEvent(subj, title, desc, type, now + daysOffset * DAY_MS, time)
                showAddDialog = false
            }
        )
    }

    editingEvent?.let { ev ->
        EventEditorDialog(
            initial = ev,
            subjectOptions = allSubj,
            onDismiss = { editingEvent = null },
            onSave = { subj, title, desc, type, daysOffset, time ->
                onUpdateEvent(
                    ev.copy(
                        subjectId = subj,
                        title = title,
                        description = desc,
                        type = type,
                        dateMillis = if (daysOffset == 0) ev.dateMillis else now + daysOffset * DAY_MS,
                        timeLabel = time
                    )
                )
                editingEvent = null
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = extras.yellowAccent,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Afegir esdeveniment")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar") }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("El meu calendari", style = MaterialTheme.typography.titleLarge)
                        Text(monthFmt.format(Date(now)).replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // AI Calendar Sidekick
                item {
                    PiuCard(containerColor = extras.turquoiseSoft.copy(alpha = 0.65f), borderColor = PiuTurquoise.copy(alpha = 0.4f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = extras.actionTeal)
                            Text("Assistent IA del calendari", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Escriu el que tens pendent i la IA crea els exàmens, entregues i blocs d'estudi automàticament:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = aiPrompt,
                            onValueChange = { aiPrompt = it },
                            placeholder = { Text("Ex: Examen de mates dijous a les 10 i repàs dimecres tarda") },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("ai_calendar_prompt_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onAiPlanCalendar(aiPrompt)
                                aiPrompt = ""
                            },
                            enabled = aiPrompt.isNotBlank() && !isPlanningWithAi,
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.fillMaxWidth().testTag("ai_calendar_plan_button")
                        ) {
                            if (isPlanningWithAi) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = extras.onActionTeal)
                                Spacer(Modifier.width(8.dp))
                                Text("Organitzant calendari...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Organitzar amb IA")
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Dia", "Setmana", "Mes").forEach { mode ->
                            FilterChip(selected = viewMode == mode, onClick = { viewMode = mode }, label = { Text(mode) })
                        }
                    }
                }

                // Compact 7-day strip with Streak Fire badges
                item {
                    val cal = Calendar.getInstance()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        repeat(7) { offset ->
                            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
                            val dayNum = c.get(Calendar.DAY_OF_MONTH)
                            val dayShort = SimpleDateFormat("EE", Locale.forLanguageTag("ca-ES")).format(c.time).take(2)
                            val hasFire = keyFmt.format(c.time) in completedStudyDates
                            val hasEvent = events.any {
                                val ec = Calendar.getInstance().apply { timeInMillis = it.dateMillis }
                                ec.get(Calendar.YEAR) == c.get(Calendar.YEAR) &&
                                    ec.get(Calendar.DAY_OF_YEAR) == c.get(Calendar.DAY_OF_YEAR)
                            }
                            val hasTask = tasks.any {
                                if (it.status == "Completada") false else {
                                    val tc = Calendar.getInstance().apply { timeInMillis = it.dueDateMillis }
                                    tc.get(Calendar.YEAR) == c.get(Calendar.YEAR) &&
                                        tc.get(Calendar.DAY_OF_YEAR) == c.get(Calendar.DAY_OF_YEAR)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (offset == 0) extras.yellowSoft else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(dayShort, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$dayNum", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                    Spacer(Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (hasFire) {
                                            Icon(
                                                Icons.Rounded.LocalFireDepartment,
                                                contentDescription = "Ratxa d'estudi completada",
                                                tint = Color(0xFFFF6D00),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        if (hasEvent) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(PiuCoral)
                                            )
                                        }
                                        if (hasTask) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(PiuInfo)
                                            )
                                        }
                                        if (!hasFire && !hasEvent && !hasTask) {
                                            Box(modifier = Modifier.size(6.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (filteredTasks.isNotEmpty()) {
                    item {
                        Text(
                            "Deures amb entrega propera (${filteredTasks.size})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    items(filteredTasks, key = { "task_${it.id}" }) { task ->
                        val subj = allSubj.firstOrNull { it.id == task.subjectId }
                        PiuCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = task.status == "Completada", onCheckedChange = { onToggleTask(task) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${subj?.shortName ?: "General"} · Entrega ${dateFmt.format(Date(task.dueDateMillis))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                PiuStatusChip(label = task.priority)
                            }
                        }
                    }
                }

                if (filteredEvents.isEmpty() && filteredTasks.isEmpty()) {
                    item {
                        PiuEmptyState(
                            title = "Cap esdeveniment en aquesta vista",
                            subtitle = "Afegeix exàmens, entregues o sessions d'estudi amb el botó + o amb la IA."
                        )
                    }
                } else {
                    items(filteredEvents, key = { it.id }) { ev ->
                        val subj = allSubj.firstOrNull { it.id == ev.subjectId }
                        val barColor = when (ev.type) {
                            "Examen" -> PiuCoral
                            "Entrega" -> PiuInfo
                            "Completada" -> PiuTurquoise
                            else -> extras.yellowAccent
                        }
                        PiuCard(onClick = { editingEvent = ev }) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .height(52.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(barColor)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${subj?.shortName ?: "General"} · ${dateFmt.format(Date(ev.dateMillis))} · ${ev.timeLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (ev.description.isNotBlank()) {
                                        Text(ev.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    PiuStatusChip(label = ev.type)
                                    IconButton(onClick = { onDeleteEvent(ev.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar esdeveniment", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun EventEditorDialog(
    initial: CalendarEventEntity?,
    subjectOptions: List<TaskCalendarSubj>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int, String) -> Unit
) {
    var subjectId by remember(initial?.id) { mutableStateOf(initial?.subjectId ?: "math") }
    var title by remember(initial?.id) { mutableStateOf(initial?.title ?: "") }
    var desc by remember(initial?.id) { mutableStateOf(initial?.description ?: "") }
    var type by remember(initial?.id) { mutableStateOf(initial?.type ?: "Estudi") }
    var timeLabel by remember(initial?.id) { mutableStateOf(initial?.timeLabel ?: "17:00") }
    var daysAhead by remember(initial?.id) { mutableStateOf(if (initial == null) 1 else 0) }

    val dayOptions = listOf(
        0 to if (initial == null) "Avui" else "Mantenir data actual",
        1 to "Demà (1 dia)",
        2 to "D'aquí a 2 dies",
        4 to "D'aquí a 4 dies",
        7 to "D'aquí a 7 dies"
    )
    val selectedDayLabel = dayOptions.firstOrNull { it.first == daysAhead }?.second ?: "D'aquí a $daysAhead dies"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Nou esdeveniment" else "Editar esdeveniment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Títol") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripció") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
                PiuDropdown(
                    label = "Tipus",
                    selected = type,
                    options = listOf("Examen", "Entrega", "Estudi", "Completada"),
                    onSelected = { type = it }
                )
                PiuDropdown(
                    label = "Assignatura",
                    selected = subjectOptions.firstOrNull { it.id == subjectId }?.name ?: "Matemàtiques",
                    options = subjectOptions.map { it.name },
                    onSelected = { name -> subjectId = subjectOptions.find { it.name == name }?.id ?: "math" }
                )
                OutlinedTextField(value = timeLabel, onValueChange = { timeLabel = it }, label = { Text("Hora (p. ex. 09:00)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                PiuDropdown(
                    label = "Dia",
                    selected = selectedDayLabel,
                    options = dayOptions.map { it.second },
                    onSelected = { chosen ->
                        daysAhead = dayOptions.firstOrNull { it.second == chosen }?.first ?: 1
                    }
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank()) onSave(subjectId, title, desc, type, daysAhead, timeLabel) }) {
                Text("Desar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel·lar") } }
    )
}
