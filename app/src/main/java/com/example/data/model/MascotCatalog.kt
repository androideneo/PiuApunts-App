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
    val speechPrefix: String,
    val aiPromptQuirk: String,
    val costPoints: Int,
    @DrawableRes val drawableRes: Int,
    val usesAnimatedGifForChick: Boolean = false
)

object MascotCatalog {
    /** Empty string means no mascot is equipped (default WhatsApp-style person avatar). */
    const val DEFAULT_MASCOT_ID = ""
    const val DEFAULT_BLEND_ARGB = 0xFFFFFFFFL
    const val STREAK_SHIELD_COST = 200
    const val COLOR_UNLOCK_COST = 100
    const val NOTE_UPLOAD_REWARD = 10
    const val DAILY_STUDY_STREAK_REWARD = 25
    const val WEB_BASE_URL = "https://ais-pre-uqtudrbjnzbgmsjwhkljfe-542897736078.europe-west2.run.app"

    /** Ordered strictly by shop progression and price, with ZERO rarities. */
    val mascots: List<MascotSpec> = listOf(
        MascotSpec(
            id = "piusavi",
            name = "PiuSavi",
            personality = "El pollet de l'institut, amb molta energia per portar la ratxa al dia.",
            specialty = "Company d'estudi",
            speechPrefix = "Piu!",
            aiPromptQuirk = "Comença la resposta amb l'expressió curta «Piu!» de forma natural i després respon clar i directe per a adolescents.",
            costPoints = 100,
            drawableRes = R.drawable.mascot_chick_static,
            usesAnimatedGifForChick = true
        ),
        MascotSpec(
            id = "borradog",
            name = "Borradog",
            personality = "Un gos quadrat que és una goma d'esborrar, sempre llest per corregir errades.",
            specialty = "Repàs i correcció",
            speechPrefix = "Esborrat i clar!",
            aiPromptQuirk = "Comença la resposta amb l'expressió curta «Esborrat i clar!» i ves directe al gra.",
            costPoints = 500,
            drawableRes = R.drawable.mascot_borradog
        ),
        MascotSpec(
            id = "waka_paint",
            name = "Waka Paint",
            personality = "El lloro ple de colors que converteix qualsevol tema en esquemes visuals.",
            specialty = "Esquemes i mapes",
            speechPrefix = "Waka!",
            aiPromptQuirk = "Comença la resposta amb l'expressió curta «Waka!» i explica de manera visual i clara.",
            costPoints = 750,
            drawableRes = R.drawable.mascot_waka_paint
        ),
        MascotSpec(
            id = "pluma_grafica",
            name = "PlumaGrafica",
            personality = "La ocell groga amb punta de boli a la cua, experta en resums nets.",
            specialty = "Resums i apunts",
            speechPrefix = "Apunta això:",
            aiPromptQuirk = "Comença la resposta amb «Apunta això:» i organitza els punts de forma neta.",
            costPoints = 1000,
            drawableRes = R.drawable.mascot_pluma_grafica
        ),
        MascotSpec(
            id = "gatia",
            name = "GATIA",
            personality = "La gata robot retro per dominar mates, ciències i tecnologia.",
            specialty = "Mates i ciències",
            speechPrefix = "Sistema llest:",
            aiPromptQuirk = "Comença la resposta amb «Sistema llest:» amb un toc precís però proper per a estudiants d'ESO.",
            costPoints = 5000,
            drawableRes = R.drawable.mascot_gatia
        )
    )

    fun normalizeId(id: String?): String {
        val clean = id?.trim()?.lowercase(Locale.ROOT).orEmpty()
        return when (clean) {
            "pollibro" -> "piusavi"
            else -> clean
        }
    }

    fun byIdOrNull(id: String?): MascotSpec? {
        val norm = normalizeId(id)
        if (norm.isBlank()) return null
        return mascots.firstOrNull { it.id == norm }
    }

    fun byId(id: String?): MascotSpec =
        byIdOrNull(id) ?: mascots.first()

    fun parseUnlockedIds(csv: String): Set<String> =
        csv.split(",")
            .map { normalizeId(it) }
            .filter { id -> mascots.any { it.id == id } }
            .toSet()

    fun parsePurchasedColors(csv: String): List<String> {
        val normalized = csv.split(",")
            .map { normalizeHex(it) }
            .filter { it.isNotBlank() }
            .distinct()
        return if (normalized.isEmpty()) listOf("#FFFFFF") else listOf("#FFFFFF") + normalized.filter { it != "#FFFFFF" }
    }

    fun normalizeHex(hex: String?): String {
        if (hex.isNullOrBlank()) return "#FFFFFF"
        val clean = hex.trim().removePrefix("#").uppercase(Locale.ROOT)
        if (clean.length != 6 || !clean.all { it in '0'..'9' || it in 'A'..'F' }) return "#FFFFFF"
        return "#$clean"
    }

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

    /** Strict quiz score rule: 100% = +40, >=50% = +20, <50% = -20. */
    fun quizPointsDelta(correct: Int, total: Int): Int {
        if (total <= 0) return 0
        if (correct == total) return 40
        return if (correct * 2 >= total) 20 else -20
    }

    /** Multiplayer duel rule: winner gets playersCount * 10 (2->+20, 3->+30), losers lose 10. */
    fun duelWinReward(participantCount: Int): Int = participantCount.coerceAtLeast(2) * 10
    const val DUEL_LOSS_PENALTY = 10

    fun buildChallengeDeepLink(challengeId: String): String =
        "piuapunts://challenge/${challengeId.trim()}"

    fun buildChallengeWebLink(challengeId: String): String =
        "$WEB_BASE_URL/?challenge=${challengeId.trim()}"

    fun buildChallengeShareMessage(challengeId: String, topicTitle: String, creatorName: String): String {
        val deep = buildChallengeDeepLink(challengeId)
        val web = buildChallengeWebLink(challengeId)
        return "$creatorName t'ha desafiat a PiuApunts ($topicTitle).\n\n" +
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
        Triple("math", listOf("equaci", "àlgebra", "algebra", "geometr", "derivad", "integral", "funci", "trigonometr", "estadíst", "probabilit", "polinom", "matriu", "matemàt", "matemat", "pitàgor", "teorema", "vector", "càlcul"),
            listOf("equaci" to "Equacions i àlgebra", "polinom" to "Polinomis", "trigonometr" to "Trigonometria", "geometr" to "Geometria", "estadíst" to "Estadística", "probabilit" to "Probabilitat", "funci" to "Funcions")),
        Triple("fyq", listOf("física", "fisica", "química", "quimica", "newton", "força", "energia", "cinemàt", "velocitat", "acceleraci", "àtom", "molècul", "enllaç", "reacci", "llei d'ohm", "estequiometr"),
            listOf("newton" to "Lleis de Newton", "força" to "Dinàmica i forces", "velocitat" to "Cinemàtica", "energia" to "Energia i treball", "reacci" to "Reaccions químiques")),
        Triple("bio", listOf("biolog", "cèl·lul", "adn", "arn", "genèt", "ecosistem", "mitosi", "meiosi", "fotosínt", "evoluci", "cromosom"),
            listOf("cèl·lul" to "La cèl·lula", "adn" to "Genètica i ADN", "genèt" to "Genètica i ADN", "ecosistem" to "Ecosistemes", "mitosi" to "Divisió cel·lular")),
        Triple("soc", listOf("història", "historia", "geograf", "revoluci", "guerra", "romà", "imperi", "edat mitjana", "renaixement", "industrial", "segle xix", "segle xx", "democràc", "constituci"),
            listOf("revoluci" to "Revolucions modernes", "guerra" to "Conflictes del segle XX", "romà" to "Món antic", "mitjana" to "Edat Mitjana", "clima" to "Geografia")),
        Triple("cat", listOf("català", "catala", "ortograf", "sintaxi", "morfolog", "literatura", "verdaguer", "rodoreda", "accentuaci", "pronoms febles"),
            listOf("ortograf" to "Ortografia", "sintaxi" to "Sintaxi", "literatura" to "Literatura catalana", "pronoms" to "Pronoms febles")),
        Triple("esp", listOf("castell", "lengua", "español", "oración", "cervantes", "quijote", "lorca", "tilde", "gramática", "novela"),
            listOf("oración" to "Sintaxis", "cervantes" to "Literatura", "tilde" to "Ortografía")),
        Triple("eng", listOf("english", "anglés", "anglès", "grammar", "vocabulary", "essay", "past simple", "present perfect", "modal verb", "conditional", "passive voice"),
            listOf("past" to "Verb Tenses", "modal" to "Modal Verbs", "essay" to "Writing", "vocabulary" to "Vocabulary")),
        Triple("tec", listOf("tecnolog", "electròn", "arduino", "robòt", "disseny 3d", "transistor"),
            listOf("arduino" to "Robòtica i Arduino", "electròn" to "Electrònica", "3d" to "Disseny 3D")),
        Triple("dig", listOf("python", "kotlin", "javascript", "html", "algoritm", "ciberseguretat", "phishing", "digitalització"),
            listOf("python" to "Programació", "phishing" to "Ciberseguretat")),
        Triple("fra", listOf("français", "francès", "frances", "avoir", "être", "passé composé"),
            listOf("passé" to "Passé Composé")),
        Triple("ale", listOf("deutsch", "alemany", "alemán", "nominativ", "akkusativ"),
            listOf("akkusativ" to "Artikel & Verben")),
        Triple("ita", listOf("italiano", "italià", "essere", "avere", "presente indicativo"),
            listOf("essere" to "Presente indicativo")),
        Triple("eco", listOf("economia", "inflació", "pressupost", "canvas", "emprenedoria"),
            listOf("inflació" to "Finances personals", "canvas" to "Empresa i model Canvas"))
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
