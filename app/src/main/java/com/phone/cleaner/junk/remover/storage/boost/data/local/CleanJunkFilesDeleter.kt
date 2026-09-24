package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import java.io.File

/**
 * Every unlink on shared storage goes through MediaProvider, which serializes them at roughly
 * 10 ms per file, so deleting in parallel gains nothing. What is avoidable is every other
 * filesystem call: sizes come from the scan instead of being re-measured.
 */
class CleanJunkFilesDeleter {

    fun deleteFiles(
        items: List<CleanableItem>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): CleanResult {
        // Empty-content items run last: they prune folders the plain deletes may have emptied.
        val ordered = items.sortedBy { it.cleanEmptyDescendantsOnly }
        var deletedCount = 0
        var freedBytes = 0L

        ordered.forEachIndexed { index, item ->
            val file = File(item.id)
            val deleted = if (item.cleanEmptyDescendantsOnly) {
                pruneEmptyDescendants(file)
            } else {
                deletePath(file)
            }
            if (deleted) {
                deletedCount++
                freedBytes += item.sizeBytes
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

    private fun deletePath(file: File): Boolean = runCatching {
        // A non-empty folder refuses a plain delete, so the extra stat is only paid for folders.
        file.delete() || (file.isDirectory && file.deleteRecursively())
    }.getOrDefault(false)

    private fun pruneEmptyDescendants(directory: File): Boolean = runCatching {
        directory.isDirectory && pruneEmptyFolders(directory) != null
    }.getOrDefault(false)

    /**
     * Deletes every folder under [directory] that holds no real files and reports whether
     * [directory] itself holds none, or null when it cannot be listed. Ignorable files such as
     * `.nomedia` are removed only together with their otherwise-empty folder.
     */
    private fun pruneEmptyFolders(directory: File): Boolean? {
        val children = JunkFileScanSupport.tryListFiles(directory) ?: return null
        var hasRealContent = false
        val ignorableFiles = mutableListOf<File>()

        for (child in children) {
            when {
                child.isDirectory -> {
                    val isEmpty = pruneEmptyFolders(child) == true
                    if (!isEmpty || !child.delete()) hasRealContent = true
                }
                child.name.lowercase() in IGNORABLE_FILE_NAMES -> ignorableFiles += child
                else -> hasRealContent = true
            }
        }

        if (hasRealContent) return false
        return ignorableFiles.all { it.delete() }
    }

    private companion object {
        val IGNORABLE_FILE_NAMES = setOf(
            ".nomedia",
            ".ds_store",
            "thumbs.db",
            "desktop.ini",
        )
    }
}
