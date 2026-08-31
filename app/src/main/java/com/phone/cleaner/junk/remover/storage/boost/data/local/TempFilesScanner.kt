package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.util.tempFileExtensions
import com.phone.cleaner.junk.remover.storage.boost.util.tempFolderNames
import com.example.common.showLog
import java.io.File

class TempFilesScanner(private val context: Context) {

    fun scanTempFiles(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()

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
                tag = "TempFilesScanner",
            )
        }

        JunkFileScanSupport.findAndScanNamedFolders(
            directory = Environment.getExternalStorageDirectory(),
            folderNames = tempFolderNames,
            result = result,
            seenPaths = seenPaths,
            tag = "TempFilesScanner",
        )

        JunkFileScanSupport.scanDirectory(
            directory = context.cacheDir,
            result = result,
            seenPaths = seenPaths,
            collectAll = false,
            matchesFile = { file -> isTempFile(file) },
            tag = "TempFilesScanner",
            maxDepth = 6,
        )

        showLog("TempFilesScanner: total found = ${result.size}")
        return result
    }

    private fun isTempFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        if (extension in tempFileExtensions) return true

        val parentName = file.parentFile?.name?.lowercase().orEmpty()
        if (parentName in tempFolderNames) return true

        val fileName = file.name.lowercase()
        return fileName.endsWith(".tmp") || fileName.endsWith(".temp")
    }
}
