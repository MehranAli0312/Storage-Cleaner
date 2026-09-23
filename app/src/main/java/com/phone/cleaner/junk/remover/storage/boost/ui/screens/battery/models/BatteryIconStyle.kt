package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.models

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@Immutable
data class BatteryIconStyle(
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
)

val BatteryOptimizeStep.iconStyle: BatteryIconStyle
    get() = when (this) {
        BatteryOptimizeStep.SCREEN_TIMEOUT -> BatteryIconStyle(R.drawable.ic_battery_glyph_timeout, Icon3DPalette.Indigo)
        BatteryOptimizeStep.SOUND -> BatteryIconStyle(R.drawable.ic_battery_glyph_sound, Icon3DPalette.Rose)
        BatteryOptimizeStep.BRIGHTNESS -> BatteryIconStyle(R.drawable.ic_battery_glyph_brightness, Icon3DPalette.Amber)
        BatteryOptimizeStep.VIBRATION -> BatteryIconStyle(R.drawable.ic_battery_glyph_vibration, Icon3DPalette.Violet)
    }
