package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal enum class ProcessManagerPropertyAction(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    @param:StringRes @get:StringRes val titleRes: Int,
) {
    Open(R.drawable.ic_open_bg, R.string.open),
    GooglePlay(R.drawable.ic_play_bg, R.string.google_play),

    Settings(R.drawable.ic_setting_bg, R.string.property_settings),
    ShareApk(R.drawable.ic_share_app, R.string.share_apk),
    Uninstall(R.drawable.ic_uninstall_bg, R.string.uninstall_button),
}

internal data class ProcessManagerPropertyInfoRow(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    @param:StringRes @get:StringRes val titleRes: Int,
    val value: String,
)

internal fun AppInfo.formattedVersionName(unavailable: String): String {
    return versionName.ifBlank { unavailable }
}

internal fun AppInfo.formattedSizeParts(): Pair<String, String> {
    val bytes = sizeKb.toLong().coerceAtLeast(0L) * 1024L
    return bytes.formatStorageSize() to formatRawBytes(bytes)
}

internal fun AppInfo.formattedChangedLabel(unavailable: String): String {
    if (lastUpdateTimeMs <= 0L) return unavailable
    return SimpleDateFormat("MM/dd/yyyy, HH:mm:ss z", Locale.US)
        .format(Date(lastUpdateTimeMs))
}

private fun formatRawBytes(bytes: Long): String {
    return NumberFormat.getIntegerInstance(Locale.US)
        .format(bytes)
        .replace(',', ' ')
}
