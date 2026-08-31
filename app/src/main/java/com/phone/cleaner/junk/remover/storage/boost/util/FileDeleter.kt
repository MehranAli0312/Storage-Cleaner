package com.phone.cleaner.junk.remover.storage.boost.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class DeleteResult(
    val deletedPaths: List<String>,
    val failedPaths: List<String>,
    val freedBytes: Long = 0L,
) {
    val deletedCount: Int get() = deletedPaths.size
    val failedCount: Int get() = failedPaths.size
    val hasFailures: Boolean get() = failedPaths.isNotEmpty()
}

object FileDeleter {

    /**
     * Deletes one or more files by path. Accepts any list size — single item or bulk.
     *
     * @param paths List of absolute file paths to delete.
     * @param onEachDeleted Optional per-file callback invoked on the IO thread immediately
     *                      after each successful deletion (useful for progress updates).
     * @return [DeleteResult] with separated lists of what was deleted vs. what failed.
     */
    suspend fun deleteFiles(
        paths: List<String>,
        onEachDeleted: ((path: String) -> Unit)? = null,
    ): DeleteResult = withContext(Dispatchers.IO) {
        val deleted = mutableListOf<String>()
        val failed = mutableListOf<String>()
        var freedBytes = 0L
        for (path in paths) {
            val file = File(path)
            val sizeBytes = if (file.exists() && file.isFile) file.length() else 0L
            if (file.exists() && file.delete()) {
                deleted.add(path)
                freedBytes += sizeBytes
                onEachDeleted?.invoke(path)
            } else {
                failed.add(path)
            }
        }
        DeleteResult(deletedPaths = deleted, failedPaths = failed, freedBytes = freedBytes)
    }
}
