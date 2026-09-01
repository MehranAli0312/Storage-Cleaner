package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.ui.common.UsageDateSelector
import com.phone.cleaner.junk.remover.storage.boost.ui.common.chart.UsageTrendChart
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeekFactory

/**
 * One day of activity: the headline, the week it sits in, and the apps ranked by the metric
 * in force.
 *
 * The chart is the day picker — tapping a point selects that day, and the headline and the
 * list below follow it. The stepper underneath moves a whole week, so the two controls change
 * one thing each instead of both nudging the same day from different places.
 *
 * The chrome stays put and only the list scrolls, so changing the day moves the numbers
 * rather than the layout.
 */
@Composable
internal fun AppUsageActivityBody(
    day: UsageDay,
    metric: AppUsageMetric,
    report: DayUsageReport,
    week: List<DayUsageTotals>,
    canMoveForward: Boolean,
    onDaySelected: (Int) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onAppClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val apps = report.appsRankedBy(metric)
    val now = System.currentTimeMillis()
    val selectedIndex = remember(week, day) {
        week.indexOfFirst { it.dayStartMs == day.startMs }.takeIf { it >= 0 }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Spacer(Modifier.height(30.dp))

        Text(
            text = relativeDayText(day),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = metricHeadlineText(metric, report.totals.headlineValue(metric)),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 20.sp),
            textAlign = TextAlign.Center,
        )

        // Unlocks belong to the device rather than to any app, so they sit under the screen
        // time headline as context for it instead of asking for a card of their own. There
        // is nothing equivalent to say about a day's notifications.
        if (metric == AppUsageMetric.SCREEN_TIME) {
            Spacer(Modifier.height(4.dp))

            Text(
                text = stringResource(
                    R.string.app_usage_unlocks_total,
                    report.totals.unlockCount,
                ),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(16.dp))

        UsageTrendChart(
            values = week.map { it.headlineValue(metric) },
            slotLabels = week.map { weekdayText(it.dayStartMs) },
            formatAxis = metric.chartAxisFormatter(LocalContext.current),
            modifier = Modifier.padding(horizontal = 16.dp),
            selectedIndex = selectedIndex,
            onSlotSelected = onDaySelected,
            // A day that has not happened holds nothing, so it is not a day to land on.
            isSlotSelectable = { index -> week.getOrNull(index)?.dayStartMs?.let { it <= now } == true },
        )

        Spacer(Modifier.height(26.dp))

        UsageDateSelector(
            label = weekRangeText(UsageWeekFactory.weekContaining(day)),
            canMoveForward = canMoveForward,
            onPrevious = onPreviousWeek,
            onNext = onNextWeek,
        )

        Spacer(Modifier.height(16.dp))

        if (apps.isEmpty()) {
            AppUsageMessage(
                messageRes = R.string.app_usage_empty,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
                    AppUsageAppRow(
                        app = app,
                        metric = metric,
                        showDivider = index < apps.lastIndex,
                        onClick = { onAppClick(app.packageName) },
                        modifier = Modifier.padding(horizontal = 10.dp),
                    )
                }
            }
        }
    }
}

/** "All apps (166)", the count beside the metric filter. */
@Composable
internal fun AppUsageCountLabel(
    count: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(R.string.app_usage_all_apps, count),
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium.copy(
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
        ),
    )
}
