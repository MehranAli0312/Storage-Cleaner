package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.residualFileExtensions
import com.phone.cleaner.junk.remover.storage.boost.util.residualFolderNames
import com.example.common.showLog
import java.io.File

class JunkResidualFilesScanner(private val context: Context) {

    fun scanJunkResidualFiles(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()

        val externalRoot = Environment.getExternalStorageDirectory()
        logStorageDiagnostics(externalRoot)

        JunkFileScanSupport.scanDirectory(
            directory = File(externalRoot, "LOST.DIR"),
            result = result,
            seenPaths = seenPaths,
            collectAll = true,
            matchesFile = { true },
            tag = "JunkResidualFilesScanner",
        )

        JunkFileScanSupport.findAndScanNamedFolders(
            directory = externalRoot,
            folderNames = residualFolderNames,
            result = result,
            seenPaths = seenPaths,
            tag = "JunkResidualFilesScanner",
        )

        scanResidualFilesOnStorage(externalRoot, result, seenPaths)

        showLog("JunkResidualFilesScanner: total found = ${result.size}")
        return result
    }

    private fun scanResidualFilesOnStorage(
        root: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        depth: Int = 0,
        maxDepth: Int = 6,
    ) {
        if (depth > maxDepth) return

        val children = JunkFileScanSupport.tryListFiles(root) ?: return

        for (child in children) {
            if (child.isFile && isResidualFile(child)) {
                JunkFileScanSupport.addFile(child, result, seenPaths)
            } else if (child.isDirectory) {
                if (child.name.equals("Android", ignoreCase = true) && depth == 0) continue
                scanResidualFilesOnStorage(child, result, seenPaths, depth + 1, maxDepth)
            }
        }
    }

    private fun isResidualFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        if (extension in residualFileExtensions) return true

        val fileName = file.name.lowercase()
        return fileName.contains("crash") && fileName.endsWith(".txt")
    }

    private fun logStorageDiagnostics(externalRoot: File) {
        val rootFiles = JunkFileScanSupport.tryListFiles(externalRoot)
        showLog(
            "JunkResidualFilesScanner: root=${externalRoot.absolutePath} | " +
                    "exists=${externalRoot.exists()} | canRead=${externalRoot.canRead()} | " +
                    "isExternalStorageManager=${StoragePermissionCompat.isManagerModeEnabled()} | " +
                    "rootItems=${rootFiles?.size ?: "NULL"}",
        )
    }
}
