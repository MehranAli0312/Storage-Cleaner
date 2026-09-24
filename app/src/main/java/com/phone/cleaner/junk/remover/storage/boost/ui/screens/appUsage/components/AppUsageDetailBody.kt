package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.ui.common.UsageDateSelector
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIcon
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppDetailActionRow
import com.phone.cleaner.junk.remover.storage.boost.ui.common.chart.UsageTrendChart
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOURS_PER_DAY
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeekFactory

private val CardShape = RoundedCornerShape(28.dp)
private val IconShape = RoundedCornerShape(16.dp)
private const val HOUR_LABEL_STEP = 4
private const val HOURS_PER_HALF_DAY = 12

@Composable
internal fun AppUsageDetailBody(
    series: AppUsageSeries,
    day: UsageDay,
    metric: AppUsageMetric,
    breakdown: AppUsageBreakdown,
    canMoveForward: Boolean,
    onDaySelected: (Int) -> Unit,
    onPreviousSpan: () -> Unit,
    onNextSpan: () -> Unit,
    onOpenClick: () -> Unit,
    onAppInfoClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDaily = breakdown == AppUsageBreakdown.DAILY
    val week = remember(day, isDaily) {
        if (isDaily) UsageWeekFactory.weekContaining(day) else null
    }
    val now = System.currentTimeMillis()
    val selectedIndex = week?.days?.indexOfFirst { it.startMs == day.startMs }?.takeIf { it >= 0 }
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .tileCardSurface(CardShape)
                .padding(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(
                    packageName = series.app.packageName,
                    contentDescription = series.app.appName,
                    fallbackRes = R.drawable.ic_apk_cache,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(IconShape),
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = usageDayText(day),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.onSurfaceVariant,
                        ),
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Text(
                        text = appHeadlineText(metric, series.app.measure),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 26.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = colorScheme.onBackground,
                        ),
                        maxLines = 2,
                        modifier = Modifier.basicMarquee()
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            UsageTrendChart(
                values = series.slots.map { it.valueOf(metric) },
                slotLabels = slotLabels(day = day, breakdown = breakdown, slots = series.slots.size),
                formatAxis = metric.chartAxisFormatter(LocalContext.current),
                selectedIndex = selectedIndex,
                onSlotSelected = if (isDaily) onDaySelected else null,
                isSlotSelectable = { index ->
                    week?.days?.getOrNull(index)?.let { it.startMs <= now } == true
                },
            )

            Spacer(Modifier.height(16.dp))

            UsageDateSelector(
                label = if (week != null) weekRangeText(week) else usageDayText(day),
                canMoveForward = canMoveForward,
                onPrevious = onPreviousSpan,
                onNext = onNextSpan,
            )
        }

        AppDetailActionRow(
            onOpenClick = onOpenClick,
            onAppInfoClick = onAppInfoClick,
            modifier = Modifier.padding(top = 14.dp),
        )
    }
}

@Composable
private fun slotLabels(
    day: UsageDay,
    breakdown: AppUsageBreakdown,
    slots: Int,
): List<String> = when (breakdown) {
    AppUsageBreakdown.DAILY -> UsageWeekFactory
        .weekContaining(day)
        .days
        .map { weekdayText(it.startMs) }

    AppUsageBreakdown.HOURLY -> List(minOf(slots, HOURS_PER_DAY)) { hour ->
        if (hour % HOUR_LABEL_STEP != 0) {
            ""
        } else {
            stringResource(
                R.string.app_usage_chart_hour_label,
                if (hour % HOURS_PER_HALF_DAY == 0) HOURS_PER_HALF_DAY else hour % HOURS_PER_HALF_DAY,
            )
        }
    }
}
