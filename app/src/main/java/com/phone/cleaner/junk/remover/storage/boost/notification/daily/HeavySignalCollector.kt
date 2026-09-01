package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AppInternalStorageUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CacheFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.EmptyFoldersUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.JunkResidualFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.StorageApkFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.TempFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.WhatsAppMediaUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withContext

/**
 * The readings that cost a walk of the storage volume, taken about once a week.
 *
 * Every figure here is produced by the same code the matching screen runs, not by a cheaper
 * approximation of it: the junk total is the six Junk Cleaner scanners summed, the duplicate
 * count is Junk Cleaner's own size-then-content-hash pass, the compression saving is the
 * Compress dashboard's estimate. That is what lets a notification promise "1.2 GB" and have
 * the screen agree when it opens.
 *
 * Nothing calls this on the main path. It runs from [HeavySignalScanWorker], which the
 * system only starts while the device is charging, idle and on an unmetered link.
 */
class HeavySignalCollector(
    private val context: Context,
    private val storageApkFilesUseCase: StorageApkFilesUseCase,
    private val junkResidualFilesUseCase: JunkResidualFilesUseCase,
    private val appInternalStorageUseCase: AppInternalStorageUseCase,
    private val tempFilesUseCase: TempFilesUseCase,
    private val cacheFilesUseCase: CacheFilesUseCase,
    private val emptyFoldersUseCase: EmptyFoldersUseCase,
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val whatsAppMediaUseCase: WhatsAppMediaUseCase,
) {

    /**
     * Without storage access none of this can be read, and a scan that reports zero would
     * poison the snapshot for a week. The caller is told so it can leave the cached
     * readings alone.
     */
    fun canScan(): Boolean = StoragePermissionCompat.hasStorageAccess(context)

    suspend fun collect(nowMs: Long): SignalSnapshot = withContext(Dispatchers.IO) {
        // Run in sequence rather than in parallel: this is already the heaviest thing the
        // app does, and six concurrent volume walks on a mid-range device is how a
        // background scan turns into an OEM task-killer's example of a misbehaving app.
        SignalSnapshot.of(
            listOfNotNull(
                read { junkTotalBytes(nowMs) },
                read { duplicatePhotoCount(nowMs) },
                read { screenshotCount(nowMs) },
                read { whatsAppMediaBytes(nowMs) },
                read { compressibleSavingsBytes(nowMs) },
            ),
        )
    }

    /** The same six scanners Junk Cleaner runs, summed the way its total row is. */
    private fun junkTotalBytes(nowMs: Long): SignalReading? {
        val total = listOf(
            storageApkFilesUseCase.scanStorageApkFiles().sumOf { it.sizeKb.toLong() * BYTES_PER_KB },
            junkResidualFilesUseCase.scanJunkResidualFiles().sumOf { it.sizeBytes },
            appInternalStorageUseCase.scanAppInternalStorage().sumOf { it.sizeBytes },
            tempFilesUseCase.scanTempFiles().sumOf { it.sizeBytes },
            cacheFilesUseCase.scanCacheFiles().sumOf { it.sizeBytes },
            emptyFoldersUseCase.scanEmptyFolders().sumOf { it.sizeBytes },
        ).sum()

        if (total <= 0L) return null
        return SignalReading.ofBytes(SignalType.JUNK_TOTAL_BYTES, total, nowMs)
    }

    /**
     * Files that have at least one exact copy, counted the way Duplicate Photos lists them —
     * every file in a duplicate group, not the number of groups.
     */
    private suspend fun duplicatePhotoCount(nowMs: Long): SignalReading? {
        val count = getMediaFilesUseCase.getDuplicateImages().sumOf { it.files.size }
        if (count <= 0) return null
        return SignalReading.ofCount(SignalType.DUPLICATE_PHOTO_COUNT, count, nowMs)
    }

    private suspend fun screenshotCount(nowMs: Long): SignalReading? {
        val count = getMediaFilesUseCase.getScreenshotPhotos().size
        if (count <= 0) return null
        return SignalReading.ofCount(SignalType.SCREENSHOT_COUNT, count, nowMs)
    }

    /** Images, videos, audio and documents together, as the WhatsApp Cleaner header adds up. */
    private suspend fun whatsAppMediaBytes(nowMs: Long): SignalReading? {
        val total = listOf(
            whatsAppMediaUseCase.getImages(),
            whatsAppMediaUseCase.getVideos(),
            whatsAppMediaUseCase.getAudios(),
            whatsAppMediaUseCase.getDocuments(),
        ).sumOf { flow -> flow.toList().sumOf { it.sizeInBytes } }

        if (total <= 0L) return null
        return SignalReading.ofBytes(SignalType.WHATSAPP_MEDIA_BYTES, total, nowMs)
    }

    /**
     * What the Compress dashboard offers to save across photos and videos.
     *
     * Every photo and every video, exactly as the dashboard counts them — a screenshot is
     * compressible too, and excluding one here would put a smaller number in the
     * notification than the screen shows.
     */
    private suspend fun compressibleSavingsBytes(nowMs: Long): SignalReading? {
        val photoBytes = getMediaFilesUseCase.getImages().toList().sumOf { it.sizeInBytes }
        val videoBytes = getMediaFilesUseCase.getAllVideosSorted().sumOf { it.sizeInBytes }

        val savings = (photoBytes + videoBytes).estimatedCompressionSavings()
        if (savings <= 0L) return null
        return SignalReading.ofBytes(SignalType.COMPRESSIBLE_SAVINGS_BYTES, savings, nowMs)
    }

    /** A volume the app cannot finish walking costs that signal, not the whole scan. */
    private inline fun read(block: () -> SignalReading?): SignalReading? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private companion object {

        /** `AppInfo` carries an APK's size in kilobytes; every other scanner reports bytes. */
        const val BYTES_PER_KB = 1024L
    }
}
