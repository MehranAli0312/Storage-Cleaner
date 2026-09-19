package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import java.io.File

internal object JunkFileScanSupport {

    fun tryListFiles(directory: File): Array<File>? {
        return try {
            directory.listFiles()
        } catch (_: SecurityException) {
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

    fun directorySizeBytes(directory: File): Long {
        return try {
            directory.walkTopDown()
                .filter { it.isFile }
                .sumOf { it.length() }
        } catch (_: SecurityException) {
            0L
        } catch (_: Exception) {
            0L
        }
    }

    fun scanDirectory(
        directory: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        collectAll: Boolean,
        matchesFile: (File) -> Boolean,
        maxDepth: Int = 10,
    ) {
        if (!directory.exists()) return
        if (tryListFiles(directory) == null) return

        directory.walkTopDown()
            .maxDepth(maxDepth)
            .filter { file ->
                file.isFile && (collectAll || matchesFile(file))
            }
            .forEach { file -> addFile(file, result, seenPaths) }
    }

    fun findNamedFolders(
        directory: File,
        folderNames: Set<String>,
        result: MutableList<File>,
        seenPaths: MutableSet<String> = mutableSetOf(),
        depth: Int = 0,
        maxDepth: Int = 8,
        skipAndroidAtRoot: Boolean = true,
    ) {
        if (depth > maxDepth) return

        val children = tryListFiles(directory) ?: return

        for (child in children) {
            if (!child.isDirectory) continue
            if (skipAndroidAtRoot && child.name.equals("Android", ignoreCase = true) && depth == 0) continue

            val folderName = child.name.lowercase()
            if (folderName in folderNames) {
                if (seenPaths.add(child.absolutePath)) {
                    result.add(child)
                }
            } else {
                findNamedFolders(
                    directory = child,
                    folderNames = folderNames,
                    result = result,
                    seenPaths = seenPaths,
                    depth = depth + 1,
                    maxDepth = maxDepth,
                    skipAndroidAtRoot = skipAndroidAtRoot,
                )
            }
        }
    }

    fun findAndScanNamedFolders(
        directory: File,
        folderNames: Set<String>,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        depth: Int = 0,
        maxDepth: Int = 8,
        skipAndroidAtRoot: Boolean = true,
    ) {
        val folders = mutableListOf<File>()
        findNamedFolders(
            directory = directory,
            folderNames = folderNames,
            result = folders,
            depth = depth,
            maxDepth = maxDepth,
            skipAndroidAtRoot = skipAndroidAtRoot,
        )
        for (folder in folders) {
            scanDirectory(
                directory = folder,
                result = result,
                seenPaths = seenPaths,
                collectAll = true,
                matchesFile = { true },
            )
        }
    }
}
