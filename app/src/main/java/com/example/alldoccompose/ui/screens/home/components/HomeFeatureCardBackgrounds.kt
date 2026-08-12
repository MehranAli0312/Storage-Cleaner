package com.example.alldoccompose.ui.screens.home.components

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
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.BoxCard
import com.example.alldoccompose.ui.common.PlaceHolder
import com.example.alldoccompose.ui.screens.home.models.HomeFeatureEmptyType
import java.io.File


internal fun getPlaceHolder(type: HomeFeatureEmptyType): Int = when (type) {
    HomeFeatureEmptyType.Photo -> R.drawable.place_image
    HomeFeatureEmptyType.Video -> R.drawable.place_video
    HomeFeatureEmptyType.Audio -> R.drawable.place_video
    HomeFeatureEmptyType.File -> R.drawable.place_video
}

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
    if (thumbnailPath != null) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current).data(File(thumbnailPath))
                .crossfade(true).build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    } else if (iconRes != null) {
        BoxCard(
            modifier = Modifier
                .fillMaxSize()
        ) {
            PlaceHolder(iconRes)
        }
    }
}

@Composable
internal fun HomeFeatureCardOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.2f)),
    )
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
