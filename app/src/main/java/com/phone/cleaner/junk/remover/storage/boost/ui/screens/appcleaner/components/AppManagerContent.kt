package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.InsightGradientCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPressHoldTip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.AppManagerSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.AppManagerTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.SortChip
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

@Composable
internal fun AppManagerContent(
    listState: LazyListState,
    tab: AppManagerTab,
    summary: AppManagerSummary,
    visibleApps: List<AppInfo>,
    unusedPackages: Set<String>,
    totalDeviceBytes: Long,
    selectedPackages: SnapshotStateSet<String>,
    onTabSelected: (AppManagerTab) -> Unit,
    onToggle: (AppInfo) -> Unit,
    onPeek: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
    ) {
        if (tab == AppManagerTab.UNUSED) {
            item(key = "am_unused_summary") {
                AppUnusedSummaryCard(
                    unusedCount = summary.unusedCount,
                    unusedBytes = summary.unusedBytes,
                )
            }
        } else {
            item(key = "am_hero") {
                AppManagerHero(summary = summary, totalDeviceBytes = totalDeviceBytes)
            }
            if (summary.unusedCount > 0) {
                item(key = "am_unused_insight") {
                    InsightGradientCard(
                        iconRes = R.drawable.ic_app_glyph_unused,
                        title = stringResource(R.string.am_unused_apps),
                        subtitle = pluralStringResource(
                            R.plurals.am_unused_subtitle,
                            summary.unusedCount,
                            numberFormat.format(summary.unusedCount),
                        ),
                        amount = summary.unusedBytes.formatStorageSize(),
                        amountCaption = stringResource(R.string.fm_can_be_freed),
                        actionLabel = stringResource(R.string.fm_review),
                        onClick = { onTabSelected(AppManagerTab.UNUSED) },
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }

        item(key = "am_section_title") {
            SectionTitle(
                title = stringResource(R.string.am_apps_section),
                trailing = pluralStringResource(
                    R.plurals.am_app_count,
                    visibleApps.size,
                    numberFormat.format(visibleApps.size),
                ),
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        item(key = "am_tabs") {
            AppManagerTabs(
                selected = tab,
                unusedCount = summary.unusedCount,
                onSelected = onTabSelected,
                modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
            )
        }

        if (visibleApps.isNotEmpty() && selectedPackages.isEmpty()) {
            item(key = "am_press_hold_tip") {
                AppPressHoldTip(modifier = Modifier.padding(bottom = 12.dp))
            }
        }

        if (visibleApps.isEmpty()) {
            item(key = "am_empty") {
                AppListEmptyHint(
                    message = stringResource(
                        if (tab == AppManagerTab.UNUSED) R.string.am_no_unused_apps else R.string.am_no_apps,
                    ),
                )
            }
        } else {
            itemsIndexed(items = visibleApps, key = { _, app -> app.packageName }) { index, app ->
                AppManagerRow(
                    app = app,
                    isUnused = app.packageName in unusedPackages,
                    position = listPosition(index, visibleApps.size),
                    isSelected = app.packageName in selectedPackages,
                    onToggle = { onToggle(app) },
                    onPeek = { onPeek(app) },
                )
            }
        }
    }
}

@Composable
private fun AppManagerTabs(
    selected: AppManagerTab,
    unusedCount: Int,
    onSelected: (AppManagerTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(AppManagerTab.entries, key = { it.name }) { tab ->
            SortChip(
                label = if (tab == AppManagerTab.UNUSED && unusedCount > 0) {
                    stringResource(
                        R.string.am_tab_unused_count,
                        NumberFormat.getIntegerInstance().format(unusedCount),
                    )
                } else {
                    stringResource(tab.labelRes)
                },
                isSelected = tab == selected,
                onClick = { onSelected(tab) },
            )
        }
    }
}
