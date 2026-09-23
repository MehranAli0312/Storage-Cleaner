package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListHeroCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListRow
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListValue
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppPressHoldTip
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.displayName
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components.lastUsedText
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.sizeBytes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.shape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.listPosition
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

@Composable
internal fun ProcessManagerAppList(
    apps: List<AppInfo>,
    selectedPackages: Set<String>,
    onToggle: (String) -> Unit,
    onPeek: (AppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val appCountLabel = pluralStringResource(R.plurals.am_app_count, apps.size, numberFormat.format(apps.size))

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
    ) {
        item(key = "pm_hero", contentType = "pm_hero") {
            AppListHeroCard(
                iconRes = R.drawable.ic_tool_glyph_hibernate_apps,
                palette = Icon3DPalette.Indigo,
                label = stringResource(R.string.pm_running_apps),
                value = appCountLabel,
                caption = stringResource(R.string.select_apps_to_stop),
            )
        }

        item(key = "pm_section_title", contentType = "pm_section_title") {
            SectionTitle(
                title = stringResource(R.string.am_apps_section),
                trailing = appCountLabel,
                modifier = Modifier.padding(top = 8.dp, bottom = 10.dp),
            )
        }

        if (selectedPackages.isEmpty()) {
            item(key = "pm_press_hold_tip", contentType = "pm_press_hold_tip") {
                AppPressHoldTip(modifier = Modifier.padding(bottom = 12.dp))
            }
        }

        itemsIndexed(
            items = apps,
            key = { _, app -> app.packageName.ifBlank { app.path } },
            contentType = { _, _ -> "process_app" },
        ) { index, app ->
            val isSelected = app.packageName in selectedPackages
            AppListRow(
                packageName = app.packageName,
                title = app.displayName(),
                subtitle = app.lastUsedText(),
                shape = listPosition(index, apps.size).shape(),
                isSelected = isSelected,
                onClick = { onToggle(app.packageName) },
                onLongClick = { onPeek(app) },
            ) {
                AppListValue(text = app.sizeBytes.formatStorageSize())
                Spacer(modifier = Modifier.width(12.dp))
                AppCheckbox(
                    checked = isSelected,
                    onCheckedChange = { onToggle(app.packageName) },
                )
            }
        }
    }
}
