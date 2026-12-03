package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeFeatureCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.White

internal val HomeGridHorizontalPadding = 16.dp
internal val HomeGridItemSpacing = 16.dp
private val TileShape = RoundedCornerShape(16.dp)
private val TileScrim = Brush.verticalGradient(
    0.3f to Color.Transparent,
    0.65f to Color.Black.copy(alpha = 0.62f),
    1f to Color.Black.copy(alpha = 0.88f),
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
    val storageSize = (cardState as? HomeFeatureCardState.Ready)?.sizeLabel
    val status = when (cardState) {
        is HomeFeatureCardState.Loading -> stringResource(R.string.scanning)
        is HomeFeatureCardState.Retry -> stringResource(R.string.speed_test_try_again)
        else -> null
    }

    Box(
        modifier = modifier
            .aspectRatio(1f / 0.8f)
            .then(clickModifier)
            .clip(TileShape),
    ) {
        HomeFeatureBackground(cardState = cardState)

        Box(
            modifier = Modifier
                .matchParentSize()
                .background(brush = TileScrim),
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, end = 12.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = White,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )

            if (storageSize != null) {
                Text(
                    text = storageSize,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = White,
                    ),
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(),
                )
            } else if (status != null) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = White.copy(alpha = 0.88f),
                    ),
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(),
                )
            }
        }
    }
}
