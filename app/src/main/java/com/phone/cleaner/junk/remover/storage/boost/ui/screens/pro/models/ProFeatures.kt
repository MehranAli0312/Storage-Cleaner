package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.models

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessBenefit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

val proIncludedFeatures: List<AccessBenefit> = listOf(
    AccessBenefit(
        iconRes = R.drawable.ic_hero_glyph_browser,
        palette = Icon3DPalette.Sky,
        titleRes = R.string.pro_feature_browser_cleaner,
        bodyRes = R.string.pro_feature_browser_cleaner_desc,
        tagRes = R.string.pro_tag_new,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_hero_glyph_cross,
        palette = Icon3DPalette.Rose,
        titleRes = R.string.pro_feature_remove_ads,
        bodyRes = R.string.pro_feature_remove_ads_desc,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_compress_glyph,
        palette = Icon3DPalette.Violet,
        titleRes = R.string.pro_feature_video_compress,
        bodyRes = R.string.pro_feature_video_compress_desc,
    ),
)
