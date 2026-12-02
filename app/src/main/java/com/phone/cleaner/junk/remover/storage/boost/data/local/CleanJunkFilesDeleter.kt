package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import java.io.File

/**
 * Every unlink on shared storage goes through MediaProvider, which serializes them at roughly
 * 10 ms per file, so selected paths are processed sequentially.
 */
class CleanJunkFilesDeleter {

    fun deleteFiles(
        items: List<CleanableItem>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): CleanResult {
        val ordered = items.distinctBy { it.id }
        var deletedCount = 0
        var freedBytes = 0L

        ordered.forEachIndexed { index, item ->
            val file = File(item.id)
            val deletedBytes = deleteSelectedPath(file, item)
            if (deletedBytes != null) {
                deletedCount++
                freedBytes += deletedBytes
            }
            // Per-file reports would restart the progress animation every few milliseconds and
            // stall it, so progress is reported once per whole percent.
            val current = index + 1
            if (current == ordered.size || percentOf(current, ordered.size) != percentOf(index, ordered.size)) {
                onProgress(current, ordered.size)
            }
        }

        return CleanResult(
            deletedCount = deletedCount,
            failedCount = ordered.size - deletedCount,
            freedBytes = freedBytes,
        )
    }

    private fun percentOf(current: Int, total: Int): Int = current * 100 / total

    private fun deleteSelectedPath(file: File, item: CleanableItem): Long? = runCatching {
        if (file.canonicalFile != file.absoluteFile) return null
        val segments = file.path.split(File.separatorChar)
        if (segments.zipWithNext().any { (parent, child) ->
                parent.equals("Android", ignoreCase = true) &&
                    (child.equals("data", ignoreCase = true) || child.equals("obb", ignoreCase = true))
            }
        ) return null
        val bytes = when {
            file.isDirectory -> {
                if (JunkFileScanSupport.tryListFiles(file)?.isEmpty() != true) return null
                0L
            }
            !item.cleanEmptyDescendantsOnly && file.isFile -> {
                val length = file.length()
                if (length != item.sizeBytes) return null
                length
            }
            else -> return null
        }
        if (file.delete()) bytes else null
    }.getOrNull()
}
