package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.example.common.showLog
import java.io.File

class EmptyFoldersScanner(private val context: Context) {

    fun scanEmptyFolders(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()
        val storageRoot = Environment.getExternalStorageDirectory()

        scanDirectory(
            directory = storageRoot,
            storageRoot = storageRoot,
            result = result,
            seenPaths = seenPaths,
            depth = 0,
        )

        showLog("EmptyFoldersScanner: total found = ${result.size}")
        return result
    }

    private fun scanDirectory(
        directory: File,
        storageRoot: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        depth: Int,
    ) {
        if (depth > MAX_DEPTH || result.size >= MAX_RESULTS) return
        if (!directory.isDirectory || !directory.exists()) return

        val children = JunkFileScanSupport.tryListFiles(directory) ?: return

        for (child in children) {
            if (result.size >= MAX_RESULTS) return
            if (!child.isDirectory) continue
            if (depth == 0 && child.name.equals("Android", ignoreCase = true)) continue

            val childEntries = JunkFileScanSupport.tryListFiles(child)
            if (childEntries == null) continue

            if (childEntries.isEmpty()) {
                val path = child.absolutePath
                if (seenPaths.add(path)) {
                    val relativePath = runCatching {
                        child.relativeTo(storageRoot).path
                    }.getOrDefault(child.name)
                    result.add(
                        JunkFile(
                            name = relativePath.ifEmpty { child.name },
                            path = path,
                            sizeBytes = 0L,
                        ),
                    )
                }
            } else {
                scanDirectory(
                    directory = child,
                    storageRoot = storageRoot,
                    result = result,
                    seenPaths = seenPaths,
                    depth = depth + 1,
                )
            }
        }
    }

    private companion object {
        const val MAX_DEPTH = 12
        const val MAX_RESULTS = 5_000
    }
}
