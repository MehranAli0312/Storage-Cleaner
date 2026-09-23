package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models

import androidx.annotation.StringRes

internal data class OnboardSlide(
    @StringRes val titleRes: Int,
    @StringRes val highlightRes: Int,
    @StringRes val descriptionRes: Int,
    val illustration: OnboardIllustration,
    val leadingStat: OnboardStat,
    val trailingStat: OnboardStat,
)
