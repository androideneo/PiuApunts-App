package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.db.AiMessageEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.model.EducationCatalog
import com.example.ui.AiUiState
import com.example.ui.components.AiFormattedText
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuNavy
import com.example.ui.theme.PiuTurquoise

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiStudioScreen(
    notes: List<NoteDocumentEntity>,
    allMessages: List<AiMessageEntity>,
    activeConversationId: String,
    selectedSubjectId: String,
    selectedNoteIds: Set<Long>,
    deepThinkingEnabled: Boolean,
    aiState: AiUiState,
    isGeneratingQuiz: Boolean,
    onSelectSubject: (String) -> Unit,
    onToggleNote: (Long) -> Unit,
    onClearNotes: () -> Unit,
    onImportNoteForAi: (Uri, String, String) -> Unit,
    onToggleDeepThinking: (Boolean) -> Unit,
    onSendPrompt: (String) -> Unit,
    onNewConversation: () -> Unit,
    onOpenConversation: (String) -> Unit,
    onSaveToNotes: (String, String, String) -> Unit,
    onCopyFeedback: (String) -> Unit,
    planName: String,
    aiUsageToday: Int,
    aiDailyLimit: Int,
    onOpenPlans: () -> Unit,
    onGenerateAiQuiz: (String, List<NoteDocumentEntity>) -> Unit
) {
    val extras = LocalPiuExtras.current
    val clipboard = LocalClipboardManager.current
    var inputText by rememberSaveable { mutableStateOf("") }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showNotesPickerDialog by remember { mutableStateOf(false) }
    var selectedStyle by rememberSaveable { mutableStateOf("Complet") }

    val selectedNotes = remember(notes, selectedNoteIds) {
        notes.filter { it.id in selectedNoteIds }
    }
    val hasUnreadableSelected = selectedNotes.any { !it.isAiReadable }
    val conversationMessages = remember(allMessages, activeConversationId) {
        allMessages.filter { it.conversationId == activeConversationId }
    }
    val pastConversations = remember(allMessages) {
        allMessages.groupBy { it.conversationId }.entries
            .sortedByDescending { it.value.lastOrNull()?.createdAt ?: 0L }
            .map { (id, list) -> id to (list.firstOrNull()?.conversationTitle ?: "Conversa") }
    }
    val isBusy = aiState is AiUiState.Loading || aiState is AiUiState.Streaming || isGeneratingQuiz

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportNoteForAi(uri, selectedSubjectId, "Estudi IA")
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(conversationMessages.size, aiState) {
        if (conversationMessages.isNotEmpty() || aiState is AiUiState.Streaming || aiState is AiUiState.Loading) {
            runCatching { listState.animateScrollToItem((listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)) }
        }
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Converses anteriors") },
            text = {
                if (pastConversations.isEmpty()) {
                    Text("Encara no tens converses desades.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pastConversations.forEach { (id, title) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (id == activeConversationId) extras.yellowSoft else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onOpenConversation(id)
                                        showHistoryDialog = false
                                    }
                            ) {
                                Text(
                                    title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistoryDialog = false }) { Text("Tancar") } }
        )
    }

    if (showNotesPickerDialog) {
        NotesPickerDialog(
            allNotes = notes,
            selectedSubjectId = selectedSubjectId,
            selectedIds = selectedNoteIds,
            onToggle = onToggleNote,
            onClear = onClearNotes,
            onUploadClick = {
                showNotesPickerDialog = false
                filePicker.launch(arrayOf("application/pdf", "text/plain", "text/markdown", "image/*"))
            },
            onDismiss = { showNotesPickerDialog = false }
        )
    }

    val styleHint = when (selectedStyle) {
        "Breu" -> "Fes-ho concís i directe al gra."
        "Pas a pas" -> "Explica-ho pas a pas, numerant cada raonament."
        "Amb exemples" -> "Inclou exemples pràctics i resolts de nivell 4t d'ESO."
        else -> "Fes-ho complet, ben estructurat amb negretes, encapçalaments i fórmules clares."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Native PiuApunts Header Card
            item {
                PiuCard(containerColor = extras.yellowSoft.copy(alpha = 0.85f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PiuMascot(
                            mood = if (isBusy) MascotMood.LOADING else MascotMood.THINKING,
                            size = 64.dp
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Estudi IA", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Tria els teus apunts o PDF per generar resums, esquemes, fórmules i tests.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { showHistoryDialog = true },
                                modifier = Modifier.testTag("ai_history_button")
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = "Historial de converses")
                            }
                            IconButton(
                                onClick = onNewConversation,
                                modifier = Modifier.testTag("ai_new_chat_button")
                            ) {
                                Icon(Icons.Rounded.AddComment, contentDescription = "Nova conversa")
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PiuStatusChip(
                            label = "Mode gratuït · sense càrrecs",
                            containerColor = extras.turquoiseSoft,
                            contentColor = extras.onTurquoiseSoft
                        )
                        PiuStatusChip(
                            label = "Pla $planName: $aiUsageToday/$aiDailyLimit avui (demo)",
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable(onClick = onOpenPlans)
                        )
                    }
                }
            }

            // Context Selector: Subject + Uploaded Notes/PDFs + Direct Upload + Deep Thinking Toggle
            item {
                PiuCard {
                    Text("Context i documents", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(8.dp))
                    PiuDropdown(
                        label = "Assignatura",
                        selected = EducationCatalog.subjectById(selectedSubjectId)?.name ?: "Matemàtiques",
                        options = EducationCatalog.subjects.map { it.name },
                        onSelected = { name ->
                            onSelectSubject(EducationCatalog.subjects.find { it.name == name }?.id ?: "math")
                        }
                    )

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { showNotesPickerDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.turquoiseSoft,
                                contentColor = extras.onTurquoiseSoft
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_select_notes_button")
                        ) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (selectedNotes.isEmpty()) "Triar apunts (${notes.size})" else "${selectedNotes.size} sel.",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                filePicker.launch(arrayOf("application/pdf", "text/plain", "text/markdown", "image/*"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_upload_pdf_button")
                        ) {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pujar PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    if (selectedNotes.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            selectedNotes.forEach { doc ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (doc.fileType.equals("PDF", ignoreCase = true)) extras.coralSoft else extras.skySoft,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = noteIconFor(doc.fileType),
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = if (doc.fileType.equals("PDF", ignoreCase = true)) extras.onCoralSoft else extras.onSkySoft
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = doc.fileName.take(22),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Treure document",
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(50))
                                                .clickable { onToggleNote(doc.id) }
                                                .padding(2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (hasUnreadableSelected) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Algun fitxer seleccionat no té format de lectura directa (prova PDF, TXT o imatge per a una anàlisi completa).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (deepThinkingEnabled) extras.skySoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = if (deepThinkingEnabled) extras.onSkySoft else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Pensament profund (gratuït)",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (deepThinkingEnabled) extras.onSkySoft else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Raonament pas a pas en mode gratuït; mai activa models de pagament.",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (deepThinkingEnabled) extras.onSkySoft.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = deepThinkingEnabled,
                            onCheckedChange = onToggleDeepThinking,
                            modifier = Modifier.testTag("deep_thinking_switch")
                        )
                    }
                }
            }

            // Style selector + Quick generation tools
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Complet", "Breu", "Pas a pas", "Amb exemples")) { mode ->
                            FilterChip(
                                selected = selectedStyle == mode,
                                onClick = { selectedStyle = mode },
                                label = { Text(mode, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    val contextDesc = if (selectedNotes.isNotEmpty()) {
                        "basant-te estrictament en els documents seleccionats"
                    } else {
                        "sobre el tema principal de l'assignatura"
                    }
                    val tools = listOf(
                        AiTool("Resum", "Clar i estructurat", Icons.Rounded.Description) {
                            onSendPrompt("Fes un resum clar i ordenat en català $contextDesc. $styleHint")
                        },
                        AiTool("Esquema", "Punts i subpunts", Icons.Rounded.FormatListBulleted) {
                            onSendPrompt("Crea un esquema estructurat amb títols, punts i subpunts fàcils de memoritzar $contextDesc. $styleHint")
                        },
                        AiTool("Qüestionari", "Test interactiu IA", Icons.Rounded.Quiz) {
                            onGenerateAiQuiz(selectedSubjectId, selectedNotes)
                        },
                        AiTool("Targetes", "Preguntes/respostes", Icons.Rounded.Style) {
                            onSendPrompt("Genera 6 targetes d'estudi (Pregunta / Resposta breu) per repassar $contextDesc.")
                        },
                        AiTool("Mapa mental", "Connecta conceptes", Icons.Rounded.AccountTree) {
                            onSendPrompt("Elabora un mapa conceptual jeràrquic amb fletxes i relacions clau $contextDesc.")
                        },
                        AiTool("Explica millor", "Més fàcil i clar", Icons.Rounded.AutoAwesome) {
                            onSendPrompt("Explica'm els conceptes i fórmules clau d'una manera molt senzilla per a 4t d'ESO $contextDesc. $styleHint")
                        }
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(tools) { tool ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 1.dp,
                                border = BorderStroke(1.dp, extras.cardBorder.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .width(138.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isBusy, onClick = tool.onClick)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Icon(tool.icon, contentDescription = null, tint = extras.iconAccent, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text(tool.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(tool.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            if (isGeneratingQuiz) {
                item {
                    PiuCard(containerColor = extras.turquoiseSoft) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Text("Estem preparant el teu qüestionari interactiu personalitzat...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Friendly starter card when conversation is empty
            if (conversationMessages.isEmpty() && aiState is AiUiState.Idle && !isGeneratingQuiz) {
                item {
                    PiuCard(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)) {
                        Text("Prova a preguntar:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Spacer(Modifier.height(6.dp))
                        val starters = listOf(
                            "Resol pas a pas l'equació 2x² - 5x + 2 = 0 amb la fórmula general.",
                            "Resumeix el meu PDF en 5 idees clau i proposa'm exercicis.",
                            "Explica'm les lleis de Newton amb exemples quotidians."
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            starters.forEach { prompt ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSendPrompt(prompt) }
                                ) {
                                    Text(
                                        text = "“$prompt”",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Conversation messages with full rich Markdown & Math formatting
            items(conversationMessages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        ),
                        color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        tonalElevation = if (isUser) 0.dp else 1.5.dp,
                        border = if (isUser) null else BorderStroke(1.dp, extras.cardBorder.copy(alpha = 0.6f)),
                        modifier = if (isUser) Modifier.widthIn(max = 300.dp) else Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (!isUser && (!msg.sourceDocName.isNullOrBlank() || msg.usedDeepThinking)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (!msg.sourceDocName.isNullOrBlank()) {
                                        PiuStatusChip(label = "Font: ${msg.sourceDocName.take(28)}")
                                    }
                                    if (msg.usedDeepThinking) {
                                        PiuStatusChip(label = "Pensament profund", containerColor = extras.skySoft)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                            if (isUser) {
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                AiFormattedText(
                                    rawText = msg.content,
                                    textColor = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    TextButton(onClick = {
                                        clipboard.setText(AnnotatedString(msg.content))
                                        onCopyFeedback("Resposta copiada!")
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copiar resposta", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Copiar", style = MaterialTheme.typography.labelSmall)
                                    }
                                    TextButton(onClick = {
                                        onSaveToNotes(
                                            msg.subjectId ?: selectedSubjectId,
                                            "Resum_${msg.conversationTitle.take(20)}",
                                            msg.content
                                        )
                                    }) {
                                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Desar als apunts", modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Desar als apunts", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Streaming / Loading / Error bubbles (also formatted!)
            when (aiState) {
                is AiUiState.Loading -> {
                    item {
                        PiuCard(containerColor = extras.yellowSoft.copy(alpha = 0.6f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Text(
                                    if (deepThinkingEnabled) "Pensant pas a pas..." else "Llegint els teus apunts i preparant la resposta...",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                is AiUiState.Streaming -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            border = BorderStroke(1.dp, PiuTurquoise.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PiuStatusChip(label = "Escrivint...", containerColor = extras.turquoiseSoft)
                                    if (aiState.usedDeepThinking) {
                                        PiuStatusChip(label = "Pensament profund", containerColor = extras.skySoft)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                AiFormattedText(rawText = aiState.text)
                            }
                        }
                    }
                }

                is AiUiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                else -> Unit
            }
        }

        // Input Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Pregunta o demana un resum/esquema...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_prompt_input")
                )
                val canSend = inputText.isNotBlank() && !isBusy
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (canSend) extras.actionTeal else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(enabled = canSend) {
                            val msg = inputText
                            inputText = ""
                            onSendPrompt(msg)
                        }
                        .testTag("ai_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Enviar pregunta",
                            tint = if (canSend) extras.onActionTeal else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesPickerDialog(
    allNotes: List<NoteDocumentEntity>,
    selectedSubjectId: String,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
    onClear: () -> Unit,
    onUploadClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val extras = LocalPiuExtras.current
    var showAllSubjects by remember { mutableStateOf(true) }
    val visibleNotes = remember(allNotes, showAllSubjects, selectedSubjectId) {
        if (showAllSubjects) allNotes.sortedByDescending { it.id in selectedIds }
        else allNotes.filter { it.subjectId == selectedSubjectId }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Selecciona apunts i PDF", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(
                    "Pots triar fins a 3 documents alhora (${selectedIds.size}/3)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = showAllSubjects,
                        onClick = { showAllSubjects = true },
                        label = { Text("Tots (${allNotes.size})") }
                    )
                    FilterChip(
                        selected = !showAllSubjects,
                        onClick = { showAllSubjects = false },
                        label = { Text(EducationCatalog.subjectById(selectedSubjectId)?.shortName ?: "Mat.") }
                    )
                }

                if (visibleNotes.isEmpty()) {
                    Text(
                        "No tens apunts en aquesta vista. Puja un PDF, TXT o foto per analitzar-lo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 310.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        visibleNotes.forEach { note ->
                            val isSelected = note.id in selectedIds
                            val subj = EducationCatalog.subjectById(note.subjectId)?.shortName ?: "General"
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) extras.turquoiseSoft.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) BorderStroke(1.5.dp, PiuTurquoise) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onToggle(note.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = noteIconFor(note.fileType),
                                        contentDescription = null,
                                        tint = if (note.fileType.equals("PDF", ignoreCase = true)) PiuCoral else extras.iconAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            note.fileName,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "$subj · ${note.fileType} · ${if (note.isAiReadable) "Llest IA" else "Sense lectura"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = if (isSelected) "Seleccionat" else "Seleccionar",
                                        tint = if (isSelected) PiuTurquoise else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onUploadClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Pujar nou PDF o apunts")
                }
            }
        },
        dismissButton = {
            if (selectedIds.isNotEmpty()) {
                TextButton(onClick = onClear) { Text("Netejar") }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Fet") }
        }
    )
}

private fun noteIconFor(fileType: String): ImageVector = when (fileType.uppercase()) {
    "PDF" -> Icons.Rounded.PictureAsPdf
    "JPG", "JPEG", "PNG", "WEBP" -> Icons.Rounded.Image
    else -> Icons.Rounded.Description
}

private data class AiTool(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)
