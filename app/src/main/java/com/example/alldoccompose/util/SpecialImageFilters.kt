package com.example.alldoccompose.util

import com.example.alldoccompose.domain.models.MediaFile
import java.io.File

object SpecialImageFilters {

    private val imageExtensions = setOf(
        "jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif",
    )

    fun isImageFile(file: File): Boolean =
        file.extension.lowercase() in imageExtensions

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
