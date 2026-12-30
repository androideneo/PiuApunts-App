package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import java.security.MessageDigest
import java.util.Locale

data class MascotSpec(
    val id: String,
    val name: String,
    val personality: String,
    val specialty: String,
    val costPoints: Int,
    @DrawableRes val drawableRes: Int,
    val usesAnimatedGifForPollibro: Boolean = false
)

data class BlendSwatch(
    val label: String,
    val colorArgb: Long
)

object MascotCatalog {
    const val DEFAULT_MASCOT_ID = "pollibro"
    const val DEFAULT_BLEND_ARGB = 0xFFFFFFFFL
    const val STREAK_SHIELD_COST = 120
    const val WEB_BASE_URL = "https://ais-pre-uqtudrbjnzbgmsjwhkljfe-542897736078.europe-west2.run.app"

    val mascots: List<MascotSpec> = listOf(
        MascotSpec(
            id = "pollibro",
            name = "Pollibro",
            personality = "El pollet oficial, alegre i incansable. Sempre t'anima a mantenir la ratxa.",
            specialty = "Company oficial",
            costPoints = 0,
            drawableRes = R.drawable.mascot_chick_static,
            usesAnimatedGifForPollibro = true
        ),
        MascotSpec(
            id = "pluma_grafica",
            name = "PlumaGrafica",
            personality = "Creativa, ordenada i amb una ploma estilogràfica com a cua. Adora fer resums impecables.",
            specialty = "Resums i redacció",
            costPoints = 150,
            drawableRes = R.drawable.mascot_pluma_grafica
        ),
        MascotSpec(
            id = "borradog",
            name = "Borradog",
            personality = "Un gosset en forma de goma d'esborrar, perfeccionista i simpàtic. No deixa passar cap error.",
            specialty = "Repàs i correcció",
            costPoints = 250,
            drawableRes = R.drawable.mascot_borradog
        ),
        MascotSpec(
            id = "waka_paint",
            name = "Waka Paint",
            personality = "Un lloro artístic amb llacet vermell. Converteix qualsevol tema en esquemes visuals.",
            specialty = "Mapes mentals i art",
            costPoints = 350,
            drawableRes = R.drawable.mascot_waka_paint
        ),
        MascotSpec(
            id = "gatia",
            name = "GATIA",
            personality = "Una gateta ordinador retro superintel·ligent. Imbatible amb matemàtiques, ciències i codi.",
            specialty = "Mates, IA i tecnologia",
            costPoints = 500,
            drawableRes = R.drawable.mascot_gatia
        )
    )

    val blendSwatches: List<BlendSwatch> = listOf(
        BlendSwatch("Original", 0xFFFFFFFFL),
        BlendSwatch("Solar", 0xFFFFE57FL),
        BlendSwatch("Turquesa", 0xFF7CE8D8L),
        BlendSwatch("Cel", 0xFF8EC5FFL),
        BlendSwatch("Cirera", 0xFFFF9EC4L),
        BlendSwatch("Lavanda", 0xFFC5A3FFL),
        BlendSwatch("Menta", 0xFF9DF2B0L),
        BlendSwatch("Coral", 0xFFFFA896L),
        BlendSwatch("Or", 0xFFFFD166L),
        BlendSwatch("Ambre", 0xFFFFB770L)
    )

    fun byId(id: String?): MascotSpec =
        mascots.firstOrNull { it.id == id?.trim()?.lowercase(Locale.ROOT) } ?: mascots.first()

    fun parseUnlockedIds(csv: String): Set<String> =
        (csv.split(",").map { it.trim().lowercase(Locale.ROOT) }.filter { it.isNotEmpty() } + DEFAULT_MASCOT_ID).toSet()

    fun toColor(argb: Long): Color = Color(argb.toInt())

    fun argbToHex(argb: Long): String = String.format(Locale.US, "#%06X", (argb and 0xFFFFFFL))

    fun hexToArgb(hex: String?): Long {
        if (hex.isNullOrBlank()) return DEFAULT_BLEND_ARGB
        val clean = hex.trim().removePrefix("#")
        return runCatching {
            val rgb = clean.take(6).toLong(16)
            0xFF000000L or rgb
        }.getOrDefault(DEFAULT_BLEND_ARGB)
    }

    /** Fallback deterministic mascot for legacy cloud profiles without mascotId */
    fun fallbackMascotForUid(uid: String): String {
        if (uid.isBlank()) return DEFAULT_MASCOT_ID
        val idx = (uid.hashCode() and Int.MAX_VALUE) % mascots.size
        return mascots[idx].id
    }

    fun buildChallengeDeepLink(challengeId: String): String =
        "piuapunts://challenge/${challengeId.trim()}"

    fun buildChallengeWebLink(challengeId: String): String =
        "$WEB_BASE_URL/?challenge=${challengeId.trim()}"

    fun buildChallengeShareMessage(challengeId: String, topicTitle: String, creatorName: String): String {
        val deep = buildChallengeDeepLink(challengeId)
        val web = buildChallengeWebLink(challengeId)
        return "Hola! $creatorName t'ha desafiat a PiuApunts ($topicTitle).\n\n" +
            "Obre a l'app: $deep\n" +
            "O juga a la web: $web"
    }
}

/** Private SHA-256 hash used as document key in emailDirectory (no raw emails listed publicly). */
fun hashEmailForDirectory(email: String): String {
    val normalized = email.trim().lowercase(Locale.ROOT)
    val bytes = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}

data class AutoCategoryResult(
    val subjectId: String,
    val topicName: String,
    val wasAutoDetected: Boolean
)

/** Organizes an attached note/file automatically into the best matching subject & topic. */
fun classifyNoteSubjectAndTopic(
    fileName: String,
    extractedText: String,
    fallbackSubjectId: String,
    fallbackTopic: String
): AutoCategoryResult {
    val haystack = "${fileName.replace('_', ' ').replace('-', ' ')} ${extractedText.take(2500)}"
        .lowercase(Locale.ROOT)

    val rules: List<Triple<String, List<String>, List<Pair<String, String>>>> = listOf(
        Triple(
            "math",
            listOf("equaci", "àlgebra", "algebra", "geometr", "derivad", "integral", "funci", "trigonometr", "estadíst", "probabilit", "polinom", "matriu", "matemàt", "matemat", "pitágor", "pitàgor", "teorema", "vector", "calcul", "càlcul"),
            listOf(
                "equaci" to "Equacions i àlgebra",
                "polinom" to "Polinomis",
                "trigonometr" to "Trigonometria",
                "geometr" to "Geometria",
                "estadíst" to "Estadística",
                "probabilit" to "Probabilitat",
                "derivad" to "Derivades i funcions",
                "funci" to "Funcions"
            )
        ),
        Triple(
            "fyq",
            listOf("física", "fisica", "química", "quimica", "newton", "força", "energia", "cinemàt", "velocitat", "acceleraci", "àtom", "atom", "molècul", "enllaç", "taula periòd", "reacci", "òptic", "circuit", "llei d'ohm", "gravetat", "estequiometr"),
            listOf(
                "newton" to "Lleis de Newton",
                "força" to "Dinàmica i forces",
                "velocitat" to "Cinemàtica",
                "energia" to "Energia i treball",
                "àtom" to "Estructura atòmica",
                "reacci" to "Reaccions químiques",
                "ohm" to "Electricitat"
            )
        ),
        Triple(
            "bio",
            listOf("biolog", "cèl·lul", "celul", "adn", "arn", "genèt", "genet", "ecosistem", "mitosi", "meiosi", "fotosínt", "sistema nerviós", "circulatori", "evoluci", "bacteri", "proteïn", "cromosom"),
            listOf(
                "cèl·lul" to "La cèl·lula",
                "adn" to "Genètica i ADN",
                "genèt" to "Genètica i ADN",
                "ecosistem" to "Ecosistemes",
                "mitosi" to "Divisió cel·lular",
                "evoluci" to "Evolució"
            )
        ),
        Triple(
            "soc",
            listOf("història", "historia", "geograf", "revoluci", "guerra", "romà", "imperi", "edat mitjana", "renaixement", "il·lustraci", "industrial", "segle xix", "segle xx", "democràc", "constituci", "clima", "poblaci", "europa", "catalunya", "espanya"),
            listOf(
                "revoluci" to "Revolucions modernes",
                "guerra" to "Conflictes del segle XX",
                "romà" to "Món antic",
                "mitjana" to "Edat Mitjana",
                "clima" to "Geografia i clima",
                "poblaci" to "Demografia"
            )
        ),
        Triple(
            "cat",
            listOf("català", "catala", "ortograf", "sintaxi", "morfolog", "literatura", "verdaguer", "rodoreda", "pla", "espriu", "llull", "accentuaci", "dièresi", "pronoms febles", "subjecte", "predicat"),
            listOf(
                "ortograf" to "Ortografia",
                "sintaxi" to "Sintaxi",
                "literatura" to "Literatura catalana",
                "pronoms" to "Pronoms febles",
                "accentuaci" to "Accentuació"
            )
        ),
        Triple(
            "esp",
            listOf("castell", "lengua", "español", "espanol", "oración", "oracion", "cervantes", "quijote", "lorca", "tilde", "gramática", "gramatica", "metáfora", "novela", "poesía"),
            listOf(
                "oración" to "Sintaxis",
                "cervantes" to "Literatura",
                "quijote" to "Literatura",
                "tilde" to "Ortografía"
            )
        ),
        Triple(
            "eng",
            listOf("english", "anglés", "anglès", "grammar", "vocabulary", "essay", "reading", "past simple", "present perfect", "modal verb", "phrasal", "listening", "conditional", "passive voice"),
            listOf(
                "past" to "Verb Tenses",
                "perfect" to "Verb Tenses",
                "modal" to "Modal Verbs",
                "essay" to "Writing",
                "vocabulary" to "Vocabulary"
            )
        ),
        Triple(
            "tec",
            listOf("tecnolog", "informàt", "programaci", "python", "javascript", "kotlin", "html", "algoritm", "arduino", "robòt", "disseny 3d", "electròn", "transistor", "xarxa", "internet"),
            listOf(
                "python" to "Programació",
                "arduino" to "Robòtica i Arduino",
                "algoritm" to "Algorismes",
                "electròn" to "Electrònica",
                "3d" to "Disseny 3D"
            )
        )
    )

    var bestSubject: String? = null
    var bestScore = 0
    var bestTopic: String? = null

    for ((subjId, keywords, topicMap) in rules) {
        val score = keywords.count { haystack.contains(it) }
        if (score > bestScore) {
            bestScore = score
            bestSubject = subjId
            bestTopic = topicMap.firstOrNull { (k, _) -> haystack.contains(k) }?.second
        }
    }

    if (bestSubject != null && bestScore > 0) {
        val cleanNameTopic = fileName.substringBeforeLast('.')
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .take(36)
        val resolvedTopic = bestTopic ?: cleanNameTopic.ifBlank { fallbackTopic.ifBlank { "General" } }
        return AutoCategoryResult(
            subjectId = bestSubject,
            topicName = resolvedTopic,
            wasAutoDetected = true
        )
    }

    return AutoCategoryResult(
        subjectId = fallbackSubjectId.ifBlank { "math" },
        topicName = fallbackTopic.ifBlank { "General" },
        wasAutoDetected = false
    )
}
