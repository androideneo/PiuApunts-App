package com.example.data.cloud

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.SecureRandom

data class EmailVerificationDispatchResult(
    val usedSixDigitCode: Boolean,
    val deliveryInfoMessage: String
)

/**
 * Dispatches account verification emails from "PiuApunts" with a Steam-inspired dark slate
 * HTML template and the PiuApunts emblem.
 *
 * Uses BuildConfig.PIU_EMAIL_WEBHOOK_URL or BuildConfig.PIU_RESEND_API_KEY if configured in
 * AI Studio Secrets; otherwise triggers Firebase Auth's built-in email verification link.
 */
object RegistrationEmailService {
    private const val TAG = "PiuRegEmail"
    private const val SENDER_NAME = "PiuApunts"
    private const val SENDER_EMAIL = "hola@piuapunts.app"

    fun generateSixDigitCode(): String {
        val code = SecureRandom().nextInt(900_000) + 100_000
        return code.toString()
    }

    fun buildSteamStyleHtml(displayName: String, code: String): String {
        val safeName = displayName.trim().ifBlank { "Estudiant" }
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
        return """
            <!DOCTYPE html>
            <html lang="ca">
            <head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"></head>
            <body style="margin:0;padding:0;background:#101720;font-family:-apple-system,BlinkMacSystemFont,'Segoe UI',Roboto,sans-serif;color:#E6EDF3;">
              <table role="presentation" width="100%" cellspacing="0" cellpadding="0" style="padding:32px 16px;background:#101720;">
                <tr><td align="center">
                  <table role="presentation" width="540" cellspacing="0" cellpadding="0" style="max-width:540px;width:100%;background:#17212E;border:1px solid #2A3F5A;border-radius:12px;overflow:hidden;">
                    <tr>
                      <td style="padding:24px 28px;background:linear-gradient(135deg,#1B2838 0%,#26364A 100%);border-bottom:2px solid #55B8A7;">
                        <table role="presentation" cellspacing="0" cellpadding="0">
                          <tr>
                            <td style="width:44px;height:44px;border-radius:10px;background:#F5C84C;text-align:center;vertical-align:middle;font-size:22px;font-weight:800;color:#26364A;">P</td>
                            <td style="padding-left:14px;">
                              <div style="font-size:20px;font-weight:800;letter-spacing:0.4px;color:#FFFFFF;">PiuApunts</div>
                              <div style="font-size:12px;color:#8BCFC4;margin-top:2px;">Verificació de seguretat del compte</div>
                            </td>
                          </tr>
                        </table>
                      </td>
                    </tr>
                    <tr>
                      <td style="padding:28px;">
                        <div style="font-size:16px;font-weight:600;color:#FFFFFF;margin-bottom:10px;">Hola, $safeName</div>
                        <div style="font-size:14px;line-height:1.6;color:#C7D5E0;margin-bottom:22px;">
                          Per activar el teu compte a PiuApunts i sincronitzar els teus apunts, mascotes i ratxa al núvol, introdueix aquest codi de verificació:
                        </div>
                        <div style="background:#0F1824;border:1px solid #3D6C8A;border-radius:10px;padding:18px;text-align:center;margin-bottom:22px;">
                          <div style="font-size:11px;text-transform:uppercase;letter-spacing:1.6px;color:#8BCFC4;margin-bottom:8px;">Codi de confirmació PiuApunts</div>
                          <div style="font-size:34px;font-weight:800;letter-spacing:8px;color:#F5C84C;font-family:monospace;">$code</div>
                        </div>
                        <div style="font-size:12px;line-height:1.5;color:#8F98A0;">
                          Si no has sol·licitat aquest registre, pots ignorar aquest missatge de manera segura.
                        </div>
                      </td>
                    </tr>
                    <tr>
                      <td style="padding:16px 28px;background:#121A24;border-top:1px solid #243447;font-size:11px;color:#7C8B99;">
                        Enviat per PiuApunts · Institut &amp; Estudi en línia
                      </td>
                    </tr>
                  </table>
                </td></tr>
              </table>
            </body>
            </html>
        """.trimIndent()
    }

    fun hasCustomCodeMailer(): Boolean =
        BuildConfig.PIU_EMAIL_WEBHOOK_URL.isNotBlank() || BuildConfig.PIU_RESEND_API_KEY.isNotBlank()

    suspend fun sendVerificationCode(
        toEmail: String,
        displayName: String,
        code: String
    ): Result<EmailVerificationDispatchResult> = withContext(Dispatchers.IO) {
        val cleanEmail = toEmail.trim()
        val subject = "Codi de verificació de PiuApunts: $code"
        val html = buildSteamStyleHtml(displayName, code)

        val webhookUrl = BuildConfig.PIU_EMAIL_WEBHOOK_URL.trim()
        val resendKey = BuildConfig.PIU_RESEND_API_KEY.trim()

        if (webhookUrl.isNotBlank()) {
            return@withContext runCatching {
                val payload = JSONObject().apply {
                    put("fromName", SENDER_NAME)
                    put("from", "$SENDER_NAME <$SENDER_EMAIL>")
                    put("to", cleanEmail)
                    put("subject", subject)
                    put("code", code)
                    put("html", html)
                }
                postJson(webhookUrl, payload, bearerToken = null)
                EmailVerificationDispatchResult(
                    usedSixDigitCode = true,
                    deliveryInfoMessage = "Hem enviat un codi de 6 dígits des de «PiuApunts» a $cleanEmail."
                )
            }
        }

        if (resendKey.isNotBlank()) {
            return@withContext runCatching {
                val payload = JSONObject().apply {
                    put("from", "$SENDER_NAME <$SENDER_EMAIL>")
                    put("to", org.json.JSONArray().put(cleanEmail))
                    put("subject", subject)
                    put("html", html)
                }
                postJson("https://api.resend.com/emails", payload, bearerToken = resendKey)
                EmailVerificationDispatchResult(
                    usedSixDigitCode = true,
                    deliveryInfoMessage = "Hem enviat un codi de 6 dígits des de «PiuApunts» a $cleanEmail."
                )
            }
        }

        Result.success(
            EmailVerificationDispatchResult(
                usedSixDigitCode = false,
                deliveryInfoMessage = "Hem enviat l'enllaç de verificació al teu correu ($cleanEmail) via Firebase Auth."
            )
        )
    }

    suspend fun sendFirebaseVerificationLink(): Result<Unit> {
        return try {
            val user = Firebase.auth.currentUser
                ?: return Result.failure(IllegalStateException("Cal estar autenticat per enviar verificació."))
            user.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "sendEmailVerification failed: ${e.message}")
            Result.failure(e)
        }
    }

    private fun postJson(urlString: String, body: JSONObject, bearerToken: String?) {
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 10_000
            readTimeout = 10_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("Email service HTTP $code")
            }
        } finally {
            conn.disconnect()
        }
    }
}
