package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.ContentResolver
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaType
import com.phone.cleaner.junk.remover.storage.boost.util.SpecialMediaFilters
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableSize
import com.example.common.showLog
import java.io.File
import android.net.Uri
import com.phone.cleaner.junk.remover.storage.boost.util.SpecialMediaFilters.isVideoFile

class TrashMediaScanner(
    private val context: Context,
) {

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
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.IS_TRASHED
        )

        val selection = "${MediaStore.MediaColumns.IS_TRASHED}=?"
        val selectionArgs = arrayOf("1")
        for (uri in mediaContentUris) {
            try {
                contentResolver.query(
                    uri,
                    projection,
                    selection,
                    selectionArgs,
                    "${MediaStore.MediaColumns.DATE_MODIFIED} DESC",
                )?.use { cursor ->
                    appendFromCursor(
                        cursor = cursor,
                        collectionUri = uri,
                        seen = seen,
                        result = result
                    )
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
        val roots = listOfNotNull(
            Environment.getExternalStorageDirectory(),
            context.getExternalFilesDirs(null).firstOrNull()?.parentFile?.parentFile?.parentFile
        ).distinctBy { it.absolutePath }

        roots.forEach { root ->
            findTrashDirectories(root, seen, result)
        }
    }

    private fun findTrashDirectories(
        root: File,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {

        root.walkTopDown().maxDepth(8).onFail { file, e ->
            showLog("Cannot access : ${file.absolutePath} ${e.message}")
        }.forEach { file ->

            if (!file.isDirectory) return@forEach

            val name = file.name.lowercase()

            if (
                name.contains("trash") ||
                name.contains("recycle") ||
                name.contains("deleted")
            ) {
                file.walkTopDown()
                    .maxDepth(10)
                    .forEach { child ->

                        if (!child.isFile) return@forEach

                        if (!SpecialMediaFilters.isMediaFile(child))
                            return@forEach

                        addMediaFile(
                            child,
                            seen,
                            result
                        )
                    }
            }
        }
    }


    private fun appendFromCursor(
        cursor: android.database.Cursor,
        collectionUri: android.net.Uri,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val idColumn =
            cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)

        val nameColumn =
            cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)

        val sizeColumn =
            cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)

        val dateColumn =
            cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)

        while (cursor.moveToNext()) {

            val id = cursor.getLong(idColumn)
            val contentUri = android.content.ContentUris.withAppendedId(
                collectionUri,
                id
            )

            val mediaType =
                if (collectionUri.toString().contains("/video"))
                    MediaType.VIDEO
                else
                    MediaType.IMAGE

            val name = cursor.getString(nameColumn) ?: ""
            val size = cursor.getLong(sizeColumn)
            val date = cursor.getLong(dateColumn)

            if (!seen.add(contentUri.toString())) continue

            result += MediaFile(
                path = contentUri.toString(),
                name = name,
                readableSize = size.toReadableSize(),
                readableDate = date.toReadableDate(),
                sizeInBytes = size,
                dateModified = date,
                mediaType = mediaType,
            )
        }
    }

    private fun addMediaFile(
        file: File,
        seen: MutableSet<String>,
        result: MutableList<MediaFile>,
    ) {
        val path = file.absolutePath

        if (!seen.add(path)) return

        val size = file.length()
        val dateModified = file.lastModified() / 1000L
        val mediaType =
            if (isVideoFile(file))
                MediaType.VIDEO
            else
                MediaType.IMAGE

        result += MediaFile(
            path = path,
            name = file.name,
            readableSize = size.toReadableSize(),
            readableDate = dateModified.toReadableDate(),
            sizeInBytes = size,
            dateModified = dateModified,
            mediaType = mediaType,
        )
    }

    private val mediaContentUris: List<Uri> by lazy {

        buildList {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                runCatching {
                    add(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
                }

                runCatching {
                    add(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY))
                }

                runCatching {
                    add(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL))
                }

                runCatching {
                    add(MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY))
                }

            } else {

                add(MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                add(MediaStore.Video.Media.EXTERNAL_CONTENT_URI)

            }
        }
    }
}
