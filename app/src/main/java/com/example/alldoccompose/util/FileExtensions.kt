package com.example.alldoccompose.util

import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.webkit.MimeTypeMap
import com.example.alldoccompose.domain.models.WhatsAppMediaFolder
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.withContext
import java.io.File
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

suspend fun refreshMediaStore(context: Context, file: String, callback: () -> Unit) =
    withContext(IO) {
        MediaScannerConnection.scanFile(
            context,
            arrayOf(file),
            null
        ) { _, _ ->
            showLog("refreshMediaStore: ")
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