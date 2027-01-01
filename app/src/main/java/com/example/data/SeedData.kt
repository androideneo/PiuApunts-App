package com.example.data

import com.example.data.db.AchievementEntity
import com.example.data.db.CalendarEventEntity
import com.example.data.db.ChallengeEntity
import com.example.data.db.NoteDocumentEntity
import com.example.data.db.TaskEntity
import com.example.data.db.TeacherMessageEntity
import com.example.data.db.UserProfileEntity
import com.example.data.model.AllowedAccounts
import com.example.data.model.EducationCatalog

object SeedData {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    /**
     * Individual @savi.cat cloud-backed profile preset.
     * Every account begins cleanly with 0 points and 0 streak days.
     */
    fun schoolPresetProfile(email: String): UserProfileEntity {
        val preset = AllowedAccounts.presetFor(email)
        val normalized = email.trim().lowercase()
        return UserProfileEntity(
            email = normalized,
            firstName = preset?.firstName ?: "Estudiant",
            lastName = preset?.lastName ?: "",
            birthDate = "",
            stage = "ESO",
            level = preset?.level ?: "4t d'ESO",
            school = preset?.school ?: "Institut Salvador Vilaseca (Reus)",
            schoolType = "Públic",
            community = "Catalunya",
            province = "Tarragona",
            comarca = "Baix Camp",
            municipality = "Reus",
            selectedSubjectsCsv = EducationCatalog.subjects.filter { !it.isOptative }.joinToString("|") { it.name },
            passwordHash = "",
            passwordSalt = "",
            streakDays = 0,
            points = 0,
            completedActivitiesToday = 0,
            dailyGoalTarget = 3,
            weeklyActivityCsv = "0,0,0,0,0,0,0",
            isPreseededSample = false,
            dailyStudyMinutes = 15,
            completedStudyDatesCsv = "",
            hiddenSubjectIdsCsv = ""
        )
    }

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
                extractedText = "TEMA — POLINOMIS: Suma de monomis semblants, identitats notables i regla de Ruffini.",
                sizeBytes = 640L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = true,
                createdAt = now - 2 * DAY_MS
            ),
            NoteDocumentEntity(
                userEmail = email,
                subjectId = "cat",
                topicName = "Pronoms febles",
                fileName = "Guia_Pronoms_Febles_mostra.txt",
                fileType = "TXT",
                localPath = null,
                extractedText = "PRONOMINALITZACIÓ: el/la/els/les (CD det), en/n' (CD indet), li/els (CI), ho (atribut), hi (lloc).",
                sizeBytes = 520L,
                isAiReadable = true,
                isSampleData = true,
                isBookmarked = false,
                createdAt = now - 1 * DAY_MS
            )
        )
    }

    fun initialTasksForReinaldo(now: Long = System.currentTimeMillis()): List<TaskEntity> = listOf(
        TaskEntity(
            userEmail = AllowedAccounts.REINALDO_EMAIL,
            subjectId = "math",
            title = "Exercicis de factorització (Ruffini)",
            description = "Resoldre les activitats de polinomis.",
            dueDateMillis = now + 1 * DAY_MS,
            priority = "Alta",
            status = "Pendent",
            isSampleData = true
        ),
        TaskEntity(
            userEmail = AllowedAccounts.REINALDO_EMAIL,
            subjectId = "soc",
            title = "Eix cronològic IGM",
            description = "Causes, fases principals i Tractat de Versalles.",
            dueDateMillis = now + 3 * DAY_MS,
            priority = "Mitjana",
            status = "En curs",
            isSampleData = true
        )
    )

    fun initialEventsForReinaldo(now: Long = System.currentTimeMillis()): List<CalendarEventEntity> = listOf(
        CalendarEventEntity(
            userEmail = AllowedAccounts.REINALDO_EMAIL,
            subjectId = "math",
            title = "Sessió d'estudi: Polinomis",
            description = "Repàs de 15 minuts.",
            type = "Estudi",
            dateMillis = now,
            timeLabel = "17:30",
            isSampleData = true
        ),
        CalendarEventEntity(
            userEmail = AllowedAccounts.REINALDO_EMAIL,
            subjectId = "soc",
            title = "Examen Primera Guerra Mundial",
            description = "Causes i Versalles.",
            type = "Examen",
            dateMillis = now + 4 * DAY_MS,
            timeLabel = "09:00",
            isSampleData = true
        )
    )

    fun initialTeacherMessages(email: String, now: Long = System.currentTimeMillis()): List<TeacherMessageEntity> =
        EducationCatalog.subjects.mapIndexed { idx, subj ->
            TeacherMessageEntity(
                userEmail = email,
                subjectId = subj.id,
                senderRole = "teacher",
                text = "Hola. Soc el/la ${subj.teacherRole} (${subj.teacherName}). Atenc dubtes de ${subj.name} de ${subj.officeHoursLabel()}.",
                isUnread = idx == 0,
                createdAt = now - (EducationCatalog.subjects.size - idx) * 3600_000L
            )
        }

    fun initialChallenges(email: String): List<ChallengeEntity> = listOf(
        ChallengeEntity(userEmail = email, period = "Diari", title = "Sessió de focus", description = "Completa els minuts d'estudi d'avui.", rewardPoints = 25, currentProgress = 0, targetProgress = 1, isClaimed = false),
        ChallengeEntity(userEmail = email, period = "Diari", title = "Supera un test", description = "+20 punts aprovant o +40 si fas un 100%.", rewardPoints = 20, currentProgress = 0, targetProgress = 1, isClaimed = false),
        ChallengeEntity(userEmail = email, period = "Setmanal", title = "Puja apunts al núvol", description = "Cada fitxer pujat i organitzat suma +10 punts.", rewardPoints = 10, currentProgress = 0, targetProgress = 3, isClaimed = false)
    )

    fun initialAchievements(email: String): List<AchievementEntity> = listOf(
        AchievementEntity(userEmail = email, code = "first_steps", title = "Inici a PiuApunts", description = "Has creat el teu compte i estàs llest per sumar punts.", iconKey = "star", isUnlocked = true),
        AchievementEntity(userEmail = email, code = "streak_5", title = "Ratxa de 5 dies", description = "Completa la teva sessió d'estudi 5 dies seguits.", iconKey = "fire", isUnlocked = false),
        AchievementEntity(userEmail = email, code = "notes_lover", title = "Arxiu complet", description = "Puja 5 fitxers d'apunts al núvol.", iconKey = "notes", isUnlocked = false),
        AchievementEntity(userEmail = email, code = "quiz_master", title = "Ple al test", description = "Treu un 100% en un qüestionari.", iconKey = "quiz", isUnlocked = false),
        AchievementEntity(userEmail = email, code = "duel_winner", title = "Campió/na de desafiaments", description = "Guanya un desafiament contra companys.", iconKey = "check", isUnlocked = false)
    )
}
