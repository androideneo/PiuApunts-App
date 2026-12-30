package com.example.data.cloud

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import android.util.Log
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

private const val ATTACH_TAG = "ChatAttachment"
const val MAX_CHAT_FILE_BYTES = 450_000

data class EncodedAttachment(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Int,
    val base64: String,
    val isImage: Boolean
)

sealed interface AttachmentResult {
    data class Success(val attachment: EncodedAttachment) : AttachmentResult
    data class Error(val message: String) : AttachmentResult
}

object ChatAttachmentHelper {
    suspend fun encodeFromUri(context: Context, uri: Uri): AttachmentResult = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val mimeType = resolver.getType(uri) ?: "application/octet-stream"
            val fileName = resolveFileName(context, uri)
            val isImage = mimeType.startsWith("image/", ignoreCase = true)

            if (isImage) {
                val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext AttachmentResult.Error("No s'ha pogut llegir la imatge seleccionada.")
                val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                    ?: return@withContext AttachmentResult.Error("Format d'imatge no compatible.")
                val scaled = scaleDown(bitmap, 1024)
                var quality = 82
                var jpegBytes: ByteArray
                do {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    jpegBytes = out.toByteArray()
                    quality -= 12
                } while (jpegBytes.size > 340_000 && quality >= 30)

                if (jpegBytes.size > MAX_CHAT_FILE_BYTES) {
                    return@withContext AttachmentResult.Error("La imatge és massa gran per al xat gratuït (màx. 450 KB).")
                }
                val b64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
                val finalName = if (fileName.endsWith(".jpg", true) || fileName.endsWith(".jpeg", true)) {
                    fileName
                } else {
                    "${fileName.substringBeforeLast('.')}.jpg"
                }
                AttachmentResult.Success(
                    EncodedAttachment(
                        fileName = finalName.take(160),
                        mimeType = "image/jpeg",
                        sizeBytes = jpegBytes.size,
                        base64 = b64,
                        isImage = true
                    )
                )
            } else {
                val rawBytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext AttachmentResult.Error("No s'ha pogut llegir el fitxer seleccionat.")
                if (rawBytes.size > MAX_CHAT_FILE_BYTES) {
                    return@withContext AttachmentResult.Error(
                        "Aquest fitxer ocupa ${formatSize(rawBytes.size)} i supera el límit de 450 KB del xat gratuït. Tria un document més lleuger o una imatge (Firebase Storage es pot activar manualment a la consola per a fitxers grans)."
                    )
                }
                val b64 = Base64.encodeToString(rawBytes, Base64.NO_WRAP)
                AttachmentResult.Success(
                    EncodedAttachment(
                        fileName = fileName.take(160),
                        mimeType = mimeType.take(120),
                        sizeBytes = rawBytes.size,
                        base64 = b64,
                        isImage = false
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(ATTACH_TAG, "Failed to encode attachment", e)
            AttachmentResult.Error("No s'ha pogut preparar el fitxer per enviar.")
        }
    }

    fun decodeImageBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }

    fun openAttachment(
        context: Context,
        fileName: String,
        mimeType: String,
        base64: String
    ): Result<Unit> {
        return runCatching {
            val dir = File(context.cacheDir, "shared_attachments").apply { mkdirs() }
            val safeName = fileName.replace(Regex("[^a-zA-Z0-9._\\-]"), "_").ifBlank { "fitxer" }
            val outFile = File(dir, safeName)
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            outFile.writeBytes(bytes)
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun formatSize(bytes: Int): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> String.format("%.1f MB", bytes / (1024f * 1024f))
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) {
                    val name = c.getString(idx)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "document" } ?: "document"
    }

    private fun scaleDown(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(bitmap, (w * ratio).toInt().coerceAtLeast(1), (h * ratio).toInt().coerceAtLeast(1), true)
    }
}
