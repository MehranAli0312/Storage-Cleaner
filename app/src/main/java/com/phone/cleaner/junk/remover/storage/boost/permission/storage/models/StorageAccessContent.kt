package com.phone.cleaner.junk.remover.storage.boost.permission.storage.models

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessBenefit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessHeroBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessHeroChip
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

val storageAccessHeroBadge = AccessHeroBadge(
    iconRes = R.drawable.ic_hero_glyph_check,
    palette = Icon3DPalette.Mint,
)

val storageAccessStartChip = AccessHeroChip(
    iconRes = R.drawable.ic_wa_glyph_image,
    palette = Icon3DPalette.Sky,
    labelRes = R.string.storage_access_chip_photos,
)

val storageAccessEndChip = AccessHeroChip(
    iconRes = R.drawable.ic_wa_glyph_video,
    palette = Icon3DPalette.Rose,
    labelRes = R.string.storage_access_chip_videos,
)

val storageAccessBenefits: List<AccessBenefit> = listOf(
    AccessBenefit(
        iconRes = R.drawable.ic_wa_glyph_image,
        palette = Icon3DPalette.Sky,
        titleRes = R.string.storage_access_benefit_media_title,
        bodyRes = R.string.storage_access_benefit_media_body,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_wa_glyph_document,
        palette = Icon3DPalette.Violet,
        titleRes = R.string.storage_access_benefit_files_title,
        bodyRes = R.string.storage_access_benefit_files_body,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_hero_glyph_storage,
        palette = Icon3DPalette.Teal,
        titleRes = R.string.storage_access_benefit_junk_title,
        bodyRes = R.string.storage_access_benefit_junk_body,
    ),
)
