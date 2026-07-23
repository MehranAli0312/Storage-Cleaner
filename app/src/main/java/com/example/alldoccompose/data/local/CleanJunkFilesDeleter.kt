package com.example.alldoccompose.data.local

import com.example.alldoccompose.domain.models.CleanJunkResult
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
                showLog("CleanJunkFilesDeleter: missing $path")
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
                showLog("CleanJunkFilesDeleter: deleted $path")
            } else {
                failedCount++
                showLog("CleanJunkFilesDeleter: failed $path")
            }
        }

        return CleanJunkResult(
            deletedCount = deletedCount,
            failedCount = failedCount,
            freedBytes = freedBytes,
        )
    }
}
