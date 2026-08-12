package com.example.alldoccompose.ui.screens.onboard.data

import com.example.alldoccompose.ui.screens.onboard.models.OnboardPageType

internal fun buildOnboardPages(showAdPage: Boolean): List<OnboardPageType> {
    return if (showAdPage) {
        listOf(
            OnboardPageType.Content,
            OnboardPageType.Content,
            OnboardPageType.Ad,
            OnboardPageType.Content,
        )
    } else {
        listOf(
            OnboardPageType.Content,
            OnboardPageType.Content,
            OnboardPageType.Content,
        )
    }
}
