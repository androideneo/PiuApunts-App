package com.example.data.cloud

import android.util.Log
import com.example.data.model.AllowedAccounts
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

private const val EMAIL_AUTH_TAG = "EmailAuth"

class CloudEmailAuthException(
    val errorCode: String,
    val userMessage: String,
    cause: Throwable? = null
) : Exception(userMessage, cause)

private fun mapFirebaseEmailError(error: Throwable, isRegister: Boolean = false): CloudEmailAuthException {
    if (error is FirebaseAuthUserCollisionException) {
        return CloudEmailAuthException(
            errorCode = error.errorCode,
            userMessage = "Aquest correu electrònic ja té un compte al núvol. Inicia sessió amb la seva contrasenya o prem «Continua amb Google».",
            cause = error
        )
    }
    if (error is FirebaseAuthWeakPasswordException) {
        return CloudEmailAuthException(
            errorCode = error.errorCode,
            userMessage = "La contrasenya és massa feble. Fes servir almenys 6 caràcters.",
            cause = error
        )
    }
    if (error is FirebaseNetworkException) {
        return CloudEmailAuthException(
            errorCode = "NETWORK_ERROR",
            userMessage = "No hi ha connexió a internet. Comprova la xarxa i torna-ho a provar.",
            cause = error
        )
    }
    if (error is FirebaseAuthInvalidCredentialsException) {
        val code = error.errorCode
        val msg = when (code) {
            "ERROR_INVALID_EMAIL" -> "El format del correu electrònic no és vàlid."
            else -> "Correu o contrasenya de PiuApunts incorrectes. Si vas crear el compte amb Google, prem «Continua amb Google»."
        }
        return CloudEmailAuthException(errorCode = code, userMessage = msg, cause = error)
    }
    if (error is FirebaseAuthInvalidUserException) {
        return CloudEmailAuthException(
            errorCode = error.errorCode,
            userMessage = "Aquest compte no existeix al núvol. Prem «Registra't» per crear-lo o «Continua amb Google».",
            cause = error
        )
    }
    if (error is FirebaseAuthException) {
        val code = error.errorCode
        val msg = when (code) {
            "ERROR_OPERATION_NOT_ALLOWED" ->
                "L'accés amb correu i contrasenya encara no està activat al projecte de Firebase. Activa «Email/Password» a Firebase Console."
            "ERROR_TOO_MANY_REQUESTS" ->
                "Massa intents seguits. Espera uns minuts abans de tornar-ho a provar."
            "ERROR_USER_DISABLED" ->
                "Aquest compte està desactivat temporalment."
            else -> if (isRegister) {
                "No s'ha pogut crear el compte al núvol ($code). Torna-ho a provar."
            } else {
                "No s'ha pogut iniciar sessió ($code). Torna-ho a provar."
            }
        }
        return CloudEmailAuthException(errorCode = code, userMessage = msg, cause = error)
    }
    return CloudEmailAuthException(
        errorCode = "UNKNOWN",
        userMessage = if (isRegister) {
            "No s'ha pogut crear el compte al núvol. Torna-ho a provar."
        } else {
            "No s'ha pogut iniciar sessió. Torna-ho a provar."
        },
        cause = error
    )
}

suspend fun signInWithCloudEmail(email: String, password: String): Result<String> {
    return try {
        val result = Firebase.auth.signInWithEmailAndPassword(email.trim(), password).await()
        val uid = result.user?.uid
            ?: return Result.failure(
                CloudEmailAuthException("NO_UID", "No s'ha pogut obtenir la sessió de Firebase.")
            )
        Result.success(uid)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val mapped = mapFirebaseEmailError(e, isRegister = false)
        Log.w(EMAIL_AUTH_TAG, "Email sign-in failed: ${mapped.errorCode}")
        Result.failure(mapped)
    }
}

/**
 * For @savi.cat institutional accounts (which cannot verify via institute inbox):
 * validates the authorized password against SHA-256 and signs in or auto-provisions
 * the isolated Firebase Auth UID on first access.
 */
suspend fun signInOrProvisionSchoolAccount(email: String, password: String): Result<String> {
    val cleanEmail = email.trim().lowercase()
    if (!AllowedAccounts.isAuthorized(cleanEmail)) {
        return signInWithCloudEmail(cleanEmail, password)
    }
    if (!AllowedAccounts.matchesSchoolPassword(password)) {
        return Result.failure(
            CloudEmailAuthException(
                "INVALID_SCHOOL_PASS",
                "Contrasenya incorrecta per al compte d'institut @savi.cat."
            )
        )
    }
    val signInAttempt = try {
        val res = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
        val uid = res.user?.uid
        if (uid != null) return Result.success(uid)
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseAuthInvalidUserException) {
        null
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        // Newer Firebase Auth enumerates protection may return INVALID_LOGIN_CREDENTIALS on non-existent users.
        // Safely try creating once; if already exists with a user-changed password, collision error clarifies it.
        null
    } catch (e: Exception) {
        return Result.failure(mapFirebaseEmailError(e, isRegister = false))
    }

    if (signInAttempt != null) return Result.success(signInAttempt)

    return try {
        val created = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
        val uid = created.user?.uid
            ?: return Result.failure(CloudEmailAuthException("NO_UID", "No s'ha pogut crear la sessió de Firebase."))
        Result.success(uid)
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseAuthUserCollisionException) {
        Result.failure(
            CloudEmailAuthException(
                "ERROR_WRONG_PASSWORD",
                "La contrasenya d'aquest compte @savi.cat no coincideix.",
                e
            )
        )
    } catch (e: Exception) {
        Result.failure(mapFirebaseEmailError(e, isRegister = true))
    }
}

suspend fun registerWithCloudEmail(email: String, password: String): Result<String> {
    return try {
        val result = Firebase.auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val uid = result.user?.uid
            ?: return Result.failure(
                CloudEmailAuthException("NO_UID", "No s'ha pogut crear la sessió de Firebase.")
            )
        Result.success(uid)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val mapped = mapFirebaseEmailError(e, isRegister = true)
        Log.w(EMAIL_AUTH_TAG, "Email registration failed: ${mapped.errorCode}")
        Result.failure(mapped)
    }
}

suspend fun sendCloudPasswordReset(email: String): Result<Unit> {
    return try {
        Firebase.auth.sendPasswordResetEmail(email.trim()).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val mapped = mapFirebaseEmailError(e, isRegister = false)
        Log.w(EMAIL_AUTH_TAG, "Password reset failed: ${mapped.errorCode}")
        Result.failure(mapped)
    }
}

fun hasCloudPasswordProvider(): Boolean {
    val user = Firebase.auth.currentUser ?: return false
    return user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
}

suspend fun changeCloudPassword(currentPassword: String, newPassword: String): Result<String> {
    val user = Firebase.auth.currentUser
        ?: return Result.failure(CloudEmailAuthException("NO_CLOUD_USER", "No hi ha sessió iniciada al núvol."))
    val email = user.email.orEmpty().trim()
    if (email.isBlank()) {
        return Result.failure(CloudEmailAuthException("NO_EMAIL", "No s'ha trobat el correu del compte."))
    }
    if (newPassword.length < 6) {
        return Result.failure(CloudEmailAuthException("WEAK_PASSWORD", "La nova contrasenya ha de tenir almenys 6 caràcters."))
    }
    return try {
        val hasPwd = user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
        if (hasPwd) {
            if (currentPassword.isBlank()) {
                return Result.failure(CloudEmailAuthException("EMPTY_CURRENT", "Introdueix la contrasenya actual."))
            }
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
            user.updatePassword(newPassword).await()
            Result.success("Contrasenya de PiuApunts actualitzada al núvol i al dispositiu!")
        } else {
            val credential = EmailAuthProvider.getCredential(email, newPassword)
            user.linkWithCredential(credential).await()
            Result.success("Contrasenya de PiuApunts creada i vinculada al teu compte!")
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseAuthRecentLoginRequiredException) {
        Result.failure(
            CloudEmailAuthException(
                "RECENT_LOGIN_REQUIRED",
                "Per seguretat, tanca sessió i torna a iniciar-la abans de crear o canviar la contrasenya.",
                e
            )
        )
    } catch (e: Exception) {
        val mapped = mapFirebaseEmailError(e, isRegister = false)
        Log.w(EMAIL_AUTH_TAG, "Password change failed: ${mapped.errorCode}")
        Result.failure(mapped)
    }
}
