package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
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
private val TileShape = RoundedCornerShape(12.dp)
private val TileScrim = Brush.verticalGradient(
    0.4f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.6f),
)

@Composable
fun HomeFeatureTile(
    title: String,
    cardState: HomeFeatureCardState,
    @StringRes countSizeRes: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val clickModifier = if (onClick != null) {
        Modifier.bounceClick(onClick = onClick)
    } else {
        Modifier
    }
    val subtitle = tileSubtitle(cardState, countSizeRes)

    Box(
        modifier = modifier
            .aspectRatio(1f)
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
                .padding(horizontal = HomeGridHorizontalPadding)
                .padding(bottom = 5.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )

            if (subtitle != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = White.copy(alpha = 0.88f),
                    ),
                    maxLines = 1,
                    modifier = Modifier.basicMarquee(),
                )
            }
        }
    }
}

@Composable
private fun tileSubtitle(
    cardState: HomeFeatureCardState,
    @StringRes countSizeRes: Int,
): String? = when (cardState) {
    is HomeFeatureCardState.Ready -> stringResource(
        countSizeRes,
        cardState.itemCount,
        cardState.sizeLabel,
    )

    is HomeFeatureCardState.Loading -> stringResource(R.string.scanning)
    is HomeFeatureCardState.Retry -> stringResource(R.string.speed_test_try_again)
    is HomeFeatureCardState.Locked,
    is HomeFeatureCardState.Empty,
    -> null
}
