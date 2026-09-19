package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.util.thumbnailFolderNames
import java.io.File

class ThumbnailFilesScanner(private val context: Context) {

    fun scanThumbnailFiles(): List<JunkFile> {
        val folders = mutableListOf<File>()
        val storageRoot = Environment.getExternalStorageDirectory()

        JunkFileScanSupport.findNamedFolders(
            directory = storageRoot,
            folderNames = thumbnailFolderNames,
            result = folders,
        )

        return folders.mapNotNull { folder ->
            val sizeBytes = JunkFileScanSupport.directorySizeBytes(folder)
            if (sizeBytes <= 0L) return@mapNotNull null

            val name = runCatching {
                folder.relativeTo(storageRoot).path
            }.getOrDefault(folder.name)

            JunkFile(
                name = name.replace('\\', '/'),
                path = folder.absolutePath,
                sizeBytes = sizeBytes,
            )
        }
    }
}
