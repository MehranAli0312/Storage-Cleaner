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
 * The blocks sit at the same offsets as [DataUsageChart] and [DataUsageAppRow] draw at, so
 * the real report replaces them in place instead of shifting the screen on arrival.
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
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(30.dp))

                // "Used" label and the total beneath it.
                PlaceholderBlock(width = 46.dp, height = 13.dp)
                Spacer(Modifier.height(6.dp))
                PlaceholderBlock(width = 104.dp, height = 20.dp)

                Spacer(Modifier.height(26.dp))

                ChartPlaceholder(modifier = Modifier.padding(horizontal = 16.dp))

                Spacer(Modifier.height(22.dp))

                // Two lines of the note under the chart.
                PlaceholderBlock(width = 220.dp, height = 11.dp)
                Spacer(Modifier.height(6.dp))
                PlaceholderBlock(width = 160.dp, height = 11.dp)

                Spacer(Modifier.height(22.dp))
            }
        }

        items(ROW_COUNT) {
            AppRowPlaceholder(modifier = Modifier.padding(horizontal = 10.dp))
        }
    }
}

/** The axis labels, plot area and day markers of [DataUsageChart], without the bars. */
@Composable
private fun ChartPlaceholder(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(ChartAxisLabelWidth)
                    .height(ChartPlotHeight),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                repeat(3) { PlaceholderBlock(width = 26.dp, height = 10.dp) }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(ChartPlotHeight)
                    .padding(start = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                repeat(3) {
                    PlaceholderBlock(modifier = Modifier.fillMaxWidth(), height = 2.dp)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ChartAxisLabelWidth + 6.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            repeat(3) { PlaceholderBlock(width = 12.dp, height = 10.dp) }
        }
    }
}

/** Icon, name, usage figure and share bar at the offsets [DataUsageAppRow] uses. */
@Composable
private fun AppRowPlaceholder(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PlaceholderColor),
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                PlaceholderBlock(width = 96.dp, height = 12.dp)
                PlaceholderBlock(width = 44.dp, height = 10.dp)
            }

            PlaceholderBlock(modifier = Modifier.fillMaxWidth(), height = 4.dp)
        }

        Spacer(Modifier.size(24.dp))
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
