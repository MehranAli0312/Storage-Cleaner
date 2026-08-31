package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R

/**
 * The two counts under the ring: how often the phone was unlocked, and how many
 * notifications arrived.
 *
 * [notifications] is null when notification access has not been granted. There is no
 * tally to read in that case, and a zero would claim a measurement that was never taken,
 * so the card shows a dash instead.
 */
@Composable
internal fun AppUsageSummaryCards(
    unlocks: Int,
    notifications: Int?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SummaryCard(
            value = stringResource(R.string.app_usage_chart_count, unlocks),
            labelRes = R.string.app_usage_unlocks,
            modifier = Modifier.weight(1f),
        )
        SummaryCard(
            value = notifications
                ?.let { stringResource(R.string.app_usage_chart_count, it) }
                ?: stringResource(R.string.app_usage_unavailable),
            labelRes = R.string.app_usage_notifications,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SummaryCard(
    value: String,
    labelRes: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(90.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 20.sp),
            textAlign = TextAlign.Center,
        )

        Text(
            text = stringResource(labelRes),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
            ),
            textAlign = TextAlign.Center,
        )
    }
}
