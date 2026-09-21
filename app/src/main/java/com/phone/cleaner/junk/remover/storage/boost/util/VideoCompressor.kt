package com.phone.cleaner.junk.remover.storage.boost.util

import android.content.ContentValues
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import kotlin.math.sqrt

@UnstableApi
object VideoCompressor {

    private const val MOVIES_SUBDIR = COMPRESSED_VIDEOS_FOLDER
    private const val PROGRESS_POLL_INTERVAL_MS = 200L
    private const val MIN_TARGET_BITRATE = 200_000
    private const val MAX_TARGET_BITRATE = 10_000_000

    suspend fun compressVideo(
        context: Context,
        sourcePath: String,
        compressionLevel: Int,
        onProgress: (Int) -> Unit = {},
    ): File? = coroutineScope {
        val source = File(sourcePath)
        if (!source.exists() || source.length() <= 0L) return@coroutineScope null

        val savingsRatio = compressionLevel.compressionSavingsRatio()
        val keepRatio = (1.0 - savingsRatio).coerceIn(0.15, 0.95)
        val targetBitrate = estimateTargetBitrate(sourcePath, keepRatio)
        val scale = sqrt(keepRatio).toFloat().coerceIn(0.35f, 0.98f)

        val outDir = File(context.cacheDir, "compressed_videos").apply { mkdirs() }
        val outFile = File(
            outDir,
            "compressed_${source.nameWithoutExtension}_${compressionLevel}_${System.currentTimeMillis()}.mp4",
        )
        if (outFile.exists()) outFile.delete()

        val mediaItem = MediaItem.fromUri(Uri.fromFile(source))
        val effects = Effects(
            emptyList(),
            listOf(
                ScaleAndRotateTransformation.Builder()
                    .setScale(scale, scale)
                    .build(),
            ),
        )
        val editedMediaItem = EditedMediaItem.Builder(mediaItem)
            .setEffects(effects)
            .setRemoveAudio(false)
            .build()

        val encoderFactory = DefaultEncoderFactory.Builder(context)
            .setRequestedVideoEncoderSettings(
                VideoEncoderSettings.Builder()
                    .setBitrate(targetBitrate)
                    .build(),
            )
            .build()

        val exportedFile = CompletableDeferred<File?>()
        val transformer = Transformer.Builder(context)
            .setVideoMimeType(MimeTypes.VIDEO_H264)
            .setEncoderFactory(encoderFactory)
            .addListener(
                object : Transformer.Listener {
                    override fun onCompleted(
                        composition: Composition,
                        exportResult: ExportResult
                    ) {
                        exportedFile.complete(outFile.takeIf { it.exists() && it.length() > 0L })
                    }

                    override fun onError(
                        composition: Composition,
                        exportResult: ExportResult,
                        exportException: ExportException,
                    ) {
                        outFile.delete()
                        exportedFile.complete(null)
                    }
                },
            )
            .build()

        transformer.start(editedMediaItem, outFile.absolutePath)
        val progressJob = launch { trackProgress(transformer, onProgress) }

        try {
            exportedFile.await()
        } catch (cancellation: CancellationException) {
            transformer.cancel()
            outFile.delete()
            throw cancellation
        } finally {
            progressJob.cancel()
        }
    }

    private suspend fun trackProgress(transformer: Transformer, onProgress: (Int) -> Unit) {
        val progressHolder = ProgressHolder()
        while (currentCoroutineContext().isActive) {
            if (transformer.getProgress(progressHolder) == Transformer.PROGRESS_STATE_AVAILABLE) {
                onProgress(progressHolder.progress)
            }
            delay(PROGRESS_POLL_INTERVAL_MS)
        }
    }

    fun saveToMovies(context: Context, sourcePath: String, displayName: String): Uri? {
        val source = File(sourcePath)
        if (!source.exists() || source.length() <= 0L) return null

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveViaMediaStore(context, source, displayName)
            } else {
                saveViaPublicDirectory(context, source, displayName)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun estimateTargetBitrate(sourcePath: String, keepRatio: Double): Int {
        val fileSize = File(sourcePath).length()
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(sourcePath)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?: return defaultTargetBitrate(keepRatio)
            if (durationMs <= 0L) return defaultTargetBitrate(keepRatio)

            val estimatedOriginalBitrate =
                ((fileSize * 8 * 1000) / durationMs).toInt().coerceAtLeast(MIN_TARGET_BITRATE)
            (estimatedOriginalBitrate * keepRatio).toInt()
                .coerceIn(MIN_TARGET_BITRATE, MAX_TARGET_BITRATE)
        } catch (_: Exception) {
            defaultTargetBitrate(keepRatio)
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun defaultTargetBitrate(keepRatio: Double): Int =
        (2_000_000 * keepRatio).toInt().coerceIn(MIN_TARGET_BITRATE, MAX_TARGET_BITRATE)

    private fun saveViaMediaStore(context: Context, source: File, displayName: String): Uri? {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(
                MediaStore.Video.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_MOVIES}/$MOVIES_SUBDIR",
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }

        val uri = resolver.insert(collection, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { output ->
                source.inputStream().use { input -> input.copyTo(output) }
            } ?: run {
                resolver.delete(uri, null, null)
                return null
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            uri
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun saveViaPublicDirectory(context: Context, source: File, displayName: String): Uri? {
        val moviesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
        val outDir = File(moviesDir, MOVIES_SUBDIR).apply { mkdirs() }
        val outFile = File(outDir, displayName)
        source.inputStream().use { input ->
            FileOutputStream(outFile).use { output -> input.copyTo(output) }
        }
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DATA, outFile.absolutePath)
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
        }
        return context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: Uri.fromFile(outFile)
    }
}
