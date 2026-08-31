package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

private val AppCardShape = RoundedCornerShape(12.dp)

@Composable
internal fun ProcessManagerEmptyHint(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.no_apps_found),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
    }
}

@Composable
internal fun ProcessManagerListShimmer(modifier: Modifier = Modifier) {
    // Window bounds so every row's placeholders share one sweep across the screen; with View
    // bounds each small block would run its own highlight and the rows would look out of step.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        userScrollEnabled = false,
    ) {
        items(10) {
            // The card itself stays static — only its contents shimmer.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer, AppCardShape)
                    .padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ShimmerBlock(
                    modifier = Modifier
                        .size(30.dp)
                        .shimmer(shimmer),
                    corner = 8.dp,
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .shimmer(shimmer),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(13.dp),
                    )
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(11.dp),
                    )
                }

                ShimmerBlock(
                    modifier = Modifier
                        .size(16.dp)
                        .shimmer(shimmer),
                    corner = 4.dp,
                )
                ShimmerBlock(
                    modifier = Modifier
                        .size(16.dp)
                        .shimmer(shimmer),
                    corner = 5.dp,
                )
            }
        }
    }
}
