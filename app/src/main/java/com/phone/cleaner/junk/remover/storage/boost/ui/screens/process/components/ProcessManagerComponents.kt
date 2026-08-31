package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.shimmer

@Composable
internal fun ProcessManagerAutomaticModeBar(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 14.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.automatic_mode),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            modifier = Modifier.weight(1f),
        )
        Switch(
            modifier = Modifier.scale(0.7f),
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppMainColor,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = AppTheme.extendedColors.stroke,
            ),
        )
    }
}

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
    // Window bounds so every row shares one sweep; per-row bounds would look out of step.
    val shimmer = rememberAppShimmer(ShimmerBounds.Window)

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        userScrollEnabled = false,
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(vertical = 4.dp),
            ) {
                repeat(8) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 13.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ShimmerBlock(
                            modifier = Modifier
                                .size(16.dp)
                                .shimmer(shimmer),
                            corner = 5.dp,
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        ShimmerBlock(
                            modifier = Modifier
                                .size(30.dp)
                                .shimmer(shimmer),
                            corner = 8.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .shimmer(shimmer),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ShimmerBlock(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(13.dp),
                            )
                            ShimmerBlock(
                                modifier = Modifier
                                    .fillMaxWidth(0.35f)
                                    .height(11.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
