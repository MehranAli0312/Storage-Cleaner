package com.example.alldoccompose.data.local

import android.content.Context
import com.example.alldoccompose.domain.models.ResidualFile
import com.example.common.showLog
import java.io.File

/**
 * Sirf apni app ka internal SDK/debug data scan karta hai —
 * code_cache (Studio debug) aur files (Crashlytics, Firebase).
 */
class InternalAppDataScanner(private val context: Context) {

    fun scanInternalAppData(): List<ResidualFile> {
        val result = mutableListOf<ResidualFile>()
        val seenPaths = mutableSetOf<String>()

        listOfNotNull(
            context.codeCacheDir,
            context.filesDir,
        ).forEach { dir ->
            scanDirectory(dir, result, seenPaths)
        }

        showLog("InternalAppDataScanner: total found = ${result.size}")
        return result
    }

    private fun scanDirectory(
        directory: File,
        result: MutableList<ResidualFile>,
        seenPaths: MutableSet<String>,
        maxDepth: Int = 12
    ) {
        if (!directory.exists()) return

        val beforeCount = result.size
        val listable = tryListFiles(directory)

        if (listable == null) {
            showLog("InternalAppDataScanner: skip (not listable) ${directory.absolutePath}")
            return
        }

        directory.walkTopDown()
            .onFail { file, exception ->
                showLog("InternalAppDataScanner: walk fail ${file.absolutePath} -> ${exception.message}")
            }
            .maxDepth(maxDepth)
            .filter { it.isFile }
            .forEach { file -> addFile(file, result, seenPaths) }

        val found = result.size - beforeCount
        showLog(
            "InternalAppDataScanner: '${directory.name}' -> found=$found | " +
                    "path=${directory.absolutePath}"
        )
    }

    private fun tryListFiles(directory: File): Array<File>? {
        return try {
            directory.listFiles()
        } catch (exception: SecurityException) {
            showLog("InternalAppDataScanner: SecurityException on ${directory.absolutePath}")
            null
        }
    }

    private fun addFile(
        file: File,
        result: MutableList<ResidualFile>,
        seenPaths: MutableSet<String>
    ) {
        val path = file.absolutePath
        if (!seenPaths.add(path)) return

        result.add(
            ResidualFile(
                name = file.name,
                path = path,
                sizeBytes = file.length()
            )
        )
    }
}
