package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White

private val TileWidth = 100.dp
private val TileHeight = 80.dp
private val TileShape = RoundedCornerShape(12.dp)
private val TileScrim = Brush.verticalGradient(
    0.4f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.6f),
)

@Composable
fun HomeFeatureTile(
    title: String,
    cardState: HomeFeatureCardState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val clickModifier = if (onClick != null) {
        Modifier.bounceClick(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(width = TileWidth, height = TileHeight)
            .then(clickModifier)
            .clip(TileShape),
    ) {
        when (cardState) {
            is HomeFeatureCardState.Loading -> HomeFeatureLoadingBackground(type = cardState.type)
            is HomeFeatureCardState.Empty -> HomeFeatureEmptyBackground(type = cardState.type)
            is HomeFeatureCardState.Ready -> HomeFeatureReadyBackground(
                thumbnailPath = cardState.thumbnailPath,
                iconRes = cardState.iconRes,
            )
        }

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(brush = TileScrim),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 7.dp, end = 7.dp, bottom = 5.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            if (cardState is HomeFeatureCardState.Ready) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(
                        R.string.home_tile_count_size,
                        cardState.itemCount,
                        cardState.sizeLabel,
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = White.copy(alpha = 0.88f),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
