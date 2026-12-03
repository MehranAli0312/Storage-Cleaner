package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private val TileShape = RoundedCornerShape(18.dp)

@Composable
internal fun WaMediaTypeGrid(
    groups: List<WaMediaGroup>,
    onOpen: (WhatsAppMediaType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        groups.forEach { group ->
            WaMediaTypeTile(
                group = group,
                onClick = { onOpen(group.type) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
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
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 32.dp)
            TileArrowBadge(tint = colorScheme.primary)
        }

        Text(
            text = stringResource(style.titleRes),
            modifier = Modifier.basicMarquee(),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground,
            ),
            maxLines = 1,
        )

        if (group.isLoading) {
            val shimmer = rememberAppShimmer()
            ShimmerBlock(
                modifier = Modifier
                    .size(width = 56.dp, height = 18.dp)
                    .shimmer(shimmer),
                corner = 8.dp,
            )
        } else {
            Text(
                text = group.totalBytes.formatStorageSize(),
                modifier = Modifier.basicMarquee(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
            )
        }
    }
}
