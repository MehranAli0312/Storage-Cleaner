package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models

import androidx.annotation.StringRes

/**
 * One label / value line of a Device Info card.
 *
 * [value] is null when the platform would not tell us, which the row renders as the
 * unavailable placeholder rather than as a blank or a zero.
 */
internal data class DeviceInfoRowItem(
    @param:StringRes @get:StringRes val labelRes: Int,
    val value: String?,
)
