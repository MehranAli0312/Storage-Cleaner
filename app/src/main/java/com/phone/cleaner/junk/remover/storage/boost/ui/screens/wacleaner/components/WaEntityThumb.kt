package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.data.docIconRes
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import java.io.File

private const val PLAY_BADGE_FRACTION = 0.42f
private const val ICON_FRACTION = 0.55f

@Composable
internal fun WaEntityThumb(
    entity: WhatsAppMediaEntity,
    size: Dp,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    showPlayBadge: Boolean = true,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        when (entity.mediaType) {
            WhatsAppMediaType.IMAGE -> AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(entity.previewModel)
                    .crossfade(true)
                    .build(),
                contentDescription = entity.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = painterResource(R.drawable.place_image),
            )

            WhatsAppMediaType.VIDEO -> {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(entity.previewModel)
                        .crossfade(true)
                        .build(),
                    contentDescription = entity.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    error = painterResource(R.drawable.place_video),
                )
                if (showPlayBadge) {
                    Image(
                        painter = painterResource(R.drawable.ic_video_play),
                        contentDescription = null,
                        modifier = Modifier.size(size * PLAY_BADGE_FRACTION),
                    )
                }
            }

            WhatsAppMediaType.AUDIO -> Image(
                painter = painterResource(R.drawable.ic_audio),
                contentDescription = entity.name,
                modifier = Modifier.size(size * ICON_FRACTION),
            )

            WhatsAppMediaType.DOCUMENT -> Image(
                painter = painterResource(docIconRes(File(entity.path).extension.lowercase())),
                contentDescription = entity.name,
                modifier = Modifier.size(size * ICON_FRACTION),
            )
        }
    }
}

internal val WhatsAppMediaEntity.previewModel: Any
    get() = thumbnailPath
        ?.takeIf { mediaType == WhatsAppMediaType.VIDEO }
        ?.let { path -> if (path.startsWith("content://")) path.toUri() else File(path) }
        ?: File(path)
