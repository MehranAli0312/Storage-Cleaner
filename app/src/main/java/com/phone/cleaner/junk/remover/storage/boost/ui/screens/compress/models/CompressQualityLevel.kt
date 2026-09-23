package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.util.COMPRESS_SLIDER_HIGH
import com.phone.cleaner.junk.remover.storage.boost.util.COMPRESS_SLIDER_LOW
import com.phone.cleaner.junk.remover.storage.boost.util.COMPRESS_SLIDER_MEDIUM
import com.phone.cleaner.junk.remover.storage.boost.util.compressionSavingsRatio
import kotlin.math.abs
import kotlin.math.roundToInt

private const val PERCENT_SCALE = 100

enum class CompressQualityLevel(
    val sliderValue: Int,
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val descriptionRes: Int,
    val palette: Icon3DPalette,
) {
    LOW(COMPRESS_SLIDER_LOW, R.string.low, R.string.compress_level_low_desc, Icon3DPalette.Sky),
    MEDIUM(COMPRESS_SLIDER_MEDIUM, R.string.medium, R.string.compress_level_medium_desc, Icon3DPalette.Violet),
    HIGH(COMPRESS_SLIDER_HIGH, R.string.high, R.string.compress_level_high_desc, Icon3DPalette.Rose),
    ;

    val savingsFraction: Float get() = sliderValue.compressionSavingsRatio().toFloat()

    val savingsPercent: Int get() = (savingsFraction * PERCENT_SCALE).roundToInt()

    companion object {
        fun fromSliderValue(value: Int): CompressQualityLevel =
            entries.minBy { abs(it.sliderValue - value) }
    }
}
