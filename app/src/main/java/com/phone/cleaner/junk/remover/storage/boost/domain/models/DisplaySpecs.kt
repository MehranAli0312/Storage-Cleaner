package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class DisplaySpecs(
    val widthPixels: Int,
    val heightPixels: Int,
    val densityDpi: Int,
    val densityBucket: String?,
    val xDpi: Float?,
    val yDpi: Float?,
    val diagonalInches: Float?,
    val refreshRateHz: Float?,
    val hdrSupported: Boolean?,
    val brightnessPercent: Int?,
    val screenTimeoutMs: Long?,
)
