package com.phone.cleaner.junk.remover.storage.boost.accessibility

import androidx.annotation.StringRes

internal data class AutomationOverlayState(
    val isVisible: Boolean = false,
    @param:StringRes @get:StringRes val messageRes: Int = 0,
    val currentPosition: Int = 0,
    val totalCount: Int = 0,
)
