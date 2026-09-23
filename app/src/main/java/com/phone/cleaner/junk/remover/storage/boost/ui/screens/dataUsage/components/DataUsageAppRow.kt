package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppDataUsage
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListRow
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applist.AppListValue
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val LimitShape = RoundedCornerShape(10.dp)
private const val HEAVY_BADGE_ALPHA = 0.12f

@Composable
internal fun DataUsageAppRow(
    usage: AppDataUsage,
    totalBytes: Long,
    isHeavy: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    onLimitClick: () -> Unit,
    onPeek: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    AppListRow(
        packageName = usage.app.packageName,
        title = usage.app.appName.ifBlank { usage.app.packageName },
        subtitle = sharePercentText(bytes = usage.bytes, totalBytes = totalBytes)
            ?: usage.bytes.formatStorageSize(),
        shape = shape,
        share = if (totalBytes > 0L) usage.bytes.toFloat() / totalBytes else 0f,
        shareColor = if (isHeavy) colorScheme.error else colorScheme.primary,
        onClick = onClick,
        onLongClick = onPeek,
        modifier = modifier,
        badge = if (isHeavy) {
            {
                AppListBadge(
                    text = stringResource(R.string.data_usage_heavy),
                    background = colorScheme.error.copy(alpha = HEAVY_BADGE_ALPHA),
                    content = colorScheme.error,
                )
            }
        } else {
            null
        },
    ) {
        Column(horizontalAlignment = Alignment.End) {
            AppListValue(text = usage.bytes.formatStorageSize())
            Text(
                text = stringResource(R.string.data_usage_app_details),
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clip(LimitShape)
                    .background(AppTheme.extendedColors.softAccent)
                    .bounceClick(onClick = onLimitClick)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.extendedColors.onSoftAccent,
                ),
                maxLines = 1,
            )
        }
    }
}
