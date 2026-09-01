package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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

/**
 * Placeholder for the report while the platform is being queried.
 *
 * The blocks sit at the same offsets as the hero, [DataUsageAppRow] and the collapsed
 * breakdown header draw at, so the real report replaces them in place instead of shifting
 * the screen on arrival.
 */
@Composable
internal fun DataUsageShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmer),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(Modifier.height(12.dp))

                // The period total and the line of insight under it.
                PlaceholderBlock(width = 130.dp, height = 26.dp)
                Spacer(Modifier.height(8.dp))
                PlaceholderBlock(width = 180.dp, height = 12.dp)

                Spacer(Modifier.height(20.dp))
            }
        }

        items(ROW_COUNT) {
            AppRowPlaceholder(modifier = Modifier.padding(horizontal = 10.dp))
        }

        item {
            Spacer(Modifier.height(14.dp))
            // The collapsed "Daily breakdown" header, which is all the real screen shows
            // until the reader opens it.
            PlaceholderBlock(
                modifier = Modifier.padding(horizontal = 16.dp),
                width = 120.dp,
                height = 14.dp,
            )
        }
    }
}

/** Icon, name, share line and the Limit action at the offsets [DataUsageAppRow] uses. */
@Composable
private fun AppRowPlaceholder(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PlaceholderColor),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PlaceholderBlock(width = 96.dp, height = 12.dp)
            PlaceholderBlock(width = 130.dp, height = 10.dp)
        }

        PlaceholderBlock(width = 34.dp, height = 12.dp)
    }
}

@Composable
private fun PlaceholderBlock(
    height: Dp,
    modifier: Modifier = Modifier,
    width: Dp? = null,
) {
    Box(
        modifier = modifier
            .then(if (width != null) Modifier.width(width) else Modifier)
            .height(height)
            .clip(RoundedCornerShape(4.dp))
            .background(PlaceholderColor),
    )
}
