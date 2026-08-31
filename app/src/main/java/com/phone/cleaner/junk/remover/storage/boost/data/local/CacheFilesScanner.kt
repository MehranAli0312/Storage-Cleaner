package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.util.cacheFolderNames
import com.example.common.showLog
import java.io.File

class CacheFilesScanner(private val context: Context) {

    fun scanCacheFiles(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()

        listOfNotNull(
            context.cacheDir,
            context.externalCacheDir,
            context.codeCacheDir,
        ).forEach { directory ->
            JunkFileScanSupport.scanDirectory(
                directory = directory,
                result = result,
                seenPaths = seenPaths,
                collectAll = true,
                matchesFile = { true },
                tag = "CacheFilesScanner",
            )
        }

        context.getExternalFilesDir(null)?.let { externalFiles ->
            val cacheDir = File(externalFiles, "cache")
            JunkFileScanSupport.scanDirectory(
                directory = cacheDir,
                result = result,
                seenPaths = seenPaths,
                collectAll = true,
                matchesFile = { true },
                tag = "CacheFilesScanner",
            )
        }

        JunkFileScanSupport.findAndScanNamedFolders(
            directory = Environment.getExternalStorageDirectory(),
            folderNames = cacheFolderNames,
            result = result,
            seenPaths = seenPaths,
            tag = "CacheFilesScanner",
        )

        showLog("CacheFilesScanner: total found = ${result.size}")
        return result
    }
}
