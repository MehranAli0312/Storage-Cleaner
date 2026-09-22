package com.phone.cleaner.junk.remover.storage.boost.notification.daily

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.JunkTreeScanUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.WhatsAppMediaUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withContext

class HeavySignalCollector(
    private val context: Context,
    private val junkTreeScanUseCase: JunkTreeScanUseCase,
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val whatsAppMediaUseCase: WhatsAppMediaUseCase,
) {

    fun canScan(): Boolean = StoragePermissionCompat.hasStorageAccess(context)

    suspend fun collect(nowMs: Long): SignalSnapshot = withContext(Dispatchers.IO) {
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

    private suspend fun junkTotalBytes(nowMs: Long): SignalReading? {
        val total = junkTreeScanUseCase.scanJunkTree().totalJunkBytes

        if (total <= 0L) return null
        return SignalReading.ofBytes(SignalType.JUNK_TOTAL_BYTES, total, nowMs)
    }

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

    private suspend fun compressibleSavingsBytes(nowMs: Long): SignalReading? {
        val photoBytes = getMediaFilesUseCase.getImagesSnapshot().sumOf { it.sizeInBytes }
        val videoBytes = getMediaFilesUseCase.getAllVideosSorted().sumOf { it.sizeInBytes }

        val savings = (photoBytes + videoBytes).estimatedCompressionSavings()
        if (savings <= 0L) return null
        return SignalReading.ofBytes(SignalType.COMPRESSIBLE_SAVINGS_BYTES, savings, nowMs)
    }

    private inline fun read(block: () -> SignalReading?): SignalReading? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        null
    }

    private companion object {

        const val BYTES_PER_KB = 1024L
    }
}
