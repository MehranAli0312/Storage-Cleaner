package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

private val HeroShape = RoundedCornerShape(28.dp)
private val TileShape = RoundedCornerShape(22.dp)
private const val LEGEND_ROWS = 3
private const val GRID_ROWS = 2
private const val GRID_COLUMNS = 3

@Composable
internal fun FileManagerHubShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tileCardSurface(HeroShape)
                .padding(18.dp)
                .shimmer(shimmer),
        ) {
            Row {
                ShimmerBlock(modifier = Modifier.size(56.dp), corner = 16.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShimmerBlock(modifier = Modifier.size(width = 120.dp, height = 10.dp), corner = 5.dp)
                    ShimmerBlock(modifier = Modifier.size(width = 130.dp, height = 28.dp), corner = 10.dp)
                    ShimmerBlock(modifier = Modifier.size(width = 150.dp, height = 10.dp), corner = 5.dp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                shape = CircleShape,
            )
            repeat(LEGEND_ROWS) {
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    repeat(2) {
                        ShimmerBlock(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp),
                            corner = 5.dp,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            ShimmerBlock(modifier = Modifier.size(width = 86.dp, height = 28.dp), corner = 14.dp)
        }

        ShimmerBlock(
            modifier = Modifier
                .padding(top = 10.dp, start = 4.dp)
                .size(width = 96.dp, height = 14.dp)
                .shimmer(shimmer),
            corner = 7.dp,
        )

        repeat(GRID_ROWS) {
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                repeat(GRID_COLUMNS) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .tileCardSurface(TileShape)
                            .padding(12.dp)
                            .shimmer(shimmer),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ShimmerBlock(modifier = Modifier.size(40.dp), corner = 12.dp)
                        ShimmerBlock(modifier = Modifier.size(width = 52.dp, height = 12.dp), corner = 6.dp)
                        ShimmerBlock(modifier = Modifier.size(width = 40.dp, height = 9.dp), corner = 4.dp)
                        ShimmerBlock(modifier = Modifier.size(width = 58.dp, height = 14.dp), corner = 7.dp)
                    }
                }
            }
        }
    }
}
