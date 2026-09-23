package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.models

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryTip

@Immutable
data class BatteryTipStyle(
    @param:StringRes @get:StringRes val textRes: Int,
    val icon: BatteryIconStyle,
)

val BatteryTip.style: BatteryTipStyle
    get() = when (this) {
        BatteryTip.LOW_BATTERY -> BatteryTipStyle(
            R.string.battery_tip_low,
            BatteryIconStyle(R.drawable.ic_battery_glyph_capacity, Icon3DPalette.Rose),
        )

        BatteryTip.HIGH_TEMPERATURE -> BatteryTipStyle(
            R.string.battery_tip_high_temp,
            BatteryIconStyle(R.drawable.ic_battery_glyph_temperature, Icon3DPalette.Rose),
        )

        BatteryTip.LOW_TEMPERATURE -> BatteryTipStyle(
            R.string.battery_tip_low_temp,
            BatteryIconStyle(R.drawable.ic_battery_glyph_temperature, Icon3DPalette.Sky),
        )

        BatteryTip.ENABLE_POWER_SAVING -> BatteryTipStyle(
            R.string.battery_tip_power_saving,
            BatteryIconStyle(R.drawable.ic_battery_glyph_tip, Icon3DPalette.Teal),
        )

        BatteryTip.REDUCE_BRIGHTNESS -> BatteryTipStyle(
            R.string.battery_tip_brightness,
            BatteryIconStyle(R.drawable.ic_battery_glyph_brightness, Icon3DPalette.Amber),
        )

        BatteryTip.LIMIT_BACKGROUND -> BatteryTipStyle(
            R.string.battery_tip_background,
            BatteryIconStyle(R.drawable.ic_battery_glyph_tip, Icon3DPalette.Indigo),
        )
    }
