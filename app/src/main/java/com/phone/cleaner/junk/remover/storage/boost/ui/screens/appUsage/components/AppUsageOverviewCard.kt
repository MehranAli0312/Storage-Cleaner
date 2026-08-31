package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.models.AppUsageDonutSegments
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

/** Today's ring, and the way through to the day-by-day breakdown behind it. */
@Composable
internal fun AppUsageOverviewCard(
    report: DayUsageReport,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val othersLabel = stringResource(R.string.app_usage_others)
    val segments = AppUsageDonutSegments.from(
        apps = report.apps,
        screenOnTimeMs = report.totals.measure.screenTimeMs,
        othersLabel = othersLabel,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(26.dp))

        AppUsageDonutChart(
            segments = segments,
            centerLabel = stringResource(R.string.app_usage_today),
            centerValue = usageDurationText(report.totals.measure.screenTimeMs),
        )

        Spacer(Modifier.height(22.dp))

        ViewDetailsButton(onClick = onViewDetails)

        Spacer(Modifier.height(13.dp))
    }
}

@Composable
private fun ViewDetailsButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(BorderStroke(1.dp, AppMainColor), RoundedCornerShape(12.dp))
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.app_usage_view_details),
            style = MaterialTheme.typography.labelMedium.copy(
                color = AppMainColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}
