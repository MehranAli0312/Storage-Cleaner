package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class DeviceInfoTab(
    @param:StringRes @get:StringRes val titleRes: Int,
) {
    DEVICE(R.string.device_info_tab_device),
    PROCESSOR(R.string.device_info_tab_processor),
    BATTERY(R.string.device_info_tab_battery),
    CAMERA(R.string.device_info_tab_camera),
    DISPLAY(R.string.device_info_tab_display),
    NETWORK(R.string.device_info_tab_network),
    ;

    companion object {
        val ordered: List<DeviceInfoTab> = entries
    }
}
