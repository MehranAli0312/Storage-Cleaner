package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.shimmerBlockColor
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

/**
 * Loading placeholder for the duplicate screens.
 *
 * Mirrors the real content: the "keep best" option card, then grouped rows where the first row of
 * each group is full width and the rest are indented, so the layout does not jump when results
 * arrive. Every duplicate kind (photo, video, audio, file) uses the same row shape, so one skeleton
 * covers them all.
 */
@Composable
internal fun DuplicateLoadingState(
    modifier: Modifier = Modifier,
    showKeepBestShots: Boolean = true,
    groupCount: Int = 4,
    filesPerGroup: Int = 2,
) {
    // Window bounds keep one highlight travelling across every placeholder in the list.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        userScrollEnabled = false,
    ) {
        if (showKeepBestShots) {
            item(key = "shimmer_keep_best") {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .shimmer(shimmer),
                    corner = 12.dp,
                )
            }
        }

        items(count = groupCount, key = { index -> "shimmer_group_$index" }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(filesPerGroup) { fileIndex ->
                    DuplicateRowSkeleton(isChild = fileIndex > 0, shimmer = shimmer)
                }
            }
        }
    }
}

@Composable
private fun DuplicateRowSkeleton(isChild: Boolean, shimmer: Shimmer) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isChild) {
            // Matches the branch icon slot on child rows.
            Spacer(modifier = Modifier.width(28.dp))
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkeletonBlock(
                modifier = Modifier
                    .size(48.dp)
                    .shimmer(shimmer),
                corner = 10.dp,
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .shimmer(shimmer),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(13.dp),
                )
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(0.35f)
                        .height(11.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            SkeletonBlock(
                modifier = Modifier
                    .size(16.dp)
                    .shimmer(shimmer),
                corner = 5.dp,
            )
        }
    }
}

@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier,
    corner: androidx.compose.ui.unit.Dp = 6.dp,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(corner))
            .background(shimmerBlockColor),
    )
}

@Composable
internal fun DuplicateMessageState(
    modifier: Modifier = Modifier,
    message: String,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                fontSize = 14.sp,
            ),
        )
    }
}
