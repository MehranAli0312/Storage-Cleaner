package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer
import kotlinx.coroutines.delay

private const val ScanSpinnerTimeoutMillis = 15_000L

@Composable
fun MediaGridShimmer(modifier: Modifier = Modifier) {
    var animateShimmer by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(ScanSpinnerTimeoutMillis)
        animateShimmer = false
    }
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        userScrollEnabled = false,
    ) {
        items(12) {
            val blockModifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
            ShimmerBlock(
                modifier = if (animateShimmer) {
                    blockModifier.shimmer(shimmer)
                } else {
                    blockModifier
                },
                corner = 12.dp,
            )
        }
    }
}
