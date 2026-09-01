package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.formatPreciseStorageSize

/** How many apps count as the ones worth acting on, and so carry the "Heavy" badge. */
internal const val HEAVY_APP_COUNT = 3

/**
 * "412 MB · 18.4% of total".
 *
 * The share is against the device total the platform reports, which is larger than the sum
 * of the apps: traffic the system itself accounts for has no installed app to attribute it
 * to. A period with no total drops the share rather than dividing by zero.
 */
@Composable
internal fun dataUsageShareText(bytes: Long, totalBytes: Long): String {
    val size = bytes.formatPreciseStorageSize()
    val share = sharePercentText(bytes = bytes, totalBytes = totalBytes) ?: return size
    return stringResource(R.string.data_usage_filter_label, size, share)
}

/** "18.4% of total", or null when there is no total to take a share of. */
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

/** The whole-number share the hero line quotes, as text. */
@Composable
internal fun wholePercentText(bytes: Long, totalBytes: Long): String {
    if (totalBytes <= 0L) return "0"
    val locale = LocalConfiguration.current.locales[0]
    val percent = (bytes.toDouble() / totalBytes * 100).coerceIn(0.0, 100.0)
    return String.format(locale, "%.0f", percent)
}
