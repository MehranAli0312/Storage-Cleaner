package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.util.tempFileExtensions
import com.phone.cleaner.junk.remover.storage.boost.util.tempFolderNames
import java.io.File

class TempFilesScanner(private val context: Context) {

    fun scanTempFiles(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()
        val storageRoot = Environment.getExternalStorageDirectory()

        listOfNotNull(
            context.cacheDir?.parentFile?.let { File(it, "temp") },
            context.externalCacheDir?.parentFile?.let { File(it, "temp") },
        ).forEach { directory ->
            JunkFileScanSupport.scanDirectory(
                directory = directory,
                result = result,
                seenPaths = seenPaths,
                collectAll = true,
                matchesFile = { true },
            )
        }

        JunkFileScanSupport.findAndScanNamedFolders(
            directory = storageRoot,
            folderNames = tempFolderNames,
            result = result,
            seenPaths = seenPaths,
        )

        File(storageRoot, "Android/media").takeIf { it.isDirectory }?.let { mediaRoot ->
            JunkFileScanSupport.findAndScanNamedFolders(
                directory = mediaRoot,
                folderNames = tempFolderNames,
                result = result,
                seenPaths = seenPaths,
                maxDepth = 6,
                skipAndroidAtRoot = false,
            )
        }

        JunkFileScanSupport.scanDirectory(
            directory = context.cacheDir,
            result = result,
            seenPaths = seenPaths,
            collectAll = false,
            matchesFile = { file -> isTempFile(file) },
            maxDepth = 6,
        )

        scanTempFilesOnStorage(
            root = storageRoot,
            result = result,
            seenPaths = seenPaths,
        )

        return result
    }

    private fun scanTempFilesOnStorage(
        root: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        depth: Int = 0,
        maxDepth: Int = 5,
    ) {
        if (depth > maxDepth) return

        val children = JunkFileScanSupport.tryListFiles(root) ?: return

        for (child in children) {
            if (child.isFile && isTempFile(child)) {
                JunkFileScanSupport.addFile(child, result, seenPaths)
            } else if (child.isDirectory) {
                if (child.name.equals("Android", ignoreCase = true) && depth == 0) continue
                scanTempFilesOnStorage(child, result, seenPaths, depth + 1, maxDepth)
            }
        }
    }

    private fun isTempFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        if (extension in tempFileExtensions) return true

        val parentName = file.parentFile?.name?.lowercase().orEmpty()
        if (parentName in tempFolderNames) return true

        val fileName = file.name.lowercase()
        return fileName.endsWith(".tmp") ||
            fileName.endsWith(".temp") ||
            fileName.endsWith(".crdownload") ||
            fileName.endsWith(".partial")
    }
}
