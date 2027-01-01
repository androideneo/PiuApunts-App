package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.Bookmark
import com.example.ui.theme.BookmarkBorder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import com.example.ui.theme.Quiz
import androidx.compose.material.icons.rounded.Search
import com.example.ui.theme.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.CustomSubjectEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.ui.components.AiFormattedText
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuEmptyState
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.LocalPiuExtras
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class NoteSubjectOption(
    val id: String,
    val name: String,
    val shortName: String,
    val color: androidx.compose.ui.graphics.Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotesScreen(
    notes: List<NoteDocumentEntity>,
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    onBack: () -> Unit,
    onImportUri: (Uri, String, String) -> Unit,
    onAddTextNote: (String, String, String, String) -> Unit,
    onRenameNote: (NoteDocumentEntity, String) -> Unit,
    onToggleBookmark: (NoteDocumentEntity) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAskAiWithNote: (NoteDocumentEntity, String) -> Unit,
    onGenerateQuizFromNote: (NoteDocumentEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    val subjectOptions = remember(customSubjects) {
        EducationCatalog.subjects.map {
            NoteSubjectOption(it.id, it.name, it.shortName, it.color)
        } + customSubjects.map {
            NoteSubjectOption(it.subjectId, it.name, it.shortName, androidx.compose.ui.graphics.Color(MascotCatalog.hexToArgb(it.colorHex).toInt()))
        }
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilterSubject by rememberSaveable { mutableStateOf("all") }
    var uploadSubjectId by rememberSaveable { mutableStateOf("math") }
    var uploadTopic by rememberSaveable { mutableStateOf("General") }
    var showAddTextDialog by remember { mutableStateOf(false) }
    var selectedNoteForView by remember { mutableStateOf<NoteDocumentEntity?>(null) }
    var noteToRename by remember { mutableStateOf<NoteDocumentEntity?>(null) }
    var noteToDelete by remember { mutableStateOf<NoteDocumentEntity?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportUri(uri, uploadSubjectId, uploadTopic)
        }
    }

    val filteredNotes = remember(notes, searchQuery, selectedFilterSubject) {
        notes.filter { note ->
            val matchSubject = selectedFilterSubject == "all" || note.subjectId == selectedFilterSubject
            val matchQuery = searchQuery.isBlank() ||
                note.fileName.contains(searchQuery, ignoreCase = true) ||
                note.topicName.contains(searchQuery, ignoreCase = true)
            matchSubject && matchQuery
        }
    }
    val dateFmt = SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("ca-ES"))

    if (showAddTextDialog) {
        AddTextNoteDialog(
            initialSubjectId = uploadSubjectId,
            subjectOptions = subjectOptions,
            onDismiss = { showAddTextDialog = false },
            onSave = { subj, topic, title, body ->
                onAddTextNote(subj, topic, title, body)
                showAddTextDialog = false
            }
        )
    }

    noteToRename?.let { note ->
        var newName by remember(note.id) { mutableStateOf(note.fileName) }
        AlertDialog(
            onDismissRequest = { noteToRename = null },
            title = { Text("Canviar nom del document") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nom del fitxer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { onRenameNote(note, newName); noteToRename = null }) { Text("Desar") }
            },
            dismissButton = {
                TextButton(onClick = { noteToRename = null }) { Text("Cancel·lar") }
            }
        )
    }

    noteToDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { noteToDelete = null },
            title = { Text("Eliminar document") },
            text = { Text("Vols eliminar «${note.fileName}» dels teus apunts?") },
            confirmButton = {
                Button(onClick = { onDeleteNote(note.id); noteToDelete = null }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { noteToDelete = null }) { Text("Cancel·lar") }
            }
        )
    }

    selectedNoteForView?.let { note ->
        NoteViewerDialog(
            note = note,
            onDismiss = { selectedNoteForView = null },
            onAskAi = { prompt ->
                selectedNoteForView = null
                onAskAiWithNote(note, prompt)
            },
            onGenerateQuiz = {
                selectedNoteForView = null
                onGenerateQuizFromNote(note)
            }
        )
    }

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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Els meus apunts", style = MaterialTheme.typography.titleLarge)
                    Text("PDF, DOCX, PPTX, TXT, JPG i PNG", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Upload Card
            item {
                PiuCard(containerColor = LocalPiuExtras.current.skySoft.copy(alpha = 0.7f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pujar nous apunts", style = MaterialTheme.typography.titleSmall)
                        PiuStatusChip(label = "+10 pts / arxiu")
                    }
                    Spacer(Modifier.height(8.dp))
                    PiuDropdown(
                        label = "Assignatura destí",
                        selected = subjectOptions.firstOrNull { it.id == uploadSubjectId }?.name ?: "Matemàtiques",
                        options = subjectOptions.map { it.name },
                        onSelected = { name ->
                            uploadSubjectId = subjectOptions.find { it.name == name }?.id ?: "math"
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uploadTopic,
                        onValueChange = { uploadTopic = it },
                        label = { Text("Tema") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                filePicker.launch(arrayOf("application/pdf", "text/plain", "image/*", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/vnd.openxmlformats-officedocument.presentationml.presentation", "*/*"))
                            },
                            modifier = Modifier.weight(1f).testTag("upload_document_button")
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pujar document", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { showAddTextDialog = true },
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Escriure", maxLines = 1)
                        }
                    }
                }
            }

            // Search & Subject Filters
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cerca apunts o temes...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedFilterSubject == "all",
                            onClick = { selectedFilterSubject = "all" },
                            label = { Text("Totes") }
                        )
                    }
                    items(subjectOptions) { subj ->
                        FilterChip(
                            selected = selectedFilterSubject == subj.id,
                            onClick = { selectedFilterSubject = subj.id },
                            label = { Text(subj.shortName) }
                        )
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                item {
                    PiuEmptyState(
                        title = "No hi ha apunts aquí encara",
                        subtitle = "Puja un fitxer o escriu una nota per organitzar-la i utilitzar-la a Estudi IA."
                    )
                }
            } else {
                items(filteredNotes, key = { it.id }) { note ->
                    val subj = subjectOptions.firstOrNull { it.id == note.subjectId }
                    PiuCard(onClick = { selectedNoteForView = note }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background((subj?.color ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    note.fileType.take(4),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = subj?.color ?: MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.fileName, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${subj?.shortName ?: "General"} · ${note.topicName} · ${dateFmt.format(Date(note.createdAt))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onToggleBookmark(note) }) {
                                Icon(
                                    if (note.isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Marcar com a favorit",
                                    tint = if (note.isBookmarked) LocalPiuExtras.current.yellowAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                PiuStatusChip(label = if (note.isAiReadable) "Llegible IA" else "Només desat")
                                if (note.isSampleData) PiuStatusChip(label = "Dades de mostra")
                            }
                            Row {
                                IconButton(onClick = { noteToRename = note }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Canvia el nom", modifier = Modifier.size(20.dp))
                                }
                                IconButton(onClick = { noteToDelete = note }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Elimina", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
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

@Composable
private fun AddTextNoteDialog(
    initialSubjectId: String,
    subjectOptions: List<NoteSubjectOption>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var subjectId by remember { mutableStateOf(initialSubjectId) }
    var topic by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nous apunts de text") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PiuDropdown(
                    label = "Assignatura",
                    selected = subjectOptions.firstOrNull { it.id == subjectId }?.name ?: "Matemàtiques",
                    options = subjectOptions.map { it.name },
                    onSelected = { name -> subjectId = subjectOptions.firstOrNull { it.name == name }?.id ?: "math" }
                )
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Tema") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Títol") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    label = { Text("Contingut dels apunts") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { if (body.isNotBlank()) onSave(subjectId, topic, title, body) }) { Text("Desar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteViewerDialog(
    note: NoteDocumentEntity,
    onDismiss: () -> Unit,
    onAskAi: (String) -> Unit,
    onGenerateQuiz: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(note.fileName, maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PiuStatusChip(label = note.fileType)
                    PiuStatusChip(label = if (note.isAiReadable) "Llegible IA" else "Només desat")
                    if (note.isSampleData) PiuStatusChip(label = "Dades de mostra")
                }
                AiFormattedText(
                    rawText = note.extractedText.ifBlank { "Aquest document no conté text visible en vista prèvia." }
                )
                Spacer(Modifier.height(4.dp))
                Text("Accions ràpides d'estudi", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LocalPiuExtras.current.yellowSoft,
                        modifier = Modifier.clickable { onAskAi("Fes un resum clar i ordenat d'aquests apunts per a 4t d'ESO.") }
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Resumir", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LocalPiuExtras.current.skySoft,
                        modifier = Modifier.clickable { onAskAi("Crea un esquema visual amb punts clau d'aquests apunts.") }
                    ) {
                        Text("Esquema", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LocalPiuExtras.current.turquoiseSoft,
                        modifier = Modifier.clickable { onGenerateQuiz() }
                    ) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Generar test", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tancar") }
        }
    )
}
