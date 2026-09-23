package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListRow
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListValue
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.sizeBytes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.shape
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaListPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun AppManagerRow(
    app: AppInfo,
    isUnused: Boolean,
    position: WaListPosition,
    isSelected: Boolean,
    onToggle: () -> Unit,
    onPeek: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppListRow(
        packageName = app.packageName,
        title = app.displayName(),
        subtitle = app.lastUsedText(),
        subtitleColor = if (isUnused) {
            AppTheme.extendedColors.accentOrange
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        shape = position.shape(),
        isSelected = isSelected,
        onClick = onToggle,
        onLongClick = onPeek,
        modifier = modifier,
    ) {
        AppListValue(text = app.sizeBytes.formatStorageSize())
        Spacer(modifier = Modifier.width(12.dp))
        AppCheckbox(checked = isSelected, onCheckedChange = onToggle)
    }
}

internal fun AppInfo.displayName(): String = appName.ifBlank { packageName }

@Composable
internal fun AppInfo.lastUsedText(): String = lastUsedLabel.ifBlank { stringResource(R.string.app_not_in_use) }
