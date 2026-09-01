package com.phone.cleaner.junk.remover.storage.boost.ui.screens.batteryusage.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

private const val SHIMMER_ROWS = 6

/** Shared empty / error placeholder for the Battery Drain screen. */
@Composable
internal fun BatteryUsageMessage(
    @StringRes messageRes: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(messageRes),
            modifier = Modifier.padding(horizontal = 32.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Placeholder rows for the culprits list. A plain [Column] rather than its own list: it is
 * emitted into the screen's single scroll alongside the header and the day picker.
 */
@Composable
internal fun BatteryUsageShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(vertical = 4.dp),
    ) {
        repeat(SHIMMER_ROWS) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerBlock(
                    modifier = Modifier
                        .size(42.dp)
                        .shimmer(shimmer),
                    corner = 10.dp,
                )
                Spacer(Modifier.width(14.dp))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .shimmer(shimmer),
                ) {
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(12.dp),
                        corner = 4.dp,
                    )
                    Spacer(Modifier.height(6.dp))
                    ShimmerBlock(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(10.dp),
                        corner = 4.dp,
                    )
                }
                Spacer(Modifier.width(8.dp))
                ShimmerBlock(
                    modifier = Modifier
                        .width(40.dp)
                        .height(20.dp)
                        .shimmer(shimmer),
                    corner = 8.dp,
                )
            }
        }
    }
}
