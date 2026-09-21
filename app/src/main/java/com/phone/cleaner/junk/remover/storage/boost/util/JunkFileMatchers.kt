package com.phone.cleaner.junk.remover.storage.boost.util

import java.io.File

private val PACKAGE_NAME_PATTERN = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")
private val OPAQUE_DATE_FOLDER = Regex("""^\d{4}([-_]?\d{2}){1,2}$""")
private val OPAQUE_NUMERIC_FOLDER = Regex("""^\d{3,}$""")

fun isTempFile(file: File): Boolean {
    val extension = file.extension.lowercase()
    if (extension in tempFileExtensions) return true

    val parentName = file.parentFile?.name?.lowercase().orEmpty()
    if (parentName in tempFolderNames) return true

    val fileName = file.name.lowercase()
    return fileName.endsWith(".tmp") ||
        fileName.endsWith(".temp") ||
        fileName.endsWith(".crdownload") ||
        fileName.endsWith(".partial")
}

fun isResidualFile(file: File): Boolean {
    val extension = file.extension.lowercase()
    if (extension in residualFileExtensions) return true

    val fileName = file.name.lowercase()
    return fileName.contains("crash") && fileName.endsWith(".txt")
}

fun looksLikePackageName(name: String): Boolean {
    if (!name.contains('.')) return false
    if (name.startsWith('.')) return false
    return PACKAGE_NAME_PATTERN.matches(name)
}

fun looksOpaqueFolderName(name: String): Boolean =
    OPAQUE_DATE_FOLDER.matches(name) || OPAQUE_NUMERIC_FOLDER.matches(name)
