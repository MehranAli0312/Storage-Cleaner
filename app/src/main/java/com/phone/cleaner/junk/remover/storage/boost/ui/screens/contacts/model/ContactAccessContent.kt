package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model

import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessBenefit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessHeroBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.models.AccessHeroChip
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

val contactAccessHeroBadge = AccessHeroBadge(
    iconRes = R.drawable.ic_contact_access_search,
    palette = Icon3DPalette.Violet,
)

val contactAccessStartChip = AccessHeroChip(
    iconRes = R.drawable.ic_contact_duplicate_names,
    palette = Icon3DPalette.Rose,
    labelRes = R.string.contact_section_duplicates,
)

val contactAccessEndChip = AccessHeroChip(
    iconRes = R.drawable.ic_contact_backup_contacts,
    palette = Icon3DPalette.Teal,
    labelRes = R.string.contact_access_chip_backup,
)

val contactAccessBenefits: List<AccessBenefit> = listOf(
    AccessBenefit(
        iconRes = R.drawable.ic_contact_duplicate_names,
        palette = Icon3DPalette.Sky,
        titleRes = R.string.contact_access_benefit_duplicates_title,
        bodyRes = R.string.contact_access_benefit_duplicates_body,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_contact_incomplete_names,
        palette = Icon3DPalette.Violet,
        titleRes = R.string.contact_access_benefit_gaps_title,
        bodyRes = R.string.contact_access_benefit_gaps_body,
    ),
    AccessBenefit(
        iconRes = R.drawable.ic_contact_backup_contacts,
        palette = Icon3DPalette.Teal,
        titleRes = R.string.contact_access_benefit_backup_title,
        bodyRes = R.string.contact_access_benefit_backup_body,
    ),
)
