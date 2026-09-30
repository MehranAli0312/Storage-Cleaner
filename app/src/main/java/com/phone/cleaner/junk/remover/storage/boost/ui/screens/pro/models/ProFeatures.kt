package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.models

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessBenefit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

val proIncludedFeatures: List<AccessBenefit> = listOf(
    AccessBenefit(
        iconRes = R.drawable.ic_hero_glyph_junk,
        palette = Icon3DPalette.Sky,
        titleRes = R.string.pro_feature_unlimited_cleaning,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_hero_glyph_cross,
        palette = Icon3DPalette.Rose,
        titleRes = R.string.pro_feature_ads_free,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_compress_glyph,
        palette = Icon3DPalette.Violet,
        titleRes = R.string.pro_feature_compressor,
    ),
)
