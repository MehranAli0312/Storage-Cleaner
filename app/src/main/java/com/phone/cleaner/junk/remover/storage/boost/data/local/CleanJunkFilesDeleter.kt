package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanJunkResult
import com.example.common.showLog
import java.io.File

class CleanJunkFilesDeleter {

    fun deleteFiles(paths: List<String>): CleanJunkResult {
        var deletedCount = 0
        var failedCount = 0
        var freedBytes = 0L

        paths.forEach { path ->
            val file = File(path)
            if (!file.exists()) {
                failedCount++
                return@forEach
            }

            val sizeBytes = if (file.isFile) file.length() else 0L
            val deleted = runCatching {
                when {
                    file.isDirectory -> file.delete()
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
}
