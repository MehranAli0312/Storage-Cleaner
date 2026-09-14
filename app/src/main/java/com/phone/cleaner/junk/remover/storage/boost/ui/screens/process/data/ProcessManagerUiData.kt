package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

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
