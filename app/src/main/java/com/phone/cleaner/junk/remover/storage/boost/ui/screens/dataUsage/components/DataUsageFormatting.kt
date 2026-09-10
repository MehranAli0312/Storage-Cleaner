package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

internal const val HEAVY_APP_COUNT = 3

@Composable
internal fun dataUsageShareText(bytes: Long, totalBytes: Long): String {
    val size = bytes.formatStorageSize()
    val share = sharePercentText(bytes = bytes, totalBytes = totalBytes) ?: return size
    return stringResource(R.string.data_usage_filter_label, size, share)
}

@Composable
internal fun sharePercentText(bytes: Long, totalBytes: Long): String? {
    if (totalBytes <= 0L) return null
    val locale = LocalConfiguration.current.locales[0]
    val percent = (bytes.toDouble() / totalBytes * 100).coerceIn(0.0, 100.0)
    return stringResource(
        R.string.data_usage_percent_of_total,
        String.format(locale, "%.1f", percent),
    )
}

@Composable
internal fun wholePercentText(bytes: Long, totalBytes: Long): String {
    if (totalBytes <= 0L) return "0"
    val locale = LocalConfiguration.current.locales[0]
    val percent = (bytes.toDouble() / totalBytes * 100).coerceIn(0.0, 100.0)
    return String.format(locale, "%.0f", percent)
}
