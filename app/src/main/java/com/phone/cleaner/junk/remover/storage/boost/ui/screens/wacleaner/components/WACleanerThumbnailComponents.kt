package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.BoxCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.PlaceHolder
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.docIconRes
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import java.io.File

private val ThumbShape = RoundedCornerShape(12.dp)
private val ThumbSize = 96.dp

/** Same placeholder art the home screen uses for each media kind. */
internal fun placeholderResFor(mediaType: WhatsAppMediaType): Int = when (mediaType) {
    WhatsAppMediaType.IMAGE -> R.drawable.place_image
    WhatsAppMediaType.VIDEO -> R.drawable.place_video
    WhatsAppMediaType.AUDIO -> R.drawable.ic_audio
    WhatsAppMediaType.DOCUMENT -> R.drawable.no_data
}

@Composable
internal fun ThumbnailRow(
    items: List<WhatsAppMediaEntity>,
    onPlay: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
        items(items = items.take(20), key = { it.path }) { entity ->
            MediaThumbnail(entity = entity, onPlay = onPlay)
        }
    }
}

@Composable
internal fun MediaThumbnail(
    entity: WhatsAppMediaEntity,
    onPlay: (String) -> Unit,
) {
    val thumbSize = Modifier
        .size(ThumbSize)
        .clip(ThumbShape)

    when (entity.mediaType) {
        WhatsAppMediaType.IMAGE -> {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(entity.path))
                    .crossfade(true)
                    .build(),
                contentDescription = entity.name,
                contentScale = ContentScale.Crop,
                modifier = thumbSize.background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    ThumbShape
                ),
                error = painterResource(R.drawable.place_image),
            )
        }

        WhatsAppMediaType.VIDEO -> {
            Box(
                modifier = thumbSize.background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    ThumbShape
                ),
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
                    error = painterResource(R.drawable.place_video),
                )

                Image(
                    painter = painterResource(R.drawable.ic_video_play),
                    contentDescription = stringResource(R.string.video),
                    modifier = Modifier
                        .size(26.dp)
                        .bounceClick { onPlay(entity.path) },
                )
            }
        }

        WhatsAppMediaType.AUDIO -> {
            Box(
                modifier = Modifier
                    .clip(ThumbShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_audio),
                    contentDescription = stringResource(R.string.audio),
                    modifier = Modifier.size(34.dp),
                )
            }
        }

        WhatsAppMediaType.DOCUMENT -> {
            // Files are shown as a plain white card around the file-type icon, not a thumbnail.
            Box(
                modifier = Modifier
                    .clip(ThumbShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(docIconRes(File(entity.path).extension.lowercase())),
                    contentDescription = entity.name,
                    modifier = Modifier.size(34.dp),
                )
            }
        }
    }
}

/**
 * Loading row. Mirrors the home screen media tiles: the placeholder art for that media kind on a
 * card, with a small progress ring in the corner.
 */
@Composable
internal fun ShimmerThumbnailRow(mediaType: WhatsAppMediaType) {
    val placeholderRes = placeholderResFor(mediaType)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
        items(4) {
            BoxCard(
                modifier = Modifier
                    .size(ThumbSize)
                    .clip(ThumbShape),
            ) {
                PlaceHolder(placeholderRes)
            }
        }
    }
}

/** "No Data" card shown when a section has nothing, per media kind. */
@Composable
internal fun EmptyMediaHint(type: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ThumbShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.no_data),
            contentDescription = null,
            modifier = Modifier.size(34.dp),
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = stringResource(R.string.no_data),
                style = MaterialTheme.typography.titleSmall.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = stringResource(R.string.no_wa_media_found, type),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Normal,
                    fontSize = 11.sp,
                ),
            )
        }
    }
}
