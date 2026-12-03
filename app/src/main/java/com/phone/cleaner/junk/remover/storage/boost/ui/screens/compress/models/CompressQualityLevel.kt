package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models

import com.phone.cleaner.junk.remover.storage.boost.util.COMPRESS_SLIDER_HIGH
import com.phone.cleaner.junk.remover.storage.boost.util.COMPRESS_SLIDER_LOW
import com.phone.cleaner.junk.remover.storage.boost.util.COMPRESS_SLIDER_MEDIUM
import kotlin.math.abs

enum class CompressQualityLevel(
    val sliderValue: Int,
) {
    LOW(COMPRESS_SLIDER_LOW),
    MEDIUM(COMPRESS_SLIDER_MEDIUM),
    HIGH(COMPRESS_SLIDER_HIGH),
    ;

    companion object {
        fun fromSliderValue(value: Int): CompressQualityLevel =
            entries.minBy { abs(it.sliderValue - value) }
    }
}
