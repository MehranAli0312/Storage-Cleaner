package com.example.alldoccompose.ui.screens.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.bounceClick
import java.io.File

sealed interface HomeFeatureCardState {
    data object Loading : HomeFeatureCardState
    data class Empty(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Ready(
        val sizeLabel: String,
        val thumbnailPath: String? = null,
        val iconRes: Int? = null,
    ) : HomeFeatureCardState
}

enum class HomeFeatureEmptyType {
    Photo,
    Video,
    Audio,
    File,
}

@Composable
fun HomeFeatures(
    modifier: Modifier = Modifier,
    title: String,
    cardState: HomeFeatureCardState,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(12.dp)
    val clickModifier = if (onClick != null) {
        Modifier.bounceClick(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .height(200.dp)
            .clip(shape)
            .then(clickModifier),
    ) {
        when (cardState) {
            HomeFeatureCardState.Loading -> LoadingCardBackground()
            is HomeFeatureCardState.Empty -> EmptyCardBackground(type = cardState.type)
            is HomeFeatureCardState.Ready -> ReadyCardBackground(
                thumbnailPath = cardState.thumbnailPath,
                iconRes = cardState.iconRes,
            )
        }

        CardOverlay()

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                ),
            )

            when (cardState) {
                HomeFeatureCardState.Loading -> Unit
                is HomeFeatureCardState.Empty -> {
                    Text(
                        text = "0 GB",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 24.sp,
                        ),
                    )
                }

                is HomeFeatureCardState.Ready -> {
                    Text(
                        text = cardState.sizeLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            fontSize = 30.sp,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingCardBackground() {
    val transition = rememberInfiniteTransition(label = "home_feature_loading")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "home_feature_pulse",
    )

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
private fun EmptyCardBackground(type: HomeFeatureEmptyType) {
    val iconRes = when (type) {
        HomeFeatureEmptyType.Photo -> R.drawable.home_feature_empty_photos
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
            modifier = Modifier.size(120.dp),
        )
    }
}

@Composable
private fun ReadyCardBackground(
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
                modifier = Modifier.size(72.dp).padding(bottom = 20.dp),
            )
        }
    }
}

@Composable
private fun CardOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.2f)),
    )
}
