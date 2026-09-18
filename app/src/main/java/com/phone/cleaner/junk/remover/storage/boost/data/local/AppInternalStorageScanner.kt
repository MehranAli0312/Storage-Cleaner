package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import java.io.File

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

        return result
    }

    private fun scanDirectory(
        directory: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        maxDepth: Int = 12
    ) {
        if (!directory.exists()) return
        if (tryListFiles(directory) == null) return

        directory.walkTopDown()
            .maxDepth(maxDepth)
            .filter { it.isFile }
            .forEach { file -> addFile(file, result, seenPaths) }
    }

    private fun tryListFiles(directory: File): Array<File>? {
        return try {
            directory.listFiles()
        } catch (_: SecurityException) {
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
