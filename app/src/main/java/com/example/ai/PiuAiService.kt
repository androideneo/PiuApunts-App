package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.PdfInlineAttachment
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
private const val DEEP_THINK_TIMEOUT_MS = 95_000L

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

object PiuAiService {
    const val COST_TIER_LABEL = "Mode gratuït actiu · sense càrrecs"

    private val systemPrompt: Content = content {
        text(
            """
            Ets l'assistent educatiu oficial de PiuApunts, una plataforma pensada per a estudiants de secundària (ESO) de Catalunya.
            Regles obligatòries:
            1. Respon SEMPRE en l'idioma que indiqui la petició de l'estudiant (per defecte en català). Fes-ho de manera correcta, propera, clara i respectuosa, adaptada al nivell de secundària (12–18 anys), sense sonar infantil.
            2. Prioritza SEMPRE els apunts, imatges i documents PDF que l'estudiant hagi seleccionat com a context.
            3. Cita el nom del document font (per exemple, «segons els apunts nom_fitxer.pdf») quan la informació provingui d'ell.
            4. No inventis dades que no apareguin als apunts. Si falta informació, digues-ho clarament amb honestedat.
            5. Ajuda l'estudiant a entendre els conceptes pas a pas amb exemples clars, en lloc de donar només la resposta final.
            6. No t'identifiquis mai com una altra marca o model extern; mantén la identitat educativa de PiuApunts.
            7. Fes servir un llenguatge inclusiu i lliure d'estereotips.
            8. Format obligatori per a una lectura excel·lent:
               - Utilitza **negreta** per destacar termes clau, definicions i passos importants.
               - Utilitza encapçalaments (## Títol, ### Subtítol) i llistes ordenades o amb vinyetes.
               - Escriu les fórmules matemàtiques, físiques o químiques principals en línia pròpia entre ${'$'}${'$'} ... ${'$'}${'$'} (exemple: ${'$'}${'$'}x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}${'$'}${'$'}).
               - Escriu les expressions matemàtiques breus dins del text entre ${'$'} ... ${'$'} (exemple: ${'$'}x^2 + 3x - 4 = 0${'$'}, ${'$'}v = \frac{d}{t}${'$'}, ${'$'}H_2O${'$'}).
               - No deixis mai asteriscs solts ni etiquetes HTML.
            """.trimIndent()
        )
    }

    private fun buildModel(modelName: String, level: ThinkingLevel, includeSystem: Boolean = true): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = if (includeSystem) systemPrompt else null
        )

    private val primaryModel by lazy {
        // Free-tier model (no billing required) paired with fast fallback.
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        // Free-tier ultra-fast fallback model (no billing required).
        buildModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    // Cost-safe Deep Thinking mode: strictly uses free-tier gemini-4-hydrogen (HIGH thinking)
    // and NEVER silently escalates to paid or billable endpoints.
    private val deepThinkingModel by lazy {
        buildModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.HIGH)
    }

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

            ### Resposta orientativa de demostració — $subj
            - Consulta: «${question.take(120)}»
            - $srcLine
            - **Idea clau 1:** identifica la definició o fórmula principal del tema abans d'aplicar-la.
            - **Idea clau 2:** escriu les dades conegudes, les incògnites i comprova les unitats.
            - **Idea clau 3:** practica amb un exemple curt i revisa cada pas:

            $${'$'}x = \frac{-b \pm \sqrt{b^2 - 4ac}}{2a}${'$'}

            Quan es recuperi la quota gratuïta, torna a enviar la pregunta per obtenir una anàlisi personalitzada completa.
        """.trimIndent()
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                description = "Llista de 5 preguntes tipus test en català",
                items = Schema.obj(
                    properties = mapOf(
                        "concept" to Schema.string(description = "Concepte breu avaluat"),
                        "question" to Schema.string(description = "Enunciat de la pregunta"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactament 4 opcions de resposta"
                        ),
                        "correctIndex" to Schema.integer(description = "Índex de la resposta correcta (0 a 3)"),
                        "explanation" to Schema.string(description = "Explicació educativa breu")
                    )
                )
            )
        )
    )

    private fun quizModelConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = quizSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = quizModelConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackQuizModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = quizModelConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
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
            Log.w(TAG, "Primary model timed out; falling back to fast model", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; falling back to fast model", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamStudyAnswer(
        question: String,
        subjectName: String?,
        topicName: String? = null,
        sources: List<AiSourceDocument>,
        deepThinking: Boolean,
        historyPairs: List<Pair<String, String>>,
        languageName: String = "català",
        onChunk: (String) -> Unit
    ): String {
        val contextBlock = buildString {
            appendLine("Idioma obligatori de la resposta: $languageName")
            if (!subjectName.isNullOrBlank()) {
                appendLine("Assignatura seleccionada: $subjectName")
            }
            if (!topicName.isNullOrBlank()) {
                appendLine("Tema actual: $topicName")
            }
            if (sources.isNotEmpty()) {
                appendLine("Documents font seleccionats (${sources.size}):")
                sources.forEach { doc ->
                    when {
                        doc.pdfAttachment != null -> {
                            appendLine("- PDF adjunt: «${doc.fileName}» (analitza'n directament totes les pàgines adjuntes).")
                        }
                        doc.bitmap != null -> {
                            appendLine("- Imatge adjunta: «${doc.fileName}» (llegeix-ne el text, esquemes o fórmules visibles).")
                        }
                        !doc.textContent.isNullOrBlank() -> {
                            appendLine("- Apunts de text «${doc.fileName}»:")
                            appendLine("\"\"\"\n${doc.textContent.take(8_000)}\n\"\"\"")
                        }
                    }
                }
                appendLine("Basa't prioritàriament en aquests documents i cita'ls pel seu nom. Si alguna pregunta no apareix als documents, indica-ho clarament abans d'afegir ajuda general.")
            } else {
                appendLine("No hi ha cap document seleccionat com a font específica.")
            }
            appendLine()
            append("Sol·licitud de l'estudiant: ")
            append(question)
        }

        val userContent = content("user") {
            sources.forEach { doc ->
                doc.pdfAttachment?.let { pdf ->
                    inlineData(pdf.bytes, pdf.mimeType)
                }
                doc.bitmap?.let { bmp ->
                    image(bmp)
                }
            }
            text(contextBlock)
        }

        val historyContent = historyPairs.takeLast(8).flatMap { (role, msg) ->
            listOf(content(if (role == "user") "user" else "model") { text(msg) })
        }

        if (deepThinking) {
            return runWithFallback(deepThinkingModel, fallbackModel) { model ->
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

        return runWithFallback(primaryModel, fallbackModel) { model ->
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

    suspend fun generateQuizQuestions(
        subjectName: String,
        topicName: String,
        sources: List<AiSourceDocument>,
        languageName: String = "català"
    ): List<QuizQuestion> {
        val prompt = buildString {
            appendLine("Genera un test interactiu de 5 preguntes de tipus test en $languageName per a estudiants de secundària.")
            appendLine("Assignatura: $subjectName")
            appendLine("Tema: $topicName")
            if (sources.isNotEmpty()) {
                appendLine("Basa't estrictament en els següents documents seleccionats:")
                sources.forEach { doc ->
                    when {
                        doc.pdfAttachment != null -> appendLine("- Document PDF adjunt: «${doc.fileName}»")
                        doc.bitmap != null -> appendLine("- Imatge adjunta: «${doc.fileName}»")
                        !doc.textContent.isNullOrBlank() -> {
                            appendLine("- Text «${doc.fileName}»:")
                            appendLine(doc.textContent.take(7_000))
                        }
                    }
                }
            }
            appendLine("Cada pregunta ha de tenir exactament 4 opcions, correctIndex entre 0 i 3, un concepte curt i una explicació educativa clara.")
            appendLine("Si hi ha fórmules, escriu-les de forma clara en notació Unicode o LaTeX senzill.")
        }

        val userContent = content("user") {
            sources.forEach { doc ->
                doc.pdfAttachment?.let { pdf ->
                    inlineData(pdf.bytes, pdf.mimeType)
                }
                doc.bitmap?.let { bmp ->
                    image(bmp)
                }
            }
            text(prompt)
        }

        val rawJson = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(userContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("L'assistent ha retornat una resposta buida.")
        }

        val obj = JSONObject(rawJson)
        val arr = obj.getJSONArray("questions")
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
            Genera el repte diari oficial de PiuApunts per al dia $dateKey en $languageName per a estudiants de secundària (Catalunya).
            Assignatura del dia: $subjectName
            Enfocament temàtic: $themeHint
            Crea exactament 5 preguntes tipus test variades, engrescadores i educatives amb dificultat progressiva.
            Cada pregunta ha de tenir exactament 4 opcions, correctIndex de 0 a 3, concepte breu i explicació clara.
            Fes servir notació Unicode o LaTeX senzill per a fórmules quan calgui.
        """.trimIndent()

        val rawJson = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("No s'ha pogut generar el test diari d'avui.")
        }

        val obj = JSONObject(rawJson)
        val arr = obj.getJSONArray("questions")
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
}

