package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.model.AllowedAccounts
import com.example.data.model.MascotCatalog
import com.example.data.model.QuizQuestion
import com.example.data.model.hashEmailForDirectory
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CloudSocialRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth get() = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Cal iniciar la sessió abans d'accedir al núvol.")

    private fun <T> Flow<T>.guardFirestoreErrors(
        uid: String,
        operation: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = extractFirestoreError(error)
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // ---- 1. User Account & Public Directory ----

    suspend fun getMyAccount(): Result<CloudUserAccount?> {
        val uid = auth.currentUser?.uid ?: return Result.success(null)
        val path = "users/$uid"
        return try {
            val snap = db.collection("users").document(uid).get().await()
            val account = if (snap.exists()) {
                snap.toObject(CloudUserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                null
            }
            Result.success(account)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun upsertUserAccountAndPublicProfile(
        email: String,
        firstName: String,
        lastName: String,
        level: String,
        school: String,
        municipality: String,
        comarca: String,
        schoolLocation: String = "",
        languageCode: String = "ca",
        lastActiveDateKey: String = "",
        selectedSubjectsCsv: String,
        hiddenSubjectIdsCsv: String = "",
        dailyStudyMinutes: Int = 15,
        completedStudyDatesCsv: String = "",
        streakFreezers: Int = 0,
        unlockedMascotIdsCsv: String = "",
        equippedMascotId: String = MascotCatalog.DEFAULT_MASCOT_ID,
        purchasedColorHexesCsv: String = "#FFFFFF",
        mascotBlendHex: String = "#FFFFFF",
        points: Int,
        streakDays: Int,
        completedActivitiesToday: Int,
        dailyGoalTarget: Int,
        weeklyActivityCsv: String,
        isNewAccount: Boolean
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanFirst = firstName.trim().ifBlank { "Estudiant" }.take(80)
            val cleanLast = lastName.trim().take(80)
            val displayName = "$cleanFirst $cleanLast".trim().take(120)
            val cleanLevel = level.trim().ifBlank { "4t d'ESO" }.take(80)
            val cleanSchool = school.trim().ifBlank { "Institut Salvador Vilaseca (Reus)" }.take(160)
            val cleanEmail = email.trim().ifBlank { auth.currentUser?.email.orEmpty() }.take(200)
            val cleanLocation = schoolLocation.trim().take(200)
            val cleanLang = languageCode.trim().lowercase().take(10).ifBlank { "ca" }
            val cleanDateKey = lastActiveDateKey.trim().take(20)
            val safeMascot = MascotCatalog.normalizeId(equippedMascotId).take(40)
            val safeBlend = MascotCatalog.normalizeHex(mascotBlendHex).take(12)

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val existing = userRef.get().await()
            if (!existing.exists() || (isNewAccount && !existing.exists())) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "email" to cleanEmail,
                    "firstName" to cleanFirst,
                    "lastName" to cleanLast,
                    "displayName" to displayName,
                    "level" to cleanLevel,
                    "school" to cleanSchool,
                    "municipality" to municipality.trim().take(120),
                    "comarca" to comarca.trim().take(120),
                    "schoolLocation" to cleanLocation,
                    "languageCode" to cleanLang,
                    "lastActiveDateKey" to cleanDateKey,
                    "selectedSubjectsCsv" to selectedSubjectsCsv.take(2000),
                    "hiddenSubjectIdsCsv" to hiddenSubjectIdsCsv.take(1000),
                    "dailyStudyMinutes" to dailyStudyMinutes.coerceIn(5, 360),
                    "completedStudyDatesCsv" to completedStudyDatesCsv.take(8000),
                    "streakFreezers" to streakFreezers.coerceIn(0, 99),
                    "unlockedMascotIdsCsv" to unlockedMascotIdsCsv.take(500),
                    "equippedMascotId" to safeMascot,
                    "purchasedColorHexesCsv" to purchasedColorHexesCsv.take(2000),
                    "mascotBlendHex" to safeBlend,
                    "points" to points.coerceIn(0, 1_000_000),
                    "streakDays" to streakDays.coerceIn(0, 10_000),
                    "completedActivitiesToday" to completedActivitiesToday.coerceIn(0, 500),
                    "dailyGoalTarget" to dailyGoalTarget.coerceIn(1, 50),
                    "weeklyActivityCsv" to weeklyActivityCsv.take(200),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "firstName" to cleanFirst,
                    "lastName" to cleanLast,
                    "displayName" to displayName,
                    "level" to cleanLevel,
                    "school" to cleanSchool,
                    "municipality" to municipality.trim().take(120),
                    "comarca" to comarca.trim().take(120),
                    "schoolLocation" to cleanLocation,
                    "languageCode" to cleanLang,
                    "lastActiveDateKey" to cleanDateKey,
                    "selectedSubjectsCsv" to selectedSubjectsCsv.take(2000),
                    "hiddenSubjectIdsCsv" to hiddenSubjectIdsCsv.take(1000),
                    "dailyStudyMinutes" to dailyStudyMinutes.coerceIn(5, 360),
                    "completedStudyDatesCsv" to completedStudyDatesCsv.take(8000),
                    "streakFreezers" to streakFreezers.coerceIn(0, 99),
                    "unlockedMascotIdsCsv" to unlockedMascotIdsCsv.take(500),
                    "equippedMascotId" to safeMascot,
                    "purchasedColorHexesCsv" to purchasedColorHexesCsv.take(2000),
                    "mascotBlendHex" to safeBlend,
                    "points" to points.coerceIn(0, 1_000_000),
                    "streakDays" to streakDays.coerceIn(0, 10_000),
                    "completedActivitiesToday" to completedActivitiesToday.coerceIn(0, 500),
                    "dailyGoalTarget" to dailyGoalTarget.coerceIn(1, 50),
                    "weeklyActivityCsv" to weeklyActivityCsv.take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.update(updatePayload).await()
            }

            val publicRef = db.collection("publicProfiles").document(uid)
            path = publicRef.path
            val publicExisting = publicRef.get().await()
            val publicPayload = mapOf(
                "userId" to uid,
                "displayName" to displayName,
                "initials" to computeInitials(displayName),
                "level" to cleanLevel,
                "school" to cleanSchool,
                "mascotId" to safeMascot,
                "mascotBlendHex" to safeBlend,
                "points" to points.coerceIn(0, 1_000_000),
                "streakDays" to streakDays.coerceIn(0, 10_000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!publicExisting.exists()) {
                publicRef.set(publicPayload).await()
            } else {
                publicRef.update(publicPayload.filterKeys { it != "userId" }).await()
            }

            if (cleanEmail.contains("@")) {
                upsertEmailDirectoryEntry(
                    uid = uid,
                    email = cleanEmail,
                    displayName = displayName,
                    level = cleanLevel,
                    school = cleanSchool,
                    mascotId = safeMascot,
                    mascotBlendHex = safeBlend
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun upsertEmailDirectoryEntry(
        uid: String,
        email: String,
        displayName: String,
        level: String,
        school: String,
        mascotId: String,
        mascotBlendHex: String
    ) {
        val hash = hashEmailForDirectory(email)
        val ref = db.collection("emailDirectory").document(hash)
        val payload = mapOf(
            "userId" to uid,
            "displayName" to displayName.trim().ifBlank { "Estudiant" }.take(120),
            "initials" to computeInitials(displayName),
            "level" to level.trim().ifBlank { "4t d'ESO" }.take(80),
            "school" to school.trim().ifBlank { "PiuApunts" }.take(160),
            "mascotId" to MascotCatalog.normalizeId(mascotId).take(40),
            "mascotBlendHex" to MascotCatalog.normalizeHex(mascotBlendHex).take(12),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        runCatching { ref.set(payload).await() }
    }

    /**
     * Automatically links default @savi.cat peers (Eric, Reinaldo, Alitson excluding self)
     * whenever any of them has activated their cloud account, and auto-accepts requests from @savi.cat peers.
     */
    suspend fun ensureDefaultSaviPeersLinked(myEmail: String, myName: String) {
        val uid = auth.currentUser?.uid ?: return
        val corePeers = AllowedAccounts.defaultPeersExcluding(myEmail)
        for (peer in corePeers) {
            val dirEntry = runCatching {
                val hash = hashEmailForDirectory(peer.email)
                val snap = db.collection("emailDirectory").document(hash).get().await()
                if (snap.exists()) snap.toObject(EmailDirectoryDoc::class.java) else null
            }.getOrNull() ?: continue

            if (dirEntry.userId.isBlank() || dirEntry.userId == uid) continue
            val reqId = buildFriendRequestId(uid, dirEntry.userId)
            val reqRef = db.collection("friendRequests").document(reqId)
            val existing = runCatching { reqRef.get().await() }.getOrNull()
            if (existing == null || !existing.exists()) {
                val payload = mapOf(
                    "fromUid" to uid,
                    "fromName" to myName.trim().ifBlank { "Estudiant" }.take(120),
                    "toUid" to dirEntry.userId,
                    "toName" to dirEntry.displayName.trim().ifBlank { peer.displayName }.take(120),
                    "memberUids" to listOf(uid, dirEntry.userId).sorted(),
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                runCatching { reqRef.set(payload).await() }
            } else if (existing.getString("status") == "pending" && existing.getString("toUid") == uid) {
                runCatching {
                    reqRef.update(
                        mapOf(
                            "status" to "accepted",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
        }
    }

    suspend fun syncStudyAndMascotState(
        mascotId: String,
        unlockedMascotIdsCsv: String,
        blendHex: String,
        purchasedColorHexesCsv: String,
        streakFreezers: Int,
        dailyStudyMinutes: Int,
        completedStudyDatesCsv: String,
        hiddenSubjectIdsCsv: String,
        displayName: String,
        level: String,
        school: String,
        email: String
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val safeMascot = MascotCatalog.normalizeId(mascotId).take(40)
            val safeHex = MascotCatalog.normalizeHex(blendHex).take(12)
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                userRef.update(
                    mapOf(
                        "equippedMascotId" to safeMascot,
                        "unlockedMascotIdsCsv" to unlockedMascotIdsCsv.take(500),
                        "mascotBlendHex" to safeHex,
                        "purchasedColorHexesCsv" to purchasedColorHexesCsv.take(2000),
                        "streakFreezers" to streakFreezers.coerceIn(0, 99),
                        "dailyStudyMinutes" to dailyStudyMinutes.coerceIn(5, 360),
                        "completedStudyDatesCsv" to completedStudyDatesCsv.take(8000),
                        "hiddenSubjectIdsCsv" to hiddenSubjectIdsCsv.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val pubRef = db.collection("publicProfiles").document(uid)
            path = pubRef.path
            val pubSnap = pubRef.get().await()
            if (pubSnap.exists()) {
                pubRef.update(
                    mapOf(
                        "mascotId" to safeMascot,
                        "mascotBlendHex" to safeHex,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val cleanEmail = email.trim().ifBlank { auth.currentUser?.email.orEmpty() }
            if (cleanEmail.contains("@")) {
                upsertEmailDirectoryEntry(
                    uid = uid,
                    email = cleanEmail,
                    displayName = displayName,
                    level = level,
                    school = school,
                    mascotId = safeMascot,
                    mascotBlendHex = safeHex
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun findPeerByEmail(email: String): Result<EmailDirectoryDoc?> {
        val normalized = email.trim().lowercase()
        if (!normalized.contains("@") || normalized.length < 5) {
            return Result.failure(IllegalArgumentException("Introdueix un correu electrònic vàlid."))
        }
        val hash = hashEmailForDirectory(normalized)
        val path = "emailDirectory/$hash"
        return try {
            requireUserId()
            val snap = db.collection("emailDirectory").document(hash).get().await()
            val entry = if (snap.exists()) {
                snap.toObject(EmailDirectoryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else null
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun syncProgress(
        points: Int,
        streakDays: Int,
        completedActivitiesToday: Int,
        weeklyActivityCsv: String,
        lastActiveDateKey: String = ""
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()
            if (userSnap.exists()) {
                val updates = buildMap<String, Any> {
                    put("points", points.coerceIn(0, 1_000_000))
                    put("streakDays", streakDays.coerceIn(0, 10_000))
                    put("completedActivitiesToday", completedActivitiesToday.coerceIn(0, 500))
                    put("weeklyActivityCsv", weeklyActivityCsv.take(200))
                    if (lastActiveDateKey.isNotBlank()) {
                        put("lastActiveDateKey", lastActiveDateKey.trim().take(20))
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                userRef.update(updates).await()
            }
            val pubRef = db.collection("publicProfiles").document(uid)
            path = pubRef.path
            val pubSnap = pubRef.get().await()
            if (pubSnap.exists()) {
                pubRef.update(
                    mapOf(
                        "points" to points.coerceIn(0, 1_000_000),
                        "streakDays" to streakDays.coerceIn(0, 10_000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncLanguageCode(languageCode: String): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val snap = userRef.get().await()
            if (snap.exists()) {
                userRef.update(
                    mapOf(
                        "languageCode" to languageCode.trim().lowercase().take(10).ifBlank { "ca" },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- 1b. Cloud-Synced Notes, Artifacts, Subjects, Tasks, Calendar, Teacher Chat, AI History ----

    fun observeMyAiMessages(): Flow<List<CloudAiMessageDoc>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/aiMessages"
        emitAll(
            db.collection("users").document(uid).collection("aiMessages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudAiMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAtMs }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveCloudAiMessage(
        messageId: String,
        conversationId: String,
        conversationTitle: String,
        subjectId: String,
        topicName: String,
        role: String,
        content: String,
        sourceDocName: String?,
        usedDeepThinking: Boolean,
        createdAtMs: Long
    ): Result<Unit> {
        var path = "users/unknown/aiMessages"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val safeMsgId = messageId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "msg_$createdAtMs" }
            val safeConvId = conversationId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "conv_default" }
            val ref = db.collection("users").document(uid).collection("aiMessages").document(safeMsgId)
            path = ref.path
            val payload = buildMap<String, Any> {
                put("conversationId", safeConvId)
                put("conversationTitle", conversationTitle.trim().ifBlank { "Conversa" }.take(120))
                put("subjectId", subjectId.trim().ifBlank { "math" }.take(40))
                put("topicName", topicName.trim().ifBlank { "General" }.take(120))
                put("role", if (role == "assistant") "assistant" else "user")
                put("content", content.trim().ifBlank { " " }.take(16_000))
                if (!sourceDocName.isNullOrBlank()) put("sourceDocName", sourceDocName.take(200))
                put("usedDeepThinking", usedDeepThinking)
                put("createdAtMs", createdAtMs.coerceAtLeast(0L))
                put("createdAt", FieldValue.serverTimestamp())
            }
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudConversation(conversationId: String): Result<Unit> {
        var path = "users/unknown/aiMessages"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            val safeConvId = conversationId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val col = db.collection("users").document(uid).collection("aiMessages")
            path = col.path
            val snap = col.whereEqualTo("conversationId", safeConvId).get().await()
            snap.documents.forEach { it.reference.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCloudNote(
        noteId: String,
        subjectId: String,
        topicName: String,
        fileName: String,
        fileType: String,
        extractedText: String,
        sizeBytes: Long,
        isBookmarked: Boolean,
        createdAtMs: Long
    ) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = noteId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("notes").document(safeId).set(
                mapOf(
                    "subjectId" to subjectId.take(64).ifBlank { "math" },
                    "topicName" to topicName.take(120).ifBlank { "General" },
                    "fileName" to fileName.take(200).ifBlank { "Apunts.txt" },
                    "fileType" to fileType.take(20).ifBlank { "TXT" },
                    "extractedText" to extractedText.take(20_000),
                    "sizeBytes" to sizeBytes.coerceIn(0L, 50_000_000L),
                    "isBookmarked" to isBookmarked,
                    "createdAtMs" to createdAtMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun getMyCloudNotes(): List<CloudNoteDoc> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return runCatching {
            db.collection("users").document(uid).collection("notes").get().await()
                .toObjects(CloudNoteDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrDefault(emptyList())
    }

    suspend fun saveCloudStudyArtifact(
        artifactId: String,
        subjectId: String,
        topicName: String,
        artifactType: String,
        title: String,
        contentJson: String,
        updatedAtMs: Long
    ) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = artifactId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("studyArtifacts").document(safeId).set(
                mapOf(
                    "subjectId" to subjectId.take(64).ifBlank { "math" },
                    "topicName" to topicName.take(120).ifBlank { "General" },
                    "artifactType" to artifactType,
                    "title" to title.take(160).ifBlank { "Recurs d'estudi" },
                    "contentJson" to contentJson.take(32_000).ifBlank { "[]" },
                    "updatedAtMs" to updatedAtMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun getMyCloudStudyArtifacts(): List<CloudStudyArtifactDoc> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return runCatching {
            db.collection("users").document(uid).collection("studyArtifacts").get().await()
                .toObjects(CloudStudyArtifactDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrDefault(emptyList())
    }

    suspend fun saveCloudCustomSubject(
        subjectId: String,
        name: String,
        shortName: String,
        colorHex: String,
        topicsCsv: String,
        createdAtMs: Long
    ) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = subjectId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        runCatching {
            db.collection("users").document(uid).collection("customSubjects").document(safeId).set(
                mapOf(
                    "subjectId" to safeId,
                    "name" to name.take(80).ifBlank { "Assignatura" },
                    "shortName" to shortName.take(24).ifBlank { "Matèria" },
                    "colorHex" to colorHex.take(12).ifBlank { "#55B8A7" },
                    "topicsCsv" to topicsCsv.take(2000),
                    "createdAtMs" to createdAtMs.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun getMyCloudCustomSubjects(): List<CloudCustomSubjectDoc> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return runCatching {
            db.collection("users").document(uid).collection("customSubjects").get().await()
                .toObjects(CloudCustomSubjectDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrDefault(emptyList())
    }

    suspend fun saveCloudTask(
        taskId: String,
        subjectId: String,
        title: String,
        description: String,
        dueDateMillis: Long,
        priority: String,
        status: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = taskId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("tasks").document(safeId).set(
                mapOf(
                    "subjectId" to subjectId.take(64),
                    "title" to title.take(160).ifBlank { "Tasca" },
                    "description" to description.take(2000),
                    "dueDateMillis" to dueDateMillis.coerceAtLeast(0L),
                    "priority" to priority.take(32),
                    "status" to status.take(32),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun getMyCloudTasks(): List<CloudTaskDoc> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return runCatching {
            db.collection("users").document(uid).collection("tasks").get().await()
                .toObjects(CloudTaskDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrDefault(emptyList())
    }

    suspend fun saveCloudCalendarEvent(
        eventId: String,
        subjectId: String,
        title: String,
        description: String,
        eventType: String,
        dateMillis: Long,
        timeLabel: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = eventId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("calendarEvents").document(safeId).set(
                mapOf(
                    "subjectId" to subjectId.take(64),
                    "title" to title.take(160).ifBlank { "Esdeveniment" },
                    "description" to description.take(2000),
                    "eventType" to eventType.take(32),
                    "dateMillis" to dateMillis.coerceAtLeast(0L),
                    "timeLabel" to timeLabel.take(20),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun getMyCloudCalendarEvents(): List<CloudCalendarEventDoc> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return runCatching {
            db.collection("users").document(uid).collection("calendarEvents").get().await()
                .toObjects(CloudCalendarEventDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrDefault(emptyList())
    }

    suspend fun saveCloudTeacherMessage(
        messageId: String,
        subjectId: String,
        senderRole: String,
        text: String,
        createdAtMs: Long
    ) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = messageId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("teacherMessages").document(safeId).set(
                mapOf(
                    "subjectId" to subjectId.take(64),
                    "senderRole" to if (senderRole == "student") "student" else "teacher",
                    "text" to text.take(4000).ifBlank { " " },
                    "createdAtMs" to createdAtMs.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun getMyCloudTeacherMessages(): List<CloudTeacherMessageDoc> {
        val uid = auth.currentUser?.uid ?: return emptyList()
        return runCatching {
            db.collection("users").document(uid).collection("teacherMessages").get().await()
                .toObjects(CloudTeacherMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrDefault(emptyList())
    }

    suspend fun deleteCloudNote(noteId: String) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = noteId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("notes").document(safeId).delete().await()
        }
    }

    suspend fun deleteCloudStudyArtifact(artifactId: String) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = artifactId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("studyArtifacts").document(safeId).delete().await()
        }
    }

    suspend fun deleteCloudCustomSubject(subjectId: String) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = subjectId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        runCatching {
            db.collection("users").document(uid).collection("customSubjects").document(safeId).delete().await()
        }
    }

    suspend fun deleteCloudTask(taskId: String) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = taskId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("tasks").document(safeId).delete().await()
        }
    }

    suspend fun deleteCloudCalendarEvent(eventId: String) {
        val uid = auth.currentUser?.uid ?: return
        val safeId = eventId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        runCatching {
            db.collection("users").document(uid).collection("calendarEvents").document(safeId).delete().await()
        }
    }

    fun observePublicProfiles(): Flow<List<PublicProfile>> = flow {
        val uid = requireUserId()
        val path = "publicProfiles"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.points }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    // ---- 2. Friend Requests & Classmate List ----

    fun observeFriendRequests(): Flow<List<FriendRequestDoc>> = flow {
        val uid = requireUserId()
        val path = "friendRequests"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FriendRequestDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendFriendRequest(
        fromName: String,
        target: PublicProfile
    ): Result<Unit> {
        var path = "friendRequests"
        return try {
            val uid = requireUserId()
            require(target.userId.isNotBlank() && target.userId != uid) { "Destinatari invàlid." }
            val reqId = buildFriendRequestId(uid, target.userId)
            val docRef = db.collection("friendRequests").document(reqId)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val payload = mapOf(
                "fromUid" to uid,
                "fromName" to fromName.trim().ifBlank { "Estudiant" }.take(120),
                "toUid" to target.userId,
                "toName" to target.displayName.trim().ifBlank { "Company/a" }.take(120),
                "memberUids" to listOf(uid, target.userId).sorted(),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondFriendRequest(requestId: String, accept: Boolean): Result<Unit> {
        var path = "friendRequests/$requestId"
        return try {
            requireUserId()
            require(requestId.isNotBlank()) { "ID de sol·licitud invàlid." }
            val docRef = db.collection("friendRequests").document(requestId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to if (accept) "accepted" else "declined",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriendship(requestId: String): Result<Unit> {
        var path = "friendRequests/$requestId"
        return try {
            requireUserId()
            val docRef = db.collection("friendRequests").document(requestId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // ---- 3. Daily AI Challenge & Leaderboard ----

    fun observeDailyChallenge(dateKey: String): Flow<DailyChallengeDoc?> = flow {
        val uid = requireUserId()
        val path = "dailyChallenges/$dateKey"
        emitAll(
            db.collection("dailyChallenges").document(dateKey)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(DailyChallengeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .guardFirestoreErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun saveDailyChallenge(
        dateKey: String,
        subjectId: String,
        topicTitle: String,
        questions: List<QuizQuestion>
    ): Result<Unit> {
        var path = "dailyChallenges/$dateKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("dailyChallenges").document(dateKey)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val payload = mapOf(
                "dateKey" to dateKey,
                "subjectId" to subjectId.take(40),
                "topicTitle" to topicTitle.take(160),
                "createdByUid" to uid,
                "questions" to questions.take(10).map { it.toFirestoreMap() },
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeDailySubmissions(dateKey: String): Flow<List<DailySubmissionDoc>> = flow {
        val uid = requireUserId()
        val path = "dailyChallenges/$dateKey/submissions"
        emitAll(
            db.collection("dailyChallenges").document(dateKey)
                .collection("submissions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailySubmissionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<DailySubmissionDoc> { it.score }.thenBy { it.timeSec })
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitDailyChallengeScore(
        dateKey: String,
        displayName: String,
        score: Int,
        total: Int,
        timeSec: Int
    ): Result<Unit> {
        var path = "dailyChallenges/$dateKey/submissions/unknown"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("dailyChallenges").document(dateKey)
                .collection("submissions").document(uid)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(Unit)
            }
            val safeTotal = total.coerceIn(1, 20)
            val payload = mapOf(
                "dateKey" to dateKey,
                "userId" to uid,
                "displayName" to displayName.trim().ifBlank { "Estudiant" }.take(120),
                "score" to score.coerceIn(0, safeTotal),
                "total" to safeTotal,
                "timeSec" to timeSec.coerceIn(0, 7200),
                "submittedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // ---- 4. Real-Time Multiplayer Friend Challenges (2..12 participants) ----

    fun observeMyChallenges(): Flow<List<CloudChallengeDoc>> = flow {
        val uid = requireUserId()
        val path = "challenges"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(CloudChallengeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createFriendChallenge(
        creatorName: String,
        opponent: PublicProfile,
        subjectId: String,
        topicTitle: String,
        questions: List<QuizQuestion>,
        challengeDateKey: String = ""
    ): Result<String> {
        var path = "challenges"
        return try {
            val uid = requireUserId()
            require(opponent.userId.isNotBlank() && opponent.userId != uid) { "Rival invàlid." }
            require(questions.isNotEmpty()) { "Cal tenir almenys una pregunta." }
            val safeCreator = creatorName.trim().ifBlank { "Estudiant" }.take(120)
            val safeOpponent = opponent.displayName.trim().ifBlank { "Company/a" }.take(120)
            val docRef = db.collection("challenges").document()
            path = docRef.path
            val payload = mapOf(
                "creatorId" to uid,
                "creatorName" to safeCreator,
                "opponentId" to opponent.userId,
                "opponentName" to safeOpponent,
                "memberUids" to listOf(uid, opponent.userId).sorted(),
                "participantStates" to mapOf(
                    uid to mapOf("uid" to uid, "displayName" to safeCreator, "completed" to 0, "correct" to 0, "timeSec" to 0, "finished" to false),
                    opponent.userId to mapOf("uid" to opponent.userId, "displayName" to safeOpponent, "completed" to 0, "correct" to 0, "timeSec" to 0, "finished" to false)
                ),
                "subjectId" to subjectId.take(64),
                "topicTitle" to topicTitle.take(160),
                "challengeDateKey" to challengeDateKey.take(20),
                "isOpenInvite" to false,
                "questions" to questions.take(10).map { it.toFirestoreMap() },
                "status" to "pending",
                "creatorCompleted" to 0,
                "creatorCorrect" to 0,
                "creatorTimeSec" to 0,
                "creatorFinished" to false,
                "opponentCompleted" to 0,
                "opponentCorrect" to 0,
                "opponentTimeSec" to 0,
                "opponentFinished" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun createOpenInviteChallenge(
        creatorName: String,
        subjectId: String,
        topicTitle: String,
        questions: List<QuizQuestion>,
        challengeDateKey: String = ""
    ): Result<String> {
        var path = "challenges"
        return try {
            val uid = requireUserId()
            require(questions.isNotEmpty()) { "Cal tenir almenys una pregunta." }
            val safeCreator = creatorName.trim().ifBlank { "Estudiant" }.take(120)
            val docRef = db.collection("challenges").document()
            path = docRef.path
            val payload = mapOf(
                "creatorId" to uid,
                "creatorName" to safeCreator,
                "opponentId" to "open",
                "opponentName" to "Obert per enllaç",
                "memberUids" to listOf(uid, "open"),
                "participantStates" to mapOf(
                    uid to mapOf("uid" to uid, "displayName" to safeCreator, "completed" to 0, "correct" to 0, "timeSec" to 0, "finished" to false)
                ),
                "subjectId" to subjectId.take(64),
                "topicTitle" to topicTitle.take(160),
                "challengeDateKey" to challengeDateKey.take(20),
                "isOpenInvite" to true,
                "questions" to questions.take(10).map { it.toFirestoreMap() },
                "status" to "pending",
                "creatorCompleted" to 0,
                "creatorCorrect" to 0,
                "creatorTimeSec" to 0,
                "creatorFinished" to false,
                "opponentCompleted" to 0,
                "opponentCorrect" to 0,
                "opponentTimeSec" to 0,
                "opponentFinished" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinOrFetchChallengeById(
        challengeId: String,
        myName: String
    ): Result<CloudChallengeDoc> {
        val cleanId = challengeId.trim()
        var path = "challenges/$cleanId"
        return try {
            val uid = requireUserId()
            require(cleanId.isNotBlank()) { "Enllaç de repte invàlid." }
            val docRef = db.collection("challenges").document(cleanId)
            path = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No s'ha trobat aquest repte."))
            }
            val ch = snap.toObject(CloudChallengeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalArgumentException("Dades del repte invàlides."))
            if (ch.isOpenInvite && ch.creatorId != uid && uid !in ch.memberUids && ch.status !in listOf("finished", "declined")) {
                val safeName = myName.trim().ifBlank { "Estudiant" }.take(120)
                val newMembers = (ch.memberUids.filter { it != "open" } + uid).distinct().sorted().take(12)
                val nextOpponentId = if (ch.opponentId == "open") uid else ch.opponentId
                val nextOpponentName = if (ch.opponentId == "open") safeName else ch.opponentName
                val updatedStates = ch.participantStates.toMutableMap().apply {
                    put(uid, mapOf("uid" to uid, "displayName" to safeName, "completed" to 0, "correct" to 0, "timeSec" to 0, "finished" to false))
                }
                docRef.update(
                    mapOf(
                        "opponentId" to nextOpponentId,
                        "opponentName" to nextOpponentName,
                        "memberUids" to newMembers,
                        "participantStates" to updatedStates,
                        "status" to "active",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                return Result.success(
                    ch.copy(
                        opponentId = nextOpponentId,
                        opponentName = nextOpponentName,
                        memberUids = newMembers,
                        participantStates = updatedStates,
                        status = "active"
                    )
                )
            }
            Result.success(ch)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToChallengeInvite(challengeId: String, accept: Boolean): Result<Unit> {
        var path = "challenges/$challengeId"
        return try {
            requireUserId()
            val docRef = db.collection("challenges").document(challengeId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "status" to if (accept) "active" else "declined",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMyChallengeProgress(
        challenge: CloudChallengeDoc,
        myName: String,
        completed: Int,
        correct: Int,
        timeSec: Int,
        finished: Boolean
    ): Result<Unit> {
        var path = "challenges/${challenge.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("challenges").document(challenge.id)
            path = docRef.path
            val isCreator = challenge.creatorId == uid
            val maxQ = challenge.questions.size.coerceAtLeast(1)
            val safeCompleted = completed.coerceIn(0, maxQ)
            val safeCorrect = correct.coerceIn(0, safeCompleted)
            val safeTime = timeSec.coerceIn(0, 7200)
            val safeName = myName.trim().ifBlank { "Estudiant" }.take(120)

            val updatedStates = challenge.participantStates.toMutableMap()
            updatedStates[uid] = mapOf(
                "uid" to uid,
                "displayName" to safeName,
                "completed" to safeCompleted,
                "correct" to safeCorrect,
                "timeSec" to safeTime,
                "finished" to finished
            )

            val realMembers = challenge.realParticipantUids()
            val allDone = realMembers.size >= 2 && realMembers.all { mUid ->
                if (mUid == uid) finished else (updatedStates[mUid]?.get("finished") as? Boolean) == true
            }
            val nextStatus = if (allDone || (finished && (if (isCreator) challenge.opponentFinished else challenge.creatorFinished) && realMembers.size <= 2)) {
                "finished"
            } else {
                "active"
            }

            val payload = if (isCreator) {
                mapOf(
                    "creatorCompleted" to safeCompleted,
                    "creatorCorrect" to safeCorrect,
                    "creatorTimeSec" to safeTime,
                    "creatorFinished" to finished,
                    "participantStates" to updatedStates,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "opponentCompleted" to safeCompleted,
                    "opponentCorrect" to safeCorrect,
                    "opponentTimeSec" to safeTime,
                    "opponentFinished" to finished,
                    "participantStates" to updatedStates,
                    "status" to nextStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // ---- 5. Direct Chat & Small Inline File/Image Sharing ----

    fun observeMyChatRooms(): Flow<List<ChatRoomDoc>> = flow {
        val uid = requireUserId()
        val path = "chats"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeChatMessages(chatId: String): Flow<List<ChatMessageDoc>> = flow {
        val uid = requireUserId()
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .guardFirestoreErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendChatMessage(
        myName: String,
        peerUid: String,
        peerName: String,
        text: String,
        messageType: String = "text",
        attachmentName: String? = null,
        attachmentMimeType: String? = null,
        attachmentSizeBytes: Int? = null,
        attachmentDataBase64: String? = null,
        challengeId: String? = null
    ): Result<String> {
        var path = "chats"
        return try {
            val uid = requireUserId()
            require(peerUid.isNotBlank() && peerUid != uid) { "Destinatari invàlid." }
            val chatId = buildChatId(uid, peerUid)
            val members = listOf(uid, peerUid).sorted()
            val cleanMyName = myName.trim().ifBlank { "Estudiant" }.take(120)
            val cleanPeerName = peerName.trim().ifBlank { "Company/a" }.take(120)
            val preview = when (messageType) {
                "image" -> "Imatge: ${attachmentName ?: "foto"}"
                "file" -> "Fitxer: ${attachmentName ?: "document"}"
                "challenge_invite" -> "Invitació a desafiament: ${text.take(60)}"
                else -> text.trim()
            }.take(300)

            val roomRef = db.collection("chats").document(chatId)
            path = roomRef.path
            val existingRoom = roomRef.get().await()
            if (!existingRoom.exists()) {
                val roomPayload = mapOf(
                    "memberUids" to members,
                    "memberNames" to mapOf(uid to cleanMyName, peerUid to cleanPeerName),
                    "lastMessage" to preview,
                    "lastMessageSenderId" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                roomRef.set(roomPayload).await()
            } else {
                roomRef.update(
                    mapOf(
                        "lastMessage" to preview,
                        "lastMessageSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val msgRef = roomRef.collection("messages").document()
            path = msgRef.path
            val msgPayload = buildMap<String, Any?> {
                put("memberUids", members)
                put("senderId", uid)
                put("senderName", cleanMyName)
                put("text", text.trim().take(2000))
                put("messageType", messageType)
                if (!attachmentName.isNullOrBlank()) put("attachmentName", attachmentName.take(160))
                if (!attachmentMimeType.isNullOrBlank()) put("attachmentMimeType", attachmentMimeType.take(120))
                if (attachmentSizeBytes != null && attachmentSizeBytes >= 0) put("attachmentSizeBytes", attachmentSizeBytes.coerceAtMost(500_000))
                if (!attachmentDataBase64.isNullOrBlank()) put("attachmentDataBase64", attachmentDataBase64)
                if (!challengeId.isNullOrBlank()) put("challengeId", challengeId.take(128))
                put("createdAt", FieldValue.serverTimestamp())
            }.filterValues { it != null }

            msgRef.set(msgPayload).await()
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
