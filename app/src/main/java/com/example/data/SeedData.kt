package com.example.data

import com.example.data.db.AchievementEntity
import com.example.data.db.AiMessageEntity
import com.example.data.db.CalendarEventEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.QuizResultEntity
import com.example.data.db.TaskEntity
import com.example.data.db.TeacherMessageEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.AllowedAccounts
import com.example.data.model.EducationCatalog

object SeedData {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    /**
     * Preconfigured profile for Reinaldo Puente Quintana (4t d'ESO, Institut Salvador Vilaseca).
     * Password is NOT hardcoded: passwordHash/passwordSalt remain empty until Reinaldo sets his password on first sign-in.
     */
    fun reinaldoProfile(): UserProfileEntity = UserProfileEntity(
        email = AllowedAccounts.REINALDO_EMAIL,
        firstName = "Reinaldo",
        lastName = "Puente Quintana",
        birthDate = "",
        stage = "ESO",
        level = "4t d'ESO",
        school = "Institut Salvador Vilaseca (Reus)",
        schoolType = "Públic",
        community = "Catalunya",
        province = "Tarragona",
        comarca = "Baix Camp",
        municipality = "Reus",
        selectedSubjectsCsv = EducationCatalog.subjects.joinToString("|") { it.name },
        passwordHash = "",
        passwordSalt = "",
        streakDays = 6,
        points = 850,
        completedActivitiesToday = 2,
        dailyGoalTarget = 3,
        weeklyActivityCsv = "2,3,1,4,2,3,2",
        isPreseededSample = true
    )

    fun initialNotesForReinaldo(now: Long = System.currentTimeMillis()): List<NoteDocumentEntity> {
        val email = AllowedAccounts.REINALDO_EMAIL
        return listOf(
            NoteDocumentEntity(
                userEmail = email,
                subjectId = "math",
                topicName = "Polinomis i factorització",
                fileName = "Apunts_Polinomis_4tESO_mostra.txt",
                fileType = "TXT",
                localPath = null,
                extractedText = """
                    TEMA 3 — POLINOMIS I FACTORITZACIÓ (Dades de mostra)
                    Un polinomi P(x) és la suma de monomis de diferent grau.
                    • Suma i resta: només s'ajunten monomis semblants. Exemple: (3x² + 2x) + (5x² − x) = 8x² + x.
                    • Identitats notables:
                      (a + b)² = a² + 2ab + b²
                      (a − b)² = a² − 2ab + b²
                      (a + b)(a − b) = a² − b²
                    • Regla de Ruffini: serveix per dividir P(x) per (x − a). Si el residu és 0, x = a és una arrel.
                    • Teorema del residu: el residu de dividir P(x) per (x − a) coincideix amb P(a).
                    Consell d'examen: comprova sempre les arrels substituint el valor dins el polinomi original.
                """.trimIndent(),
                sizeBytes = 1480L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = true,
                createdAt = now - 5 * DAY_MS
            ),
            NoteDocumentEntity(
                userEmail = email,
                subjectId = "cat",
                topicName = "Pronoms febles",
                fileName = "Guia_Pronoms_Febles_mostra.txt",
                fileType = "TXT",
                localPath = null,
                extractedText = """
                    PRONOMINALITZACIÓ EN CATALÀ (Dades de mostra)
                    • CD determinat: el, la, els, les. Ex: Compro la llibreta → La compro.
                    • CD indeterminat o quantificat: en / n'. Ex: Tinc dos dubtes → En tinc dos.
                    • Atribut i CD neutre (això): ho. Ex: Sembla difícil → Ho sembla.
                    • CI: li (sing.) / els (pl.).
                    • CC de lloc (no procedència) i CRV sense 'de': hi. Ex: Vaig a l'institut → Hi vaig.
                """.trimIndent(),
                sizeBytes = 1120L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = true,
                createdAt = now - 4 * DAY_MS
            ),
            NoteDocumentEntity(
                userEmail = email,
                subjectId = "soc",
                topicName = "Primera Guerra Mundial",
                fileName = "Primera_Guerra_Mundial_Resum_mostra.pdf",
                fileType = "PDF",
                localPath = null,
                extractedText = """
                    LA PRIMERA GUERRA MUNDIAL (1914–1918) (Contingut de mostra)
                    Causes: imperialisme, nacionalismes, pau armada i sistema d'aliances (Triple Entesa vs Triple Aliança).
                    Detonant: atemptat de Sarajevo (28 de juny de 1914).
                    Fases: Guerra de moviments (1914), guerra de trinxeres (1915–1917), gir de 1917 (entrada dels EUA i sortida de Rússia).
                    Final: armistici de novembre de 1918 i Tractat de Versalles (1919).
                """.trimIndent(),
                sizeBytes = 248000L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = false,
                createdAt = now - 3 * DAY_MS
            ),
            NoteDocumentEntity(
                userEmail = email,
                subjectId = "bio",
                topicName = "Genètica i ADN",
                fileName = "Estructura_ADN_Mitosi_mostra.txt",
                fileType = "TXT",
                localPath = null,
                extractedText = """
                    GENÈTICA BÀSICA I ADN (Dades de mostra)
                    L'ADN forma una doble hèlix de nucleòtids amb bases complementàries: Adenina (A) amb Timina (T) i Citosina (C) amb Guanina (G).
                    La mitosi origina 2 cèl·lules idèntiques per al creixement i reparació de teixits.
                    La meiosi origina 4 gàmetes haploides amb variabilitat genètica.
                    Genotip = combinació d'al·lels; Fenotip = tret observable.
                """.trimIndent(),
                sizeBytes = 940L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = false,
                createdAt = now - 2 * DAY_MS
            ),
            NoteDocumentEntity(
                userEmail = email,
                subjectId = "eng",
                topicName = "Conditionals (0, 1st & 2nd)",
                fileName = "English_Conditionals_B1_mostra.txt",
                fileType = "TXT",
                localPath = null,
                extractedText = """
                    ENGLISH CONDITIONALS SUMMARY (Dades de mostra)
                    Zero Conditional: If + Present Simple, Present Simple (general truths).
                    First Conditional: If + Present Simple, will + infinitive (real future situations).
                    Second Conditional: If + Past Simple, would + infinitive (hypothetical situations).
                """.trimIndent(),
                sizeBytes = 680L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = false,
                createdAt = now - 1 * DAY_MS
            ),
            NoteDocumentEntity(
                userEmail = email,
                subjectId = "fyq",
                topicName = "Lleis de Newton",
                fileName = "Forces_i_Newton_mostra.txt",
                fileType = "TXT",
                localPath = null,
                extractedText = """
                    LES TRES LLEIS DE NEWTON (Dades de mostra)
                    1a Llei (Inèrcia): si F resultant = 0, el cos segueix en repòs o MRU.
                    2a Llei (Fonamental): F = m · a (unitats: N = kg · m/s²).
                    3a Llei (Acció-Reacció): tota força té una reacció igual i oposada sobre l'altre cos.
                """.trimIndent(),
                sizeBytes = 790L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = false,
                createdAt = now - 6 * DAY_MS
            )
        )
    }

    fun initialTasksForReinaldo(now: Long = System.currentTimeMillis()): List<TaskEntity> {
        val email = AllowedAccounts.REINALDO_EMAIL
        return listOf(
            TaskEntity(userEmail = email, subjectId = "math", title = "Exercicis de factorització (Ruffini)", description = "Resoldre les activitats 4, 5 i 6 de la fitxa de polinomis.", dueDateMillis = now + 1 * DAY_MS, priority = "Alta", status = "Pendent", isSampleData = true),
            TaskEntity(userEmail = email, subjectId = "cat", title = "Redacció argumentativa breu", description = "Escriure 200 paraules sobre l'ús responsable de la tecnologia a l'aula.", dueDateMillis = now + 2 * DAY_MS, priority = "Mitjana", status = "En curs", isSampleData = true),
            TaskEntity(userEmail = email, subjectId = "soc", title = "Eix cronològic de la Primera Guerra Mundial", description = "Inclou causes, fases principals i el Tractat de Versalles.", dueDateMillis = now + 4 * DAY_MS, priority = "Alta", status = "Pendent", isSampleData = true),
            TaskEntity(userEmail = email, subjectId = "bio", title = "Fitxa de repàs ADN i mitosi", description = "Completa l'esquema comparatiu entre mitosi i meiosi.", dueDateMillis = now + 5 * DAY_MS, priority = "Baixa", status = "En curs", isSampleData = true),
            TaskEntity(userEmail = email, subjectId = "eng", title = "Listening & Conditionals worksheet", description = "Repassar el primer i segon condicional abans del control.", dueDateMillis = now - 1 * DAY_MS, priority = "Mitjana", status = "Completada", isSampleData = true)
        )
    }

    fun initialEventsForReinaldo(now: Long = System.currentTimeMillis()): List<CalendarEventEntity> {
        val email = AllowedAccounts.REINALDO_EMAIL
        return listOf(
            CalendarEventEntity(userEmail = email, subjectId = "math", title = "Repàs ràpid: Polinomis", description = "Sessió curta de 15 minuts amb targetes i test.", type = "Estudi", dateMillis = now, timeLabel = "17:30", isSampleData = true),
            CalendarEventEntity(userEmail = email, subjectId = "math", title = "Entrega exercicis Ruffini", description = "Portar els exercicis fets al dossier.", type = "Entrega", dateMillis = now + 1 * DAY_MS, timeLabel = "08:30", isSampleData = true),
            CalendarEventEntity(userEmail = email, subjectId = "cat", title = "Redacció argumentativa", description = "Entrega en format digital o llibreta.", type = "Entrega", dateMillis = now + 2 * DAY_MS, timeLabel = "10:15", isSampleData = true),
            CalendarEventEntity(userEmail = email, subjectId = "soc", title = "Examen Primera Guerra Mundial", description = "Repassar causes, aliances i Tractat de Versalles.", type = "Examen", dateMillis = now + 4 * DAY_MS, timeLabel = "09:00", isSampleData = true),
            CalendarEventEntity(userEmail = email, subjectId = "fyq", title = "Pràctica de laboratori: Forces", description = "Comprovació experimental de F = m · a.", type = "Estudi", dateMillis = now + 6 * DAY_MS, timeLabel = "12:00", isSampleData = true),
            CalendarEventEntity(userEmail = email, subjectId = "eng", title = "Control First & Second Conditional", description = "Completat amb bona constància de repàs.", type = "Completada", dateMillis = now - 1 * DAY_MS, timeLabel = "11:30", isSampleData = true)
        )
    }

    fun initialQuizResultsForReinaldo(now: Long = System.currentTimeMillis()): List<QuizResultEntity> {
        val email = AllowedAccounts.REINALDO_EMAIL
        return listOf(
            QuizResultEntity(
                userEmail = email,
                subjectId = "math",
                topicTitle = "Polinomis i factorització",
                score = 4,
                total = 5,
                masteredConceptsCsv = "Suma de polinomis|Grau d'un polinomi|Valor numèric|Factorització",
                weakConceptsCsv = "Identitats notables",
                createdAt = now - 2 * DAY_MS
            ),
            QuizResultEntity(
                userEmail = email,
                subjectId = "bio",
                topicTitle = "Genètica i ADN",
                score = 5,
                total = 5,
                masteredConceptsCsv = "Bases nitrogenades|Mitosi|Genètica|Meiosi|Tectònica",
                weakConceptsCsv = "",
                createdAt = now - 4 * DAY_MS
            )
        )
    }

    fun initialAiMessagesForReinaldo(now: Long = System.currentTimeMillis()): List<AiMessageEntity> {
        val email = AllowedAccounts.REINALDO_EMAIL
        return listOf(
            AiMessageEntity(
                userEmail = email,
                conversationId = "conv_math_sample",
                conversationTitle = "Dubtes sobre polinomis",
                role = "user",
                content = "Pots explicar-me d'una manera senzilla la regla de Ruffini a partir dels meus apunts de mostra?",
                subjectId = "math",
                sourceDocName = "Apunts_Polinomis_4tESO_mostra.txt",
                createdAt = now - 2 * DAY_MS
            ),
            AiMessageEntity(
                userEmail = email,
                conversationId = "conv_math_sample",
                conversationTitle = "Dubtes sobre polinomis",
                role = "assistant",
                content = "Esclar! Segons «Apunts_Polinomis_4tESO_mostra.txt» (contingut de mostra), la regla de Ruffini és una drecera per dividir un polinomi P(x) entre (x − a).\n\n1. Escriu només els coeficients de P(x) ordenats (posa un 0 si falta algun grau).\n2. Posa el valor «a» a l'esquerra.\n3. Baixa el primer coeficient, multiplica per «a», suma amb el següent i repeteix.\n4. L'últim número és el residu: si dona 0, «a» és una arrel del polinomi!\n\nVols que practiquem amb un exemple pas a pas?",
                subjectId = "math",
                sourceDocName = "Apunts_Polinomis_4tESO_mostra.txt",
                createdAt = now - 2 * DAY_MS + 12_000L
            )
        )
    }

    fun initialTeacherMessages(email: String, now: Long = System.currentTimeMillis()): List<TeacherMessageEntity> = listOf(
        TeacherMessageEntity(userEmail = email, subjectId = "math", senderRole = "teacher", text = "Recordeu repassar les identitats notables i la regla de Ruffini abans del pròxim control. Si teniu dubtes, escriviu-me per aquí!", isUnread = true, createdAt = now - 1 * DAY_MS),
        TeacherMessageEntity(userEmail = email, subjectId = "cat", senderRole = "teacher", text = "La redacció argumentativa ha de tenir introducció, dos arguments clars i conclusió.", isUnread = false, createdAt = now - 2 * DAY_MS),
        TeacherMessageEntity(userEmail = email, subjectId = "eng", senderRole = "teacher", text = "Bon treball repassant els condicionals! Si necessiteu més exemples de Second Conditional, aviseu.", isUnread = false, createdAt = now - 3 * DAY_MS),
        TeacherMessageEntity(userEmail = email, subjectId = "soc", senderRole = "teacher", text = "Per a l'examen de la Primera Guerra Mundial, centreu-vos en les causes i el Tractat de Versalles.", isUnread = true, createdAt = now - 5 * 3600_000L),
        TeacherMessageEntity(userEmail = email, subjectId = "bio", senderRole = "teacher", text = "Us he deixat indicacions per comparar la mitosi i la meiosi a l'esquema del tema.", isUnread = false, createdAt = now - 4 * DAY_MS)
    )

    fun initialChallenges(email: String, isReinaldo: Boolean): List<ChallengeEntity> = listOf(
        ChallengeEntity(userEmail = email, period = "Diari", title = "Repassa 10 minuts de Matemàtiques", description = "Obre el resum de polinomis o fes una pregunta a l'assistent.", rewardPoints = 30, currentProgress = if (isReinaldo) 1 else 0, targetProgress = 1, isClaimed = false),
        ChallengeEntity(userEmail = email, period = "Diari", title = "Completa un qüestionari interactiu", description = "Respon les 5 preguntes de qualsevol assignatura.", rewardPoints = 40, currentProgress = if (isReinaldo) 1 else 0, targetProgress = 1, isClaimed = isReinaldo),
        ChallengeEntity(userEmail = email, period = "Diari", title = "Organitza un document d'apunts", description = "Puja o desa un fitxer a la seva assignatura.", rewardPoints = 25, currentProgress = 0, targetProgress = 1, isClaimed = false),
        ChallengeEntity(userEmail = email, period = "Setmanal", title = "Completa 5 activitats", description = "Combina resums, tests i tasques al teu ritme.", rewardPoints = 120, currentProgress = if (isReinaldo) 3 else 0, targetProgress = 5, isClaimed = false),
        ChallengeEntity(userEmail = email, period = "Setmanal", title = "Estudia 3 assignatures diferents", description = "Diversifica els teus repasos durant la setmana.", rewardPoints = 100, currentProgress = if (isReinaldo) 2 else 0, targetProgress = 3, isClaimed = false),
        ChallengeEntity(userEmail = email, period = "Mensual", title = "Construeix una rutina constant", description = "Aconsegueix 12 dies de constància aquest mes.", rewardPoints = 300, currentProgress = if (isReinaldo) 6 else 1, targetProgress = 12, isClaimed = false)
    )

    fun initialAchievements(email: String, isReinaldo: Boolean): List<AchievementEntity> = listOf(
        AchievementEntity(userEmail = email, code = "first_steps", title = "Primers passos", description = "Has començat el teu camí a PiuApunts.", iconKey = "star", isUnlocked = true),
        AchievementEntity(userEmail = email, code = "streak_6", title = "Constància diària", description = "Mantén una ratxa de 5 dies seguits estudiant.", iconKey = "fire", isUnlocked = isReinaldo),
        AchievementEntity(userEmail = email, code = "notes_lover", title = "Amant dels apunts", description = "Organitza 5 o més documents d'estudi.", iconKey = "notes", isUnlocked = isReinaldo),
        AchievementEntity(userEmail = email, code = "quiz_master", title = "Mestre dels tests", description = "Completa un test amb 4 o més encerts.", iconKey = "quiz", isUnlocked = isReinaldo),
        AchievementEntity(userEmail = email, code = "always_ready", title = "Sempre preparat", description = "Porta totes les tasques urgents al dia.", iconKey = "check", isUnlocked = false)
    )
}
