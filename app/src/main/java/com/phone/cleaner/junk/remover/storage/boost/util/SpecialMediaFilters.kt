package com.phone.cleaner.junk.remover.storage.boost.util

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import java.io.File

object SpecialMediaFilters {

    private val imageExtensions = setOf(
        "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif"
    )

    private val videoExtensions = setOf(
        "mp4", "mkv", "avi", "mov", "3gp", "webm", "flv", "wmv", "mpeg", "mpg", "m4v"
    )

    fun isImageFile(file: File): Boolean {
        return file.extension.lowercase() in imageExtensions
    }

    fun isVideoFile(file: File): Boolean {
        return file.extension.lowercase() in videoExtensions
    }

    fun isMediaFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        return extension in imageExtensions || extension in videoExtensions
    }

    fun isScreenshot(path: String, name: String): Boolean {
        val pathLower = path.replace('\\', '/').lowercase()
        val nameLower = name.lowercase()

        if ("/screenshots/" in pathLower || pathLower.endsWith("/screenshots")) return true
        if ("screen_shot" in pathLower || "screencapture" in pathLower) return true
        if ("screen capture" in pathLower || "/captures/" in pathLower) return true

        if (nameLower.startsWith("screenshot") || "screenshot_" in nameLower) return true
        if (nameLower.startsWith("scr_") || nameLower.startsWith("screen-")) return true
        if (nameLower.startsWith("screen_") || nameLower.startsWith("screen ")) return true

        return false
    }

    fun MediaFile.isScreenshot(): Boolean = isScreenshot(path, name)
}
