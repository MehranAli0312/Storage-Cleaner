package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.HomeJunkTileValue
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer

private val TileIconSize = 30.dp
private val ValueSlotHeight = 18.dp
private val WarningIconSize = 18.dp
private val ScanningPlaceholderWidth = 34.dp
private val ScanningPlaceholderHeight = 9.dp

private const val WARNING_PULSE_MILLIS = 900
private const val WARNING_PULSE_SCALE = 1.14f

@Composable
fun HomeJunkStatTile(
    @DrawableRes iconRes: Int,
    title: String,
    value: HomeJunkTileValue,
    modifier: Modifier = Modifier,
    onPermissionClick: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .wrapContentHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(5.dp))

        Image(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier.size(TileIconSize),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier.height(ValueSlotHeight),
            contentAlignment = Alignment.Center,
        ) {
            when (value) {
                HomeJunkTileValue.PermissionRequired -> TilePermissionWarning(onClick = onPermissionClick)
                HomeJunkTileValue.Scanning -> TileScanningPlaceholder()
                HomeJunkTileValue.Empty -> Unit
                is HomeJunkTileValue.Size -> Text(
                    text = value.bytes.formatStorageSize(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TilePermissionWarning(onClick: () -> Unit) {
    val pulse by rememberInfiniteTransition(label = "junkTileWarning").animateFloat(
        initialValue = 1f,
        targetValue = WARNING_PULSE_SCALE,
        animationSpec = infiniteRepeatable(
            animation = tween(WARNING_PULSE_MILLIS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "junkTileWarningPulse",
    )

    Icon(
        painter = painterResource(R.drawable.ic_warning),
        contentDescription = stringResource(R.string.permission_needed),
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .size(WarningIconSize)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
            .bounceClick(onClick = onClick),
    )
}

@Composable
private fun TileScanningPlaceholder() {
    val shimmer = rememberAppShimmer()

    ShimmerBlock(
        modifier = Modifier
            .width(ScanningPlaceholderWidth)
            .height(ScanningPlaceholderHeight)
            .shimmer(shimmer),
        corner = ScanningPlaceholderHeight,
    )
}
