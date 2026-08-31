package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

/** Month cards drawn empty while the calendar is being read, so the list swaps in place. */
@Composable
internal fun CalendarCleanerShimmer(
    modifier: Modifier = Modifier,
    cardCount: Int = 2,
    rowsPerCard: Int = 3,
) {
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Spacer(Modifier.height(4.dp))

        repeat(cardCount) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .shimmer(shimmer),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlaceholderBlock(width = 96.dp, height = 13.dp)
                    Spacer(Modifier.weight(1f))
                    PlaceholderBlock(width = 78.dp, height = 24.dp, corner = 8.dp)
                }

                repeat(rowsPerCard) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PlaceholderBlock(width = 17.dp, height = 17.dp, corner = 5.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PlaceholderBlock(width = 148.dp, height = 12.dp)
                            PlaceholderBlock(width = 104.dp, height = 10.dp)
                            PlaceholderBlock(width = 132.dp, height = 10.dp)
                        }
                    }
                }
            }
        }
    }
}

/** Shown when the device calendar holds nothing to clean. */
@Composable
internal fun CalendarCleanerEmptyHint(
    @StringRes messageRes: Int,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
    }
}

/**
 * Calendar access is a runtime permission, so the screen asks for it in place rather than
 * showing an empty list the user cannot explain.
 */
@Composable
internal fun CalendarPermissionRequiredHint(
    onAllowClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.calendar_permission_required),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.size(16.dp))
            AnimatedButton(
                cornerRadius = 40.dp,
                onClick = onAllowClick,
            ) {
                Text(
                    text = stringResource(R.string.allow_access),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun PlaceholderBlock(
    width: Dp?,
    height: Dp,
    modifier: Modifier = Modifier,
    corner: Dp = 4.dp,
) {
    ShimmerBlock(
        modifier = modifier
            .then(if (width != null) Modifier.width(width) else Modifier)
            .height(height),
        corner = corner,
    )
}
