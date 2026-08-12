package com.example.alldoccompose.ui.screens.home.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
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
import com.example.alldoccompose.ui.screens.home.models.HomeFeatureEmptyType
import java.io.File

@Composable
internal fun HomeFeatureLoadingBackground() {
    rememberInfiniteTransition(label = "home_feature_loading")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.home_feature_loading),
            contentDescription = null,
            modifier = Modifier.size(52.dp),
        )
        CircularProgressIndicator(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(18.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
        )
    }
}

@Composable
internal fun HomeFeatureEmptyBackground(type: HomeFeatureEmptyType) {
    val iconRes = when (type) {
        HomeFeatureEmptyType.Photo -> R.drawable.place_image
        HomeFeatureEmptyType.Video -> R.drawable.home_feature_empty_videos
        HomeFeatureEmptyType.Audio -> R.drawable.home_feature_empty_videos
        HomeFeatureEmptyType.File -> R.drawable.home_feature_empty_videos
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
        )
    }
}

@Composable
internal fun HomeFeatureReadyBackground(
    thumbnailPath: String?,
    iconRes: Int?,
) {
    if (thumbnailPath != null) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(File(thumbnailPath))
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
    } else if (iconRes != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .padding(bottom = 20.dp),
            )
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
internal fun HomeCategoryPlaceholderCard() {
    val transition = rememberInfiniteTransition(label = "category_loading")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "category_pulse",
    )

    Box(
        modifier = Modifier
            .size(width = 120.dp, height = 140.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = pulseAlpha)),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.home_feature_loading),
            contentDescription = null,
            modifier = Modifier.size(40.dp),
        )
    }
}
