package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.webkit.MimeTypeMap
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaFolder
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

fun Long.toReadableDate(isInMilliseconds: Boolean = false): String {
    val date = if (isInMilliseconds) Date(this) else Date(this * 1000)
    val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return format.format(date)
}

fun Long.toReadableSize(): String {
    if (this <= 0) return "0B"

    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    val digitGroups = (log10(this.toDouble()) / log10(1024.0)).toInt()
    return String.format(
        Locale.getDefault(),
        "(%.0f %s)",
        this / 1024.0.pow(digitGroups.toDouble()),
        units[digitGroups]
    )
}

fun File.contentHash(bufferSize: Int = 8 * 1024): String? {
    if (!isFile || !exists()) return null
    return try {
        val digest = MessageDigest.getInstance("MD5")
        inputStream().use { input ->
            val buffer = ByteArray(bufferSize)
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    } catch (e: Exception) {
        null
    }
}

const val PARTIAL_HASH_WINDOW_BYTES = 64 * 1024

fun File.partialContentHash(windowSize: Int = PARTIAL_HASH_WINDOW_BYTES): String? {
    val length = length()
    if (length <= 0L) return null
    if (length <= windowSize * 2L) return contentHash()

    return try {
        val digest = MessageDigest.getInstance("MD5")
        val buffer = ByteArray(windowSize)
        RandomAccessFile(this, "r").use { file ->
            file.readFully(buffer)
            digest.update(buffer)
            file.seek(length - windowSize)
            file.readFully(buffer)
            digest.update(buffer)
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    } catch (e: Exception) {
        null
    }
}

suspend fun refreshMediaStore(context: Context, file: String, callback: () -> Unit) =
    withContext(IO) {
        MediaScannerConnection.scanFile(
            context,
            arrayOf(file),
            null
        ) { _, _ ->
            callback()
        }
    }

fun getWhatsAppMediaFolders(): Map<WhatsAppMediaType, List<WhatsAppMediaFolder>> {
    val basePath = getWhatsAppMediaBasePath()
    return mapOf(
        WhatsAppMediaType.IMAGE to listOf(
            WhatsAppMediaFolder("$basePath/WhatsApp Images", isSent = false),
            WhatsAppMediaFolder("$basePath/WhatsApp Images/Sent", isSent = true)
        ),
        WhatsAppMediaType.AUDIO to listOf(
            WhatsAppMediaFolder("$basePath/WhatsApp Audio", isSent = false),
            WhatsAppMediaFolder("$basePath/WhatsApp Audio/Sent", isSent = true)
        ),
        WhatsAppMediaType.VIDEO to listOf(
            WhatsAppMediaFolder("$basePath/WhatsApp Video", isSent = false),
            WhatsAppMediaFolder("$basePath/WhatsApp Video/Sent", isSent = true)
        ),
        WhatsAppMediaType.DOCUMENT to listOf(
            WhatsAppMediaFolder("$basePath/WhatsApp Documents", isSent = false),
            WhatsAppMediaFolder("$basePath/WhatsApp Documents/Sent", isSent = true)
        )
    )
}

fun getWhatsAppMediaBasePath(): String {
    val storageRoot = Environment.getExternalStorageDirectory()
    val candidates = getWhatsAppMediaBasePathCandidates()

    candidates.firstOrNull { candidate ->
        File(storageRoot, candidate).let { it.exists() && it.isDirectory }
    }?.let { return it }

    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        WHATSAPP_MEDIA_PATH_SCOPED
    } else {
        WHATSAPP_MEDIA_PATH_LEGACY
    }
}

private fun getWhatsAppMediaBasePathCandidates(): List<String> = buildList {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        add(WHATSAPP_MEDIA_PATH_SCOPED)
        add(WHATSAPP_MEDIA_PATH_LEGACY)
    } else {
        add(WHATSAPP_MEDIA_PATH_LEGACY)
        add(WHATSAPP_MEDIA_PATH_SCOPED)
    }
}

fun isIgnoredWhatsAppFile(fileName: String): Boolean =
    fileName.equals(".nomedia", ignoreCase = true)

fun isEligibleWhatsAppFile(
    file: File,
    mediaType: WhatsAppMediaType,
    trustMediaStoreType: Boolean
): Boolean {
    if (trustMediaStoreType && mediaType != WhatsAppMediaType.DOCUMENT) return true
    return matchesWhatsAppMediaType(file, mediaType)
}

val ALLOWED_DOCUMENT_EXTENSIONS = setOf(
    "pdf",
    "doc", "docx",
    "xls", "xlsx",
    "ppt", "pptx",
    "txt",
)

fun matchesWhatsAppMediaType(file: File, mediaType: WhatsAppMediaType): Boolean {
    val mime = resolveMimeType(file)
    return when (mediaType) {
        WhatsAppMediaType.IMAGE -> mime?.startsWith("image/") == true
        WhatsAppMediaType.AUDIO -> mime?.startsWith("audio/") == true
        WhatsAppMediaType.VIDEO -> mime?.startsWith("video/") == true
        WhatsAppMediaType.DOCUMENT -> file.extension.lowercase() in ALLOWED_DOCUMENT_EXTENSIONS
    }
}

private fun resolveMimeType(file: File): String? {
    val extension = file.extension.lowercase()
    if (extension.isNotEmpty()) {
        MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)?.let { return it }
    }
    return sniffMimeType(file)
}

private fun sniffMimeType(file: File): String? {
    if (!file.isFile || file.length() < 4) return null

    return try {
        file.inputStream().use { stream ->
            val header = ByteArray(12)
            val read = stream.read(header)
            if (read < 4) return null

            when {
                header[0] == 0xFF.toByte() && header[1] == 0xD8.toByte() -> "image/jpeg"
                header[0] == 0x89.toByte() && header[1] == 0x50.toByte() &&
                    header[2] == 0x4E.toByte() && header[3] == 0x47.toByte() -> "image/png"
                header[0] == 0x47.toByte() && header[1] == 0x49.toByte() &&
                    header[2] == 0x46.toByte() -> "image/gif"
                read >= 12 && header[0] == 0x52.toByte() && header[1] == 0x49.toByte() &&
                    header[2] == 0x46.toByte() && header[3] == 0x46.toByte() &&
                    header[8] == 0x57.toByte() && header[9] == 0x45.toByte() &&
                    header[10] == 0x42.toByte() && header[11] == 0x50.toByte() -> "image/webp"
                header[0] == 0x49.toByte() && header[1] == 0x44.toByte() &&
                    header[2] == 0x33.toByte() -> "audio/mpeg"
                header[0] == 0xFF.toByte() && (header[1].toInt() and 0xE0) == 0xE0 -> "audio/mpeg"
                header[0] == 0x4F.toByte() && header[1] == 0x67.toByte() &&
                    header[2] == 0x67.toByte() && header[3] == 0x53.toByte() -> "audio/ogg"
                header[0] == 0x66.toByte() && header[1] == 0x4C.toByte() &&
                    header[2] == 0x61.toByte() && header[3] == 0x43.toByte() -> "audio/flac"
                read >= 8 && header[4] == 0x66.toByte() && header[5] == 0x74.toByte() &&
                    header[6] == 0x79.toByte() && header[7] == 0x70.toByte() -> "video/mp4"
                header[0] == 0x25.toByte() && header[1] == 0x50.toByte() &&
                    header[2] == 0x44.toByte() && header[3] == 0x46.toByte() -> "application/pdf"
                else -> null
            }
        }
    } catch (_: Exception) {
        null
    }
}

enum class DocumentType {
    PDF, WORD, EXCEL, POWERPOINT, TEXT, HTML
}

fun getDocumentExtensions() = listOf(
    ".pdf",
    ".doc",
    ".docx",
    ".xls",
    ".xlsx",
    ".ppt",
    ".pptx",
    ".txt",
    ".xml",
    ".html",
    ".htm",
    ".xhtml"
)

fun resolveDocumentType(fileName: String, mimeType: String?): DocumentType? {
    mimeType?.mimeTypeToDocumentType()?.let { return it }
    return fileName.extensionToDocumentType()
}

fun String.mimeTypeToDocumentType(): DocumentType? = when {
    contains("pdf") -> DocumentType.PDF
    contains("msword") || contains("wordprocessingml") -> DocumentType.WORD
    contains("ms-excel") || contains("spreadsheetml") -> DocumentType.EXCEL
    contains("ms-powerpoint") || contains("presentationml") -> DocumentType.POWERPOINT
    contains("text/plain") || contains("text/xml") || contains("application/xml") -> DocumentType.TEXT
    contains("html") || contains("xhtml") -> DocumentType.HTML
    else -> null
}
fun String.extensionToDocumentType(): DocumentType? {
    val ext = substringAfterLast('.', "").lowercase()
    if (ext.isEmpty()) return null
    return when (ext) {
        "pdf" -> DocumentType.PDF
        "doc", "docx" -> DocumentType.WORD
        "xls", "xlsx" -> DocumentType.EXCEL
        "ppt", "pptx" -> DocumentType.POWERPOINT
        "txt", "xml" -> DocumentType.TEXT
        "html", "htm", "xhtml" -> DocumentType.HTML
        else -> null
    }
}

fun getDocumentMimeTypes() = arrayOf(
    "application/pdf",

    "application/msword",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",

    "application/vnd.ms-excel",
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",

    "application/vnd.ms-powerpoint",
    "application/vnd.openxmlformats-officedocument.presentationml.presentation",

    "text/plain",
    "text/xml",
    "application/xml",

    "text/html",
    "application/xhtml+xml",
    "application/html",
)
