package com.phone.cleaner.junk.remover.storage.boost.util

import kotlin.math.abs

/** Snap values on [com.phone.cleaner.junk.remover.storage.boost.ui.common.CustomCompressionSlider]. */
const val COMPRESS_SLIDER_LOW = 10
const val COMPRESS_SLIDER_MEDIUM = 50
const val COMPRESS_SLIDER_HIGH = 90

private val COMPRESS_SNAP_LEVELS = listOf(
    COMPRESS_SLIDER_LOW,
    COMPRESS_SLIDER_MEDIUM,
    COMPRESS_SLIDER_HIGH,
)

/**
 * Maps slider snap to UI compress percent (15 / 50 / 80) as a savings fraction of original size.
 */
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
