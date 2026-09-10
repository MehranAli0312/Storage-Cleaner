package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer

private val PlaceholderColor = Color(0xFFDDDDDD)
private const val ROW_COUNT = 6

@Composable
internal fun AppUsageActivityShimmer(
    modifier: Modifier = Modifier,
    showRows: Boolean = true,
) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmer),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(30.dp))
        PlaceholderBlock(width = 64.dp, height = 13.dp)
        Spacer(Modifier.height(6.dp))
        PlaceholderBlock(width = 130.dp, height = 20.dp)

        Spacer(Modifier.height(20.dp))
        PlaceholderBlock(
            height = 96.dp,
            radius = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )

        Spacer(Modifier.height(26.dp))
        PlaceholderBlock(width = 150.dp, height = 20.dp)

        if (showRows) {
            Spacer(Modifier.height(20.dp))
            AppUsageRowsShimmer(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
internal fun AppUsageListShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)

    AppUsageRowsShimmer(
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmer),
    )
}

@Composable
private fun AppUsageRowsShimmer(modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(horizontal = 16.dp)) {
        repeat(ROW_COUNT) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PlaceholderBlock(width = 42.dp, height = 42.dp, radius = 10.dp)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlaceholderBlock(width = 110.dp, height = 12.dp)
                    PlaceholderBlock(width = 66.dp, height = 10.dp)
                }
            }
        }
    }
}

@Composable
private fun PlaceholderBlock(
    height: Dp,
    modifier: Modifier = Modifier,
    width: Dp? = null,
    radius: Dp = 4.dp,
) {
    Box(
        modifier = modifier
            .then(if (width != null) Modifier.width(width) else Modifier)
            .height(height)
            .clip(RoundedCornerShape(radius))
            .background(PlaceholderColor),
    )
}
