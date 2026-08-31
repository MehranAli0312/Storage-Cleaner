package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatterySpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoRowItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoContent

/**
 * The battery as it is right now.
 *
 * Nothing here is cached: every value comes from the platform's battery broadcast, so the
 * card changes as the device charges rather than showing a reading from when the tab was
 * opened.
 */
@Composable
internal fun BatteryInfoTab(
    content: DeviceInfoContent<BatterySpecs>,
    modifier: Modifier = Modifier,
) {
    when (content) {
        DeviceInfoContent.Loading -> DeviceInfoShimmer(rowCount = 6, modifier = modifier)

        DeviceInfoContent.Unavailable -> DeviceInfoUnavailable(
            messageRes = R.string.device_info_unavailable,
            modifier = modifier,
        )

        is DeviceInfoContent.Ready -> DeviceInfoTabContent(
            rows = batteryRows(content.value),
            modifier = modifier,
            header = {
                BatteryLevelGauge(levelPercent = content.value.levelPercent)
            },
        )
    }
}

@Composable
private fun batteryRows(specs: BatterySpecs): List<DeviceInfoRowItem> = listOf(
    DeviceInfoRowItem(
        R.string.device_info_battery_voltage,
        specs.voltageMv?.let { stringResource(R.string.device_info_voltage_mv, it) },
    ),
    DeviceInfoRowItem(R.string.device_info_battery_status, batteryStatusText(specs.status)),
    DeviceInfoRowItem(R.string.battery_health, batteryHealthText(specs.health)),
    DeviceInfoRowItem(
        R.string.device_info_battery_temp,
        temperatureText(specs.temperatureCelsius),
    ),
    DeviceInfoRowItem(R.string.device_info_battery_technology, specs.technology),
    DeviceInfoRowItem(
        R.string.device_info_battery_current,
        currentText(specs.currentNowMicroAmps),
    ),
)
