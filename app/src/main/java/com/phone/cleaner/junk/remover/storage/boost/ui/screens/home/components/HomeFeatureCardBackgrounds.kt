package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.ui.common.BoxCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PlaceHolder
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import java.io.File

internal fun getPlaceHolder(type: HomeFeatureEmptyType): Int = type.placeholderRes

@Composable
internal fun HomeFeatureLoadingBackground(type: HomeFeatureEmptyType) {
    rememberInfiniteTransition(label = "home_feature_loading")

    BoxCard(
        modifier = Modifier.fillMaxSize(),
    ) {
        PlaceHolder(getPlaceHolder(type))
    }
}

@Composable
internal fun HomeFeatureEmptyBackground(type: HomeFeatureEmptyType) {
    BoxCard(
        showProg = false,
        modifier = Modifier.fillMaxSize()

    ) {
        PlaceHolder(getPlaceHolder(type))
    }
}

@Composable
internal fun HomeFeatureReadyBackground(
    thumbnailPath: String?,
    iconRes: Int?,
) {
    BoxCard(
        showProg = false,
        modifier = Modifier.fillMaxSize()

    ) {
        if (thumbnailPath != null) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(File(thumbnailPath))
                    .crossfade(true).build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else if (iconRes != null) {
            PlaceHolder(iconRes)
        }
    }
}
