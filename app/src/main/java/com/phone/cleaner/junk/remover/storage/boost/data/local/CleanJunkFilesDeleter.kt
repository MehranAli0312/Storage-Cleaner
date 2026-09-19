package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanJunkResult
import java.io.File

class CleanJunkFilesDeleter {

    fun deleteFiles(
        paths: List<String>,
        emptyContentOnlyPaths: Set<String> = emptySet(),
    ): CleanJunkResult {
        var deletedCount = 0
        var failedCount = 0
        var freedBytes = 0L

        paths.forEach { path ->
            val file = File(path)
            if (!file.exists()) {
                failedCount++
                return@forEach
            }

            val emptyContentOnly = path in emptyContentOnlyPaths
            val sizeBytes = when {
                file.isFile -> file.length()
                file.isDirectory && emptyContentOnly -> measureEmptyContentBytes(file)
                file.isDirectory -> JunkFileScanSupport.directorySizeBytes(file)
                else -> 0L
            }
            val deleted = runCatching {
                when {
                    file.isDirectory && emptyContentOnly -> deleteEmptyContentOnly(file)
                    file.isDirectory -> file.deleteRecursively()
                    file.isFile -> file.delete()
                    else -> false
                }
            }.getOrDefault(false)
            if (deleted) {
                deletedCount++
                freedBytes += sizeBytes
            } else {
                failedCount++
            }
        }

        return CleanJunkResult(
            deletedCount = deletedCount,
            failedCount = failedCount,
            freedBytes = freedBytes,
        )
    }

    private fun deleteEmptyContentOnly(directory: File): Boolean {
        if (!directory.isDirectory) return false
        val children = JunkFileScanSupport.tryListFiles(directory) ?: return false
        var changed = false

        for (child in children) {
            when {
                child.isFile && child.name.lowercase() in IGNORABLE_FILE_NAMES -> {
                    if (child.delete()) changed = true
                }
                child.isDirectory -> {
                    if (!hasRealContent(child)) {
                        val sizeBefore = JunkFileScanSupport.directorySizeBytes(child)
                        if (child.deleteRecursively()) changed = true
                        if (sizeBefore == 0L && !child.exists()) changed = true
                    } else if (deleteEmptyContentOnly(child)) {
                        changed = true
                    }
                }
            }
        }

        return changed
    }

    private fun measureEmptyContentBytes(directory: File): Long {
        val children = JunkFileScanSupport.tryListFiles(directory) ?: return 0L
        var total = 0L
        for (child in children) {
            when {
                child.isFile && child.name.lowercase() in IGNORABLE_FILE_NAMES -> {
                    total += child.length()
                }
                child.isDirectory && !hasRealContent(child) -> {
                    total += JunkFileScanSupport.directorySizeBytes(child)
                        .coerceAtLeast(DEFAULT_BLOCK_SIZE_BYTES)
                }
                child.isDirectory -> {
                    total += measureEmptyContentBytes(child)
                }
            }
        }
        return total
    }

    private fun hasRealContent(directory: File): Boolean {
        val children = JunkFileScanSupport.tryListFiles(directory) ?: return true
        for (child in children) {
            when {
                child.isFile && child.name.lowercase() !in IGNORABLE_FILE_NAMES -> return true
                child.isDirectory && hasRealContent(child) -> return true
            }
        }
        return false
    }

    private companion object {
        const val DEFAULT_BLOCK_SIZE_BYTES = 4_096L
        val IGNORABLE_FILE_NAMES = setOf(
            ".nomedia",
            ".ds_store",
            "thumbs.db",
            "desktop.ini",
        )
    }
}
