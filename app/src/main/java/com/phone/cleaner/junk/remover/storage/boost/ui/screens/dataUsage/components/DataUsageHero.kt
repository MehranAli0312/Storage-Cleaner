package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListHeroCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.chart.UsageTrendChart
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun DataUsageHero(
    report: DataUsageReport,
    periodLabel: String,
    breakdownExpanded: Boolean,
    onToggleBreakdown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appBytes = remember(report.apps) { report.apps.sumOf { it.bytes } }

    AppListHeroCard(
        iconRes = R.drawable.ic_tool_glyph_data_usage,
        palette = Icon3DPalette.Violet,
        label = periodLabel,
        value = report.totalBytes.formatStorageSize(),
        caption = stringResource(
            R.string.data_usage_hero_insight,
            report.apps.size,
            wholePercentText(bytes = appBytes, totalBytes = report.totalBytes),
        ),
        modifier = modifier,
    ) {
        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = AppTheme.extendedColors.stroke)
        DataUsageBreakdownHeader(
            expanded = breakdownExpanded,
            onToggle = onToggleBreakdown,
        )
        AnimatedVisibility(visible = breakdownExpanded) {
            UsageTrendChart(
                values = report.dailyBytes,
                slotLabels = dayOfMonthLabels(report.dailyBytes.size),
                formatAxis = { bytes -> bytes.formatStorageSize() },
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
            )
        }
    }
}

private fun dayOfMonthLabels(days: Int): List<String> {
    if (days <= 0) return emptyList()

    val middle = (days + 1) / 2
    return List(days) { index ->
        when (val day = index + 1) {
            1, middle, days -> day.toString()
            else -> ""
        }
    }
}
