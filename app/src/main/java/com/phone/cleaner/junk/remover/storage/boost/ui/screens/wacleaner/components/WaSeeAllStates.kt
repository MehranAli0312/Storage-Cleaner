package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

private val ShimmerCardShape = RoundedCornerShape(24.dp)
private const val GRID_SHIMMER_ROWS = 4
private const val GRID_COLUMNS = 3
private const val LIST_SHIMMER_ROWS = 6

@Composable
internal fun WaSeeAllShimmer(
    isGrid: Boolean,
    showDirectionTabs: Boolean,
    modifier: Modifier = Modifier,
) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showDirectionTabs) {
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .shimmer(shimmer),
                shape = CircleShape,
            )
        }
        if (isGrid) {
            repeat(GRID_SHIMMER_ROWS) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    repeat(GRID_COLUMNS) {
                        ShimmerBlock(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .shimmer(shimmer),
                            corner = 14.dp,
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .tileCardSurface(ShimmerCardShape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                repeat(LIST_SHIMMER_ROWS) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ShimmerBlock(
                            modifier = Modifier
                                .size(44.dp)
                                .shimmer(shimmer),
                            corner = 12.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .shimmer(shimmer),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ShimmerBlock(modifier = Modifier.fillMaxWidth(0.7f).height(13.dp))
                            ShimmerBlock(modifier = Modifier.fillMaxWidth(0.4f).height(11.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun WaSeeAllEmpty(
    type: WhatsAppMediaType,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(top = 8.dp)) {
        EmptyMediaHint(type = stringResource(type.style.titleRes))
    }
}
