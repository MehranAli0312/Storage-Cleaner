package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageEntry
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageReport
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DayUsageTotals
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.UsageDateSelector
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListHeroCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPressHoldTip
import com.phone.cleaner.junk.remover.storage.boost.ui.common.chart.UsageTrendChart
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.shape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeekFactory
import java.text.NumberFormat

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
    onAppPeek: (AppUsageEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val apps = report.appsRankedBy(metric)
    val topValue = remember(apps, metric) { apps.maxOfOrNull { it.measure.valueOf(metric) } ?: 0L }
    val now = System.currentTimeMillis()
    val selectedIndex = remember(week, day) {
        week.indexOfFirst { it.dayStartMs == day.startMs }.takeIf { it >= 0 }
    }
    val numberFormat = NumberFormat.getIntegerInstance()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    ) {
        item(key = "hero", contentType = "hero") {
            AppListHeroCard(
                iconRes = metric.heroGlyphRes(),
                palette = metric.heroPalette(),
                label = relativeDayText(day),
                value = metricHeadlineText(metric, report.totals.headlineValue(metric)),
                caption = if (metric == AppUsageMetric.SCREEN_TIME) {
                    stringResource(R.string.app_usage_unlocks_total, report.totals.unlockCount)
                } else {
                    null
                },
            ) {
                Spacer(Modifier.height(16.dp))
                UsageTrendChart(
                    values = week.map { it.headlineValue(metric) },
                    slotLabels = week.map { weekdayText(it.dayStartMs) },
                    formatAxis = metric.chartAxisFormatter(LocalContext.current),
                    selectedIndex = selectedIndex,
                    onSlotSelected = onDaySelected,
                    isSlotSelectable = { index -> week.getOrNull(index)?.dayStartMs?.let { it <= now } == true },
                )
                Spacer(Modifier.height(16.dp))
                UsageDateSelector(
                    label = weekRangeText(UsageWeekFactory.weekContaining(day)),
                    canMoveForward = canMoveForward,
                    onPrevious = onPreviousWeek,
                    onNext = onNextWeek,
                )
            }
        }

        item(key = "section_title", contentType = "section_title") {
            SectionTitle(
                title = stringResource(R.string.am_apps_section),
                trailing = pluralStringResource(R.plurals.am_app_count, apps.size, numberFormat.format(apps.size)),
                modifier = Modifier.padding(top = 8.dp, bottom = 10.dp),
            )
        }

        if (apps.isEmpty()) {
            item(key = "empty", contentType = "empty") {
                AppListEmptyHint(message = stringResource(R.string.app_usage_empty))
            }
        } else {
            item(key = "press_hold_tip", contentType = "press_hold_tip") {
                AppPressHoldTip(modifier = Modifier.padding(bottom = 12.dp))
            }
            itemsIndexed(
                items = apps,
                key = { _, app -> app.packageName },
                contentType = { _, _ -> "usage_app" },
            ) { index, app ->
                AppUsageAppRow(
                    app = app,
                    metric = metric,
                    share = if (topValue > 0L) app.measure.valueOf(metric).toFloat() / topValue else 0f,
                    shape = listPosition(index, apps.size).shape(),
                    onClick = { onAppClick(app.packageName) },
                    onPeek = { onAppPeek(app) },
                )
            }
        }
    }
}
