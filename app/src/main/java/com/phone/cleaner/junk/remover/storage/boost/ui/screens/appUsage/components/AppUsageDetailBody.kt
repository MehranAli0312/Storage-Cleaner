package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageBreakdown
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageMetric
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppUsageSeries
import com.phone.cleaner.junk.remover.storage.boost.ui.common.UsageDateSelector
import com.phone.cleaner.junk.remover.storage.boost.ui.common.chart.UsageTrendChart
import com.phone.cleaner.junk.remover.storage.boost.util.usage.HOURS_PER_DAY
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageDay
import com.phone.cleaner.junk.remover.storage.boost.util.usage.UsageWeekFactory

private const val ICON_BITMAP_SIZE = 128

/** Hours the design puts a label under; the rest of the day is left unlabelled. */
private const val HOUR_LABEL_STEP = 4

private const val HOURS_PER_HALF_DAY = 12

/**
 * One app's figure for the selected day, and the shape of it across the week or across
 * the hours of that day.
 *
 * On the daily breakdown the chart doubles as the day picker and the stepper moves a week,
 * so neither control changes what the other already shows. The hourly breakdown needs no
 * picker — its slots are hours of the day the stepper is moving.
 */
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
    modifier: Modifier = Modifier,
) {
    val isDaily = breakdown == AppUsageBreakdown.DAILY
    val week = remember(day, isDaily) {
        if (isDaily) UsageWeekFactory.weekContaining(day) else null
    }
    val now = System.currentTimeMillis()
    val selectedIndex = week?.days?.indexOfFirst { it.startMs == day.startMs }?.takeIf { it >= 0 }
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(36.dp))

        AppIcon(appName = series.app.appName, icon = series.app.icon)

        Spacer(Modifier.height(14.dp))

        Text(
            text = usageDayText(day),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = appHeadlineText(metric, series.app.measure),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 20.sp),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(20.dp))

        UsageTrendChart(
            values = series.slots.map { it.valueOf(metric) },
            slotLabels = slotLabels(day = day, breakdown = breakdown, slots = series.slots.size),
            formatAxis = metric.chartAxisFormatter(LocalContext.current),
            modifier = Modifier.padding(horizontal = 16.dp),
            selectedIndex = selectedIndex,
            onSlotSelected = if (isDaily) onDaySelected else null,
            // A day that has not happened holds nothing, so it is not a day to land on.
            isSlotSelectable = { index ->
                week?.days?.getOrNull(index)?.let { it.startMs <= now } == true
            },
        )

        Spacer(Modifier.height(30.dp))

        UsageDateSelector(
            // The label names the span the arrows move, which is the week on the daily
            // breakdown and the day itself on the hourly one.
            label = if (week != null) weekRangeText(week) else usageDayText(day),
            canMoveForward = canMoveForward,
            onPrevious = onPreviousSpan,
            onNext = onNextSpan,
        )
    }
}

/**
 * "Sun" … "Sat" for a week, or a clock hour every four hours for a day.
 *
 * A label under all twenty-four hours would be unreadable at this width, so only every
 * fourth slot is named and the rest are left blank.
 */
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

@Composable
private fun AppIcon(appName: String, icon: Drawable?) {
    val iconBitmap = remember(icon) {
        icon?.toBitmap(width = ICON_BITMAP_SIZE, height = ICON_BITMAP_SIZE)?.asImageBitmap()
    }

    if (iconBitmap != null) {
        Image(
            bitmap = iconBitmap,
            contentDescription = appName,
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(7.dp)),
        )
    } else {
        Icon(
            painter = painterResource(R.drawable.ic_junk_installed_apk),
            contentDescription = appName,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(42.dp),
        )
    }
}
