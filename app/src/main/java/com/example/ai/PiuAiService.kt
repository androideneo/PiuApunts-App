package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.PdfInlineAttachment
import com.example.data.model.ConceptMapData
import com.example.data.model.ConceptMapEdge
import com.example.data.model.ConceptMapNode
import com.example.data.model.FlashcardItem
import com.example.data.model.OpenChallengeEvaluation
import com.example.data.model.OpenChallengePrompt
import com.example.data.model.OutlineItem
import com.example.data.model.QuizQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "PiuAiService"
private const val PRIMARY_TIMEOUT_MS = 28_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiSourceDocument(
    val fileName: String,
    val fileType: String,
    val textContent: String? = null,
    val bitmap: Bitmap? = null,
    val pdfAttachment: PdfInlineAttachment? = null
)

data class AiCalendarEventDraft(
    val subjectId: String,
    val title: String,
    val description: String,
    val type: String,
    val dateKey: String,
    val timeLabel: String
)

object PiuAiService {
    const val COST_TIER_LABEL = "Mode gratuït actiu · sense càrrecs"

    private val systemPrompt: Content = content {
        text(
            """
            Ets l'assistent educatiu de PiuApunts, una plataforma d'estudi per a estudiants d'ESO i Batxillerat.
            Regles obligatòries:
            1. Respon SEMPRE en l'idioma que indiqui la petició de l'estudiant. Parla amb naturalitat i claredat per a adolescents (12-18 anys), sense sonar infantil ni carrincló.
            2. Evita posar emojis en excés; només fes-ne servir algun de manera molt puntual si realment aporta claredat, i si no, no n'hi posis cap.
            3. Prioritza SEMPRE els apunts, imatges i documents PDF que l'estudiant hagi seleccionat com a context.
            4. Cita el nom del document font quan la informació provingui d'ell.
            5. No inventis dades que no apareguin als apunts. Si falta informació, digues-ho clarament.
            6. Explica pas a pas amb exemples clars.
            7. No t'identifiquis mai com una altra marca o model extern.
            8. Format net:
               - Utilitza **negreta** per a conceptes clau i passos importants.
               - Utilitza encapçalaments (## Títol, ### Subtítol) i llistes clares.
               - Escriu fórmules principals entre ${'$'}${'$'} ... ${'$'}${'$'} i expressions breus entre ${'$'} ... ${'$'}.
            """.trimIndent()
        )
    }

    private val teacherSystemPrompt: Content = content {
        text(
            """
            Interpretes un professor o professora real d'ESO i Batxillerat a l'aplicació escolar PiuApunts.
            Normes estrictes:
            - NO utilitzis MAI cap emoji ni emoticona (zero emojis).
            - Respon amb brevetat, claredat i rigor acadèmic (entre 2 i 4 frases directes).
            - Utilitza un tracte proper però professional de docent amb el seu alumne.
            - Respon en l'idioma indicat a la petició.
            """.trimIndent()
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel, system: Content? = systemPrompt): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = system
        )

    private fun buildJsonModel(modelName: String, level: ThinkingLevel, schema: Schema, system: Content? = systemPrompt): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = system
        )

    private val primaryModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }
    private val deepThinkingModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.HIGH) }

    private val primaryTeacherModel by lazy { buildModel("gemini-4-hydrogen", ThinkingLevel.LOW, teacherSystemPrompt) }
    private val fallbackTeacherModel by lazy { buildModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, teacherSystemPrompt) }

    fun isQuotaError(e: Throwable): Boolean {
        if (e is QuotaExceededException) return true
        val msg = e.message.orEmpty().lowercase()
        return "429" in msg || "quota" in msg || "resource_exhausted" in msg ||
            "resource exhausted" in msg || "rate limit" in msg || "too many requests" in msg
    }

    fun buildQuotaDemoFallback(question: String, subjectName: String?, sources: List<String>): String {
        val subj = subjectName ?: "l'assignatura"
        val srcLine = if (sources.isNotEmpty()) {
            "Documents seleccionats: **${sources.joinToString(", ")}**."
        } else {
            "No hi ha cap document seleccionat com a font."
        }
        return """
            ## Mode demostració local (sense càrrecs)

            S'ha superat temporalment la **quota gratuïta** d'Estudi IA. Per protegir el teu compte, **no s'ha activat cap model de pagament**.

            ### Resposta orientativa — $subj
            - Consulta: «${question.take(120)}»
            - $srcLine
            - **Idea clau 1:** identifica la definició o fórmula principal del tema abans d'aplicar-la.
            - **Idea clau 2:** escriu les dades conegudes, les incògnites i comprova les unitats.

            $${'$'}x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}${'$'}
        """.trimIndent()
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun appendSourcesToPrompt(sb: StringBuilder, sources: List<AiSourceDocument>) {
        if (sources.isNotEmpty()) {
            sb.appendLine("Documents font (${sources.size}):")
            sources.forEach { doc ->
                when {
                    doc.pdfAttachment != null -> sb.appendLine("- PDF adjunt: «${doc.fileName}»")
                    doc.bitmap != null -> sb.appendLine("- Imatge adjunta: «${doc.fileName}»")
                    !doc.textContent.isNullOrBlank() -> {
                        sb.appendLine("- Text «${doc.fileName}»:")
                        sb.appendLine(doc.textContent.take(7_000))
                    }
                }
            }
        }
    }

    private fun buildSourcesContent(sources: List<AiSourceDocument>, textPrompt: String): Content = content("user") {
        sources.forEach { doc ->
            doc.pdfAttachment?.let { inlineData(it.bytes, it.mimeType) }
            doc.bitmap?.let { image(it) }
        }
        text(textPrompt)
    }

    suspend fun streamStudyAnswer(
        question: String,
        subjectName: String?,
        topicName: String? = null,
        sources: List<AiSourceDocument>,
        deepThinking: Boolean,
        historyPairs: List<Pair<String, String>>,
        languageName: String = "català",
        mascotQuirk: String? = null,
        onChunk: (String) -> Unit
    ): String {
        val contextBlock = buildString {
            appendLine("Idioma obligatori de la resposta: $languageName")
            if (!mascotQuirk.isNullOrBlank()) {
                appendLine("Personalitat de la mascota equipada: $mascotQuirk")
            } else {
                appendLine("No tens cap mascota equipada: respon de manera normal, clara i directa.")
            }
            if (!subjectName.isNullOrBlank()) appendLine("Assignatura seleccionada: $subjectName")
            if (!topicName.isNullOrBlank()) appendLine("Tema actual: $topicName")
            if (sources.isNotEmpty()) {
                appendSourcesToPrompt(this, sources)
                appendLine("Basa't prioritàriament en aquests documents i cita'ls pel seu nom.")
            } else {
                appendLine("No hi ha cap document seleccionat com a font específica.")
            }
            appendLine()
            append("Sol·licitud de l'estudiant: ")
            append(question)
        }

        val userContent = buildSourcesContent(sources, contextBlock)
        val historyContent = historyPairs.takeLast(8).flatMap { (role, msg) ->
            listOf(content(if (role == "user") "user" else "model") { text(msg) })
        }

        val targetPrimary = if (deepThinking) deepThinkingModel else primaryModel
        return runWithFallback(targetPrimary, fallbackModel) { model ->
            val chat = model.startChat(history = historyContent)
            val acc = StringBuilder()
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    acc.append(delta)
                    onChunk(acc.toString())
                }
            }
            acc.toString()
        }
    }

    /** Subject Teacher chat response: brief, clear, realistic, and strictly ZERO emojis. */
    suspend fun askSubjectTeacher(
        subjectName: String,
        teacherName: String,
        officeHoursLabel: String,
        isWithinHours: Boolean,
        question: String,
        historyPairs: List<Pair<String, String>>,
        languageName: String = "català"
    ): String {
        val prompt = buildString {
            appendLine("Idioma de resposta: $languageName")
            appendLine("Ets $teacherName, docent de l'assignatura $subjectName.")
            appendLine("Horari habitual de tutories: $officeHoursLabel.")
            if (!isWithinHours) {
                appendLine("NOTA: Ara mateix ets fora de l'horari d'atenció ($officeHoursLabel). Indica-ho breument i amablement al començament i dóna només una pista breu perquè l'alumne avanci, sense emojis.")
            } else {
                appendLine("Respon al dubte concret de l'alumne de manera concisa, clara i directa (màxim 4 frases), sense emojis.")
            }
            appendLine()
            append("Pregunta de l'alumne: ")
            append(question)
        }
        val historyContent = historyPairs.takeLast(6).flatMap { (role, msg) ->
            listOf(content(if (role == "student") "user" else "model") { text(msg) })
        }
        val raw = runWithFallback(primaryTeacherModel, fallbackTeacherModel) { model ->
            val chat = model.startChat(history = historyContent)
            val acc = StringBuilder()
            chat.sendMessageStream(prompt).collect { chunk ->
                acc.append(chunk.text.orEmpty())
            }
            acc.toString()
        }
        return raw.replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF]+"), "").trim()
    }

    // ---- Structured JSON Models ----
    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                description = "Llista de 5 preguntes tipus test",
                items = Schema.obj(
                    properties = mapOf(
                        "concept" to Schema.string(description = "Concepte breu avaluat"),
                        "question" to Schema.string(description = "Enunciat de la pregunta"),
                        "options" to Schema.array(items = Schema.string(), description = "Exactament 4 opcions"),
                        "correctIndex" to Schema.integer(description = "Índex correcte (0 a 3)"),
                        "explanation" to Schema.string(description = "Explicació educativa breu")
                    )
                )
            )
        )
    )
    private val primaryQuizModel by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, quizSchema) }
    private val fallbackQuizModel by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, quizSchema) }

    suspend fun generateQuizQuestions(
        subjectName: String,
        topicName: String,
        sources: List<AiSourceDocument>,
        languageName: String = "català"
    ): List<QuizQuestion> {
        val prompt = buildString {
            appendLine("Genera un test interactiu de 5 preguntes tipus test en $languageName per a estudiants de secundària.")
            appendLine("Assignatura: $subjectName · Tema: $topicName")
            appendSourcesToPrompt(this, sources)
            appendLine("Cada pregunta ha de tenir 4 opcions, correctIndex de 0 a 3, concepte curt i explicació clara.")
        }
        val userContent = buildSourcesContent(sources, prompt)
        val rawJson = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(userContent).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        if (rawJson.isBlank()) throw IllegalStateException("Resposta buida.")
        val arr = JSONObject(rawJson).getJSONArray("questions")
        return (0 until arr.length()).map { i ->
            val q = arr.getJSONObject(i)
            val optsArr = q.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { j -> optsArr.getString(j) }
            val idx = q.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
            QuizQuestion(
                id = "ai_${System.currentTimeMillis()}_$i",
                concept = q.optString("concept", topicName),
                question = q.getString("question"),
                options = opts,
                correctIndex = idx,
                explanation = q.optString("explanation", "")
            )
        }
    }

    suspend fun generateDailyChallengeQuiz(
        dateKey: String,
        subjectName: String,
        themeHint: String,
        languageName: String = "català"
    ): List<QuizQuestion> {
        val prompt = """
            Genera el repte diari oficial de PiuApunts per al dia $dateKey en $languageName (secundària).
            Assignatura: $subjectName · Tema: $themeHint
            Crea 5 preguntes tipus test variades (4 opcions cadascuna, correctIndex 0..3, concept, explanation).
        """.trimIndent()
        val rawJson = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        if (rawJson.isBlank()) throw IllegalStateException("No s'ha pogut generar el test diari.")
        val arr = JSONObject(rawJson).getJSONArray("questions")
        return (0 until arr.length()).map { i ->
            val q = arr.getJSONObject(i)
            val optsArr = q.getJSONArray("options")
            val opts = (0 until optsArr.length()).map { j -> optsArr.getString(j) }
            val idx = q.optInt("correctIndex", 0).coerceIn(0, (opts.size - 1).coerceAtLeast(0))
            QuizQuestion(
                id = "daily_${dateKey}_$i",
                concept = q.optString("concept", subjectName),
                question = q.getString("question"),
                options = opts,
                correctIndex = idx,
                explanation = q.optString("explanation", "")
            )
        }
    }

    // ---- Written / Problem Open Challenge ("Repte") ----
    private val openChallengeSchema = Schema.obj(
        properties = mapOf(
            "topic" to Schema.string(description = "Tema concret del repte"),
            "prompt" to Schema.string(description = "Enunciat clar de redacció o problema pràctic (sense opcions tipus test)"),
            "rubricHint" to Schema.string(description = "Criteris breus de correcció per a l'avaluador")
        )
    )
    private val openEvalSchema = Schema.obj(
        properties = mapOf(
            "gradeOutOf10" to Schema.integer(description = "Nota entera de 0 a 10 segons qualitat i exactitud"),
            "feedback" to Schema.string(description = "Correcció clara per a l'estudiant sense emojis exagerats")
        )
    )
    private val primaryOpenModel by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, openChallengeSchema) }
    private val fallbackOpenModel by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, openChallengeSchema) }
    private val primaryEvalModel by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, openEvalSchema) }
    private val fallbackEvalModel by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, openEvalSchema) }

    suspend fun generateOpenChallenge(
        subjectId: String,
        subjectName: String,
        topicName: String,
        sources: List<AiSourceDocument>,
        languageName: String = "català"
    ): OpenChallengePrompt {
        val prompt = buildString {
            appendLine("Genera 1 repte pràctic de resposta escrita o problema (NO tipus test) en $languageName per a secundària.")
            appendLine("Assignatura: $subjectName · Tema: $topicName")
            appendSourcesToPrompt(this, sources)
            appendLine("Ha de demanar una explicació argumentada o la resolució d'un problema concret en 3-6 línies.")
        }
        val content = buildSourcesContent(sources, prompt)
        val raw = runWithFallback(primaryOpenModel, fallbackOpenModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(content).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val obj = JSONObject(raw)
        return OpenChallengePrompt(
            subjectId = subjectId,
            topic = obj.optString("topic", topicName).ifBlank { topicName },
            prompt = obj.getString("prompt"),
            rubricHint = obj.optString("rubricHint", "")
        )
    }

    suspend fun evaluateOpenChallenge(
        promptText: String,
        studentAnswer: String,
        rubricHint: String,
        subjectName: String,
        languageName: String = "català"
    ): OpenChallengeEvaluation {
        val prompt = """
            Avalua la resposta d'un estudiant de secundària en $languageName per a l'assignatura $subjectName.
            Enunciat: $promptText
            Criteris de correcció: $rubricHint
            Resposta de l'estudiant: $studentAnswer
            Posa una nota justa de 0 a 10 (5 = aprovat just, 10 = excel·lent) i dona un feedback constructiu en 2-4 frases.
        """.trimIndent()
        val raw = runWithFallback(primaryEvalModel, fallbackEvalModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val obj = JSONObject(raw)
        val grade = obj.optInt("gradeOutOf10", 5).coerceIn(0, 10)
        // Strict point rule: 5 = +20, 6..10 scales up to +40, <5 subtracts (-5..-25)
        val delta = if (grade >= 5) {
            20 + (grade - 5) * 4
        } else {
            -((5 - grade) * 5)
        }
        return OpenChallengeEvaluation(
            gradeOutOf10 = grade,
            pointsDelta = delta,
            feedback = obj.optString("feedback", "Avaluació completada.")
        )
    }

    // ---- Real Flashcards, Outlines & Concept Maps ----
    private val flashcardsSchema = Schema.obj(
        properties = mapOf(
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "front" to Schema.string(description = "Pregunta curta o concepte al davant"),
                        "back" to Schema.string(description = "Resposta o explicació al darrere")
                    )
                )
            )
        )
    )
    private val outlineSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "level" to Schema.integer(description = "Nivell jeràrquic: 0 títol principal, 1 subtema, 2 detall"),
                        "title" to Schema.string(description = "Text curt de l'apartat"),
                        "detail" to Schema.string(description = "Nota breu opcional")
                    )
                )
            )
        )
    )
    private val conceptMapSchema = Schema.obj(
        properties = mapOf(
            "nodes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "id" to Schema.string(description = "Identificador breu ex n1, n2"),
                        "label" to Schema.string(description = "Concepte curt (màxim 4 paraules)"),
                        "x" to Schema.double(description = "Posició horitzontal entre 0.15 i 0.85"),
                        "y" to Schema.double(description = "Posició vertical entre 0.15 i 0.85")
                    )
                )
            ),
            "edges" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "fromId" to Schema.string(description = "ID del node origen"),
                        "toId" to Schema.string(description = "ID del node destí"),
                        "label" to Schema.string(description = "Connector breu ex 'inclou', 'causa'")
                    )
                )
            )
        )
    )
    private val primaryFlashModel by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, flashcardsSchema) }
    private val fallbackFlashModel by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, flashcardsSchema) }
    private val primaryOutlineModel by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, outlineSchema) }
    private val fallbackOutlineModel by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, outlineSchema) }
    private val primaryMapModel by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, conceptMapSchema) }
    private val fallbackMapModel by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, conceptMapSchema) }

    suspend fun generateFlashcards(
        subjectName: String,
        topicName: String,
        sources: List<AiSourceDocument>,
        languageName: String = "català"
    ): List<FlashcardItem> {
        val prompt = buildString {
            appendLine("Genera 6 flashcards d'estudi en $languageName per a $subjectName · $topicName.")
            appendSourcesToPrompt(this, sources)
            appendLine("Cada targeta ha de tenir una pregunta clara al davant (front) i una resposta directa al darrere (back).")
        }
        val raw = runWithFallback(primaryFlashModel, fallbackFlashModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(buildSourcesContent(sources, prompt)).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val arr = JSONObject(raw).getJSONArray("cards")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            FlashcardItem(
                id = "fc_${System.currentTimeMillis()}_$i",
                front = o.getString("front"),
                back = o.getString("back")
            )
        }
    }

    suspend fun generateOutline(
        subjectName: String,
        topicName: String,
        sources: List<AiSourceDocument>,
        languageName: String = "català"
    ): List<OutlineItem> {
        val prompt = buildString {
            appendLine("Construeix un esquema jeràrquic complet i ordenat (7-12 punts) en $languageName per a $subjectName · $topicName.")
            appendSourcesToPrompt(this, sources)
            appendLine("Fes servir level=0 per a blocs grans, level=1 per a subapartats i level=2 per a detalls o fórmules.")
        }
        val raw = runWithFallback(primaryOutlineModel, fallbackOutlineModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(buildSourcesContent(sources, prompt)).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val arr = JSONObject(raw).getJSONArray("items")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            OutlineItem(
                id = "ol_${System.currentTimeMillis()}_$i",
                level = o.optInt("level", 0).coerceIn(0, 2),
                title = o.getString("title"),
                detail = o.optString("detail", "")
            )
        }
    }

    suspend fun generateConceptMap(
        subjectName: String,
        topicName: String,
        sources: List<AiSourceDocument>,
        languageName: String = "català"
    ): ConceptMapData {
        val prompt = buildString {
            appendLine("Construeix un mapa conceptual visual en $languageName amb 5 a 7 nodes ben separats (x entre 0.15 i 0.85, y entre 0.15 i 0.85) i les seves connexions per a $subjectName · $topicName.")
            appendSourcesToPrompt(this, sources)
            appendLine("Evita superposar nodes (posa el node central cap a x=0.5, y=0.2 i els subconceptes repartits a sota).")
        }
        val raw = runWithFallback(primaryMapModel, fallbackMapModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(buildSourcesContent(sources, prompt)).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val obj = JSONObject(raw)
        val nArr = obj.getJSONArray("nodes")
        val nodes = (0 until nArr.length()).map { i ->
            val n = nArr.getJSONObject(i)
            ConceptMapNode(
                id = n.optString("id", "n$i"),
                label = n.getString("label"),
                xFraction = n.optDouble("x", 0.5).toFloat().coerceIn(0.1f, 0.9f),
                yFraction = n.optDouble("y", 0.5).toFloat().coerceIn(0.1f, 0.9f)
            )
        }
        val nodeIds = nodes.map { it.id }.toSet()
        val eArr = obj.optJSONArray("edges")
        val edges = if (eArr != null) {
            (0 until eArr.length()).mapNotNull { i ->
                val e = eArr.getJSONObject(i)
                val fromId = e.optString("fromId", "")
                val toId = e.optString("toId", "")
                if (fromId in nodeIds && toId in nodeIds && fromId != toId) {
                    ConceptMapEdge(
                        id = "e_${System.currentTimeMillis()}_$i",
                        fromId = fromId,
                        toId = toId,
                        label = e.optString("label", "")
                    )
                } else null
            }
        } else emptyList()
        return ConceptMapData(nodes = nodes, edges = edges)
    }

    // ---- Calendar AI Event Planner ----
    private val calendarAiSchema = Schema.obj(
        properties = mapOf(
            "events" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "subjectId" to Schema.string(description = "ID de l'assignatura (ex math, cat, esp, eng, soc, bio, tec, fyq, fra, eco...)"),
                        "title" to Schema.string(description = "Títol curt de l'esdeveniment o sessió"),
                        "description" to Schema.string(description = "Descripció breu"),
                        "type" to Schema.string(description = "Tipus exacte: Examen, Entrega o Estudi"),
                        "dateKey" to Schema.string(description = "Data en format YYYY-MM-DD"),
                        "timeLabel" to Schema.string(description = "Hora en format HH:MM (ex 17:00)")
                    )
                )
            )
        )
    )
    private val primaryCalModel by lazy { buildJsonModel("gemini-4-hydrogen", ThinkingLevel.LOW, calendarAiSchema) }
    private val fallbackCalModel by lazy { buildJsonModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, calendarAiSchema) }

    suspend fun parseCalendarEventsFromPrompt(
        promptText: String,
        todayDateKey: String,
        availableSubjectsSummary: String,
        languageName: String = "català"
    ): List<AiCalendarEventDraft> {
        val prompt = """
            Avui és $todayDateKey. Idioma de sortida: $languageName.
            L'estudiant vol organitzar el seu calendari amb aquesta petició:
            «$promptText»
            Assignatures disponibles: $availableSubjectsSummary
            Genera entre 1 i 5 esdeveniments concrets (Examen, Entrega o Estudi) repartits de manera realista en dates YYYY-MM-DD a partir d'avui ($todayDateKey).
        """.trimIndent()
        val raw = runWithFallback(primaryCalModel, fallbackCalModel) { model ->
            val buf = StringBuilder()
            model.generateContentStream(prompt).collect { buf.append(it.text.orEmpty()) }
            buf.toString()
        }
        val arr = JSONObject(raw).getJSONArray("events")
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val rawType = o.optString("type", "Estudi")
            val normType = when {
                rawType.contains("exam", true) -> "Examen"
                rawType.contains("entreg", true) || rawType.contains("deure", true) -> "Entrega"
                else -> "Estudi"
            }
            AiCalendarEventDraft(
                subjectId = o.optString("subjectId", "math").ifBlank { "math" },
                title = o.optString("title", "Sessió d'estudi"),
                description = o.optString("description", ""),
                type = normType,
                dateKey = o.optString("dateKey", todayDateKey),
                timeLabel = o.optString("timeLabel", "17:00")
            )
        }
    }
}
