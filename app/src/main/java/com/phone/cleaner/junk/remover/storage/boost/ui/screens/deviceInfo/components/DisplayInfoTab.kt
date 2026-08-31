package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DisplaySpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoRowItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoContent

/** The panel: its pixels, its density, and the two settings the user controls. */
@Composable
internal fun DisplayInfoTab(
    content: DeviceInfoContent<DisplaySpecs>,
    modifier: Modifier = Modifier,
) {
    when (content) {
        DeviceInfoContent.Loading -> DeviceInfoShimmer(rowCount = 9, modifier = modifier)

        DeviceInfoContent.Unavailable -> DeviceInfoUnavailable(
            messageRes = R.string.device_info_unavailable,
            modifier = modifier,
        )

        is DeviceInfoContent.Ready -> DeviceInfoTabContent(
            rows = displayRows(content.value),
            modifier = modifier,
            header = {
                DeviceInfoIllustration(R.raw.display_info)
            },
        )
    }
}

@Composable
private fun displayRows(specs: DisplaySpecs): List<DeviceInfoRowItem> = listOf(
    DeviceInfoRowItem(
        R.string.device_info_screen_resolution,
        stringResource(
            R.string.device_info_resolution_with_unit,
            specs.widthPixels,
            specs.heightPixels,
        ),
    ),
    DeviceInfoRowItem(R.string.device_info_density, densityText(specs)),
    DeviceInfoRowItem(R.string.device_info_density_dpi, specs.densityDpi.toString()),
    DeviceInfoRowItem(
        R.string.device_info_x_dpi,
        specs.xDpi?.let { stringResource(R.string.device_info_dpi_value, it.toInt()) },
    ),
    DeviceInfoRowItem(R.string.device_info_screen_size, inchesText(specs.diagonalInches)),
    DeviceInfoRowItem(R.string.device_info_refresh_rate, refreshRateText(specs.refreshRateHz)),
    DeviceInfoRowItem(R.string.device_info_hdr, supportedText(specs.hdrSupported)),
    DeviceInfoRowItem(R.string.device_info_brightness, percentText(specs.brightnessPercent)),
    DeviceInfoRowItem(R.string.device_info_screen_timeout, timeoutText(specs.screenTimeoutMs)),
)

/** "450 dpi (XXHDPI)", or just the number when the density falls outside the buckets. */
@Composable
private fun densityText(specs: DisplaySpecs): String {
    val bucket = specs.densityBucket
        ?: return stringResource(R.string.device_info_dpi_value, specs.densityDpi)

    return stringResource(R.string.device_info_density_with_bucket, specs.densityDpi, bucket)
}

/** "600 sec". Shown in the unit the setting itself is expressed in. */
@Composable
private fun timeoutText(timeoutMs: Long?): String? {
    val millis = timeoutMs ?: return null
    return stringResource(R.string.device_info_seconds, (millis / MILLIS_PER_SECOND).toInt())
}

private const val MILLIS_PER_SECOND = 1_000L
