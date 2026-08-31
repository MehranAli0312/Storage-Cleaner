package com.phone.cleaner.junk.remover.storage.boost.util

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import java.text.DecimalFormat

data class StorageSizeDisplay(
    val value: String,
    val unit: String,
)

/** Default dashboard / list estimate: compressed size is 15% smaller than original. */
const val DEFAULT_ESTIMATED_SAVINGS_RATIO = 0.15

fun Long.estimatedAfterCompression(ratio: Double = DEFAULT_ESTIMATED_SAVINGS_RATIO): Long =
    (this * (1.0 - ratio)).toLong().coerceAtLeast(0L)

fun Long.estimatedCompressionSavings(ratio: Double = DEFAULT_ESTIMATED_SAVINGS_RATIO): Long =
    (this * ratio).toLong().coerceAtLeast(0L)

fun List<MediaFile>.totalSizeInBytes(): Long = sumOf { it.sizeInBytes }

fun Long.formatStorageSize(): String {
    if (this <= 0L) return "0 B"

    val kb = this / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1.0 -> String.format("%.2f GB", gb)
        mb >= 1.0 -> String.format("%.1f MB", mb)
        kb >= 1.0 -> String.format("%.0f KB", kb)
        else -> "$this B"
    }
}

/**
 * Same binary units as [formatStorageSize], but with one precision rule for every unit
 * instead of a different number of decimals per unit.
 *
 * That matters wherever one size is shown as a share of another: at `%.1f MB` a half of
 * `4.3 MB` prints as `2.2 MB`, which does not read as half. Two decimals keep the
 * relationship visible (`2.15 MB`), and trailing zeros are dropped so whole values stay
 * short (`4.3 MB`, not `4.30 MB`).
 *
 * Rounding happens here and nowhere else — callers pass exact byte counts.
 */
fun Long.formatPreciseStorageSize(): String {
    if (this <= 0L) return "0 B"

    val kb = this / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1.0 -> "${gb.toTrimmedDecimals()} GB"
        mb >= 1.0 -> "${mb.toTrimmedDecimals()} MB"
        kb >= 1.0 -> "${kb.toTrimmedDecimals()} KB"
        else -> "$this B"
    }
}

/**
 * Up to two decimals, trailing zeros removed. Built per call so the separator follows the
 * locale currently selected in the app rather than the one in force at first use.
 */
private fun Double.toTrimmedDecimals(): String =
    DecimalFormat("0.##").format(this)

fun Long.toStorageSizeDisplay(): StorageSizeDisplay {
    if (this <= 0L) return StorageSizeDisplay("0", "B")

    val kb = this / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0

    return when {
        gb >= 1.0 -> StorageSizeDisplay(String.format("%.2f", gb), "GB")
        mb >= 1.0 -> StorageSizeDisplay(String.format("%.1f", mb), "MB")
        kb >= 1.0 -> StorageSizeDisplay(String.format("%.0f", kb), "KB")
        else -> StorageSizeDisplay("$this", "B")
    }
}

/** Formats total foreground usage time in milliseconds. */
fun Long.formatUsageDuration(): String {
    if (this <= 0L) return "0m"

    val totalMinutes = this / (1000 * 60)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    return when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "<1m"
    }
}
