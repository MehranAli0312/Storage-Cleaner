package com.example.alldoccompose.ui.screens.wacleaner.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.util.WhatsAppMediaType
import com.example.alldoccompose.util.formatStorageSize
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import java.io.File

@Composable
internal fun WaMediaGrid(
    modifier: Modifier = Modifier,
    items: List<WhatsAppMediaEntity>,
    selectedPaths: SnapshotStateSet<String>,
    mediaType: WhatsAppMediaType,
    onToggle: (String) -> Unit,
    onPlay: (String) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        items(items = items, key = { it.path }) { entity ->
            WaMediaGridItem(
                entity = entity,
                mediaType = mediaType,
                isSelected = entity.path in selectedPaths,
                onToggle = { onToggle(entity.path) },
                onPlay = { onPlay(entity.path) },
            )
        }
    }
}

@Composable
internal fun WaMediaGridItem(
    entity: WhatsAppMediaEntity,
    mediaType: WhatsAppMediaType,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onPlay: () -> Unit,
) {
    val thumbShape = RoundedCornerShape(8.dp)

    Column(modifier = Modifier.clickable(onClick = onToggle)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(thumbShape)
                .background(AppTheme.extendedColors.mediaPlaceholder),
        ) {
            when (mediaType) {
                WhatsAppMediaType.IMAGE -> {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(File(entity.path))
                            .crossfade(true)
                            .build(),
                        contentDescription = entity.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                WhatsAppMediaType.VIDEO -> {
                    val videoModel = entity.thumbnailPath
                        ?.let { if (it.startsWith("content://")) it.toUri() else File(it) }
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
                        painter = painterResource(R.drawable.ic_video_play),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .bounceClick { onPlay() },
                    )
                }

                else -> {}
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = entity.sizeInBytes.formatStorageSize(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                modifier = Modifier.size(20.dp),
                checkmarkStroke = Stroke(5f),
                outlineStroke = Stroke(5f),
                colors = CheckboxDefaults.colors(
                    checkmarkColor = Color.White,
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
                ),
            )
        }
    }
}

@Composable
internal fun WaGridShimmer(modifier: Modifier = Modifier) {
    val shimmerInstance = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmerInstance),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(12) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppTheme.extendedColors.mediaPlaceholder),
            )
        }
    }
}

@Composable
internal fun WaEmptySeeAllHint(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.no_wa_media_found, ""),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
        )
    }
}
