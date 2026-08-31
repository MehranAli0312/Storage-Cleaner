package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.BoxCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PlaceHolder
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureEmptyType
import java.io.File


/** Placeholder art for a media kind, used for both the loading and empty states. */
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

@Composable
internal fun HomeMlPlaceholder() {
    BoxCard(
        modifier = Modifier
            .size(100.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        PlaceHolder(R.drawable.place_image)
    }

}
