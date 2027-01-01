package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuInfo
import com.example.ui.theme.PiuTurquoise
import com.example.ui.theme.PiuYellow
import com.example.ui.theme.SubjectBiology
import com.example.ui.theme.SubjectCatalan
import com.example.ui.theme.SubjectEnglish
import com.example.ui.theme.SubjectMath
import com.example.ui.theme.SubjectPhysics
import com.example.ui.theme.SubjectSocial
import com.example.ui.theme.SubjectTech
import com.example.ui.theme.SubjectSpanish
import java.security.MessageDigest
import java.util.Locale

/**
 * Authorized @savi.cat prototype accounts and peer presets.
 * Passwords are verified via SHA-256 digest (never stored in plaintext).
 */
object AllowedAccounts {
    const val REINALDO_EMAIL = "reinaldo_puente_e23@savi.cat"
    const val ALITSON_EMAIL = "alitson_ponce_e23@savi.cat"
    const val ERIC_EMAIL = "eric_cid_e23@savi.cat"
    const val MARIANDREA_EMAIL = "mariandrea_marquez_e24@savi.cat"

    val AUTHORIZED_EMAILS = setOf(
        REINALDO_EMAIL,
        ALITSON_EMAIL,
        ERIC_EMAIL,
        MARIANDREA_EMAIL
    )

    data class SaviPeerPreset(
        val email: String,
        val firstName: String,
        val lastName: String,
        val displayName: String,
        val level: String = "4t d'ESO",
        val school: String = "Institut Salvador Vilaseca (Reus)"
    )

    val DEFAULT_CORE_PEERS: List<SaviPeerPreset> = listOf(
        SaviPeerPreset(REINALDO_EMAIL, "Reinaldo", "Puente Quintana", "Reinaldo Puente"),
        SaviPeerPreset(ERIC_EMAIL, "Eric", "Cid", "Eric Cid"),
        SaviPeerPreset(ALITSON_EMAIL, "Alitson", "Ponce", "Alitson Ponce"),
        SaviPeerPreset(MARIANDREA_EMAIL, "Maria Andrea", "Márquez", "Maria Andrea Márquez")
    )

    private const val SCHOOL_PASS_SHA256 =
        "f94f570e98bc45743e04ee3cb682e260f50ce209e47a84b4591f935f75260d74"

    fun isAuthorized(email: String): Boolean =
        email.trim().lowercase(Locale.ROOT) in AUTHORIZED_EMAILS

    fun matchesSchoolPassword(password: String): Boolean {
        if (password.isBlank()) return false
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return digest == SCHOOL_PASS_SHA256
    }

    fun presetFor(email: String): SaviPeerPreset? {
        val norm = email.trim().lowercase(Locale.ROOT)
        return DEFAULT_CORE_PEERS.firstOrNull { it.email == norm }
    }

    /** Eric, Reinaldo i Alitson excluding the signed-in student themselves. */
    fun defaultPeersExcluding(myEmail: String): List<SaviPeerPreset> {
        val norm = myEmail.trim().lowercase(Locale.ROOT)
        return DEFAULT_CORE_PEERS.take(3).filter { it.email != norm }
    }
}

data class TopicInfo(
    val id: String,
    val title: String,
    val description: String,
    val progressPercent: Int
)

data class SummarySection(
    val heading: String,
    val body: String,
    val highlight: String? = null
)

data class StudySummary(
    val title: String,
    val introduction: String,
    val sections: List<SummarySection>,
    val keyTakeaways: List<String>,
    val isSampleContent: Boolean = true
)

data class QuizQuestion(
    val id: String,
    val concept: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class FlashcardItem(
    val id: String,
    val front: String,
    val back: String
)

data class OutlineItem(
    val id: String,
    val level: Int,
    val title: String,
    val detail: String = ""
)

data class ConceptMapNode(
    val id: String,
    val label: String,
    val xFraction: Float,
    val yFraction: Float
)

data class ConceptMapEdge(
    val id: String,
    val fromId: String,
    val toId: String,
    val label: String = ""
)

data class ConceptMapData(
    val nodes: List<ConceptMapNode>,
    val edges: List<ConceptMapEdge>
)

data class OpenChallengePrompt(
    val subjectId: String,
    val topic: String,
    val prompt: String,
    val rubricHint: String
)

data class OpenChallengeEvaluation(
    val gradeOutOf10: Int,
    val pointsDelta: Int,
    val feedback: String
)

data class SubjectCatalogItem(
    val id: String,
    val name: String,
    val shortName: String,
    val teacherRole: String,
    val teacherName: String,
    val officeHourStart: Int,
    val officeHourEnd: Int,
    val color: Color,
    val description: String,
    val topics: List<TopicInfo>,
    val summary: StudySummary,
    val quizQuestions: List<QuizQuestion>,
    val isOptative: Boolean = false
) {
    fun officeHoursLabel(): String =
        String.format(Locale.US, "%02d:00 – %02d:00", officeHourStart, officeHourEnd)

    fun isAvailableAtHour(hourOfDay: Int): Boolean =
        hourOfDay in officeHourStart until officeHourEnd
}

object EducationCatalog {
    val stages = listOf("ESO", "Batxillerat", "Cicles Formatius")

    val levels = listOf(
        "1r d'ESO",
        "2n d'ESO",
        "3r d'ESO",
        "4t d'ESO",
        "1r de Batxillerat",
        "2n de Batxillerat",
        "Cicle Formatiu de Grau Mitjà",
        "Cicle Formatiu de Grau Superior"
    )

    val schoolTypes = listOf("Públic", "Concertat", "Privat")

    val schools = listOf(
        "Institut Salvador Vilaseca (Reus)",
        "Institut Baix Camp (Reus)",
        "Institut Domènech i Montaner (Reus)",
        "Institut Roseta Mauri (Reus)",
        "Institut Gabriel Ferrater i Soler (Reus)",
        "Institut Gaudí (Reus)",
        "Institut Josep Tapiró (Reus)",
        "Institut Pi del Burgar (Reus)",
        "Institut Ramon Berenguer IV (Cambrils)",
        "Institut Mar de la Frau (Cambrils)",
        "Institut Antoni Ballester (Mont-roig del Camp)",
        "Institut Joan Puig i Ferreter (La Selva del Camp)",
        "Institut Riudoms (Riudoms)",
        "Institut Berenguer d'Entença (L'Hospitalet de l'Infant)",
        "Institut Martí i Franquès (Tarragona)",
        "Institut Pons d'Icart (Tarragona)",
        "Institut Vidal i Barraquer (Tarragona)"
    )

    val allSubjectNames = listOf(
        "Matemàtiques",
        "Llengua catalana",
        "Llengua castellana",
        "Anglès",
        "Geografia i Història",
        "Biologia i geologia",
        "Tecnologia i Digitalització",
        "Física i química",
        "Educació física",
        "Educació Plàstica, Visual i Audiovisual",
        "Música",
        "Valors Cívics i Ètics",
        "Francès (2a Llengua)",
        "Alemany (2a Llengua)",
        "Italià (2a Llengua)",
        "Cultura Clàssica",
        "Economia i Emprenedoria",
        "Digitalització i Programació",
        "Projecte d'Investigació / Botànica"
    )

    val autonomousCommunities = listOf("Catalunya")
    val provinces = listOf("Tarragona", "Barcelona", "Girona", "Lleida")

    val comarquesByProvince: Map<String, List<String>> = mapOf(
        "Tarragona" to listOf("Baix Camp", "Tarragonès", "Alt Camp", "Baix Penedès", "Priorat", "Conca de Barberà", "Ribera d'Ebre", "Baix Ebre", "Montsià", "Terra Alta"),
        "Barcelona" to listOf("Barcelonès", "Vallès Occidental", "Vallès Oriental", "Baix Llobregat", "Maresme", "Bages", "Osona"),
        "Girona" to listOf("Gironès", "Alt Empordà", "Baix Empordà", "La Selva", "Garrotxa"),
        "Lleida" to listOf("Segrià", "Urgell", "Noguera", "Pla d'Urgell", "Alt Urgell")
    )

    val municipalitiesByComarca: Map<String, List<String>> = mapOf(
        "Baix Camp" to listOf("Reus", "Cambrils", "Mont-roig del Camp", "Riudoms", "La Selva del Camp", "Vandellòs i l'Hospitalet de l'Infant", "Riudecanyes", "Botarell", "Almoster", "Castellvell del Camp", "Les Borges del Camp", "Montbrió del Camp"),
        "Tarragonès" to listOf("Tarragona", "Salou", "Vila-seca", "Torredembarra", "Altafulla", "Constantí", "El Morell"),
        "Alt Camp" to listOf("Valls", "Alcover", "El Pla de Santa Maria", "La Riba", "Puigpelat"),
        "Baix Penedès" to listOf("El Vendrell", "Calafell", "Cunit", "L'Arboç", "Llorenç del Penedès"),
        "Priorat" to listOf("Falset", "Cornudella de Montsant", "Gratallops", "Porrera", "El Molar"),
        "Conca de Barberà" to listOf("Montblanc", "L'Espluga de Francolí", "Santa Coloma de Queralt"),
        "Ribera d'Ebre" to listOf("Móra d'Ebre", "Móra la Nova", "Flix", "Ascó", "Riba-roja d'Ebre"),
        "Baix Ebre" to listOf("Tortosa", "Deltebre", "L'Ametlla de Mar", "Roquetes", "L'Aldea"),
        "Montsià" to listOf("Amposta", "La Ràpita", "Alcanar", "Ulldecona"),
        "Terra Alta" to listOf("Gandesa", "Batea", "Corbera d'Ebre", "Horta de Sant Joan")
    )

    fun municipalitiesFor(comarca: String): List<String> =
        municipalitiesByComarca[comarca] ?: listOf("Capital comarcal", "Altre municipi")

    private fun simpleSummary(title: String, intro: String, point: String) = StudySummary(
        title = title,
        introduction = intro,
        sections = listOf(
            SummarySection(heading = "Idees clau del tema", body = point)
        ),
        keyTakeaways = listOf(point),
        isSampleContent = true
    )

    private fun singleQuiz(idPrefix: String, concept: String, q: String, opts: List<String>, correct: Int, expl: String) =
        listOf(QuizQuestion("${idPrefix}1", concept, q, opts, correct, expl))

    val subjects: List<SubjectCatalogItem> = listOf(
        SubjectCatalogItem(
            id = "math",
            name = "Matemàtiques",
            shortName = "Mates",
            teacherRole = "Prof. de Matemàtiques",
            teacherName = "Prof. Marc Vidal",
            officeHourStart = 16,
            officeHourEnd = 17,
            color = SubjectMath,
            description = "Àlgebra, funcions, geometria analítica i estadística d'ESO.",
            topics = listOf(
                TopicInfo("math_t1", "Polinomis i factorització", "Operacions, identitats notables i regla de Ruffini.", 0),
                TopicInfo("math_t2", "Equacions i sistemes", "Equacions de segon grau, biquadrades i sistemes lineals.", 0),
                TopicInfo("math_t3", "Proporcionalitat i percentatges", "Interès compost, variacions percentuals i escales.", 0),
                TopicInfo("math_t4", "Funcions elementals", "Rectes, paràboles, domini i interpretació gràfica.", 0),
                TopicInfo("math_t5", "Geometria i trigonometria", "Teorema de Tales, raons trigonomètriques i semblança.", 0)
            ),
            summary = StudySummary(
                title = "Resum: Els polinomis i les operacions bàsiques",
                introduction = "Un polinomi és una expressió algebraica formada per monomis no semblants.",
                sections = listOf(
                    SummarySection("1. Elements d'un polinomi", "Cada monomi té coeficient i part literal. El grau és l'exponent més gran de x.", "P(x) = 3x³ − 2x + 5 → grau 3"),
                    SummarySection("2. Identitats notables", "(a + b)² = a² + 2ab + b² · (a − b)² = a² − 2ab + b² · (a + b)(a − b) = a² − b²")
                ),
                keyTakeaways = listOf("Agrupa termes semblants abans de simplificar.", "Comprova les arrels substituint a P(x).")
            ),
            quizQuestions = listOf(
                QuizQuestion("m1", "Suma de polinomis", "Quant fa (3x² + 2x) + (5x² − x)?", listOf("8x² + x", "8x² + 3x", "2x² + x", "15x² − 2x"), 0, "3x² + 5x² = 8x² i 2x − x = x."),
                QuizQuestion("m2", "Grau", "Quin és el grau de P(x) = 4x³ − 7x⁵ + 2?", listOf("3", "5", "8", "2"), 1, "L'exponent més alt és 5."),
                QuizQuestion("m3", "Identitats notables", "Desenvolupa (x + 3)²:", listOf("x² + 9", "x² + 3x + 9", "x² + 6x + 9", "2x + 6"), 2, "(a+b)² = a² + 2ab + b² → x² + 6x + 9."),
                QuizQuestion("m4", "Valor numèric", "Si P(x) = 2x² − 3x + 1, quant val P(2)?", listOf("1", "3", "5", "7"), 1, "2(4) − 3(2) + 1 = 3."),
                QuizQuestion("m5", "Factorització", "Factoritza x² − 16:", listOf("(x − 4)²", "(x + 4)(x − 4)", "(x − 8)(x + 2)", "x(x − 16)"), 1, "Diferència de quadrats: (x+4)(x−4).")
            )
        ),
        SubjectCatalogItem(
            id = "cat",
            name = "Llengua catalana",
            shortName = "Català",
            teacherRole = "Prof. de Llengua catalana",
            teacherName = "Prof. Laia Ferré",
            officeHourStart = 17,
            officeHourEnd = 18,
            color = SubjectCatalan,
            description = "Comprensió lectora, sintaxi, pronoms febles i literatura.",
            topics = listOf(
                TopicInfo("cat_t1", "Oració composta", "Coordinades, juxtaposades i subordinades bàsiques.", 0),
                TopicInfo("cat_t2", "Pronoms febles", "Combinacions i posició dels pronoms en català.", 0),
                TopicInfo("cat_t3", "Literatura contemporània", "Modernisme, Noucentisme i narrativa actual.", 0),
                TopicInfo("cat_t4", "Textos argumentatius", "Estructura, tesis i connectors textuals.", 0)
            ),
            summary = StudySummary(
                title = "Resum: Pronoms febles i argumentació",
                introduction = "Els pronoms febles substitueixen complements del verb per evitar repeticions.",
                sections = listOf(
                    SummarySection("1. Funcions clau", "CD determinat: el, la, els, les. CD indeterminat: en. CI: li/els. Atribut: ho.")
                ),
                keyTakeaways = listOf("Amb quantificador usa 'en'.", "Per a atributs usa 'ho'.")
            ),
            quizQuestions = listOf(
                QuizQuestion("c1", "Pronom directe", "«Compro *la fruita* al mercat»:", listOf("La compro al mercat.", "Li compro al mercat.", "Ho compro al mercat.", "Hi compro al mercat."), 0, "CD femení singular determinat → la."),
                QuizQuestion("c2", "Pronom en", "«Tinc tres llibres»:", listOf("Els tinc tres.", "En tinc tres.", "Ho tinc tres.", "Hi tinc tres."), 1, "Amb numeral el nom passa a 'en'."),
                QuizQuestion("c3", "Pronom hi", "«Anem a Reus» → «... anem»:", listOf("En", "Ho", "Hi", "Li"), 2, "CC de lloc sense procedència → hi."),
                QuizQuestion("c4", "Connectors", "Quin expressa oposició?", listOf("Per tant", "A més", "Tanmateix", "En resum"), 2, "Tanmateix expressa contrast."),
                QuizQuestion("c5", "Argumentació", "Element bàsic d'un text argumentatiu:", listOf("Acudit", "Una tesi i raons", "Rima", "Llista"), 1, "Cal defensar una tesi amb arguments.")
            )
        ),
        SubjectCatalogItem(
            id = "esp",
            name = "Llengua castellana",
            shortName = "Castellà",
            teacherRole = "Prof. de Llengua castellana",
            teacherName = "Prof. Sergio Navas",
            officeHourStart = 15,
            officeHourEnd = 16,
            color = SubjectSpanish,
            description = "Sintaxis, comentario de texto y literatura.",
            topics = listOf(
                TopicInfo("esp_t1", "Oraciones subordinadas", "Sustantivas, de relativo y adverbiales.", 0),
                TopicInfo("esp_t2", "Realismo y Generación del 98", "Autores, temas y contexto histórico.", 0),
                TopicInfo("esp_t3", "Comentario de texto", "Coherencia, cohesión y adecuación.", 0)
            ),
            summary = simpleSummary("Subordinadas y propiedades", "Clasificación rápida de subordinadas.", "Si se sustituye por 'eso', es sustantiva."),
            quizQuestions = listOf(
                QuizQuestion("s1", "Sustantivas", "¿Cómo probar una subordinada sustantiva?", listOf("Sustituyendo por 'eso'", "Buscando rima", "Quitando el verbo", "En plural"), 0, "Admite sustitución por 'eso'."),
                QuizQuestion("s2", "Propiedades", "Orden lógico de ideas:", listOf("Ortografía", "Coherencia", "Caligrafía", "Entonación"), 1, "La coherencia da unidad de sentido."),
                QuizQuestion("s3", "Literatura", "Movimiento realista del XIX:", listOf("Romanticismo", "Realismo", "Barroco", "Vanguardias"), 1, "El Realismo retrata la sociedad objetivamente."),
                QuizQuestion("s4", "Relativo", "En «El libro que leí», «El libro» es el:", listOf("Verbo", "Antecedente", "Nexo", "Adverbio"), 1, "Sustantivo al que remite 'que'."),
                QuizQuestion("s5", "Acentuación", "Las palabras esdrújulas:", listOf("Siempre llevan tilde", "Nunca", "Solo en vocal", "Solo en -n"), 0, "Se acentúan siempre.")
            )
        ),
        SubjectCatalogItem(
            id = "eng",
            name = "Anglès",
            shortName = "Anglès",
            teacherRole = "Prof. d'Anglès",
            teacherName = "Prof. Claire Bennett",
            officeHourStart = 18,
            officeHourEnd = 19,
            color = SubjectEnglish,
            description = "Gramàtica B1, condicionals, modal verbs i expressió escrita.",
            topics = listOf(
                TopicInfo("eng_t1", "Conditionals (0, 1st & 2nd)", "Situacions reals i hipotètiques.", 0),
                TopicInfo("eng_t2", "Passive Voice", "Transformació d'activa a passiva.", 0),
                TopicInfo("eng_t3", "Modal Verbs", "Obligació, consell i probabilitat.", 0)
            ),
            summary = simpleSummary("Conditionals & Passive", "If + present -> will. If + past -> would.", "Passive = to be + past participle."),
            quizQuestions = listOf(
                QuizQuestion("e1", "First Conditional", "If it rains tomorrow, we ___ at home.", listOf("stay", "will stay", "stayed", "would stay"), 1, "will + infinitive."),
                QuizQuestion("e2", "Second Conditional", "If I ___ more time, I would learn.", listOf("have", "had", "will have", "has"), 1, "Past simple after If."),
                QuizQuestion("e3", "Passive", "Students use the app:", listOf("The app is used.", "The app used.", "Was use.", "Uses."), 0, "is/are + past participle."),
                QuizQuestion("e4", "Modals", "Advice modal:", listOf("should", "mustn't", "couldn't", "might not"), 0, "should gives advice."),
                QuizQuestion("e5", "Present Perfect", "Common marker:", listOf("yesterday", "last week", "already", "in 2019"), 2, "already/just/yet.")
            )
        ),
        SubjectCatalogItem(
            id = "soc",
            name = "Geografia i Història",
            shortName = "Socials",
            teacherRole = "Prof. de Geografia i Història",
            teacherName = "Prof. Jordi Casals",
            officeHourStart = 19,
            officeHourEnd = 20,
            color = SubjectSocial,
            description = "Història contemporània, guerres mundials, geografia i món actual.",
            topics = listOf(
                TopicInfo("soc_t1", "Revolució Industrial", "Canvis econòmics i socials del segle XIX.", 0),
                TopicInfo("soc_t2", "Primera Guerra Mundial", "Causes, aliances i Tractat de Versalles.", 0),
                TopicInfo("soc_t3", "Segona República i Guerra Civil", "Context històric d'Espanya i Catalunya.", 0)
            ),
            summary = simpleSummary("Primera Guerra Mundial", "1914–1918: aliances i trinxeres.", "Detonant: Sarajevo (1914). Final: Versalles (1919)."),
            quizQuestions = listOf(
                QuizQuestion("so1", "1914", "Detonant de la IGM:", listOf("Crac del 29", "Atemptat de Sarajevo", "Mur de Berlín", "Revolució Francesa"), 1, "Sarajevo, juny 1914."),
                QuizQuestion("so2", "Aliances", "Triple Entesa:", listOf("Alemanya i Àustria", "Regne Unit, França i Rússia", "Espanya i Portugal", "EUA i Japó"), 1, "França, Regne Unit i Rússia."),
                QuizQuestion("so3", "1917", "Què passa el 1917?", listOf("Versalles", "Entren els EUA", "Polònia", "Vapor"), 1, "EUA entra al conflicte."),
                QuizQuestion("so4", "Versalles", "Tractat de 1919:", listOf("Tordesillas", "Versalles", "Roma", "Maastricht"), 1, "Tractat de Versalles."),
                QuizQuestion("so5", "Trinxeres", "Fase estàtica 1915–1917:", listOf("Llampec", "Trinxeres", "Freda", "Comercial"), 1, "Guerra de trinxeres.")
            )
        ),
        SubjectCatalogItem(
            id = "bio",
            name = "Biologia i geologia",
            shortName = "Biologia",
            teacherRole = "Prof. de Biologia i geologia",
            teacherName = "Prof. Marta Solé",
            officeHourStart = 17,
            officeHourEnd = 18,
            color = SubjectBiology,
            description = "La cèl·lula, genètica mendeliana, ADN i tectònica de plaques.",
            topics = listOf(
                TopicInfo("bio_t1", "Genètica i ADN", "Doble hèlix, gens i mutacions.", 0),
                TopicInfo("bio_t2", "Mitosi i meiosi", "Divisió cel·lular.", 0),
                TopicInfo("bio_t3", "Tectònica de plaques", "Límits divergents i convergents.", 0)
            ),
            summary = simpleSummary("ADN i mitosi", "A-T i C-G a la doble hèlix.", "Mitosi dona 2 cèl·lules; meiosi dona 4 gàmetes."),
            quizQuestions = listOf(
                QuizQuestion("b1", "ADN", "Amb quina s'aparella A?", listOf("C", "G", "T", "U"), 2, "Adenina amb Timina."),
                QuizQuestion("b2", "Mitosi", "Cèl·lules filles:", listOf("1", "2 idèntiques", "4 diferents", "8"), 1, "Dues idèntiques."),
                QuizQuestion("b3", "Genètica", "Tret observable:", listOf("Al·lel", "Fenotip", "Genotip", "Base"), 1, "Fenotip."),
                QuizQuestion("b4", "Meiosi", "Funció:", listOf("Ferides", "Gàmetes", "Fotosíntesi", "ATP"), 1, "Forma gàmetes."),
                QuizQuestion("b5", "Tectònica", "Límit de dorsals:", listOf("Divergent", "Convergent", "Transformant", "Subducció"), 0, "Separació de plaques.")
            )
        ),
        SubjectCatalogItem(
            id = "tec",
            name = "Tecnologia i Digitalització",
            shortName = "Tecno",
            teacherRole = "Prof. de Tecnologia",
            teacherName = "Prof. Pau Rius",
            officeHourStart = 16,
            officeHourEnd = 17,
            color = SubjectTech,
            description = "Electrònica, llei d'Ohm, programació i disseny sostenible.",
            topics = listOf(
                TopicInfo("tec_t1", "Electrònica bàsica", "Resistències, díodes i llei d'Ohm.", 0),
                TopicInfo("tec_t2", "Programació i control", "Sensors i actuadors.", 0),
                TopicInfo("tec_t3", "Disseny sostenible", "Cicle de vida i eficiència.", 0)
            ),
            summary = simpleSummary("Llei d'Ohm i components", "V = I · R.", "Els díodes deixen passar el corrent en un sol sentit."),
            quizQuestions = listOf(
                QuizQuestion("t1", "Ohm", "Si R=10 Ω i I=2 A, quant val V?", listOf("5 V", "12 V", "20 V", "0,2 V"), 2, "V = I·R = 20 V."),
                QuizQuestion("t2", "Díode", "Component unidireccional:", listOf("Resistència", "Díode", "Interruptor", "Pila"), 1, "El díode."),
                QuizQuestion("t3", "Unitats", "Unitat de resistència:", listOf("Watts", "Volts", "Ohms", "Amperes"), 2, "Ohms (Ω)."),
                QuizQuestion("t4", "Sensors", "Detecta llum:", listOf("LDR", "Motor", "Brunzidor", "Relé"), 0, "LDR."),
                QuizQuestion("t5", "Actuadors", "Executa acció física:", listOf("Actuador", "Sensor", "Variable", "Bit"), 0, "Actuador.")
            )
        ),
        SubjectCatalogItem(
            id = "fyq",
            name = "Física i química",
            shortName = "FiQ",
            teacherRole = "Prof. de Física i química",
            teacherName = "Prof. Oriol Roca",
            officeHourStart = 18,
            officeHourEnd = 19,
            color = SubjectPhysics,
            description = "Cinemàtica, forces, lleis de Newton i reaccions químiques.",
            topics = listOf(
                TopicInfo("fyq_t1", "Moviment MRU i MRUA", "Velocitat i acceleració.", 0),
                TopicInfo("fyq_t2", "Lleis de Newton", "F = m · a i acció-reacció.", 0),
                TopicInfo("fyq_t3", "Reaccions químiques", "Estequiometria i massa.", 0)
            ),
            summary = simpleSummary("Forces i Lleis de Newton", "1a Inèrcia, 2a F=m·a, 3a Acció-reacció.", "Treballa sempre en unitats SI."),
            quizQuestions = listOf(
                QuizQuestion("f1", "Newton", "Força per accelerar 4 kg a 3 m/s²:", listOf("1,3 N", "7 N", "12 N", "0,75 N"), 2, "4 · 3 = 12 N."),
                QuizQuestion("f2", "MRU", "Acceleració al MRU:", listOf("Positiva", "Zero", "Creixent", "Negativa"), 1, "Velocitat constant → a = 0."),
                QuizQuestion("f3", "Unitats", "Unitat SI d'energia:", listOf("Newton", "Joule", "Pascal", "Watt"), 1, "Joules (J)."),
                QuizQuestion("f4", "Lavoisier", "En una reacció química:", listOf("La massa es conserva", "Es perd massa", "Varia a zero", "Cap"), 0, "La massa total es conserva."),
                QuizQuestion("f5", "Enllaços", "Metall + no metall:", listOf("Iònic", "Metàl·lic", "Pont H", "Apolar"), 0, "Enllaç iònic.")
            )
        ),
        SubjectCatalogItem(
            id = "ef",
            name = "Educació física",
            shortName = "Ed. Física",
            teacherRole = "Prof. d'Educació física",
            teacherName = "Prof. Aina Grau",
            officeHourStart = 15,
            officeHourEnd = 16,
            color = PiuCoral,
            description = "Condició física, salut, escalfament i esports d'equip.",
            topics = listOf(
                TopicInfo("ef_t1", "Capacitats físiques bàsiques", "Resistència, força, velocitat i flexibilitat.", 0),
                TopicInfo("ef_t2", "Escalfament i prevenció", "Fases de l'escalfament i primers auxilis.", 0)
            ),
            summary = simpleSummary("Condició física i salut", "Les 4 capacitats: força, resistència, velocitat i flexibilitat.", "Escalfar sempre abans de fer exercici intens."),
            quizQuestions = singleQuiz("ef", "Capacitats", "Quina NO és una capacitat física bàsica?", listOf("Resistència", "Força", "Ortografia", "Flexibilitat"), 2, "Les 4 bàsiques són força, resistència, velocitat i flexibilitat.")
        ),
        SubjectCatalogItem(
            id = "mus",
            name = "Música",
            shortName = "Música",
            teacherRole = "Prof. de Música",
            teacherName = "Prof. Nil Torrents",
            officeHourStart = 17,
            officeHourEnd = 18,
            color = PiuYellow,
            description = "Llenguatge musical, història de la música i audició.",
            topics = listOf(
                TopicInfo("mus_t1", "Compàs i ritme", "Figures musicals, silencis i compassos.", 0),
                TopicInfo("mus_t2", "Estils i història", "Barroc, Classicisme, Romanticisme i música actual.", 0)
            ),
            summary = simpleSummary("Llenguatge i estils", "Qualitats del so: altura, durada, intensitat i timbre.", "El timbre permet distingir dos instruments fent la mateixa nota."),
            quizQuestions = singleQuiz("mus", "Qualitats del so", "Quina qualitat diferencia una flauta d'un violí?", listOf("Timbre", "Altura", "Durada", "Intensitat"), 0, "El timbre depèn de l'instrument o veu.")
        ),
        SubjectCatalogItem(
            id = "epv",
            name = "Educació Plàstica i Visual",
            shortName = "Plàstica",
            teacherRole = "Prof. de Plàstica i Visual",
            teacherName = "Prof. Berta Mas",
            officeHourStart = 16,
            officeHourEnd = 17,
            color = PiuTurquoise,
            description = "Composició, color, dibuix tècnic i llenguatge audiovisual.",
            topics = listOf(
                TopicInfo("epv_t1", "Teoria del color", "Colors primaris, secundaris i complementaris.", 0),
                TopicInfo("epv_t2", "Geometria i perspectiva", "Traçats bàsics i perspectiva cònica.", 0)
            ),
            summary = simpleSummary("Color i dibuix", "Síntesi additiva (RGB) vs subtractiva (CMYK).", "Els complementaris s'oposen al cercle cromàtic."),
            quizQuestions = singleQuiz("epv", "Color", "Quins són els colors primaris llum (RGB)?", listOf("Vermell, verd i blau", "Groc, verd i negre", "Rosa i blanc", "Cian, magenta i groc"), 0, "Red, Green, Blue (RGB).")
        ),
        SubjectCatalogItem(
            id = "val",
            name = "Valors Cívics i Ètics",
            shortName = "Valors",
            teacherRole = "Prof. de Valors Cívics i Ètics",
            teacherName = "Prof. Elena Bosch",
            officeHourStart = 16,
            officeHourEnd = 17,
            color = PiuInfo,
            description = "Ciutadania, drets humans, pensament crític i sostenibilitat.",
            topics = listOf(
                TopicInfo("val_t1", "Drets humans i democràcia", "Convivència, empatia i justícia social.", 0),
                TopicInfo("val_t2", "Ètica digital i entorn", "Privacitat, desinformació i sostenibilitat.", 0)
            ),
            summary = simpleSummary("Ètica i ciutadania", "Els drets humans són universals i inalienables.", "Contrastar fonts evita caure en desinformació."),
            quizQuestions = singleQuiz("val", "Drets Humans", "En quin any es va aprovar la Declaració Universal dels Drets Humans?", listOf("1948", "1914", "1992", "2001"), 0, "El 10 de desembre de 1948."),
            isOptative = true
        ),
        SubjectCatalogItem(
            id = "fra",
            name = "Francès (2a Llengua)",
            shortName = "Francès",
            teacherRole = "Prof. de Francès",
            teacherName = "Prof. Camille Laurent",
            officeHourStart = 18,
            officeHourEnd = 19,
            color = Color(0xFF5D6EC7),
            description = "Optativa de francès: gramàtica base, vocabulari i conversa.",
            topics = listOf(
                TopicInfo("fra_t1", "Présent et Passé Composé", "Verbs être, avoir i auxiliars.", 0),
                TopicInfo("fra_t2", "Vie quotidienne", "Presentacions, institut i temps lliure.", 0)
            ),
            summary = simpleSummary("Francès bàsic", "Passé composé = avoir/être + participe passé.", "Je suis, tu es, il est..."),
            quizQuestions = singleQuiz("fra", "Verbe être", "Completa: «Nous ___ au lycée».", listOf("sommes", "avons", "sont", "êtes"), 0, "Nous sommes."),
            isOptative = true
        ),
        SubjectCatalogItem(
            id = "ale",
            name = "Alemany (2a Llengua)",
            shortName = "Alemany",
            teacherRole = "Prof. d'Alemany",
            teacherName = "Prof. Lukas Weber",
            officeHourStart = 17,
            officeHourEnd = 18,
            color = Color(0xFF7560A8),
            description = "Optativa d'alemany: estructura V2, gèneres der/die/das i diàlegs.",
            topics = listOf(
                TopicInfo("ale_t1", "Artikel & Verben", "Nominatiu i acusatiu bàsics.", 0),
                TopicInfo("ale_t2", "Schule und Freizeit", "Vocabulari escolar i aficions.", 0)
            ),
            summary = simpleSummary("Alemany A1-A2", "A l'oració enunciativa el verb conjugat sempre va en 2a posició (V2).", "Substantius sempre en majúscula."),
            quizQuestions = singleQuiz("ale", "Ortografia", "Com s'escriuen tots els substantius en alemany?", listOf("Amb inicial majúscula", "Sempre en cursiva", "Sense articles", "Sense vocals"), 0, "Tots els substantius porten majúscula inicial."),
            isOptative = true
        ),
        SubjectCatalogItem(
            id = "ita",
            name = "Italià (2a Llengua)",
            shortName = "Italià",
            teacherRole = "Prof. d'Italià",
            teacherName = "Prof. Sofia Conti",
            officeHourStart = 19,
            officeHourEnd = 20,
            color = Color(0xFF3E9176),
            description = "Optativa d'italià: present d'indicatiu, articles i cultura.",
            topics = listOf(
                TopicInfo("ita_t1", "Presente indicativo", "Verbs esseri, avere i conjugacions -are/-ere/-ire.", 0),
                TopicInfo("ita_t2", "Conversazione", "Salutacions, escola i viatges.", 0)
            ),
            summary = simpleSummary("Italià A1-A2", "Plural regular: masculí -i, femení -e.", "Essere: io sono, tu sei, lui/lei è."),
            quizQuestions = singleQuiz("ita", "Presente", "«Io ___ uno studente»:", listOf("sono", "sei", "siamo", "è"), 0, "Io sono."),
            isOptative = true
        ),
        SubjectCatalogItem(
            id = "cult",
            name = "Cultura Clàssica",
            shortName = "Clàssica",
            teacherRole = "Prof. de Cultura Clàssica",
            teacherName = "Prof. Helena Prat",
            officeHourStart = 15,
            officeHourEnd = 16,
            color = Color(0xFFA66A43),
            description = "Optativa d'ESO: Grècia i Roma, mitologia i arrels lèxiques.",
            topics = listOf(
                TopicInfo("cult_t1", "Mitologia grecoromana", "Déus olímpics i mites fonamentals.", 0),
                TopicInfo("cult_t2", "Llatí i arrels del lèxic", "Etimologia i herència cultural.", 0)
            ),
            summary = simpleSummary("Món clàssic", "De Grècia heretem la democràcia i el teatre; de Roma, el dret i el llatí.", "Equivalències: Zeus-Júpiter, Atena-Minerva."),
            quizQuestions = singleQuiz("cult", "Mitologia", "Quin és l'equivalent romà de Zeus?", listOf("Júpiter", "Mart", "Neptú", "Apol·lo"), 0, "Zeus correspon a Júpiter."),
            isOptative = true
        ),
        SubjectCatalogItem(
            id = "eco",
            name = "Economia i Emprenedoria",
            shortName = "Economia",
            teacherRole = "Prof. d'Economia",
            teacherName = "Prof. Arnau Serra",
            officeHourStart = 18,
            officeHourEnd = 19,
            color = Color(0xFF2D857B),
            description = "Optativa d'ESO: pressupost personal, estalvi i projecte emprenedor.",
            topics = listOf(
                TopicInfo("eco_t1", "Finances personals", "Ingressos, despeses, estalvi i inflació.", 0),
                TopicInfo("eco_t2", "Empresa i model Canvas", "Proposta de valor i pla econòmic.", 0)
            ),
            summary = simpleSummary("Economia pràctica", "Diferencia despeses fixes (lloguer) de variables (oci).", "El punt mort iguala ingressos totals i costos totals."),
            quizQuestions = singleQuiz("eco", "Finances", "Què passa quan puja el nivell general de preus?", listOf("Inflació", "Superàvit", "Amortització", "Aranzel"), 0, "Pujada generalitzada de preus = inflació."),
            isOptative = true
        ),
        SubjectCatalogItem(
            id = "dig",
            name = "Digitalització i Programació",
            shortName = "Digitalització",
            teacherRole = "Prof. de Digitalització",
            teacherName = "Prof. Pol Vergés",
            officeHourStart = 19,
            officeHourEnd = 20,
            color = Color(0xFF3E6C9C),
            description = "Optativa d'ESO: ciberseguretat, xarxes, dades i programació.",
            topics = listOf(
                TopicInfo("dig_t1", "Ciberseguretat i privacitat", "Contrasenyes, 2FA i phishing.", 0),
                TopicInfo("dig_t2", "Pensament computacional", "Variables, bucles i condicionals.", 0)
            ),
            summary = simpleSummary("Digitalització segura", "Fes servir contrasenyes úniques i autenticació en dos passos (2FA).", "El phishing intenta suplantar identitats per obtenir dades."),
            quizQuestions = singleQuiz("dig", "Seguretat", "Què protegeix millor un compte si filtren la contrasenya?", listOf("Autenticació en dos passos (2FA)", "Posar 123456", "Compartir-la", "Desactivar TLS"), 0, "La 2FA afegeix un segon factor de verificació."),
            isOptative = true
        ),
        SubjectCatalogItem(
            id = "proy",
            name = "Projecte d'Investigació / Botànica",
            shortName = "Projectes",
            teacherRole = "Prof. de Projecte d'Investigació",
            teacherName = "Prof. Núria Pujol",
            officeHourStart = 15,
            officeHourEnd = 16,
            color = Color(0xFF478F59),
            description = "Optativa d'ESO: mètode científic, recerca documental i exposició.",
            topics = listOf(
                TopicInfo("proy_t1", "Mètode científic", "Hipòtesi, variables i recollida de dades.", 0),
                TopicInfo("proy_t2", "Fonts i presentació", "Citació bibliogràfica i conclusions.", 0)
            ),
            summary = simpleSummary("Com investigar", "Formula una pregunta clara, dissenya proves i contrasta amb dades reals.", "Cita sempre l'autor i la font."),
            quizQuestions = singleQuiz("proy", "Mètode científic", "Quin és el pas posterior a observar un fenomen i fer-se una pregunta?", listOf("Formular una hipòtesi", "Publicar sense proves", "Esborrar dades", "Improvisar"), 0, "Cal plantejar una hipòtesi comprovable."),
            isOptative = true
        )
    )

    fun subjectById(id: String): SubjectCatalogItem? = subjects.find { it.id == id }
}

/**
 * Team info & inJUè competition factual summary (no fabricated metrics or unconfirmed partnerships).
 */
object ProjectInfo {
    data class TeamMember(val name: String, val role: String, val email: String)

    val team = listOf(
        TeamMember("Alitson", "Creativitat i recerca d'idees", "alitson_ponce_e23@savi.cat"),
        TeamMember("Eric Cid", "Idees i tasques pràctiques", "eric_cid_e23@savi.cat"),
        TeamMember("Reinaldo", "Gestió, desenvolupament i multimèdia", "reinaldo_puente_e23@savi.cat"),
        TeamMember("Maria Andrea", "Direcció artística i creativa", "mariandrea_marquez_e24@savi.cat")
    )

    val sdgs = listOf(
        "ODS 4 — Educació de qualitat (principal)",
        "ODS 9 — Indústria, innovació i infraestructures (principal)",
        "ODS 8 — Treball digne i creixement econòmic (prospectiu)",
        "ODS 11 — Ciutats i comunitats sostenibles (prospectiu)"
    )

    val prospectivePartners = listOf(
        "Start.cat (contacte tecnològic potencial, no confirmat)",
        "URV i Fundació URV (assessorament potencial)",
        "REDESSA (orientació d'emprenedoria potencial)",
        "Ajuntament de Reus i centres educatius locals (proves pilot potencials)"
    )
}
