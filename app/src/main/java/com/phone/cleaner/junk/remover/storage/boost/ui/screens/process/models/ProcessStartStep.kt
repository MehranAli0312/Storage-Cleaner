package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

enum class ProcessStartStep(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val bodyRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
) {
    OPEN_SETTINGS(
        R.string.pm_start_step_open_title,
        R.string.pm_start_step_open_body,
        R.drawable.ic_app_action_info,
        Icon3DPalette.Sky,
    ),
    FORCE_STOP(
        R.string.pm_start_step_stop_title,
        R.string.pm_start_step_stop_body,
        R.drawable.ic_onboard_bolt,
        Icon3DPalette.Rose,
    ),
    SHOW_RESULT(
        R.string.pm_start_step_result_title,
        R.string.pm_start_step_result_body,
        R.drawable.ic_hero_glyph_check,
        Icon3DPalette.Mint,
    ),
}
