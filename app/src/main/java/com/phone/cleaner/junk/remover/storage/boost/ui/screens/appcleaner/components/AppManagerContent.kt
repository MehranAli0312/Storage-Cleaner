package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition
import java.text.NumberFormat

@Composable
internal fun AppManagerContent(
    visibleApps: List<AppInfo>,
    selectedPackages: SnapshotStateSet<String>,
    onToggle: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
    ) {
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

        if (visibleApps.isEmpty()) {
            item(key = "am_empty") {
                AppListEmptyHint(
                    message = stringResource(R.string.am_no_apps),
                )
            }
        } else {
            itemsIndexed(items = visibleApps, key = { _, app -> app.packageName }) { index, app ->
                AppManagerRow(
                    app = app,
                    position = listPosition(index, visibleApps.size),
                    isSelected = app.packageName in selectedPackages,
                    onToggle = { onToggle(app) },
                )
            }
        }
    }
}
