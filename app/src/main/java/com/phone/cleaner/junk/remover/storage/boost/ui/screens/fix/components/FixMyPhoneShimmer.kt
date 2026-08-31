package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

/** Placeholder for the findings and plan while the device is being read. */
@Composable
fun FixMyPhoneShimmer(modifier: Modifier = Modifier) {
    // Window bounds keep one highlight travelling across every card in the list.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        ShimmerBlock(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(20.dp)
                .shimmer(shimmer),
            alpha = 0.4f,
        )

        repeat(3) {
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .shimmer(shimmer),
                corner = 16.dp,
            )
        }
    }
}
