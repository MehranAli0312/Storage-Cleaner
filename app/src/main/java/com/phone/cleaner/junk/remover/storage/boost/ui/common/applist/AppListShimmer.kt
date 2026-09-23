package com.phone.cleaner.junk.remover.storage.boost.ui.common.applist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

private val HeroShape = RoundedCornerShape(28.dp)
private val ListShape = RoundedCornerShape(24.dp)
private const val LEGEND_COLUMNS = 3
private const val SHIMMER_ROWS = 6

@Composable
fun AppListShimmer(
    modifier: Modifier = Modifier,
    showHero: Boolean = true,
    showRows: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)
    Column(
        modifier = modifier.padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showHero) {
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
                        ShimmerBlock(modifier = Modifier.size(width = 110.dp, height = 10.dp), corner = 5.dp)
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
                Row(
                    modifier = Modifier.padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    repeat(LEGEND_COLUMNS) {
                        ShimmerBlock(
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp),
                            corner = 6.dp,
                        )
                    }
                }
            }
        }

        if (showRows) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .tileCardSurface(ListShape)
                    .padding(16.dp)
                    .shimmer(shimmer),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                repeat(SHIMMER_ROWS) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ShimmerBlock(modifier = Modifier.size(42.dp), corner = 12.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ShimmerBlock(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .height(12.dp),
                                corner = 6.dp,
                            )
                            ShimmerBlock(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .height(10.dp),
                                corner = 5.dp,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ShimmerBlock(modifier = Modifier.size(18.dp), corner = 5.dp)
                    }
                }
            }
        }
    }
}
