package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.example.common.showLog
import java.io.File

internal object JunkFileScanSupport {

    fun tryListFiles(directory: File): Array<File>? {
        return try {
            directory.listFiles()
        } catch (exception: SecurityException) {
            showLog("JunkFileScanSupport: SecurityException on ${directory.absolutePath}")
            null
        }
    }

    fun addFile(
        file: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
    ) {
        val path = file.absolutePath
        if (!seenPaths.add(path)) return

        result.add(
            JunkFile(
                name = file.name,
                path = path,
                sizeBytes = file.length(),
            ),
        )
    }

    fun scanDirectory(
        directory: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        collectAll: Boolean,
        matchesFile: (File) -> Boolean,
        tag: String,
        maxDepth: Int = 10,
    ) {
        if (!directory.exists()) return

        val beforeCount = result.size
        if (tryListFiles(directory) == null) {
            showLog("$tag: skip (not listable) ${directory.absolutePath}")
            return
        }

        directory.walkTopDown()
            .onFail { file, exception ->
                showLog("$tag: walk fail ${file.absolutePath} -> ${exception.message}")
            }
            .maxDepth(maxDepth)
            .filter { file ->
                file.isFile && (collectAll || matchesFile(file))
            }
            .forEach { file -> addFile(file, result, seenPaths) }

        val found = result.size - beforeCount
        showLog("$tag: '${directory.name}' -> found=$found | path=${directory.absolutePath}")
    }

    fun findAndScanNamedFolders(
        directory: File,
        folderNames: Set<String>,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        tag: String,
        depth: Int = 0,
        maxDepth: Int = 8,
    ) {
        if (depth > maxDepth) return

        val children = tryListFiles(directory) ?: return

        for (child in children) {
            if (!child.isDirectory) continue
            if (child.name.equals("Android", ignoreCase = true) && depth == 0) continue

            val folderName = child.name.lowercase()
            if (folderName in folderNames) {
                scanDirectory(
                    directory = child,
                    result = result,
                    seenPaths = seenPaths,
                    collectAll = true,
                    matchesFile = { true },
                    tag = tag,
                )
            } else {
                findAndScanNamedFolders(
                    directory = child,
                    folderNames = folderNames,
                    result = result,
                    seenPaths = seenPaths,
                    tag = tag,
                    depth = depth + 1,
                    maxDepth = maxDepth,
                )
            }
        }
    }
}
