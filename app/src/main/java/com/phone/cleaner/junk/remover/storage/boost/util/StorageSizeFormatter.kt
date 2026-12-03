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
private const val UNIT_KILOBYTE = "KB"
private const val UNIT_MEGABYTE = "MB"
private const val UNIT_GIGABYTE = "GB"
private const val MAX_TWO_DECIMALS = "0.##"

fun Long.formatStorageSize(): String = toStorageSizeDisplay().run { "$value $unit".bidiIsolate() }

fun Long.toStorageSizeDisplay(): StorageSizeDisplay {
    if (this <= 0L) return StorageSizeDisplay("0", UNIT_KILOBYTE)

    val kb = this / KILO
    val mb = kb / KILO
    val gb = mb / KILO

    return when {
        gb >= 1.0 -> StorageSizeDisplay(gb.toTrimmedDecimals(), UNIT_GIGABYTE)
        mb >= 1.0 -> StorageSizeDisplay(mb.toTrimmedDecimals(), UNIT_MEGABYTE)
        else -> StorageSizeDisplay(kb.toTrimmedDecimals(), UNIT_KILOBYTE)
    }
}

private fun Double.toTrimmedDecimals(): String =
    DecimalFormat(MAX_TWO_DECIMALS).format(this)
