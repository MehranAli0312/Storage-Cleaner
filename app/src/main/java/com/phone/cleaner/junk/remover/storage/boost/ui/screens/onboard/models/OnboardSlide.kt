package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models

import androidx.annotation.RawRes
import androidx.annotation.StringRes

internal data class OnboardSlide(
    @StringRes val titleRes: Int,
    @StringRes val descriptionRes: Int,
    @RawRes val animationRes: Int,
)
