package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.shimmerBlockColor
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

/**
 * Placeholder that mirrors the contact row layout, shown while the first results are still
 * being scanned so the screen never opens on a blank frame.
 */
@Composable
fun ContactListShimmer(
    modifier: Modifier = Modifier,
    groupCount: Int = 4,
    rowsPerGroup: Int = 3,
) {
    // Window bounds keep one highlight travelling across every placeholder in the list.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        userScrollEnabled = false,
    ) {
        items(count = groupCount, key = { index -> "contact_shimmer_$index" }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PlaceholderBlock(
                    modifier = Modifier
                        .width(160.dp)
                        .height(14.dp)
                        .shimmer(shimmer),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                ) {
                    repeat(rowsPerGroup) {
                        ContactRowPlaceholder(shimmer = shimmer)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactRowPlaceholder(shimmer: Shimmer) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(15.dp),
    ) {
        PlaceholderBlock(
            modifier = Modifier
                .size(30.dp)
                .shimmer(shimmer),
            shape = CircleShape,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .shimmer(shimmer),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PlaceholderBlock(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(12.dp),
            )
            PlaceholderBlock(
                modifier = Modifier
                    .fillMaxWidth(0.35f)
                    .height(10.dp),
            )
        }

        PlaceholderBlock(modifier = Modifier.size(16.dp).shimmer(shimmer))
    }
}

@Composable
private fun PlaceholderBlock(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(6.dp),
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(shimmerBlockColor),
    )
}
