package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListRow
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.shape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaListPosition

@Composable
internal fun AppManagerRow(
    app: AppInfo,
    position: WaListPosition,
    isSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppListRow(
        packageName = app.packageName,
        title = app.displayName(),
        subtitle = app.packageName,
        shape = position.shape(),
        isSelected = isSelected,
        onClick = onToggle,
        modifier = modifier,
    ) {
        AppCheckbox(checked = isSelected, onCheckedChange = onToggle)
    }
}

internal fun AppInfo.displayName(): String = appName.ifBlank { packageName }

@Composable
internal fun AppInfo.lastUsedText(): String = lastUsedLabel.ifBlank { stringResource(R.string.app_not_in_use) }
