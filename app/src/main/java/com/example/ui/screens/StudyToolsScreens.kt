package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.Edit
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.db.CustomSubjectEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.StudyArtifactEntity
import com.example.data.model.ConceptMapData
import com.example.data.model.ConceptMapEdge
import com.example.data.model.ConceptMapNode
import com.example.data.model.EducationCatalog
import com.example.data.model.FlashcardItem
import com.example.data.model.OutlineItem
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.AccountTree
import com.example.ui.theme.ArrowDownward
import com.example.ui.theme.ArrowUpward
import com.example.ui.theme.AutoAwesome
import com.example.ui.theme.Autorenew
import com.example.ui.theme.FormatIndentDecrease
import com.example.ui.theme.FormatIndentIncrease
import com.example.ui.theme.FormatListBulleted
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuTurquoise
import com.example.ui.theme.Style
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import kotlin.math.roundToInt

private const val TYPE_FLASHCARDS = "FLASHCARDS"
private const val TYPE_OUTLINE = "OUTLINE"
private const val TYPE_CONCEPT_MAP = "CONCEPT_MAP"

private fun parseFlashcardsJson(json: String): List<FlashcardItem> = runCatching {
    val arr = JSONArray(json)
    buildList {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            add(FlashcardItem(o.optString("id", "fc_$i"), o.optString("front"), o.optString("back")))
        }
    }
}.getOrDefault(emptyList())

private fun serializeFlashcardsJson(items: List<FlashcardItem>): String =
    JSONArray().apply {
        items.forEach { c ->
            put(JSONObject().apply {
                put("id", c.id)
                put("front", c.front)
                put("back", c.back)
            })
        }
    }.toString()

private fun parseOutlineJson(json: String): List<OutlineItem> = runCatching {
    val arr = JSONArray(json)
    buildList {
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            add(OutlineItem(o.optString("id", "ol_$i"), o.optInt("level", 0).coerceIn(0, 2), o.optString("title"), o.optString("detail")))
        }
    }
}.getOrDefault(emptyList())

private fun serializeOutlineJson(items: List<OutlineItem>): String =
    JSONArray().apply {
        items.forEach { it ->
            put(JSONObject().apply {
                put("id", it.id)
                put("level", it.level.coerceIn(0, 2))
                put("title", it.title)
                put("detail", it.detail)
            })
        }
    }.toString()

private fun parseConceptMapJson(json: String): ConceptMapData = runCatching {
    val obj = JSONObject(json)
    val nArr = obj.optJSONArray("nodes") ?: JSONArray()
    val eArr = obj.optJSONArray("edges") ?: JSONArray()
    val nodes = buildList {
        for (i in 0 until nArr.length()) {
            val o = nArr.getJSONObject(i)
            add(ConceptMapNode(o.optString("id", "n_$i"), o.optString("label", "Concepte"), o.optDouble("x", 0.5).toFloat().coerceIn(0.08f, 0.92f), o.optDouble("y", 0.5).toFloat().coerceIn(0.08f, 0.92f)))
        }
    }
    val edges = buildList {
        for (i in 0 until eArr.length()) {
            val o = eArr.getJSONObject(i)
            add(ConceptMapEdge(o.optString("id", "e_$i"), o.optString("fromId"), o.optString("toId"), o.optString("label")))
        }
    }
    ConceptMapData(nodes, edges)
}.getOrDefault(
    ConceptMapData(
        nodes = listOf(
            ConceptMapNode("n1", "Concepte central", 0.5f, 0.22f),
            ConceptMapNode("n2", "Idea A", 0.25f, 0.65f),
            ConceptMapNode("n3", "Idea B", 0.75f, 0.65f)
        ),
        edges = listOf(
            ConceptMapEdge("e1", "n1", "n2", "inclou"),
            ConceptMapEdge("e2", "n1", "n3", "inclou")
        )
    )
)

private fun serializeConceptMapJson(map: ConceptMapData): String =
    JSONObject().apply {
        put("nodes", JSONArray().apply {
            map.nodes.forEach { n ->
                put(JSONObject().apply {
                    put("id", n.id)
                    put("label", n.label)
                    put("x", n.xFraction.toDouble())
                    put("y", n.yFraction.toDouble())
                })
            }
        })
        put("edges", JSONArray().apply {
            map.edges.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("fromId", e.fromId)
                    put("toId", e.toId)
                    put("label", e.label)
                })
            }
        })
    }.toString()

@Composable
fun StudyToolsScreen(
    initialSubjectId: String = "math",
    initialTopic: String = "General",
    initialTabIndex: Int = 0,
    customSubjects: List<CustomSubjectEntity> = emptyList(),
    notes: List<NoteDocumentEntity> = emptyList(),
    artifacts: List<StudyArtifactEntity> = emptyList(),
    isGeneratingAi: Boolean = false,
    onGenerateAiArtifact: (String, String, String, List<NoteDocumentEntity>, (StudyArtifactEntity) -> Unit) -> Unit,
    onSaveArtifact: (Long, String?, String, String, String, String, String) -> Unit,
    onDeleteArtifact: (StudyArtifactEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTabIndex.coerceIn(0, 2)) }
    var subjectId by rememberSaveable { mutableStateOf(initialSubjectId.ifBlank { "math" }) }
    var topicName by rememberSaveable { mutableStateOf(initialTopic.ifBlank { "General" }) }
    var editingArtifactId by rememberSaveable { mutableStateOf(0L) }
    var editingCloudId by rememberSaveable { mutableStateOf<String?>(null) }
    var artifactTitle by rememberSaveable { mutableStateOf("Recurs d'estudi") }

    // Draft editors
    var flashcards by remember {
        mutableStateOf(
            listOf(FlashcardItem("fc_1", "Concepte clau", "Definició curta i exemple per recordar."))
        )
    }
    var outlineItems by remember {
        mutableStateOf(
            listOf(
                OutlineItem("ol_1", 0, "1. Tema principal", "Resum general"),
                OutlineItem("ol_2", 1, "1.1 Subtema", "Idea essencial")
            )
        )
    }
    var conceptMap by remember {
        mutableStateOf(parseConceptMapJson(""))
    }

    val activeType = when (selectedTab) {
        0 -> TYPE_FLASHCARDS
        1 -> TYPE_OUTLINE
        else -> TYPE_CONCEPT_MAP
    }
    val subjectOptions = remember(customSubjects) {
        EducationCatalog.subjects.map { it.id to it.name } + customSubjects.map { it.subjectId to it.name }
    }
    val savedForTab = remember(artifacts, activeType, subjectId) {
        artifacts.filter { it.artifactType == activeType && (subjectId.isBlank() || it.subjectId == subjectId) }
    }

    fun loadArtifactIntoEditor(art: StudyArtifactEntity) {
        editingArtifactId = art.id
        editingCloudId = art.cloudId
        subjectId = art.subjectId
        topicName = art.topicName
        artifactTitle = art.title
        when (art.artifactType) {
            TYPE_FLASHCARDS -> flashcards = parseFlashcardsJson(art.contentJson).ifEmpty { listOf(FlashcardItem("fc_1", "Pregunta", "Resposta")) }
            TYPE_OUTLINE -> outlineItems = parseOutlineJson(art.contentJson).ifEmpty { listOf(OutlineItem("ol_1", 0, "Punt 1", "")) }
            else -> conceptMap = parseConceptMapJson(art.contentJson)
        }
    }

    LaunchedEffect(savedForTab.size, activeType) {
        if (editingCloudId == null && savedForTab.isNotEmpty()) {
            loadArtifactIntoEditor(savedForTab.first())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Flashcards, esquemes i mapes", style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("Construeix i edita els teus materials al núvol", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0; editingArtifactId = 0L; editingCloudId = null },
                        icon = { Icon(Icons.Rounded.Style, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        text = { Text("Flashcards", maxLines = 1) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1; editingArtifactId = 0L; editingCloudId = null },
                        icon = { Icon(Icons.Rounded.FormatListBulleted, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        text = { Text("Esquemes", maxLines = 1) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2; editingArtifactId = 0L; editingCloudId = null },
                        icon = { Icon(Icons.Rounded.AccountTree, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        text = { Text("Mapes", maxLines = 1) }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PiuCard(containerColor = extras.skySoft.copy(alpha = 0.55f)) {
                    PiuDropdown(
                        label = "Assignatura",
                        selected = subjectOptions.firstOrNull { it.first == subjectId }?.second ?: "Matemàtiques",
                        options = subjectOptions.map { it.second },
                        onSelected = { name ->
                            subjectId = subjectOptions.firstOrNull { it.second == name }?.first ?: "math"
                            editingArtifactId = 0L
                            editingCloudId = null
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = topicName,
                            onValueChange = { topicName = it },
                            label = { Text("Tema") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = artifactTitle,
                            onValueChange = { artifactTitle = it },
                            label = { Text("Títol") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val readable = notes.filter { it.subjectId == subjectId && it.isAiReadable }
                                onGenerateAiArtifact(subjectId, topicName, activeType, readable) { created ->
                                    loadArtifactIntoEditor(created)
                                }
                            },
                            enabled = !isGeneratingAi,
                            colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                            modifier = Modifier.weight(1f).testTag("study_tools_generate_ai")
                        ) {
                            if (isGeneratingAi) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = extras.onActionTeal)
                                Spacer(Modifier.width(6.dp))
                                Text("Generant...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Construir amb IA", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                editingArtifactId = 0L
                                editingCloudId = null
                                artifactTitle = "${topicName.ifBlank { "Nou" }} (${activeType.lowercase()})"
                                when (activeType) {
                                    TYPE_FLASHCARDS -> flashcards = listOf(FlashcardItem(UUID.randomUUID().toString().take(6), "Concepte", "Explicació"))
                                    TYPE_OUTLINE -> outlineItems = listOf(OutlineItem(UUID.randomUUID().toString().take(6), 0, "1. Punt principal", ""))
                                    else -> conceptMap = parseConceptMapJson("")
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Nou")
                        }
                    }
                }
            }

            // Saved items bar
            if (savedForTab.isNotEmpty()) {
                item {
                    Text("Desats al núvol (${savedForTab.size})", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedForTab, key = { it.cloudId }) { art ->
                            val active = art.cloudId == editingCloudId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) extras.yellowSoft else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, if (active) extras.yellowAccent else extras.cardBorder),
                                modifier = Modifier.clickable { loadArtifactIntoEditor(art) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(art.title, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    IconButton(onClick = { onDeleteArtifact(art) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar recurs", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> item {
                    FlashcardDeckEditor(
                        cards = flashcards,
                        onCardsChange = { flashcards = it },
                        onSaveToCloud = {
                            onSaveArtifact(
                                editingArtifactId,
                                editingCloudId,
                                subjectId,
                                topicName,
                                TYPE_FLASHCARDS,
                                artifactTitle.ifBlank { "Flashcards · $topicName" },
                                serializeFlashcardsJson(flashcards)
                            )
                        }
                    )
                }
                1 -> item {
                    OutlineEditorCard(
                        items = outlineItems,
                        onItemsChange = { outlineItems = it },
                        onSaveToCloud = {
                            onSaveArtifact(
                                editingArtifactId,
                                editingCloudId,
                                subjectId,
                                topicName,
                                TYPE_OUTLINE,
                                artifactTitle.ifBlank { "Esquema · $topicName" },
                                serializeOutlineJson(outlineItems)
                            )
                        }
                    )
                }
                else -> item {
                    ConceptMapEditorCard(
                        map = conceptMap,
                        onMapChange = { conceptMap = it },
                        onSaveToCloud = {
                            onSaveArtifact(
                                editingArtifactId,
                                editingCloudId,
                                subjectId,
                                topicName,
                                TYPE_CONCEPT_MAP,
                                artifactTitle.ifBlank { "Mapa · $topicName" },
                                serializeConceptMapJson(conceptMap)
                            )
                        }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun FlashcardDeckEditor(
    cards: List<FlashcardItem>,
    onCardsChange: (List<FlashcardItem>) -> Unit,
    onSaveToCloud: () -> Unit
) {
    val extras = LocalPiuExtras.current
    var index by remember(cards.size) { mutableIntStateOf(0) }
    var flipped by remember(index, cards.size) { mutableStateOf(false) }
    var newFront by remember { mutableStateOf("") }
    var newBack by remember { mutableStateOf("") }
    val safeIdx = index.coerceIn(0, (cards.size - 1).coerceAtLeast(0))
    val activeCard = cards.getOrNull(safeIdx)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (activeCard != null) {
            PiuCard(
                containerColor = if (flipped) extras.turquoiseSoft else extras.yellowSoft,
                onClick = { flipped = !flipped }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PiuStatusChip(label = if (flipped) "Resposta" else "Pregunta")
                    Text("${safeIdx + 1} / ${cards.size}", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(Modifier.height(14.dp))
                AnimatedContent(targetState = flipped, label = "flashcard_flip") { isBack ->
                    Text(
                        text = if (isBack) activeCard.back else activeCard.front,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = { if (safeIdx > 0) index = safeIdx - 1 }, enabled = safeIdx > 0) {
                        Text("Anterior")
                    }
                    IconButton(onClick = { flipped = !flipped }) {
                        Icon(Icons.Rounded.Autorenew, contentDescription = "Girar carta")
                    }
                    OutlinedButton(onClick = { if (safeIdx < cards.lastIndex) index = safeIdx + 1 }, enabled = safeIdx < cards.lastIndex) {
                        Text("Següent")
                    }
                }
            }
        }

        PiuCard {
            Text("Editor de cartes", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            cards.forEachIndexed { idx, c ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.front, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(c.back, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = {
                        onCardsChange(cards.toMutableList().apply { removeAt(idx) })
                    }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar carta", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = newFront, onValueChange = { newFront = it }, label = { Text("Nova pregunta (davant)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = newBack, onValueChange = { newBack = it }, label = { Text("Nova resposta (darrere)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        onCardsChange(cards + FlashcardItem("fc_${UUID.randomUUID().toString().take(5)}", newFront.trim(), newBack.trim()))
                        newFront = ""
                        newBack = ""
                    },
                    enabled = newFront.isNotBlank() && newBack.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Afegir carta")
                }
                Button(
                    onClick = onSaveToCloud,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Desar al núvol")
                }
            }
        }
    }
}

@Composable
private fun OutlineEditorCard(
    items: List<OutlineItem>,
    onItemsChange: (List<OutlineItem>) -> Unit,
    onSaveToCloud: () -> Unit
) {
    val extras = LocalPiuExtras.current
    var draftTitle by remember { mutableStateOf("") }
    var draftDetail by remember { mutableStateOf("") }
    var editingItem by remember { mutableStateOf<OutlineItem?>(null) }

    editingItem?.let { item ->
        var t by remember(item.id) { mutableStateOf(item.title) }
        var d by remember(item.id) { mutableStateOf(item.detail) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Editar punt de l'esquema") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = t, onValueChange = { t = it }, label = { Text("Títol") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = d, onValueChange = { d = it }, label = { Text("Detall") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onItemsChange(items.map { if (it.id == item.id) it.copy(title = t.trim(), detail = d.trim()) else it })
                    editingItem = null
                }, enabled = t.isNotBlank()) { Text("Desar") }
            },
            dismissButton = { TextButton(onClick = { editingItem = null }) { Text("Cancel·lar") } }
        )
    }

    PiuCard {
        Text("Editor d'esquemes", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        items.forEachIndexed { idx, node ->
            val indentDp = (node.level * 18).dp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = indentDp, top = 3.dp, bottom = 3.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(node.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (node.level == 0) FontWeight.Bold else FontWeight.SemiBold))
                    if (node.detail.isNotBlank()) {
                        Text(node.detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = {
                    if (node.level > 0) onItemsChange(items.toMutableList().apply { this[idx] = node.copy(level = node.level - 1) })
                }) {
                    Icon(Icons.Rounded.FormatIndentDecrease, contentDescription = "Menys sagnat", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = {
                    if (node.level < 2) onItemsChange(items.toMutableList().apply { this[idx] = node.copy(level = node.level + 1) })
                }) {
                    Icon(Icons.Rounded.FormatIndentIncrease, contentDescription = "Més sagnat", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = {
                    if (idx > 0) onItemsChange(items.toMutableList().apply { val x = removeAt(idx); add(idx - 1, x) })
                }) {
                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Pujar", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = {
                    if (idx < items.lastIndex) onItemsChange(items.toMutableList().apply { val x = removeAt(idx); add(idx + 1, x) })
                }) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Baixar", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { editingItem = node }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Editar", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = {
                    onItemsChange(items.toMutableList().apply { removeAt(idx) })
                }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = draftTitle, onValueChange = { draftTitle = it }, label = { Text("Nou apartat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = draftDetail, onValueChange = { draftDetail = it }, label = { Text("Explicació curta (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    onItemsChange(items + OutlineItem("ol_${UUID.randomUUID().toString().take(5)}", 0, draftTitle.trim(), draftDetail.trim()))
                    draftTitle = ""
                    draftDetail = ""
                },
                enabled = draftTitle.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Afegir punt")
            }
            Button(
                onClick = onSaveToCloud,
                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                modifier = Modifier.weight(1f)
            ) {
                Text("Desar al núvol")
            }
        }
    }
}

@Composable
private fun ConceptMapEditorCard(
    map: ConceptMapData,
    onMapChange: (ConceptMapData) -> Unit,
    onSaveToCloud: () -> Unit
) {
    val extras = LocalPiuExtras.current
    var selectedNodeId by remember { mutableStateOf<String?>(null) }
    var connectSourceId by remember { mutableStateOf<String?>(null) }
    var newNodeLabel by remember { mutableStateOf("") }
    var edgeLabelDraft by remember { mutableStateOf("relacionat") }
    var renameTarget by remember { mutableStateOf<ConceptMapNode?>(null) }

    renameTarget?.let { node ->
        var txt by remember(node.id) { mutableStateOf(node.label) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Editar node") },
            text = {
                OutlinedTextField(value = txt, onValueChange = { txt = it }, label = { Text("Etiqueta del concepte") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = {
                    onMapChange(map.copy(nodes = map.nodes.map { if (it.id == node.id) it.copy(label = txt.trim()) else it }))
                    renameTarget = null
                }, enabled = txt.isNotBlank()) { Text("Desar") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel·lar") } }
        )
    }

    PiuCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Editor de mapes conceptuals", style = MaterialTheme.typography.titleMedium)
            if (connectSourceId != null) {
                PiuStatusChip(label = "Tria node destí")
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Arrossega els nodes pel llenç per organitzar-los o prem un node per connectar-lo, editar-lo o esborrar-lo.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        ) {
            val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val edgeColor = PiuTurquoise

            Canvas(modifier = Modifier.fillMaxSize()) {
                val nodesById = map.nodes.associateBy { it.id }
                map.edges.forEach { edge ->
                    val from = nodesById[edge.fromId]
                    val to = nodesById[edge.toId]
                    if (from != null && to != null) {
                        drawLine(
                            color = edgeColor,
                            start = Offset(from.xFraction * size.width, from.yFraction * size.height),
                            end = Offset(to.xFraction * size.width, to.yFraction * size.height),
                            strokeWidth = 5f
                        )
                    }
                }
            }

            map.nodes.forEach { node ->
                val isSelected = selectedNodeId == node.id
                val isSource = connectSourceId == node.id
                val xPx = (node.xFraction * widthPx - 58f).roundToInt().coerceIn(0, (widthPx - 116f).roundToInt().coerceAtLeast(0))
                val yPx = (node.yFraction * heightPx - 24f).roundToInt().coerceIn(0, (heightPx - 48f).roundToInt().coerceAtLeast(0))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = when {
                        isSource -> extras.coralSoft
                        isSelected -> extras.yellowSoft
                        else -> MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (isSelected || isSource) 2.dp else 1.dp,
                        color = if (isSource) PiuCoral else if (isSelected) PiuTurquoise else extras.cardBorder
                    ),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .offset { IntOffset(xPx, yPx) }
                        .pointerInput(node.id, widthPx, heightPx) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val currentList = map.nodes
                                val updated = currentList.map { n ->
                                    if (n.id == node.id) {
                                        n.copy(
                                            xFraction = (n.xFraction + dragAmount.x / widthPx).coerceIn(0.08f, 0.92f),
                                            yFraction = (n.yFraction + dragAmount.y / heightPx).coerceIn(0.08f, 0.92f)
                                        )
                                    } else n
                                }
                                onMapChange(map.copy(nodes = updated))
                            }
                        }
                        .clickable {
                            val src = connectSourceId
                            if (src != null && src != node.id) {
                                val edge = ConceptMapEdge("e_${UUID.randomUUID().toString().take(5)}", src, node.id, edgeLabelDraft.trim())
                                onMapChange(map.copy(edges = map.edges + edge))
                                connectSourceId = null
                            } else {
                                selectedNodeId = node.id
                            }
                        }
                ) {
                    Text(
                        text = node.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }

        val selectedNode = map.nodes.firstOrNull { it.id == selectedNodeId }
        if (selectedNode != null) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(onClick = { renameTarget = selectedNode }) { Text("Renombrar") }
                OutlinedButton(onClick = {
                    connectSourceId = if (connectSourceId == selectedNode.id) null else selectedNode.id
                }) {
                    Text(if (connectSourceId == selectedNode.id) "Cancel·lar" else "Connectar")
                }
                IconButton(onClick = {
                    onMapChange(
                        ConceptMapData(
                            nodes = map.nodes.filterNot { it.id == selectedNode.id },
                            edges = map.edges.filterNot { it.fromId == selectedNode.id || it.toId == selectedNode.id }
                        )
                    )
                    selectedNodeId = null
                }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Eliminar node", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = newNodeLabel,
            onValueChange = { newNodeLabel = it },
            label = { Text("Nom del nou node") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    val id = "n_${UUID.randomUUID().toString().take(5)}"
                    val added = ConceptMapNode(id, newNodeLabel.trim(), 0.5f, 0.5f)
                    onMapChange(map.copy(nodes = map.nodes + added))
                    selectedNodeId = id
                    newNodeLabel = ""
                },
                enabled = newNodeLabel.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Afegir node")
            }
            Button(
                onClick = onSaveToCloud,
                colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                modifier = Modifier.weight(1f)
            ) {
                Text("Desar al núvol")
            }
        }
    }
}
