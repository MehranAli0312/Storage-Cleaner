package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * What the panel is and how it is currently configured.
 *
 * The resolution is the display's full size, not the app's window, so a device in split
 * screen or with a floating window still reports the panel it actually has.
 */
data class DisplaySpecs(
    val widthPixels: Int,
    val heightPixels: Int,
    val densityDpi: Int,
    /** The density bucket name the platform resolves resources against (XXHDPI, …). */
    val densityBucket: String?,
    val xDpi: Float?,
    val yDpi: Float?,
    val diagonalInches: Float?,
    val refreshRateHz: Float?,
    val hdrSupported: Boolean?,
    /** Null when the brightness setting cannot be read; not the same as 0%. */
    val brightnessPercent: Int?,
    val screenTimeoutMs: Long?,
)
