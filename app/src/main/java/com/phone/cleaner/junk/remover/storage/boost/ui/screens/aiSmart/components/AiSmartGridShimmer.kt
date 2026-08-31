package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

/** Placeholder albums, laid out on the same two-column grid the real ones land on. */
@Composable
internal fun AiSmartGridShimmer(modifier: Modifier = Modifier) {
    // Window bounds keep one highlight travelling across the whole grid.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    LazyVerticalGrid(
        columns = GridCells.Fixed(AI_SMART_GRID_SPANS),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        userScrollEnabled = false,
    ) {
        items(6) {
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shimmer(shimmer),
                corner = 14.dp,
            )
        }
    }
}

/** Two columns: wide enough for the album name to survive, narrow enough to show the cover. */
internal const val AI_SMART_GRID_SPANS = 2
