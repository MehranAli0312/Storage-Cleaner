package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.data

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models.OnboardSlide

internal fun buildOnboardPages(): List<OnboardSlide> = listOf(
    OnboardSlide(
        titleRes = R.string.onboard_duplicate_title,
        descriptionRes = R.string.onboard_duplicate_description,
        animationRes = R.raw.delete_duplicate_anim,
    ),
    OnboardSlide(
        titleRes = R.string.onboard_swipe_title,
        descriptionRes = R.string.onboard_swipe_description,
        animationRes = R.raw.swipe_to_delete_anim,
    ),
)
