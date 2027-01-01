package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.db.CustomSubjectEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.TaskEntity
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuStatusChip
import com.example.ui.components.PiuSubjectBadge
import com.example.ui.theme.AccountTree
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.Description
import com.example.ui.theme.ExpandLess
import com.example.ui.theme.ExpandMore
import com.example.ui.theme.FormatListBulleted
import com.example.ui.theme.Forum
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.Quiz
import com.example.ui.theme.Style
import com.example.ui.theme.Visibility
import com.example.ui.theme.VisibilityOff

private data class SubjectCardModel(
    val id: String,
    val name: String,
    val description: String,
    val color: Color,
    val topicCount: Int,
    val progress: Int,
    val isOptative: Boolean,
    val isCustom: Boolean,
    val isHidden: Boolean
)

@Composable
fun SubjectsScreen(
    notes: List<NoteDocumentEntity>,
    tasks: List<TaskEntity>,
    hiddenSubjectIds: Set<String> = emptySet(),
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    onToggleSubjectVisibility: (String) -> Unit = {},
    onCreateCustomSubject: (String, String, String, List<String>) -> Unit = { _, _, _, _ -> },
    onSelectSubject: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    var showHidden by rememberSaveable { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val allSubjects = remember(hiddenSubjectIds, customSubjects) {
        val builtIn = EducationCatalog.subjects.map { s ->
            SubjectCardModel(
                id = s.id,
                name = s.name,
                description = s.description,
                color = s.color,
                topicCount = s.topics.size,
                progress = s.topics.map { it.progressPercent }.average().toInt(),
                isOptative = s.isOptative,
                isCustom = false,
                isHidden = s.id in hiddenSubjectIds
            )
        }
        val custom = customSubjects.map { cs ->
            SubjectCardModel(
                id = cs.subjectId,
                name = cs.name,
                description = "Assignatura personalitzada (${cs.topicsList.size} temes)",
                color = Color(MascotCatalog.hexToArgb(cs.colorHex).toInt()),
                topicCount = cs.topicsList.size,
                progress = 0,
                isOptative = false,
                isCustom = true,
                isHidden = cs.subjectId in hiddenSubjectIds
            )
        }
        builtIn + custom
    }

    val filtered = remember(allSubjects, query, showHidden) {
        allSubjects.filter { s ->
            val matchHidden = showHidden || !s.isHidden
            val matchQuery = query.isBlank() ||
                s.name.contains(query, ignoreCase = true) ||
                s.description.contains(query, ignoreCase = true)
            matchHidden && matchQuery
        }
    }

    if (showCreateDialog) {
        CreateCustomSubjectDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, shortName, colorHex, topics ->
                onCreateCustomSubject(name, shortName, colorHex, topics)
                showCreateDialog = false
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 700.dp) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Les meves assignatures", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("create_custom_subject_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Nova")
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Inclou totes les optatives d'ESO. Pots ocultar les que no fas amb la icona de l'ull o crear assignatures pròpies.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cerca una assignatura...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subjects_search_input")
                )
                if (hiddenSubjectIds.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    FilterChip(
                        selected = showHidden,
                        onClick = { showHidden = !showHidden },
                        label = { Text("Mostrar ocultes (${hiddenSubjectIds.size})") }
                    )
                }
            }

            items(filtered.chunked(columns)) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { subject ->
                        val noteCount = notes.count { it.subjectId == subject.id }
                        val pendingTasks = tasks.count { it.subjectId == subject.id && it.status != "Completada" }
                        SubjectCard(
                            subject = subject,
                            noteCount = noteCount,
                            pendingTasks = pendingTasks,
                            onToggleVisibility = { onToggleSubjectVisibility(subject.id) },
                            onClick = { onSelectSubject(subject.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (columns == 2 && rowItems.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun CreateCustomSubjectDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var shortName by remember { mutableStateOf("") }
    var topicsRaw by remember { mutableStateOf("Tema 1, Tema 2") }
    val colorOptions = listOf("#55B8A7", "#4A78D6", "#F1B24A", "#E66C5E", "#8B6CE8", "#3E9176")
    var selectedHex by remember { mutableStateOf(colorOptions.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova assignatura") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de l'assignatura") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = shortName,
                    onValueChange = { shortName = it },
                    label = { Text("Nom curt (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = topicsRaw,
                    onValueChange = { topicsRaw = it },
                    label = { Text("Temes inicials (separats per comes)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Color", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colorOptions.forEach { hex ->
                        val col = Color(MascotCatalog.hexToArgb(hex).toInt())
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(col)
                                .border(
                                    width = if (selectedHex == hex) 3.dp else 1.dp,
                                    color = if (selectedHex == hex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val topics = topicsRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onCreate(name, shortName, selectedHex, topics)
                },
                enabled = name.isNotBlank()
            ) {
                Text("Crear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        }
    )
}

@Composable
private fun SubjectCard(
    subject: SubjectCardModel,
    noteCount: Int,
    pendingTasks: Int,
    onToggleVisibility: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PiuCard(
        modifier = modifier.testTag("subject_card_${subject.id}"),
        containerColor = if (subject.isHidden) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PiuSubjectBadge(subjectId = subject.id, color = subject.color, size = 46.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${subject.topicCount} temes · $noteCount apunts · $pendingTasks tasques",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (subject.isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = if (subject.isHidden) "Mostrar assignatura" else "Ocultar assignatura",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (subject.isOptative) PiuStatusChip(label = "Optativa")
            else if (subject.isCustom) PiuStatusChip(label = "Pròpia")
            else Spacer(Modifier.width(4.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = subject.color.copy(alpha = 0.14f)
            ) {
                Text(
                    "Entrar",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = subject.color,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun SubjectDetailScreen(
    subjectId: String,
    notes: List<NoteDocumentEntity>,
    tasks: List<TaskEntity>,
    customSubject: CustomSubjectEntity? = null,
    isHidden: Boolean = false,
    onToggleVisibility: () -> Unit = {},
    onAddCustomTopic: (String) -> Unit = {},
    onDeleteCustomSubject: () -> Unit = {},
    onOpenStudyTools: (String, String, Int) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
    onStartQuiz: (String) -> Unit,
    onOpenAiForSubject: (String) -> Unit,
    onOpenTeacherChat: (String) -> Unit,
    onOpenNotesScreen: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val builtIn = EducationCatalog.subjectById(subjectId)
    if (builtIn == null && customSubject == null) return

    val subjectName = builtIn?.name ?: customSubject!!.name
    val teacherLabel = builtIn?.let { "${it.teacherName} (${it.officeHoursLabel()})" } ?: "Prof. de $subjectName (16:00 – 18:00)"
    val subjectColor = builtIn?.color ?: Color(MascotCatalog.hexToArgb(customSubject!!.colorHex).toInt())
    val topicTitles = builtIn?.topics?.map { it.id to (it.title to it.description) }
        ?: customSubject!!.topicsList.mapIndexed { idx, t -> "c_$idx" to (t to "Tema personalitzat") }

    val subjectNotes = notes.filter { it.subjectId == subjectId }
    val subjectTasks = tasks.filter { it.subjectId == subjectId }
    val tabs = if (builtIn != null) listOf("Temes", "Resum i Test", "Apunts", "Tasques") else listOf("Temes", "Apunts", "Tasques")
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var expandedTopicId by rememberSaveable { mutableStateOf(topicTitles.firstOrNull()?.first) }
    var showAddTopicDialog by remember { mutableStateOf(false) }

    if (showAddTopicDialog) {
        var newTopic by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTopicDialog = false },
            title = { Text("Afegir tema a $subjectName") },
            text = {
                OutlinedTextField(
                    value = newTopic,
                    onValueChange = { newTopic = it },
                    label = { Text("Nom del tema") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddCustomTopic(newTopic)
                        showAddTopicDialog = false
                    },
                    enabled = newTopic.isNotBlank()
                ) { Text("Afegir") }
            },
            dismissButton = { TextButton(onClick = { showAddTopicDialog = false }) { Text("Cancel·lar") } }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                    }
                    PiuSubjectBadge(subjectId = subjectId, color = subjectColor, size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subjectName, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(teacherLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onToggleVisibility) {
                        Icon(
                            if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = if (isHidden) "Mostrar assignatura" else "Ocultar assignatura"
                        )
                    }
                    IconButton(onClick = { onOpenTeacherChat(subjectId) }) {
                        Icon(Icons.Rounded.Forum, contentDescription = "Parlar amb el professorat", tint = subjectColor)
                    }
                    if (customSubject != null) {
                        IconButton(onClick = { onDeleteCustomSubject(); onBack() }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Eliminar assignatura", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                ScrollableTabRow(selectedTabIndex = selectedTab.coerceAtMost(tabs.lastIndex), edgePadding = 8.dp) {
                    tabs.forEachIndexed { i, title ->
                        Tab(
                            selected = selectedTab == i,
                            onClick = { selectedTab = i },
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }
            }
        }

        val resolvedTab = if (builtIn == null && selectedTab >= 1) selectedTab + 1 else selectedTab
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (resolvedTab) {
                0 -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onOpenAiForSubject(subjectId) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Estudi IA", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (builtIn != null) {
                                OutlinedButton(
                                    onClick = { onStartQuiz(subjectId) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Fer test", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val firstTopic = topicTitles.firstOrNull()?.second?.first ?: subjectName
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onOpenStudyTools(subjectId, firstTopic, 0) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Cards", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(onClick = { onOpenStudyTools(subjectId, firstTopic, 1) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.FormatListBulleted, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Esquema", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(onClick = { onOpenStudyTools(subjectId, firstTopic, 2) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Mapa", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (customSubject != null) {
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { showAddTopicDialog = true }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Afegir tema nou")
                            }
                        }
                    }
                    items(topicTitles) { (id, info) ->
                        val expanded = expandedTopicId == id
                        PiuCard(onClick = { expandedTopicId = if (expanded) null else id }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(info.first, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (expanded) "Replega" else "Desplega"
                                )
                            }
                            if (expanded) {
                                Spacer(Modifier.height(8.dp))
                                Text(info.second, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onOpenStudyTools(subjectId, info.first, 1) }) { Text("Esquema") }
                                    OutlinedButton(onClick = { onOpenStudyTools(subjectId, info.first, 2) }) { Text("Mapa") }
                                }
                            }
                        }
                    }
                }
                1 -> if (builtIn != null) {
                    item {
                        val s = builtIn.summary
                        PiuCard {
                            Text(s.title, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Text(s.introduction, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(builtIn.summary.sections) { sec ->
                        PiuCard {
                            Text(sec.heading, style = MaterialTheme.typography.titleSmall, color = subjectColor)
                            Spacer(Modifier.height(6.dp))
                            Text(sec.body, style = MaterialTheme.typography.bodyMedium)
                            if (!sec.highlight.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = LocalPiuExtras.current.yellowSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        sec.highlight,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                    item {
                        PiuCard(containerColor = LocalPiuExtras.current.turquoiseSoft.copy(alpha = 0.7f)) {
                            Text("Idees clau per recordar", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(6.dp))
                            builtIn.summary.keyTakeaways.forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(3.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onStartQuiz(builtIn.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LocalPiuExtras.current.actionTeal,
                                    contentColor = LocalPiuExtras.current.onActionTeal
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Començar el test interactiu (${builtIn.quizQuestions.size} preguntes)")
                            }
                        }
                    }
                }
                2 -> {
                    item {
                        OutlinedButton(onClick = onOpenNotesScreen, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Description, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Gestionar i pujar apunts")
                        }
                    }
                    if (subjectNotes.isEmpty()) {
                        item {
                            PiuCard {
                                Text("Encara no tens documents pujats en aquesta assignatura.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        items(subjectNotes) { note ->
                            PiuCard(onClick = onOpenNotesScreen) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(subjectColor.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(note.fileType.take(4), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = subjectColor)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(note.fileName, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(note.topicName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    PiuStatusChip(label = if (note.isAiReadable) "Llegible IA" else "Desat")
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (subjectTasks.isEmpty()) {
                        item {
                            PiuCard {
                                Text("No tens tasques registrades per a $subjectName.", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        items(subjectTasks) { task ->
                            PiuCard(onClick = { onToggleTask(task) }) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(task.title, style = MaterialTheme.typography.titleSmall)
                                        Text(task.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    PiuStatusChip(label = task.status)
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
