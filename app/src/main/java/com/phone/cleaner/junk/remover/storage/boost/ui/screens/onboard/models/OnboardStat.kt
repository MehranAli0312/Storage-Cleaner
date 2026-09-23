package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

internal data class OnboardStat(
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int,
    @StringRes val valueRes: Int,
    val tone: OnboardStatTone,
)
