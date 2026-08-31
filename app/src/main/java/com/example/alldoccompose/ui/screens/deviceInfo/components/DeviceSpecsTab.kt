package com.example.alldoccompose.ui.screens.deviceInfo.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.DeviceSpecs
import com.example.alldoccompose.ui.screens.deviceInfo.models.DeviceInfoRowItem
import com.example.alldoccompose.ui.screens.states.DeviceInfoContent

/** Identity and radio: what the device is, as `Build` and the telephony stack describe it. */
@Composable
internal fun DeviceSpecsTab(
    content: DeviceInfoContent<DeviceSpecs>,
    modifier: Modifier = Modifier,
) {
    when (content) {
        DeviceInfoContent.Loading -> DeviceInfoShimmer(rowCount = 9, modifier = modifier)

        DeviceInfoContent.Unavailable -> DeviceInfoUnavailable(
            messageRes = R.string.device_info_unavailable,
            modifier = modifier,
        )

        is DeviceInfoContent.Ready -> DeviceInfoTabContent(
            rows = deviceRows(content.value),
            modifier = modifier,
            header = {
                DeviceInfoIllustration(R.raw.device_info)
            },
        )
    }
}

@Composable
private fun deviceRows(specs: DeviceSpecs): List<DeviceInfoRowItem> = listOf(
    DeviceInfoRowItem(R.string.device_info_android_os, specs.androidVersion),
    DeviceInfoRowItem(R.string.device_info_model_name, specs.modelName),
    DeviceInfoRowItem(R.string.device_info_hardware, specs.hardware),
    DeviceInfoRowItem(R.string.device_info_android_id, specs.androidId),
    DeviceInfoRowItem(R.string.device_info_manufacturer, specs.manufacturer),
    DeviceInfoRowItem(R.string.device_info_board, specs.board),
    DeviceInfoRowItem(R.string.device_info_device_type, phoneTypeText(specs.phoneType)),
    DeviceInfoRowItem(R.string.device_info_esim, supportedText(specs.esimSupported)),
    DeviceInfoRowItem(
        R.string.device_info_network_type,
        transportText(specs.networkTransport),
    ),
)
