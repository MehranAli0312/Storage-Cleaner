package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaMediaGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer
import java.text.NumberFormat

private val TileShape = RoundedCornerShape(24.dp)
private val PreviewThumbSize = 30.dp
private val PreviewStep = 12.dp
private const val MAX_IMAGE_PREVIEWS = 3
private const val MAX_DOC_PREVIEWS = 2
private val WaveHeights = listOf(10, 18, 12, 22, 14, 20, 8)

@Composable
internal fun WaMediaTypeGrid(
    groups: List<WaMediaGroup>,
    onOpen: (WhatsAppMediaType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        groups.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { group ->
                    WaMediaTypeTile(
                        group = group,
                        onClick = { onOpen(group.type) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun WaMediaTypeTile(
    group: WaMediaGroup,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = group.type.style
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .tileCardSurface(TileShape)
            .bounceClick(onClick = onClick)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 44.dp)
            Spacer(modifier = Modifier.weight(1f))
            if (!group.isLoading) TypePreview(group = group)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = stringResource(style.titleRes),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground,
            ),
            maxLines = 1,
        )

        if (group.isLoading) {
            Spacer(modifier = Modifier.height(8.dp))
            TileShimmer(width = 70, height = 10)
            Spacer(modifier = Modifier.height(10.dp))
            TileShimmer(width = 56, height = 14)
        } else {
            Text(
                text = pluralStringResource(
                    R.plurals.wa_file_count,
                    group.items.size,
                    NumberFormat.getIntegerInstance().format(group.items.size),
                ),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = group.totalBytes.formatStorageSize(),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = colorScheme.onBackground,
                    ),
                    maxLines = 1,
                )
                TileArrowBadge(tint = colorScheme.primary)
            }
        }
    }
}

@Composable
private fun TypePreview(group: WaMediaGroup) {
    when (group.type) {
        WhatsAppMediaType.IMAGE -> StackedThumbs(group = group, limit = MAX_IMAGE_PREVIEWS)
        WhatsAppMediaType.DOCUMENT -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            group.items.take(MAX_DOC_PREVIEWS).forEach { entity ->
                WaEntityThumb(entity = entity, size = PreviewThumbSize, cornerRadius = 9.dp)
            }
        }
        WhatsAppMediaType.VIDEO -> group.items.firstOrNull()?.let { entity ->
            WaEntityThumb(entity = entity, size = 38.dp, cornerRadius = 10.dp)
        }

        WhatsAppMediaType.AUDIO -> if (group.items.isNotEmpty()) {
            Row(
                modifier = Modifier.height(24.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WaveHeights.forEach { height ->
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(height.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(group.type.style.accent.copy(alpha = 0.7f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun StackedThumbs(group: WaMediaGroup, limit: Int) {
    val previews = group.items.take(limit)
    if (previews.isEmpty()) return
    Box(modifier = Modifier.width(PreviewThumbSize + PreviewStep * (previews.size - 1))) {
        previews.forEachIndexed { index, entity ->
            WaEntityThumb(
                entity = entity,
                size = PreviewThumbSize,
                cornerRadius = 9.dp,
                showPlayBadge = false,
                modifier = Modifier.offset(x = PreviewStep * index),
            )
        }
    }
}

@Composable
private fun TileShimmer(width: Int, height: Int) {
    val shimmer = rememberAppShimmer()
    ShimmerBlock(
        modifier = Modifier
            .size(width = width.dp, height = height.dp)
            .shimmer(shimmer),
        corner = (height / 2).dp,
    )
}
