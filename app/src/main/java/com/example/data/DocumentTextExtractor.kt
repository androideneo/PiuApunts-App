package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

private const val MAX_INLINE_PDF_BYTES = 18L * 1024L * 1024L // 18 MB safe limit under Gemini 20 MB inline limit

data class ImportedDocumentResult(
    val fileName: String,
    val fileType: String,
    val localPath: String,
    val sizeBytes: Long,
    val extractedText: String,
    val isAiReadable: Boolean
)

data class PdfInlineAttachment(
    val fileName: String,
    val bytes: ByteArray,
    val mimeType: String = "application/pdf"
)

object DocumentTextExtractor {
    private val TEXT_EXTENSIONS = setOf("txt", "md", "csv", "json", "xml")
    private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp")

    suspend fun importDocument(context: Context, uri: Uri): ImportedDocumentResult = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        var displayName = "apunts_document"
        var sizeBytes = 0L

        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
                    displayName = cursor.getString(nameIdx)
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    sizeBytes = cursor.getLong(sizeIdx)
                }
            }
        }

        val mimeType = resolver.getType(uri)?.lowercase(Locale.ROOT).orEmpty()
        var ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        if (ext.isBlank()) {
            ext = when {
                mimeType.contains("pdf") -> "pdf"
                mimeType.contains("png") -> "png"
                mimeType.contains("jpeg") || mimeType.contains("jpg") -> "jpg"
                mimeType.contains("webp") -> "webp"
                mimeType.startsWith("text/") -> "txt"
                else -> ""
            }
            if (ext.isNotBlank() && !displayName.contains('.')) {
                displayName = "$displayName.$ext"
            }
        }

        val safeName = displayName.replace(Regex("[^a-zA-Z0-9._\\- ]"), "_")
        val fileType = ext.uppercase(Locale.ROOT).ifBlank { "FITXER" }

        val targetDir = File(context.filesDir, "notes").apply { mkdirs() }
        val targetFile = File(targetDir, "${System.currentTimeMillis()}_$safeName")

        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output)
            }
        }
        val actualSize = if (sizeBytes > 0L) sizeBytes else targetFile.length()

        val (extractedText, readable) = when {
            ext in TEXT_EXTENSIONS -> {
                val text = runCatching {
                    targetFile.readText(Charsets.UTF_8).take(16_000)
                }.getOrDefault("")
                text to text.isNotBlank()
            }
            ext in IMAGE_EXTENSIONS -> {
                "Imatge desada ($fileType). Es pot analitzar visualment amb Estudi IA per crear resums, esquemes, explicacions o qüestionaris." to true
            }
            ext == "pdf" -> {
                val pages = countPdfPages(targetFile)
                val withinLimit = targetFile.length() in 1L..MAX_INLINE_PDF_BYTES
                if (withinLimit) {
                    val pagesLabel = if (pages > 0) "$pages pàgines" else "PDF"
                    val sizeMb = String.format(Locale.forLanguageTag("ca-ES"), "%.1f MB", actualSize / (1024.0 * 1024.0))
                    "Document PDF preparat ($pagesLabel · $sizeMb). L'assistent d'Estudi IA pot llegir-ne el contingut complet directament per generar resums, esquemes, mapes conceptuals, targetes i qüestionaris personalitzats." to true
                } else {
                    val sizeMb = String.format(Locale.forLanguageTag("ca-ES"), "%.1f MB", actualSize / (1024.0 * 1024.0))
                    "Document PDF desat ($sizeMb). Supera el límit màxim de 18 MB per a l'anàlisi directa amb IA; pots dividir-lo o enganxar el text rellevant a una nota." to false
                }
            }
            ext in setOf("doc", "docx", "ppt", "pptx") -> {
                "Document $fileType desat correctament. Exporta'l a PDF o TXT per analitzar-ne directament el contingut amb Estudi IA." to false
            }
            else -> {
                "Fitxer ($fileType) desat correctament als teus apunts. Fes servir PDF, TXT o imatges per a consulta directa amb Estudi IA." to false
            }
        }

        ImportedDocumentResult(
            fileName = displayName,
            fileType = fileType,
            localPath = targetFile.absolutePath,
            sizeBytes = actualSize,
            extractedText = extractedText,
            isAiReadable = readable
        )
    }

    private fun countPdfPages(file: File): Int {
        return runCatching {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { fd ->
                PdfRenderer(fd).use { renderer ->
                    renderer.pageCount
                }
            }
        }.getOrDefault(0)
    }

    suspend fun loadPdfAttachmentIfAvailable(localPath: String?, fileName: String): PdfInlineAttachment? =
        withContext(Dispatchers.IO) {
            if (localPath.isNullOrBlank()) return@withContext null
            val file = File(localPath)
            if (!file.exists()) return@withContext null
            if (!file.extension.equals("pdf", ignoreCase = true)) return@withContext null
            val len = file.length()
            if (len <= 0L || len > MAX_INLINE_PDF_BYTES) return@withContext null
            runCatching {
                PdfInlineAttachment(
                    fileName = fileName,
                    bytes = file.readBytes(),
                    mimeType = "application/pdf"
                )
            }.getOrNull()
        }

    suspend fun loadImageBitmapIfAvailable(localPath: String?, maxDim: Int = 1280): Bitmap? =
        withContext(Dispatchers.IO) {
            if (localPath.isNullOrBlank()) return@withContext null
            val file = File(localPath)
            if (!file.exists()) return@withContext null
            val ext = file.extension.lowercase(Locale.ROOT)
            if (ext !in IMAGE_EXTENSIONS) return@withContext null

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            var sampleSize = 1
            while (bounds.outWidth / sampleSize > maxDim || bounds.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            runCatching { BitmapFactory.decodeFile(file.absolutePath, opts) }.getOrNull()
        }
}
