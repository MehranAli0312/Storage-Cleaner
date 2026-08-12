package com.example.alldoccompose.ui.screens.wacleaner.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.wacleaner.data.docIconRes
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.util.WhatsAppMediaType
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import java.io.File

@Composable
internal fun ThumbnailRow(
    items: List<WhatsAppMediaEntity>,
    onPlay: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { entity ->
            MediaThumbnail(entity = entity, onPlay = onPlay)
        }
    }
}

@Composable
internal fun MediaThumbnail(
    entity: WhatsAppMediaEntity,
    onPlay: (String) -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    val thumbSize = Modifier
        .size(80.dp)
        .clip(shape)

    when (entity.mediaType) {
        WhatsAppMediaType.IMAGE -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(entity.path))
                    .crossfade(true)
                    .build(),
                contentDescription = entity.name,
                contentScale = ContentScale.Crop,
                modifier = thumbSize.background(AppTheme.extendedColors.mediaPlaceholder, shape),
                error = painterResource(R.drawable.place_image),
            )
        }

        WhatsAppMediaType.VIDEO -> {
            Box(
                modifier = thumbSize.background(MaterialTheme.colorScheme.secondaryContainer, shape),
                contentAlignment = Alignment.Center,
            ) {
                val videoModel = entity.thumbnailPath
                    ?.let { path -> if (path.startsWith("content://")) path.toUri() else File(path) }
                    ?: File(entity.path)

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(videoModel)
                        .crossfade(true)
                        .build(),
                    contentDescription = entity.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                Image(
                    painterResource(R.drawable.ic_video_play),
                    contentDescription = stringResource(R.string.video),
                    modifier = Modifier.bounceClick { onPlay(entity.path) }
                )
            }
        }

        WhatsAppMediaType.AUDIO -> {
            Box(
                modifier = thumbSize.background(MaterialTheme.colorScheme.secondaryContainer, shape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painterResource(R.drawable.audio_place),
                    contentDescription = stringResource(R.string.audio)
                )
            }
        }

        WhatsAppMediaType.DOCUMENT -> {
            val iconRes = docIconRes(File(entity.path).extension.lowercase())
            Box(
                modifier = thumbSize.background(MaterialTheme.colorScheme.secondaryContainer, shape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = entity.name
                )
            }
        }
    }
}

@Composable
internal fun ShimmerThumbnailRow() {
    val shimmerInstance = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.shimmer(shimmerInstance),
    ) {
        items(5) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AppTheme.extendedColors.mediaPlaceholder),
            )
        }
    }
}

@Composable
internal fun EmptyMediaHint(type: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.no_wa_media_found, type),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            ),
        )
    }
}
