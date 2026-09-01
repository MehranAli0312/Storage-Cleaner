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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import com.valentinilk.shimmer.Shimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

/**
 * How many rows each placeholder band gets.
 *
 * Two bands rather than all three: a day usually has a middle band and a long tail, and
 * often nothing heavy at all, so two is the shape most loads settle into. The point is to
 * say "a banded list is coming", not to guess the counts.
 */
private val SHIMMER_SECTION_ROWS = listOf(3, 4)

private val CardShape = RoundedCornerShape(16.dp)

/** Matches the loaded row's fixed height, so the list does not resize once it loads. */
private val RowHeight = 60.dp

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
 * Stands in for the ribbon while the day is being read.
 *
 * The loaded screen only draws the ribbon once there is a day to draw, so without this the
 * day picker starts at the top and is pushed down the moment the read finishes. Same title
 * line, same band height, same two legends — the row below it does not move.
 */
@Composable
internal fun BatteryDrainRibbonShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    Column(modifier = modifier.fillMaxWidth()) {
        ShimmerBlock(
            modifier = Modifier
                .width(110.dp)
                .height(10.dp)
                .shimmer(shimmer),
            corner = 4.dp,
        )

        Spacer(Modifier.height(8.dp))

        ShimmerBlock(
            modifier = Modifier
                .fillMaxWidth()
                .height(RibbonHeight)
                .shimmer(shimmer),
            corner = RibbonHeight / 2,
            alpha = 0.4f,
        )

        Spacer(Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            RibbonLegendShimmer(shimmer)
            Spacer(Modifier.width(16.dp))
            RibbonLegendShimmer(shimmer)
        }
    }
}

@Composable
private fun RibbonLegendShimmer(shimmer: Shimmer) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ShimmerBlock(
            modifier = Modifier
                .size(7.dp)
                .shimmer(shimmer),
            shape = CircleShape,
            alpha = 0.4f,
        )
        Spacer(Modifier.width(6.dp))
        ShimmerBlock(
            modifier = Modifier
                .width(52.dp)
                .height(9.dp)
                .shimmer(shimmer),
            corner = 4.dp,
        )
        Spacer(Modifier.width(4.dp))
        ShimmerBlock(
            modifier = Modifier
                .width(30.dp)
                .height(9.dp)
                .shimmer(shimmer),
            corner = 4.dp,
        )
    }
}

/**
 * The culprits list, banded exactly as [batteryDrainSections] bands it.
 *
 * A single flat card of rows would have been simpler, but the real screen is a sequence of
 * labelled bands — a heading, a card of rows, a gap — and a skeleton that omits the headings
 * reflows the moment the data lands. Every measurement here is taken from the loaded row:
 * the 60dp height, the 42dp icon, the two text lines, the badge on the end, and the hairline
 * divider between rows.
 *
 * A plain [Column] rather than its own list: it is emitted into the screen's single scroll
 * alongside the ribbon and the day picker.
 */
@Composable
internal fun BatteryUsageShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    Column(modifier = modifier.fillMaxWidth()) {
        SHIMMER_SECTION_ROWS.forEachIndexed { index, rowCount ->
            BatteryDrainSectionHeaderShimmer(shimmer)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(vertical = 4.dp),
            ) {
                repeat(rowCount) { row ->
                    BatteryDrainAppRowShimmer(shimmer)
                    if (row < rowCount - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            thickness = 0.5.dp,
                        )
                    }
                }
            }

            if (index < SHIMMER_SECTION_ROWS.lastIndex) {
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

/** The dot, the band name and the hint beside it, at the header's own padding. */
@Composable
private fun BatteryDrainSectionHeaderShimmer(shimmer: Shimmer) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShimmerBlock(
            modifier = Modifier
                .size(8.dp)
                .shimmer(shimmer),
            shape = CircleShape,
            alpha = 0.4f,
        )
        Spacer(Modifier.width(8.dp))
        ShimmerBlock(
            modifier = Modifier
                .width(78.dp)
                .height(11.dp)
                .shimmer(shimmer),
            corner = 4.dp,
            alpha = 0.4f,
        )
        Spacer(Modifier.width(8.dp))
        ShimmerBlock(
            modifier = Modifier
                .width(120.dp)
                .height(9.dp)
                .shimmer(shimmer),
            corner = 4.dp,
        )
    }
}

/** Icon, name over screen time, and the percentage badge — the loaded row's four parts. */
@Composable
private fun BatteryDrainAppRowShimmer(shimmer: Shimmer) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RowHeight)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShimmerBlock(
            modifier = Modifier
                .size(42.dp)
                .shimmer(shimmer),
            corner = 10.dp,
            alpha = 0.4f,
        )

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(11.dp)
                    .shimmer(shimmer),
                corner = 4.dp,
                alpha = 0.4f,
            )
            Spacer(Modifier.height(6.dp))
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth(0.3f)
                    .height(9.dp)
                    .shimmer(shimmer),
                corner = 4.dp,
            )
        }

        Spacer(Modifier.width(8.dp))

        ShimmerBlock(
            modifier = Modifier
                .width(38.dp)
                .height(22.dp)
                .shimmer(shimmer),
            corner = 8.dp,
        )
    }
}
