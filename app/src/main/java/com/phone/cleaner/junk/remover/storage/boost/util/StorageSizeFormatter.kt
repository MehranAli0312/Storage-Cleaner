package com.phone.cleaner.junk.remover.storage.boost.util

import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import java.text.DecimalFormat

data class StorageSizeDisplay(
    val value: String,
    val unit: String,
)

const val DEFAULT_ESTIMATED_SAVINGS_RATIO = 0.15

fun Long.estimatedAfterCompression(ratio: Double = DEFAULT_ESTIMATED_SAVINGS_RATIO): Long =
    (this * (1.0 - ratio)).toLong().coerceAtLeast(0L)

fun Long.estimatedCompressionSavings(ratio: Double = DEFAULT_ESTIMATED_SAVINGS_RATIO): Long =
    (this * ratio).toLong().coerceAtLeast(0L)

fun List<MediaFile>.totalSizeInBytes(): Long = sumOf { it.sizeInBytes }

private const val KILO = 1000.0
private const val UNIT_BYTE = "B"
private const val UNIT_KILOBYTE = "KB"
private const val UNIT_MEGABYTE = "MB"
private const val UNIT_GIGABYTE = "GB"
private const val MAX_TWO_DECIMALS = "0.##"

fun Long.formatStorageSize(): String = toStorageSizeDisplay().run { "$value $unit".bidiIsolate() }

private const val GIGA = 1_000_000_000L
private val DEVICE_CAPACITY_STEPS_GB = longArrayOf(8, 16, 32, 64, 128, 256, 512, 1024, 2048)

fun Long.roundedDeviceCapacity(): Long {
    if (this <= 0L) return this
    val gigabytes = this / GIGA
    val step = DEVICE_CAPACITY_STEPS_GB.firstOrNull { it >= gigabytes } ?: return this
    return step * GIGA
}

fun Long.toStorageSizeDisplay(): StorageSizeDisplay {
    if (this <= 0L) return StorageSizeDisplay("0", UNIT_BYTE)

    val kb = this / KILO
    val mb = kb / KILO
    val gb = mb / KILO

    return when {
        gb >= 1.0 -> StorageSizeDisplay(gb.toTrimmedDecimals(), UNIT_GIGABYTE)
        mb >= 1.0 -> StorageSizeDisplay(mb.toTrimmedDecimals(), UNIT_MEGABYTE)
        kb >= 1.0 -> StorageSizeDisplay(kb.toTrimmedDecimals(), UNIT_KILOBYTE)
        else -> StorageSizeDisplay("$this", UNIT_BYTE)
    }
}

private fun Double.toTrimmedDecimals(): String =
    DecimalFormat(MAX_TWO_DECIMALS).format(this)

fun Long.formatUsageDuration(): String {
    if (this <= 0L) return "0m".bidiIsolate()

    val totalMinutes = this / (1000 * 60)
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60

    val duration = when {
        hours > 0 -> "${hours}h ${minutes}m"
        minutes > 0 -> "${minutes}m"
        else -> "<1m"
    }
    return duration.bidiIsolate()
}
