package com.example.alldoccompose.data.local

import android.content.Context
import android.database.Cursor
import android.os.Build
import android.provider.MediaStore
import androidx.core.database.getStringOrNull
import com.example.alldoccompose.domain.models.AllDocumentEntity
import com.example.alldoccompose.util.DocumentType
import com.example.alldoccompose.util.getDocumentExtensions
import com.example.alldoccompose.util.getDocumentMimeTypes
import com.example.alldoccompose.util.resolveDocumentType
import com.example.alldoccompose.util.toReadableDate
import com.example.alldoccompose.util.toReadableSize
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File

class AllDocumentsSource {

    fun getAllDocuments(context: Context): Flow<AllDocumentEntity?> = flow {

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Files.getContentUri("external")
        }

        val projection =
            arrayOf(
                MediaStore.Files.FileColumns.DATA,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.DATE_MODIFIED,
                MediaStore.Files.FileColumns.MIME_TYPE
            )

        val documentMimeTypes = getDocumentMimeTypes()
        val placeholders = documentMimeTypes.joinToString(",") { "?" }
        val mimeSelection = "${MediaStore.Files.FileColumns.MIME_TYPE} IN ($placeholders)"
        val selection = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // OOXML files are often indexed as zip/null MIME on Android 8/9.
            "($mimeSelection OR ${MediaStore.Files.FileColumns.MIME_TYPE} IS NULL OR " +
                    "${MediaStore.Files.FileColumns.MIME_TYPE} IN ('application/zip', 'application/octet-stream', 'application/x-zip', 'application/x-zip-compressed'))"
        } else {
            mimeSelection
        }

        val sortOrder = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
        val processedPaths = mutableSetOf<String>()
        var foundAny = false

        context.contentResolver.query(
            collection,
            projection,
            selection,
            documentMimeTypes,
            sortOrder
        )?.use { cursor ->
            foundAny = this.emitDocumentsFromCursor(cursor, processedPaths) || foundAny
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            context.contentResolver.query(
                collection,
                projection,
                buildExtensionSelection(),
                null,
                sortOrder
            )?.use { cursor ->
                foundAny = this.emitDocumentsFromCursor(cursor, processedPaths) || foundAny
            }
        }

        if (!foundAny) {
            showLog("DocumentsSource: getAllDocuments: no file found")
            emit(null)
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun FlowCollector<AllDocumentEntity?>.emitDocumentsFromCursor(
        cursor: Cursor,
        processedPaths: MutableSet<String>
    ): Boolean {
        val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
        val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
        val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
        val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)
        val mimeColumn = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)

        var foundAny = false

        while (cursor.moveToNext()) {
            currentCoroutineContext().ensureActive()

            val path = cursor.getStringOrNull(pathColumn) ?: continue
            if (processedPaths.contains(path)) continue

            val file = File(path)
            if (!file.exists() || file.length() <= 0L) continue

            val mimeType = cursor.getStringOrNull(mimeColumn)
            val name = cursor.getStringOrNull(nameColumn) ?: file.name
            val documentType = resolveDocumentType(name, mimeType) ?: continue

            processedPaths.add(path)
            foundAny = true

            val size = cursor.getLong(sizeColumn)
            val dateModified = cursor.getLong(dateColumn)

            emit(
                AllDocumentEntity(
                    path = path,
                    name = name,
                    readableSize = size.toReadableSize(),
                    readableDate = dateModified.toReadableDate(),
                    sizeInBytes = size,
                    dateModifiedRaw = dateModified,
                    documentType = documentType,
                    fileExtension = file.extension
                )
            )
        }

        return foundAny
    }

    private fun extensionToDocumentType(extension: String): DocumentType =
        when (extension.lowercase()) {
            "pdf" -> DocumentType.PDF
            "doc", "docx" -> DocumentType.WORD
            "xls", "xlsx" -> DocumentType.EXCEL
            "ppt", "pptx" -> DocumentType.POWERPOINT
            "html", "htm" -> DocumentType.HTML
            else -> DocumentType.TEXT
        }

    private fun buildExtensionSelection(): String {
        return getDocumentExtensions().joinToString(" OR ") { ext ->
            "(${MediaStore.Files.FileColumns.DISPLAY_NAME} LIKE '%$ext' OR " +
                    "${MediaStore.Files.FileColumns.DATA} LIKE '%$ext')"
        }
    }
}
