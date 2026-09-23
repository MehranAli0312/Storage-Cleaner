package com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.models

internal sealed interface OnboardPageType {
    data class Content(val slide: OnboardSlide) : OnboardPageType
    data object Ad : OnboardPageType
}
