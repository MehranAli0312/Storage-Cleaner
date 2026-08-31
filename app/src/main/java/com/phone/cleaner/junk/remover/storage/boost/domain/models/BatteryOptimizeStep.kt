package com.phone.cleaner.junk.remover.storage.boost.domain.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class BatteryOptimizeStep(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val subtitleRes: Int,
) {
    SCREEN_TIMEOUT(
        iconRes = R.drawable.ic_screen_time_out,
        titleRes = R.string.screen_time_out,
        subtitleRes = R.string.screen_time_out_desc,
    ),
    SOUND(
        iconRes = R.drawable.ic_sound,
        titleRes = R.string.sound,
        subtitleRes = R.string.sound_desc,
    ),
    BRIGHTNESS(
        iconRes = R.drawable.ic_brightness,
        titleRes = R.string.brightness,
        subtitleRes = R.string.brightness_desc,
    ),
    VIBRATION(
        iconRes = R.drawable.ic_vibration,
        titleRes = R.string.vibration,
        subtitleRes = R.string.vibration_desc,
    );

    val number: Int get() = ordinal + 1

    companion object {
        val ordered: List<BatteryOptimizeStep> = entries
    }
}
