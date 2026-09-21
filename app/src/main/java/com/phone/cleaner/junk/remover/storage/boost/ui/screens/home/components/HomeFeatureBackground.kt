package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.runtime.Composable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState

@Composable
internal fun HomeFeatureBackground(cardState: HomeFeatureCardState) {
    when (cardState) {
        is HomeFeatureCardState.Loading -> HomeFeatureLoadingBackground(type = cardState.type)

        is HomeFeatureCardState.Locked -> HomeFeatureEmptyBackground(type = cardState.type)

        is HomeFeatureCardState.Retry -> HomeFeatureBadgeBackground(
            type = cardState.type,
            badgeRes = R.drawable.ic_try_again,
        )

        is HomeFeatureCardState.Empty -> HomeFeatureEmptyBackground(type = cardState.type)

        is HomeFeatureCardState.Ready -> HomeFeatureReadyBackground(
            thumbnailPath = cardState.thumbnailPath,
            iconRes = cardState.iconRes,
        )
    }
}
