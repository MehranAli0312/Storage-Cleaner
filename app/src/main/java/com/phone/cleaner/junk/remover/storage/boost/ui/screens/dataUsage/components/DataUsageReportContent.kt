package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppDataUsage
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DataUsageReport
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPressHoldTip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.shape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition
import java.text.NumberFormat

@Composable
internal fun DataUsageReportContent(
    report: DataUsageReport,
    periodLabel: String,
    onAppClick: (String) -> Unit,
    onLimitClick: (String) -> Unit,
    onAppPeek: (AppDataUsage) -> Unit,
    modifier: Modifier = Modifier,
) {
    var breakdownExpanded by rememberSaveable { mutableStateOf(false) }
    val numberFormat = NumberFormat.getIntegerInstance()

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
    ) {
        item(key = "hero", contentType = "hero") {
            DataUsageHero(
                report = report,
                periodLabel = periodLabel,
                breakdownExpanded = breakdownExpanded,
                onToggleBreakdown = { breakdownExpanded = !breakdownExpanded },
            )
        }

        if (report.apps.isNotEmpty()) {
            item(key = "section_title", contentType = "section_title") {
                SectionTitle(
                    title = stringResource(R.string.am_apps_section),
                    trailing = pluralStringResource(
                        R.plurals.am_app_count,
                        report.apps.size,
                        numberFormat.format(report.apps.size),
                    ),
                    modifier = Modifier.padding(top = 8.dp, bottom = 10.dp),
                )
            }

            item(key = "press_hold_tip", contentType = "press_hold_tip") {
                AppPressHoldTip(modifier = Modifier.padding(bottom = 12.dp))
            }
        }

        itemsIndexed(
            items = report.apps,
            key = { _, item -> item.app.packageName },
            contentType = { _, _ -> "data_usage_app" },
        ) { index, usage ->
            DataUsageAppRow(
                usage = usage,
                totalBytes = report.totalBytes,
                isHeavy = usage.isHeavy(index),
                shape = listPosition(index, report.apps.size).shape(),
                onClick = { onAppClick(usage.app.packageName) },
                onLimitClick = { onLimitClick(usage.app.packageName) },
                onPeek = { onAppPeek(usage) },
            )
        }
    }
}

internal fun AppDataUsage.isHeavy(rank: Int): Boolean = rank < HEAVY_APP_COUNT && bytes > 0L
