package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.models

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState

@Immutable
data class BatteryStatItem(
    val value: String,
    @param:StringRes @get:StringRes val labelRes: Int,
    val icon: BatteryIconStyle,
)

fun BatteryUiState.detailStats(): List<BatteryStatItem> = listOf(
    BatteryStatItem(
        value = temperatureLabel,
        labelRes = R.string.battery_temperature,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_temperature, Icon3DPalette.Rose),
    ),
    BatteryStatItem(
        value = voltageLabel,
        labelRes = R.string.battery_voltage,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_voltage, Icon3DPalette.Amber),
    ),
    BatteryStatItem(
        value = currentLabel,
        labelRes = R.string.battery_current,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_current, Icon3DPalette.Sky),
    ),
    BatteryStatItem(
        value = capacityLabel,
        labelRes = R.string.battery_capacity,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_capacity, Icon3DPalette.Violet),
    ),
)

fun BatteryUiState.infoStats(): List<BatteryStatItem> = listOf(
    BatteryStatItem(
        value = health,
        labelRes = R.string.battery_health,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_health, Icon3DPalette.Mint),
    ),
    BatteryStatItem(
        value = chargeStatus,
        labelRes = R.string.battery_status,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_status, Icon3DPalette.Sky),
    ),
    BatteryStatItem(
        value = powerStatus,
        labelRes = R.string.battery_power,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_voltage, Icon3DPalette.Amber),
    ),
    BatteryStatItem(
        value = technology,
        labelRes = R.string.battery_technology,
        icon = BatteryIconStyle(R.drawable.ic_battery_glyph_capacity, Icon3DPalette.Violet),
    ),
)
