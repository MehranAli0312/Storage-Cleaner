package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.example.common.showLog
import java.io.File

/**
 * Sirf apni app ka internal SDK/debug data scan karta hai —
 * code_cache (Studio debug) aur files (Crashlytics, Firebase).
 */
class AppInternalStorageScanner(private val context: Context) {

    fun scanAppInternalStorage(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()

        listOfNotNull(
            context.codeCacheDir,
            context.filesDir,
        ).forEach { dir ->
            scanDirectory(dir, result, seenPaths)
        }

        showLog("AppInternalStorageScanner: total found = ${result.size}")
        return result
    }

    private fun scanDirectory(
        directory: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        maxDepth: Int = 12
    ) {
        if (!directory.exists()) return

        val beforeCount = result.size
        val listable = tryListFiles(directory)

        if (listable == null) {
            showLog("AppInternalStorageScanner: skip (not listable) ${directory.absolutePath}")
            return
        }

        directory.walkTopDown()
            .onFail { file, exception ->
                showLog("AppInternalStorageScanner: walk fail ${file.absolutePath} -> ${exception.message}")
            }
            .maxDepth(maxDepth)
            .filter { it.isFile }
            .forEach { file -> addFile(file, result, seenPaths) }

        val found = result.size - beforeCount
        showLog(
            "AppInternalStorageScanner: '${directory.name}' -> found=$found | " +
                    "path=${directory.absolutePath}"
        )
    }

    private fun tryListFiles(directory: File): Array<File>? {
        return try {
            directory.listFiles()
        } catch (exception: SecurityException) {
            showLog("AppInternalStorageScanner: SecurityException on ${directory.absolutePath}")
            null
        }
    }

    private fun addFile(
        file: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>
    ) {
        val path = file.absolutePath
        if (!seenPaths.add(path)) return

        result.add(
            JunkFile(
                name = file.name,
                path = path,
                sizeBytes = file.length()
            )
        )
    }
}
