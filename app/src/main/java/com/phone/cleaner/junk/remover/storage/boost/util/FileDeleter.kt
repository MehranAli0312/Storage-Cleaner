package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ContentResolver
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.net.toUri
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class DeleteResult(
    val deletedPaths: List<String>,
    val failedPaths: List<String>,
    val freedBytes: Long = 0L,
) {
    val deletedCount: Int get() = deletedPaths.size
    val failedCount: Int get() = failedPaths.size

    fun toCleanResult(): CleanResult = CleanResult(
        deletedCount = deletedCount,
        failedCount = failedCount,
        freedBytes = freedBytes,
    )
}

object FileDeleter {

    private const val CONTENT_SCHEME_PREFIX = "content://"
    private const val EXTERNAL_VOLUME = "external"

    suspend fun deleteFiles(
        paths: List<String>,
        contentResolver: ContentResolver? = null,
        onProgress: ((processed: Int) -> Unit)? = null,
    ): DeleteResult = withContext(Dispatchers.IO) {
        val deleted = mutableListOf<String>()
        val failed = mutableListOf<String>()
        var freedBytes = 0L

        paths.forEachIndexed { index, path ->
            val sizeBytes: Long
            val wasDeleted: Boolean

            if (path.startsWith(CONTENT_SCHEME_PREFIX)) {
                val uri = path.toUri()
                sizeBytes = contentResolver?.sizeOf(uri) ?: 0L
                wasDeleted = contentResolver?.deleteContent(uri) == true
            } else {
                val file = File(path)
                sizeBytes = if (file.exists() && file.isFile) file.length() else 0L
                wasDeleted = runCatching { file.exists() && file.delete() }.getOrDefault(false)
                if (wasDeleted) contentResolver?.removeStaleMediaRow(path)
            }

            if (wasDeleted) {
                deleted.add(path)
                freedBytes += sizeBytes
            } else {
                failed.add(path)
            }
            onProgress?.invoke(index + 1)
        }

        DeleteResult(deletedPaths = deleted, failedPaths = failed, freedBytes = freedBytes)
    }

    private fun ContentResolver.deleteContent(uri: Uri): Boolean = try {
        delete(uri, null, null) > 0
    } catch (_: Exception) {
        false
    }

    private fun ContentResolver.removeStaleMediaRow(path: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) return
        runCatching {
            delete(
                MediaStore.Files.getContentUri(EXTERNAL_VOLUME),
                "${MediaStore.MediaColumns.DATA}=?",
                arrayOf(path),
            )
        }
    }

    private fun ContentResolver.sizeOf(uri: Uri): Long = try {
        query(uri, arrayOf(MediaStore.MediaColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getLong(0) else 0L
        } ?: 0L
    } catch (_: Exception) {
        0L
    }
}
