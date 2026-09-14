package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.LargeFileEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.data.largeFileIconRes
import com.phone.cleaner.junk.remover.storage.boost.ui.common.shimmerBlockColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer
import java.io.File

@Composable
internal fun AiLargeFileThumbnail(
    file: LargeFileEntity,
    onPlay: (String) -> Unit,
    onPreview: (String) -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val modifier = Modifier
        .size(80.dp)
        .clip(shape)

    when {
        file.mimeType?.startsWith("image/") == true -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(file.path))
                    .crossfade(true)
                    .build(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .background(MaterialTheme.colorScheme.secondaryContainer, shape)
                    .bounceClick { onPreview(file.path) },
                error = painterResource(R.drawable.ic_files),
            )
        }

        file.mimeType?.startsWith("video/") == true -> {
            Box(
                modifier = modifier.background(Color(0xFF1A1A2E), shape),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(file.path))
                        .crossfade(true)
                        .build(),
                    contentDescription = file.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Image(
                    painter = painterResource(R.drawable.ic_video_play),
                    contentDescription = null,
                    modifier = Modifier.bounceClick { onPlay(file.path) },
                )
            }
        }

        else -> {
            Box(
                modifier = modifier.background(MaterialTheme.colorScheme.secondaryContainer, shape),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(largeFileIconRes(file.extension, file.mimeType)),
                    contentDescription = file.name,
                )
            }
        }
    }
}

@Composable
internal fun AiShimmerThumbnailRow() {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(5) {
            ShimmerBlock(
                modifier = Modifier
                    .size(80.dp)
                    .shimmer(shimmer),
                corner = 10.dp,
            )
        }
    }
}

@Composable
internal fun AiEmptyHint(type: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.no_media_found, type),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            ),
        )
    }
}
