package com.phone.cleaner.junk.remover.storage.boost.ui.common.junk

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private const val AppIconPixelSize = 128
private val AppIconSize = 40.dp

@Composable
fun CleanableListItem(
    item: CleanableItem,
    isSelected: Boolean,
    onSelectionChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showSize: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val appIcon = remember(item.icon) {
            item.icon?.toBitmap(width = AppIconPixelSize, height = AppIconPixelSize)?.asImageBitmap()
        }

        if (appIcon != null) {
            Image(
                bitmap = appIcon,
                contentDescription = item.title,
                modifier = Modifier.size(AppIconSize),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            val subtitle = if (showSize) cleanableItemSubtitle(item) else ""
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        AppCheckbox(
            checked = isSelected,
            onCheckedChange = { onSelectionChange(!isSelected) },
        )
    }
}

@Composable
private fun cleanableItemSubtitle(item: CleanableItem): String {
    return when (item.isInstalledApk) {
        true -> stringResource(
            R.string.apk_file_status,
            stringResource(R.string.installed_apk),
            item.sizeBytes.formatStorageSize(),
        )

        false -> stringResource(
            R.string.apk_file_status,
            stringResource(R.string.never_used),
            item.sizeBytes.formatStorageSize(),
        )

        null -> item.sizeBytes.formatStorageSize()
    }
}
