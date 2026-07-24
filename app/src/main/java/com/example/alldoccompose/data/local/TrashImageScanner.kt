package com.example.alldoccompose.data.local

import android.content.ContentResolver
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.util.SpecialImageFilters
import com.example.alldoccompose.util.toReadableDate
import com.example.alldoccompose.util.toReadableSize
import com.example.common.showLog
import java.io.File

class TrashImageScanner(
    private val context: Context,
) {

    private val trashFolderNames = setOf(
        ".trash",
        "trash",
        "recycle",
        ".recycle",
        "recycle_bin",
        ".recyclebin",
        "recycle bin",
        ".recycle_bin",
        ".Trash",
    )

    fun scan(contentResolver: ContentResolver): List<MediaFile> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<MediaFile>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            queryTrashedFromMediaStore(contentResolver, seen, result)
        }

        scanTrashFolders(seen, result)

        return result.sortedByDescending { it.dateModified }
    }

    private fun queryTrashedFromMediaStore(
        contentResolver: ContentResolver,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val projection = arrayOf(
            MediaStore.Images.ImageColumns.DATA,
            MediaStore.Images.ImageColumns.DISPLAY_NAME,
            MediaStore.Images.ImageColumns.SIZE,
            MediaStore.Images.ImageColumns.DATE_MODIFIED,
        )
        val selection = "${MediaStore.MediaColumns.IS_TRASHED}=?"
        val selectionArgs = arrayOf("1")

        for (uri in imageContentUris()) {
            try {
                contentResolver.query(
                    uri,
                    projection,
                    selection,
                    selectionArgs,
                    "${MediaStore.Images.ImageColumns.DATE_MODIFIED} DESC",
                )?.use { cursor ->
                    appendFromCursor(cursor, seen, result)
                }
            } catch (exception: Exception) {
                showLog("TrashImageScanner: MediaStore trashed query failed: ${exception.message}")
            }
        }
    }

    private fun scanTrashFolders(
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val roots = buildList {
            Environment.getExternalStorageDirectory()?.let { add(it) }
        }.distinctBy { it.absolutePath }

        for (root in roots) {
            findTrashImagesInDirectory(root, seen, result, depth = 0)
        }
    }

    private fun findTrashImagesInDirectory(
        directory: File,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
        depth: Int,
    ) {
        if (depth > 8) return

        val children = JunkFileScanSupport.tryListFiles(directory) ?: return

        for (child in children) {
            if (!child.isDirectory) continue
            if (child.name.equals("Android", ignoreCase = true) && depth == 0) continue

            val folderName = child.name.lowercase()
            if (folderName in trashFolderNames || folderName.startsWith(".trash")) {
                collectImagesInFolder(child, seen, result)
            } else {
                findTrashImagesInDirectory(child, seen, result, depth + 1)
            }
        }
    }

    private fun collectImagesInFolder(
        directory: File,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        directory.walkTopDown()
            .onFail { file, exception ->
                showLog("TrashImageScanner: walk fail ${file.absolutePath} -> ${exception.message}")
            }
            .maxDepth(10)
            .filter { file -> file.isFile && SpecialImageFilters.isImageFile(file) }
            .forEach { file -> addMediaFile(file, seen, result) }
    }

    private fun appendFromCursor(
        cursor: android.database.Cursor,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DATA)
        val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DISPLAY_NAME)
        val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.SIZE)
        val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.ImageColumns.DATE_MODIFIED)

        while (cursor.moveToNext()) {
            val path = cursor.getStringOrNull(pathColumn) ?: continue
            val file = File(path)
            if (!file.exists() || file.length() <= 0L) continue
            addMediaFile(file, seen, result, cursor, nameColumn, sizeColumn, dateColumn)
        }
    }

    private fun addMediaFile(
        file: File,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
        cursor: android.database.Cursor? = null,
        nameColumn: Int = -1,
        sizeColumn: Int = -1,
        dateColumn: Int = -1,
    ) {
        val path = file.absolutePath
        if (!seen.add(path)) return

        val name = cursor?.getString(nameColumn) ?: file.name
        val size = cursor?.getLong(sizeColumn) ?: file.length()
        val dateModified = cursor?.getLong(dateColumn) ?: (file.lastModified() / 1000L)

        result += MediaFile(
            path = path,
            name = name,
            readableSize = size.toReadableSize(),
            readableDate = dateModified.toReadableDate(),
            sizeInBytes = size,
            dateModified = dateModified,
        )
    }

    private fun imageContentUris() = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                add(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
            } catch (_: Exception) {
            }
            try {
                add(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY))
            } catch (_: Exception) {
            }
        } else {
            add(MediaStore.Images.Media.getContentUri("external"))
        }
    }
}
