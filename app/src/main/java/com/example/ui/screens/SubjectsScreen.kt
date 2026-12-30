package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.TaskEntity
import com.example.data.model.EducationCatalog
import com.example.data.model.SubjectCatalogItem
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuProgressBar
import com.example.ui.components.PiuStatusChip
import com.example.ui.components.PiuSubjectBadge
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuTurquoise

@Composable
fun SubjectsScreen(
    notes: List<NoteDocumentEntity>,
    tasks: List<TaskEntity>,
    onSelectSubject: (String) -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) EducationCatalog.subjects
        else EducationCatalog.subjects.filter {
            it.name.contains(query, ignoreCase = true) || it.description.contains(query, ignoreCase = true)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 700.dp) 2 else 1

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Les meves assignatures", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tria una matèria per consultar temes, apunts, resums i tests interactius.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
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
            }

            items(filtered.chunked(columns)) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { subject ->
                        val noteCount = notes.count { it.subjectId == subject.id }
                        val pendingTasks = tasks.count { it.subjectId == subject.id && it.status != "Completada" }
                        val avgProgress = subject.topics.map { it.progressPercent }.average().toInt()
                        SubjectCard(
                            subject = subject,
                            noteCount = noteCount,
                            pendingTasks = pendingTasks,
                            progress = avgProgress,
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
private fun SubjectCard(
    subject: SubjectCatalogItem,
    noteCount: Int,
    pendingTasks: Int,
    progress: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    PiuCard(
        modifier = modifier.testTag("subject_card_${subject.id}"),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PiuSubjectBadge(subjectId = subject.id, color = subject.color, size = 48.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${subject.topics.size} temes · $noteCount apunts · $pendingTasks tasques",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PiuProgressBar(progress = progress / 100f, color = subject.color, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(10.dp))
            Text("$progress%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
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
    onBack: () -> Unit,
    onStartQuiz: (String) -> Unit,
    onOpenAiForSubject: (String) -> Unit,
    onOpenTeacherChat: (String) -> Unit,
    onOpenNotesScreen: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val subject = EducationCatalog.subjectById(subjectId) ?: return
    val subjectNotes = notes.filter { it.subjectId == subjectId }
    val subjectTasks = tasks.filter { it.subjectId == subjectId }
    val avgProgress = subject.topics.map { it.progressPercent }.average().toInt()
    val tabs = listOf("Temes", "Resum i Test", "Apunts", "Tasques")
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var expandedTopicId by rememberSaveable { mutableStateOf(subject.topics.firstOrNull()?.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                    }
                    PiuSubjectBadge(subjectId = subject.id, color = subject.color, size = 40.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subject.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subject.teacherRole, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onOpenTeacherChat(subject.id) }) {
                        Icon(Icons.Rounded.Forum, contentDescription = "Parlar amb el professorat", tint = subject.color)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PiuProgressBar(progress = avgProgress / 100f, color = subject.color, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(10.dp))
                    Text("$avgProgress%", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(6.dp))
                ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 8.dp) {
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenAiForSubject(subject.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Estudi IA", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { onStartQuiz(subject.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Fer test", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    items(subject.topics) { topic ->
                        val expanded = expandedTopicId == topic.id
                        PiuCard(onClick = { expandedTopicId = if (expanded) null else topic.id }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(topic.title, style = MaterialTheme.typography.titleSmall)
                                    Text("${topic.progressPercent}% completat", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (expanded) "Replega" else "Desplega"
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            PiuProgressBar(progress = topic.progressPercent / 100f, color = subject.color, height = 7.dp)
                            if (expanded) {
                                Spacer(Modifier.height(10.dp))
                                Text(topic.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { selectedTab = 1 }) { Text("Veure resum") }
                                    Button(onClick = { onStartQuiz(subject.id) }) { Text("Practicar") }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    item {
                        val s = subject.summary
                        PiuCard {
                            if (s.isSampleContent) {
                                PiuStatusChip(label = "Dades de mostra")
                                Spacer(Modifier.height(8.dp))
                            }
                            Text(s.title, style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(8.dp))
                            Text(s.introduction, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    items(subject.summary.sections) { sec ->
                        PiuCard {
                            Text(sec.heading, style = MaterialTheme.typography.titleSmall, color = subject.color)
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
                            subject.summary.keyTakeaways.forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(3.dp))
                            }
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onStartQuiz(subject.id) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LocalPiuExtras.current.actionTeal,
                                    contentColor = LocalPiuExtras.current.onActionTeal
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Quiz, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Començar el test interactiu (${subject.quizQuestions.size} preguntes)")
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
                                            .background(subject.color.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(note.fileType.take(4), style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = subject.color)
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
                3 -> {
                    if (subjectTasks.isEmpty()) {
                        item {
                            PiuCard {
                                Text("No tens tasques registrades per a ${subject.name}.", style = MaterialTheme.typography.bodyMedium)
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
