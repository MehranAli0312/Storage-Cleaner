package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneCheck
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@get:StringRes
val FixMyPhoneCheck.labelRes: Int
    get() = when (this) {
        FixMyPhoneCheck.STORAGE -> R.string.fix_check_storage
        FixMyPhoneCheck.BATTERY -> R.string.fix_check_battery
        FixMyPhoneCheck.DISPLAY -> R.string.fix_check_display
        FixMyPhoneCheck.CPU_LOAD -> R.string.fix_check_cpu
        FixMyPhoneCheck.NETWORK -> R.string.fix_check_network
        FixMyPhoneCheck.RUNNING_APPS -> R.string.fix_check_running_apps
        FixMyPhoneCheck.INSTALLED_APPS -> R.string.fix_check_installed_apps
        FixMyPhoneCheck.DAY_USAGE -> R.string.fix_check_day_usage
        FixMyPhoneCheck.MOBILE_DATA -> R.string.fix_check_mobile_data
    }

@get:DrawableRes
val FixMyPhoneCheck.glyphRes: Int
    get() = when (this) {
        FixMyPhoneCheck.STORAGE -> R.drawable.ic_tool_glyph_file_cleaner
        FixMyPhoneCheck.BATTERY -> R.drawable.ic_tool_glyph_battery_manager
        FixMyPhoneCheck.DISPLAY -> R.drawable.ic_fix_glyph_display
        FixMyPhoneCheck.CPU_LOAD -> R.drawable.ic_fix_glyph_cpu
        FixMyPhoneCheck.NETWORK -> R.drawable.ic_fix_glyph_wifi
        FixMyPhoneCheck.RUNNING_APPS -> R.drawable.ic_tool_glyph_app_manager
        FixMyPhoneCheck.INSTALLED_APPS -> R.drawable.ic_tool_glyph_hibernate_apps
        FixMyPhoneCheck.DAY_USAGE -> R.drawable.ic_tool_glyph_screen_time
        FixMyPhoneCheck.MOBILE_DATA -> R.drawable.ic_tool_glyph_data_usage
    }

val FixMyPhoneCheck.palette: Icon3DPalette
    get() = when (this) {
        FixMyPhoneCheck.STORAGE -> Icon3DPalette.Sky
        FixMyPhoneCheck.BATTERY -> Icon3DPalette.Teal
        FixMyPhoneCheck.DISPLAY -> Icon3DPalette.Amber
        FixMyPhoneCheck.CPU_LOAD -> Icon3DPalette.Indigo
        FixMyPhoneCheck.NETWORK -> Icon3DPalette.Ocean
        FixMyPhoneCheck.RUNNING_APPS -> Icon3DPalette.Coral
        FixMyPhoneCheck.INSTALLED_APPS -> Icon3DPalette.Violet
        FixMyPhoneCheck.DAY_USAGE -> Icon3DPalette.Ocean
        FixMyPhoneCheck.MOBILE_DATA -> Icon3DPalette.Teal
    }
