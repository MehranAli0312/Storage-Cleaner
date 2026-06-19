package com.example.alldoccompose.data.local

import android.content.Context
import android.os.Environment
import com.example.alldoccompose.domain.models.ResidualFile
import com.example.alldoccompose.util.collectAllFolderNames
import com.example.alldoccompose.util.residualExtensions
import com.example.alldoccompose.util.residualFolderNames
import com.example.common.showLog
import java.io.File

class ResidualScanner(private val context: Context) {

    fun scanResidualFiles(): List<ResidualFile> {
        val result = mutableListOf<ResidualFile>()
        val seenPaths = mutableSetOf<String>()

        val externalRoot = Environment.getExternalStorageDirectory()
        logStorageDiagnostics(externalRoot)

        // Sirf app ka cache — internal files / debug data nahi
        listOfNotNull(
            context.cacheDir,
            context.externalCacheDir,
        ).forEach { dir ->
            scanDirectory(dir, result, seenPaths, collectAll = true)
        }

        context.getExternalFilesDir(null)?.let { externalFiles ->
            val cacheDir = File(externalFiles, "cache")
            if (cacheDir.exists()) {
                scanDirectory(cacheDir, result, seenPaths, collectAll = true)
            }
        }

        // LOST.DIR — filesystem recovery junk
        scanDirectory(File(externalRoot, "LOST.DIR"), result, seenPaths, collectAll = true)

        // External storage par sirf cache / temp / thumbnails folders dhoondo
        findAndScanResidualFolders(externalRoot, result, seenPaths)

        showLog("ResidualScanner: total found = ${result.size}")
        return result
    }

    private fun logStorageDiagnostics(externalRoot: File) {
        val rootFiles = tryListFiles(externalRoot)
        showLog(
            "ResidualScanner: root=${externalRoot.absolutePath} | " +
                    "exists=${externalRoot.exists()} | canRead=${externalRoot.canRead()} | " +
                    "isExternalStorageManager=${Environment.isExternalStorageManager()} | " +
                    "rootItems=${rootFiles?.size ?: "NULL"}"
        )
    }

    /**
     * Poori Pictures/Download waghera scan nahi karta.
     * Sirf naam se cache, temp, tmp, logs, .thumbnails folders dhundhta hai.
     */
    private fun findAndScanResidualFolders(
        directory: File,
        result: MutableList<ResidualFile>,
        seenPaths: MutableSet<String>,
        depth: Int = 0,
        maxDepth: Int = 8
    ) {
        if (depth > maxDepth) return

        val children = tryListFiles(directory) ?: return

        for (child in children) {
            if (!child.isDirectory) continue
            if (child.name.equals("Android", ignoreCase = true) && depth == 0) continue

            val folderName = child.name.lowercase()

            if (folderName in collectAllFolderNames) {
                scanDirectory(child, result, seenPaths, collectAll = true)
            } else {
                findAndScanResidualFolders(child, result, seenPaths, depth + 1, maxDepth)
            }
        }
    }

    private fun scanDirectory(
        directory: File,
        result: MutableList<ResidualFile>,
        seenPaths: MutableSet<String>,
        collectAll: Boolean,
        maxDepth: Int = 10
    ) {
        if (!directory.exists()) return

        val beforeCount = result.size
        val listable = tryListFiles(directory)

        if (listable == null) {
            showLog("ResidualScanner: skip (not listable) ${directory.absolutePath}")
            return
        }

        directory.walkTopDown()
            .onFail { file, exception ->
                showLog("ResidualScanner: walk fail ${file.absolutePath} -> ${exception.message}")
            }
            .maxDepth(maxDepth)
            .filter { it.isFile && (collectAll || isResidualFile(it)) }
            .forEach { file -> addFile(file, result, seenPaths) }

        val found = result.size - beforeCount
        showLog(
            "ResidualScanner: '${directory.name}' -> found=$found | " +
                    "path=${directory.absolutePath} | collectAll=$collectAll"
        )
    }

    private fun isResidualFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        if (extension in residualExtensions) return true

        val parentName = file.parentFile?.name?.lowercase().orEmpty()
        if (parentName in residualFolderNames) return true

        val fileName = file.name.lowercase()
        return fileName.endsWith(".tmp") ||
                fileName.endsWith(".log") ||
                fileName.endsWith(".temp") ||
                fileName.contains("crash") && fileName.endsWith(".txt")
    }

    private fun tryListFiles(directory: File): Array<File>? {
        return try {
            directory.listFiles()
        } catch (exception: SecurityException) {
            showLog("ResidualScanner: SecurityException on ${directory.absolutePath}")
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
