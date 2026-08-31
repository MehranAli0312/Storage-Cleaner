package com.phone.cleaner.junk.remover.storage.boost.upgrade.data

import android.content.Context
import android.os.Environment
import android.os.StatFs
import android.provider.MediaStore
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

internal val UrgencyOrange = Color(0xFFFF8A3D)
internal val BestOfferGreen = Color(0xFF22C55E)
internal val TrialBadgeGreen = Color(0xFF16A34A)

internal data class StorageStats(val usedPercent: Int)

internal data class MediaBadgeCounts(val photos: Int, val files: Int)

internal fun readStorageStats(@Suppress("UNUSED_PARAMETER") context: Context): StorageStats {
    return runCatching {
        val path = Environment.getDataDirectory().path
        val stat = StatFs(path)
        val total = stat.totalBytes.coerceAtLeast(1L)
        val free = stat.availableBytes.coerceAtLeast(0L)
        val used = (total - free).coerceAtLeast(0L)
        val percent = ((used.toDouble() / total.toDouble()) * 100.0).roundToInt().coerceIn(1, 99)
        StorageStats(percent)
    }.getOrElse {
        StorageStats(68)
    }
}

internal fun readMediaBadgeCounts(context: Context): MediaBadgeCounts {
    fun count(uri: android.net.Uri): Int {
        return runCatching {
            context.contentResolver.query(uri, arrayOf("_id"), null, null, null)
                ?.use { it.count }
                ?: 0
        }.getOrDefault(0)
    }

    val photos = count(MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
    val videos = count(MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
    return MediaBadgeCounts(
        photos = photos.coerceAtLeast(0),
        files = videos.coerceAtLeast(0),
    )
}

internal fun formatTrialEndDate(trialDays: Int): String {
    val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, trialDays) }
    return SimpleDateFormat("dd MMM, yyyy", Locale.getDefault()).format(calendar.time)
}

internal fun formatCurrencyAmount(currencyCode: String, amount: Double): String {
    if (amount <= 0.0) return "â€”"
    val code = currencyCode.ifEmpty { "PKR" }
    return "$code ${"%.2f".format(amount)}"
}
