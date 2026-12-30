package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SubjectBiology
import com.example.ui.theme.SubjectCatalan
import com.example.ui.theme.SubjectEnglish
import com.example.ui.theme.SubjectMath
import com.example.ui.theme.SubjectPhysics
import com.example.ui.theme.SubjectSocial
import com.example.ui.theme.SubjectSpanish
import com.example.ui.theme.SubjectTech

/**
 * Authorized school emails for the PiuApunts prototype allowlist.
 * No passwords are stored in source code.
 */
object AllowedAccounts {
    val AUTHORIZED_EMAILS = setOf(
        "reinaldo_puente_e23@savi.cat",
        "alitson_ponce_e23@savi.cat",
        "eric_cid_e23@savi.cat",
        "mariandrea_marquez_e24@savi.cat"
    )

    const val REINALDO_EMAIL = "reinaldo_puente_e23@savi.cat"

    fun isAuthorized(email: String): Boolean =
        email.trim().lowercase() in AUTHORIZED_EMAILS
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

data class SubjectCatalogItem(
    val id: String,
    val name: String,
    val shortName: String,
    val teacherRole: String,
    val color: Color,
    val description: String,
    val topics: List<TopicInfo>,
    val summary: StudySummary,
    val quizQuestions: List<QuizQuestion>
)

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
        "Ciències socials",
        "Biologia i geologia",
        "Tecnologia",
        "Física i química",
        "Educació física",
        "Altres optatives"
    )

    val autonomousCommunities = listOf("Catalunya")

    val provinces = listOf("Tarragona", "Barcelona", "Girona", "Lleida")

    val comarquesByProvince: Map<String, List<String>> = mapOf(
        "Tarragona" to listOf(
            "Baix Camp",
            "Tarragonès",
            "Alt Camp",
            "Baix Penedès",
            "Priorat",
            "Conca de Barberà",
            "Ribera d'Ebre",
            "Baix Ebre",
            "Montsià",
            "Terra Alta"
        ),
        "Barcelona" to listOf(
            "Barcelonès", "Vallès Occidental", "Vallès Oriental", "Baix Llobregat", "Maresme", "Bages", "Osona"
        ),
        "Girona" to listOf("Gironès", "Alt Empordà", "Baix Empordà", "La Selva", "Garrotxa"),
        "Lleida" to listOf("Segrià", "Urgell", "Noguera", "Pla d'Urgell", "Alt Urgell")
    )

    val municipalitiesByComarca: Map<String, List<String>> = mapOf(
        "Baix Camp" to listOf(
            "Reus",
            "Cambrils",
            "Mont-roig del Camp",
            "Riudoms",
            "La Selva del Camp",
            "Vandellòs i l'Hospitalet de l'Infant",
            "Riudecanyes",
            "Botarell",
            "Almoster",
            "Castellvell del Camp",
            "Les Borges del Camp",
            "Montbrió del Camp",
            "Vinyols i els Arcs",
            "Alforja",
            "L'Aleixar",
            "Maspujols",
            "Pratdip",
            "Vilanova d'Escornalbou"
        ),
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

    val subjects: List<SubjectCatalogItem> = listOf(
        SubjectCatalogItem(
            id = "math",
            name = "Matemàtiques",
            shortName = "Mates",
            teacherRole = "Professor/a de Matemàtiques",
            color = SubjectMath,
            description = "Àlgebra, funcions, geometria analítica i estadística per a 4t d'ESO.",
            topics = listOf(
                TopicInfo("math_t1", "Polinomis i factorització", "Operacions, identitats notables i regla de Ruffini.", 82),
                TopicInfo("math_t2", "Equacions i sistemes", "Equacions de segon grau, biquadrades i sistemes lineals.", 68),
                TopicInfo("math_t3", "Proporcionalitat i percentatges", "Interès compost, variacions percentuals i escales.", 90),
                TopicInfo("math_t4", "Funcions elementals", "Rectes, paràboles, domini i interpretació gràfica.", 45),
                TopicInfo("math_t5", "Geometria i trigonometria", "Teorema de Tales, raons trigonomètriques i semblança.", 30)
            ),
            summary = StudySummary(
                title = "Resum: Els polinomis i les operacions bàsiques",
                introduction = "Un polinomi és una expressió algebraica formada per la suma o resta de diversos monomis no semblants. A 4t d'ESO és clau dominar les operacions, les identitats notables i la factorització.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Elements d'un polinomi",
                        body = "Cada monomi té un coeficient i una part literal. El grau del polinomi és l'exponent més gran de la variable x. El terme independent és el nombre sense lletra.",
                        highlight = "Exemple: P(x) = 3x³ − 2x + 5 → grau 3, coeficient principal 3, terme independent 5."
                    ),
                    SummarySection(
                        heading = "2. Suma i resta de polinomis",
                        body = "Només es poden sumar o restar monomis semblants (mateixa lletra i mateix exponent). En restar, canvia el signe de tots els termes del segon polinomi.",
                        highlight = "(3x² + 2x) + (5x² − x) = 8x² + x"
                    ),
                    SummarySection(
                        heading = "3. Identitats notables",
                        body = "Són dreceres essencials per desenvolupar i factoritzar:\n• Quadrat d'una suma: (a + b)² = a² + 2ab + b²\n• Quadrat d'una resta: (a − b)² = a² − 2ab + b²\n• Suma per diferència: (a + b)(a − b) = a² − b²"
                    ),
                    SummarySection(
                        heading = "4. Teorema del residu i Ruffini",
                        body = "Si dividim P(x) per (x − a), el residu és exactament P(a). Quan P(a) = 0, a és una arrel i (x − a) és un factor de P(x)."
                    )
                ),
                keyTakeaways = listOf(
                    "Agrupa sempre termes semblants abans de simplificar.",
                    "Recorda el doble producte 2ab en les identitats notables.",
                    "Comprova les arrels substituint-les al polinomi original."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("m1", "Suma de polinomis", "Quin és el resultat de sumar 3x² + 2x i 5x² − x?", listOf("8x² + x", "8x² + 3x", "2x² + x", "15x² − 2x"), 0, "Sumem 3x² + 5x² = 8x² i 2x − x = x."),
                QuizQuestion("m2", "Grau d'un polinomi", "Quin és el grau de P(x) = 4x³ − 7x⁵ + 2?", listOf("3", "5", "8", "2"), 1, "El grau és l'exponent més alt de la variable, que és 5."),
                QuizQuestion("m3", "Identitats notables", "Desenvolupa (x + 3)²:", listOf("x² + 9", "x² + 3x + 9", "x² + 6x + 9", "2x + 6"), 2, "Aplicant (a+b)² = a² + 2ab + b² obtenim x² + 6x + 9."),
                QuizQuestion("m4", "Valor numèric", "Si P(x) = 2x² − 3x + 1, quant val P(2)?", listOf("1", "3", "5", "7"), 1, "2(4) − 3(2) + 1 = 8 − 6 + 1 = 3."),
                QuizQuestion("m5", "Factorització", "Factoritza x² − 16:", listOf("(x − 4)²", "(x + 4)(x − 4)", "(x − 8)(x + 2)", "x(x − 16)"), 1, "És una diferència de quadrats: a² − b² = (a+b)(a−b).")
            )
        ),
        SubjectCatalogItem(
            id = "cat",
            name = "Llengua catalana",
            shortName = "Català",
            teacherRole = "Professor/a de Llengua catalana",
            color = SubjectCatalan,
            description = "Comprensió lectora, sintaxi, ortografia i literatura catalana.",
            topics = listOf(
                TopicInfo("cat_t1", "Oració composta", "Coordinades, juxtaposades i subordinades bàsiques.", 76),
                TopicInfo("cat_t2", "Pronoms febles", "Combinacions i posició dels pronoms en català.", 54),
                TopicInfo("cat_t3", "Literatura contemporània", "Modernisme, Noucentisme i narrativa actual.", 62),
                TopicInfo("cat_t4", "Textos argumentatius", "Estructura, tesis i connectors textuals.", 88)
            ),
            summary = StudySummary(
                title = "Resum: Els pronoms febles i el text argumentatiu",
                introduction = "Els pronoms febles substitueixen complements del verb per evitar repeticions. Dominar-los millora molt l'expressió escrita a 4t d'ESO.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Funcions principals",
                        body = "• CD determinat: el, la, els, les.\n• CD indeterminat o sense determinant: en / n'.\n• CI: li (singular), els (plural).\n• Atribut i CD neutre: ho.",
                        highlight = "Exemple: «Llegiràs el llibre?» → «Sí, el llegiré demà.»"
                    ),
                    SummarySection(
                        heading = "2. El pronom «hi»",
                        body = "Substitueix complements circumstancials de lloc (excepte procedència), complements de règim amb preposició (excepte de) i complements predicatius."
                    ),
                    SummarySection(
                        heading = "3. Estructura del text argumentatiu",
                        body = "1) Introducció i presentació de la tesi.\n2) Cos argumentatiu (arguments a favor, exemples, contraarguments).\n3) Conclusió coherent amb la tesi."
                    )
                ),
                keyTakeaways = listOf(
                    "Si el CD és indeterminat o porta numeral, fes servir «en».",
                    "Per indicar «això» o un atribut, utilitza sempre «ho».",
                    "Usa connectors variats: d'altra banda, tanmateix, en conseqüència."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("c1", "Pronom directe", "Substitueix el complement marcat: «Compro *la fruita* al mercat».", listOf("La compro al mercat.", "Li compro al mercat.", "Ho compro al mercat.", "Hi compro al mercat."), 0, "«La fruita» és un CD femení singular determinat → «la»."),
                QuizQuestion("c2", "Pronom «en»", "Quina frase substitueix correctament «Tinc tres llibres»?", listOf("Els tinc tres.", "En tinc tres.", "Ho tinc tres.", "Hi tinc tres."), 1, "Quan hi ha un quantificador/numeral, el nom se substitueix per «en»."),
                QuizQuestion("c3", "Pronom «hi»", "Completa: «Anem a Reus aquesta tarda.» → «... anem aquesta tarda.»", listOf("En", "Ho", "Hi", "Li"), 2, "És un CC de lloc que no indica procedència → «Hi»."),
                QuizQuestion("c4", "Connectors", "Quin connector expressa oposició?", listOf("Per tant", "A més a més", "Tanmateix", "En primer lloc"), 2, "«Tanmateix» introdueix un contrast o oposició."),
                QuizQuestion("c5", "Tipologia textual", "Quin element és imprescindible en un text argumentatiu?", listOf("Diàleg teatral", "Una tesi defensada amb raons", "Rima consonant", "Llista de preus"), 1, "Tot text argumentatiu defensa una tesi amb arguments.")
            )
        ),
        SubjectCatalogItem(
            id = "esp",
            name = "Llengua castellana",
            shortName = "Castellà",
            teacherRole = "Professor/a de Llengua castellana",
            color = SubjectSpanish,
            description = "Sintaxi de l'oració composta, comentari de text i literatura.",
            topics = listOf(
                TopicInfo("esp_t1", "Oracions subordinades", "Substantives, de relatiu i adverbials.", 65),
                TopicInfo("esp_t2", "El Realisme i la Generació del 98", "Autors, temes i contextos històrics.", 72),
                TopicInfo("esp_t3", "Comentari de text", "Coherència, cohesió i adequació.", 80)
            ),
            summary = StudySummary(
                title = "Resum: Les oracions subordinades i la cohesió textual",
                introduction = "En aquest tema de mostra repassem com identificar les oracions subordinades segons la funció que fan dins l'oració principal.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Subordinades substantives",
                        body = "Equivalen a un sintagma nominal i es poden substituir per «eso» o «esa cosa».",
                        highlight = "Exemple: «Quiero que vengas» → «Quiero eso»."
                    ),
                    SummarySection(
                        heading = "2. Subordinades de relatiu",
                        body = "Modifiquen un antecedent nominal, normalment introduïdes per «que», «quien», «donde» o «el cual»."
                    ),
                    SummarySection(
                        heading = "3. Propietats del text",
                        body = "Un bon text compleix adequació (registre i receptor), coherència (ordre lògic de les idees) i cohesió (connectors i referents)."
                    )
                ),
                keyTakeaways = listOf(
                    "Prova de substituir la proposició per «eso» per detectar una substantiva.",
                    "Busca l'antecedent del nexe «que» per identificar una de relatiu.",
                    "Revisa sempre l'accentuació diacrítica i la puntuació."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("s1", "Substantives", "Com es pot provar una subordinada substantiva?", listOf("Substituint-la per «eso»", "Buscant una rima", "Eliminant el verb principal", "Canviant el temps verbal"), 0, "Les substantives fan funcions de sintagma nominal i admeten «eso»."),
                QuizQuestion("s2", "Propietats textuals", "Quina propietat assegura que les idees tinguin un ordre lògic?", listOf("Ortografia", "Coherència", "Cal·ligrafia", "Entonació"), 1, "La coherència dona unitat de sentit al text."),
                QuizQuestion("s3", "Literatura", "Quin moviment busca retratar la realitat social amb objectivitat al segle XIX?", listOf("Romanticisme", "Realisme", "Barroc", "Reneixement"), 1, "El Realisme analitza la societat quotidiana de forma objectiva."),
                QuizQuestion("s4", "Relatiu", "A «El libro que leí era interesante», què és «El libro»?", listOf("Verb principal", "Antecedent", "Connector causal", "Adverbi"), 1, "És el nom al qual fa referència el relatiu «que»."),
                QuizQuestion("s5", "Accentuació", "Quina opció indica una paraula esdrúixola?", listOf("Sempre porta accent", "Només si acaba en vocal", "Mai porta accent", "Només si acaba en -n"), 0, "Les paraules esdrúixoles s'accentuen sempre en castellà.")
            )
        ),
        SubjectCatalogItem(
            id = "eng",
            name = "Anglès",
            shortName = "Anglès",
            teacherRole = "Professor/a d'Anglès",
            color = SubjectEnglish,
            description = "Gramàtica B1, temps verbals, condicionals i expressió oral.",
            topics = listOf(
                TopicInfo("eng_t1", "Conditionals (0, 1st & 2nd)", "Estructures i usos habituals en situacions reals i hipotètiques.", 70),
                TopicInfo("eng_t2", "Passive Voice", "Transformació d'activa a passiva en present i passat.", 55),
                TopicInfo("eng_t3", "Modal Verbs", "Obligació, consell i possibilitat (must, should, might).", 84)
            ),
            summary = StudySummary(
                title = "Resum: Oracions condicionals i veu passiva",
                introduction = "Les estructures condicionals expressen causa i conseqüència. A 4t d'ESO consolidem els tipus 0, 1 i 2, i la veu passiva bàsica.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Conditional Type 1 (real / probable)",
                        body = "If + Present Simple, will + verb en infinitiu.",
                        highlight = "Exemple: «If I study daily, I will pass the exam.»"
                    ),
                    SummarySection(
                        heading = "2. Conditional Type 2 (hipotètic)",
                        body = "If + Past Simple, would + verb en infinitiu."
                    ),
                    SummarySection(
                        heading = "3. Passive Voice",
                        body = "Es forma amb «to be» en el temps corresponent + participi passat (3a columna o -ed). Exemple: «The notes were uploaded yesterday.»"
                    )
                ),
                keyTakeaways = listOf(
                    "No posis «will» ni «would» dins la part del «if».",
                    "Recorda el verb «to be» abans del participi a la passiva.",
                    "Practica frases curtes cada dia en veu alta."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("e1", "First Conditional", "Completa: «If it rains tomorrow, we ___ at home.»", listOf("stay", "will stay", "stayed", "would stayed"), 1, "El primer condicional usa will + infinitiu a la clàusula principal."),
                QuizQuestion("e2", "Second Conditional", "Completa: «If I ___ more time, I would learn Japanese.»", listOf("have", "had", "will have", "has"), 1, "El segon condicional usa Past Simple després de «If»."),
                QuizQuestion("e3", "Passive Voice", "Passa a passiva: «Students use the app every day.»", listOf("The app is used every day.", "The app used every day.", "The app was use every day.", "The app uses every day."), 0, "En present simple passiu: is/are + past participle."),
                QuizQuestion("e4", "Modal Verbs", "Quin modal s'usa principalment per donar un consell?", listOf("should", "mustn't", "could have", "may not"), 0, "«Should» serveix per fer recomanacions o consells."),
                QuizQuestion("e5", "Present Perfect", "Quina expressió acompanya habitualment el Present Perfect?", listOf("yesterday", "last week", "already", "in 2019"), 2, "«Already», «just» i «yet» són marcadors típics del Present Perfect.")
            )
        ),
        SubjectCatalogItem(
            id = "soc",
            name = "Ciències socials",
            shortName = "Socials",
            teacherRole = "Professor/a de Ciències socials",
            color = SubjectSocial,
            description = "Història contemporània, guerres mundials i món actual.",
            topics = listOf(
                TopicInfo("soc_t1", "Revolució Industrial", "Canvis econòmics, socials i tecnològics del segle XIX.", 85),
                TopicInfo("soc_t2", "Primera Guerra Mundial", "Causes, aliances i Tractat de Versalles.", 60),
                TopicInfo("soc_t3", "Segona República i Guerra Civil", "Context històric de Catalunya i Espanya.", 40)
            ),
            summary = StudySummary(
                title = "Resum: La Primera Guerra Mundial (1914–1918)",
                introduction = "Un conflicte global que va transformar Europa políticament, econòmicament i socialment a principis del segle XX.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Causes profundes i detonant",
                        body = "Rivalitats colonials, nacionalismes, carrera d'armaments i sistema d'aliances (Triple Entesa vs Triple Aliança). El detonant va ser l'atemptat de Sarajevo el juny de 1914."
                    ),
                    SummarySection(
                        heading = "2. Fases del conflicte",
                        body = "• Guerra de moviments (1914).\n• Guerra de trinxeres o posicions (1915–1917).\n• Entrada dels EUA i sortida de Rússia (1917) fins a l'armistici de 1918."
                    ),
                    SummarySection(
                        heading = "3. Conseqüències i Tractat de Versalles",
                        body = "Desaparició d'imperis (Austrohongarès, Otomà, Alemany), creació de la Societat de Nacions i dures reparacions imposades a Alemanya.",
                        highlight = "Clau d'examen: relaciona l'esclat de 1914 amb la «pau armada»."
                    )
                ),
                keyTakeaways = listOf(
                    "Distingeix sempre entre causes profundes i detonant immediat.",
                    "Recorda els dos bàndols principals i el gir de 1917.",
                    "Connecta el Tractat de Versalles amb les tensions dels anys trenta."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("so1", "Detonant 1914", "Quin fet va desencadenar directament l'inici de la Primera Guerra Mundial?", listOf("El crac del 29", "L'atemptat de Sarajevo", "La caiguda del mur de Berlín", "La Revolució Francesa"), 1, "L'assassinat de l'arxiduc Francesc Ferran a Sarajevo el 1914."),
                QuizQuestion("so2", "Aliances", "Quins països formaven la Triple Entesa?", listOf("Alemanya, Itàlia i Àustria", "Regne Unit, França i Rússia", "Espanya, França i Portugal", "EUA, Japó i Alemanya"), 1, "La Triple Entesa agrupava França, el Regne Unit i Rússia."),
                QuizQuestion("so3", "Any clau", "Quin esdeveniment va passar el 1917?", listOf("Tractat de Versalles", "Entrada dels Estats Units", "Invasió de Polònia", "Inici de la Revolució Industrial"), 1, "El 1917 entren els EUA i Rússia es retira per la revolució."),
                QuizQuestion("so4", "Conseqüències", "Quin tractat va imposar fortes condicions a Alemanya el 1919?", listOf("Tractat de Tordesillas", "Tractat de Versalles", "Tractat de Roma", "Tractat de Maastricht"), 1, "El Tractat de Versalles va redefinir fronteres i reparacions."),
                QuizQuestion("so5", "Característiques", "Com s'anomena la fase de lluita estàtica en excavacions defensives?", listOf("Guerra llampec", "Guerra de trinxeres", "Guerra freda", "Guerra comercial"), 1, "Entre 1915 i 1917 predominà la guerra de posicions o trinxeres.")
            )
        ),
        SubjectCatalogItem(
            id = "bio",
            name = "Biologia i geologia",
            shortName = "Biologia",
            teacherRole = "Professor/a de Biologia i geologia",
            color = SubjectBiology,
            description = "La cèl·lula, genètica mendeliana, ADN i tectònica de plaques.",
            topics = listOf(
                TopicInfo("bio_t1", "Genètica i ADN", "Estructura de la doble hèlix, gens i mutacions.", 74),
                TopicInfo("bio_t2", "Mitosi i meiosi", "Divisió cel·lular i reproducció.", 66),
                TopicInfo("bio_t3", "Tectònica de plaques", "Límits divergents, convergents i falles.", 48)
            ),
            summary = StudySummary(
                title = "Resum: L'ADN i la divisió cel·lular",
                introduction = "L'ADN conté la informació genètica que dirigeix el funcionament i el desenvolupament de tots els éssers vius.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Estructura de l'ADN",
                        body = "Doble hèlix formada per nucleòtids (sucre desoxiribosa, grup fosfat i base nitrogenada: A, T, C, G). Les bases s'aparellen: A–T i C–G.",
                        highlight = "Regla clau: Adenina amb Timina; Citosina amb Guanina."
                    ),
                    SummarySection(
                        heading = "2. Mitosi vs Meiosi",
                        body = "• Mitosi: produeix 2 cèl·lules idèntiques (creixement i reparació).\n• Meiosi: produeix 4 gàmetes diferents amb la meitat de cromosomes."
                    ),
                    SummarySection(
                        heading = "3. Herència mendeliana",
                        body = "El genotip és la combinació d'al·lels; el fenotip és la característica observable. Un al·lel dominant s'expressa en homozigosi i heterozigosi."
                    )
                ),
                keyTakeaways = listOf(
                    "Recorda sempre la complementarietat A–T i C–G.",
                    "Mitosi = 2 cèl·lules idèntiques; Meiosi = 4 cèl·lules haploides.",
                    "Distingeix entre genotip (gens) i fenotip (trets observables)."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("b1", "Bases nitrogenades", "Amb quina base s'aparella l'Adenina (A) a l'ADN?", listOf("Citosina (C)", "Guanina (G)", "Timina (T)", "Uracil (U)"), 2, "A l'ADN, A s'aparella amb T i C amb G."),
                QuizQuestion("b2", "Mitosi", "Quantes cèl·lules filles s'obtenen al final d'una mitosi?", listOf("1", "2 idèntiques", "4 diferents", "8"), 1, "La mitosi genera 2 cèl·lules genèticament idèntiques."),
                QuizQuestion("b3", "Genètica", "Com s'anomena la manifestació observable d'un caràcter?", listOf("Al·lel", "Fenotip", "Genotip", "Nucleòtid"), 1, "El fenotip és el tret observable (per exemple, color d'ulls)."),
                QuizQuestion("b4", "Meiosi", "Quina funció té la meiosi?", listOf("Reparar ferides", "Formar gàmetes", "Fer la fotosíntesi", "Crear proteïnes"), 1, "La meiosi redueix la càrrega cromosòmica a la meitat per formar gàmetes."),
                QuizQuestion("b5", "Tectònica", "Quin límit forma dorsals oceàniques?", listOf("Divergent", "Convergent", "Transformant", "Subducció"), 0, "En els límits divergents les plaques se separen i aflora magma.")
            )
        ),
        SubjectCatalogItem(
            id = "tec",
            name = "Tecnologia",
            shortName = "Tecno",
            teacherRole = "Professor/a de Tecnologia",
            color = SubjectTech,
            description = "Electrònica digital, programació, pneumàtica i disseny.",
            topics = listOf(
                TopicInfo("tec_t1", "Electrònica bàsica", "Resistències, díodes, condensadors i llei d'Ohm.", 78),
                TopicInfo("tec_t2", "Programació i control", "Sensors, actuadors i lògica condicional.", 60),
                TopicInfo("tec_t3", "Disseny sostenible", "Cicle de vida dels productes i eficiència.", 72)
            ),
            summary = StudySummary(
                title = "Resum: Electrònica i Llei d'Ohm",
                introduction = "L'electrònica permet controlar el corrent elèctric per crear circuits útils, sensors i sistemes automatitzats.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Llei d'Ohm",
                        body = "Relaciona voltatge (V), intensitat (I) i resistència (R): V = I · R.",
                        highlight = "Recorda les unitats: volts (V), amperes (A) i ohms (Ω)."
                    ),
                    SummarySection(
                        heading = "2. Components essencials",
                        body = "• Resistència: limita el pas del corrent.\n• Díode / LED: deixa passar el corrent en un sol sentit.\n• Condensador: emmagatzema càrrega temporalment."
                    )
                ),
                keyTakeaways = listOf(
                    "Converteix mA a A abans d'aplicar la llei d'Ohm.",
                    "Un LED sempre necessita una resistència de protecció en sèrie."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("t1", "Llei d'Ohm", "Si R = 10 Ω i I = 2 A, quin és el voltatge V?", listOf("5 V", "12 V", "20 V", "0,2 V"), 2, "V = I · R = 2 · 10 = 20 V."),
                QuizQuestion("t2", "Components", "Quin component només deixa passar el corrent en un sentit?", listOf("Resistència", "Díode", "Interruptor", "Pila"), 1, "El díode actua com una vàlvula unidireccional."),
                QuizQuestion("t3", "Unitats", "En quina unitat es mesura la resistència elèctrica?", listOf("Watts", "Volts", "Ohms (Ω)", "Amperes"), 2, "La resistència es mesura en ohms (Ω)."),
                QuizQuestion("t4", "Sensors", "Quin dispositiu detecta canvis de llum?", listOf("LDR", "Motor", "Brunzidor", "Relé"), 0, "Una LDR varia la seva resistència segons la llum incident."),
                QuizQuestion("t5", "Automatització", "Com s'anomena l'element que executa una acció física (p. ex. un motor)?", listOf("Actuador", "Sensor", "Variable", "Compilador"), 0, "Els actuadors transformen senyals elèctrics en accions físiques.")
            )
        ),
        SubjectCatalogItem(
            id = "fyq",
            name = "Física i química",
            shortName = "FiQ",
            teacherRole = "Professor/a de Física i química",
            color = SubjectPhysics,
            description = "Cinemàtica, forces, energia, enllaços químics i reaccions.",
            topics = listOf(
                TopicInfo("fyq_t1", "Moviment MRU i MRUA", "Velocitat, acceleració i gràfiques posició-temps.", 64),
                TopicInfo("fyq_t2", "Lleis de Newton", "Inèrcia, força resultant i acció-reacció.", 52),
                TopicInfo("fyq_t3", "Reaccions químiques", "Ajust estequiomètric i conservació de la massa.", 45)
            ),
            summary = StudySummary(
                title = "Resum: Forces i Lleis de Newton",
                introduction = "Les tres lleis de Newton expliquen com les forces modifiquen el moviment dels cossos.",
                sections = listOf(
                    SummarySection(
                        heading = "1. Primera llei (Inèrcia)",
                        body = "Un cos manté el seu estat de repòs o MRU si la força resultant sobre ell és zero."
                    ),
                    SummarySection(
                        heading = "2. Segona llei (Fonamental)",
                        body = "La força neta és igual a la massa multiplicada per l'acceleració: F = m · a.",
                        highlight = "1 N = 1 kg · m/s²"
                    ),
                    SummarySection(
                        heading = "3. Tercera llei (Acció-Reacció)",
                        body = "Si un cos A fa una força sobre B, B fa una força igual i de sentit contrari sobre A."
                    )
                ),
                keyTakeaways = listOf(
                    "Treballa sempre en unitats del Sistema Internacional (m, s, kg, N).",
                    "Dibuixa un diagrama de forces abans de calcular."
                )
            ),
            quizQuestions = listOf(
                QuizQuestion("f1", "Segona llei", "Quina força cal per accelerar 4 kg a 3 m/s²?", listOf("1,3 N", "7 N", "12 N", "0,75 N"), 2, "F = m · a = 4 · 3 = 12 N."),
                QuizQuestion("f2", "MRU", "En un MRU, com és l'acceleració?", listOf("Constant positiva", "Zero", "Creixent", "Negativa"), 1, "La velocitat és constant, per tant a = 0."),
                QuizQuestion("f3", "Unitats SI", "Quina és la unitat d'energia al Sistema Internacional?", listOf("Newton", "Joule (J)", "Pascal", "Watt"), 1, "L'energia es mesura en joules (J)."),
                QuizQuestion("f4", "Conservació", "Què afirma la llei de Lavoisier?", listOf("La velocitat es conserva", "La massa total es conserva en una reacció", "L'energia desapareix", "La pressió és constant"), 1, "En una reacció química, la massa dels reactius iguala la dels productes."),
                QuizQuestion("f5", "Enllaços", "Entre àtoms metàl·lics i no metàl·lics sol formar-se un enllaç...", listOf("Iònic", "Metàl·lic", "De pont d'hidrogen", "Covalent apolar"), 0, "Transferència d'electrons entre metall i no metall: enllaç iònic.")
            )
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
