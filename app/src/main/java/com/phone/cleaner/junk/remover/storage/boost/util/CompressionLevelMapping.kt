package com.phone.cleaner.junk.remover.storage.boost.util

import kotlin.math.abs

const val COMPRESS_SLIDER_LOW = 10
const val COMPRESS_SLIDER_MEDIUM = 50
const val COMPRESS_SLIDER_HIGH = 90

fun Int.photoJpegQuality(): Int = (100 - this).coerceIn(1, 100)

private val COMPRESS_SNAP_LEVELS = listOf(
    COMPRESS_SLIDER_LOW,
    COMPRESS_SLIDER_MEDIUM,
    COMPRESS_SLIDER_HIGH,
)

fun Int.compressionSavingsRatio(): Double = when (this) {
    COMPRESS_SLIDER_LOW -> 0.15
    COMPRESS_SLIDER_MEDIUM -> 0.50
    COMPRESS_SLIDER_HIGH -> 0.80
    else -> {
        val nearest = COMPRESS_SNAP_LEVELS.minBy { abs(it - this) }
        when (nearest) {
            COMPRESS_SLIDER_LOW -> 0.15
            COMPRESS_SLIDER_MEDIUM -> 0.50
            else -> 0.80
        }
    }
}
