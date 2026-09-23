package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactMenuEntryId
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

enum class ContactCountLabel(@param:StringRes @get:StringRes val formatRes: Int) {
    Contacts(R.string.contact_count_label),
    Groups(R.string.contact_group_count_label),
    Backup(R.string.contact_backup_count_label),
}

data class ContactMenuItem(
    @param:StringRes @get:StringRes val titleRes: Int,
    val count: Int,
    val route: String,
    val countLabel: ContactCountLabel = ContactCountLabel.Contacts,
    @param:DrawableRes @get:DrawableRes val iconRes: Int = R.drawable.ic_contact,
    val palette: Icon3DPalette = Icon3DPalette.Ocean,
)

data class ContactMenuSection(
    @param:StringRes @get:StringRes val titleRes: Int,
    val style: ContactSectionStyle,
    val items: List<ContactMenuItem>,
)

data class ContactMenuItemDefinition(
    val id: ContactMenuEntryId,
    @param:StringRes @get:StringRes val titleRes: Int,
    val route: String,
    val countLabel: ContactCountLabel = ContactCountLabel.Contacts,
    @param:DrawableRes @get:DrawableRes val iconRes: Int = R.drawable.ic_contact,
    val palette: Icon3DPalette = Icon3DPalette.Ocean,
)

data class ContactMenuSectionDefinition(
    @param:StringRes @get:StringRes val titleRes: Int,
    val style: ContactSectionStyle,
    val items: List<ContactMenuItemDefinition>,
)

val contactMenuSectionDefinitions: List<ContactMenuSectionDefinition> = listOf(
    ContactMenuSectionDefinition(
        titleRes = R.string.contact_section_duplicates,
        style = ContactSectionStyle.CompactGrid,
        items = listOf(
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.DUPLICATE_NAMES,
                titleRes = R.string.contact_duplicate_names,
                route = NavRoute.ContactDuplicateNamesScreenRoute.route,
                countLabel = ContactCountLabel.Groups,
                iconRes = R.drawable.ic_contact_duplicate_names,
                palette = Icon3DPalette.Sky,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.DUPLICATE_NUMBERS,
                titleRes = R.string.contact_duplicate_numbers,
                route = NavRoute.ContactDuplicateNumbersScreenRoute.route,
                countLabel = ContactCountLabel.Groups,
                iconRes = R.drawable.ic_contact_duplicate_numbers,
                palette = Icon3DPalette.Violet,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.DUPLICATE_EMAILS,
                titleRes = R.string.contact_duplicate_emails,
                route = NavRoute.ContactDuplicateEmailsScreenRoute.route,
                countLabel = ContactCountLabel.Groups,
                iconRes = R.drawable.ic_contact_duplicate_emails,
                palette = Icon3DPalette.Rose,
            ),
        ),
    ),
    ContactMenuSectionDefinition(
        titleRes = R.string.contact_section_incomplete,
        style = ContactSectionStyle.GroupedList,
        items = listOf(
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.INCOMPLETE_NAMES,
                titleRes = R.string.contact_incomplete_names,
                route = NavRoute.ContactIncompleteNamesScreenRoute.route,
                iconRes = R.drawable.ic_contact_incomplete_names,
                palette = Icon3DPalette.Amber,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.INCOMPLETE_NUMBERS,
                titleRes = R.string.contact_incomplete_numbers,
                route = NavRoute.ContactIncompleteNumbersScreenRoute.route,
                iconRes = R.drawable.ic_contact_incomplete_numbers,
                palette = Icon3DPalette.Teal,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.WITHOUT_NAME,
                titleRes = R.string.contact_without_name,
                route = NavRoute.ContactWithoutNameScreenRoute.route,
                iconRes = R.drawable.ic_contact_without_name,
                palette = Icon3DPalette.Indigo,
            ),
        ),
    ),
    ContactMenuSectionDefinition(
        titleRes = R.string.contact_section_general,
        style = ContactSectionStyle.FeaturedGrid,
        items = listOf(
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.ALL_CONTACTS,
                titleRes = R.string.contact_all_contacts,
                route = NavRoute.ContactAllContactsScreenRoute.route,
                iconRes = R.drawable.ic_contact_all_contacts,
                palette = Icon3DPalette.Ocean,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.BACKUP_CONTACTS,
                titleRes = R.string.contact_backup_contacts,
                countLabel = ContactCountLabel.Backup,
                route = NavRoute.ContactBackupContactsScreenRoute.route,
                iconRes = R.drawable.ic_contact_backup_contacts,
                palette = Icon3DPalette.Mint,
            ),
        ),
    ),
)

fun buildContactMenuSections(counts: ContactHubCounts): List<ContactMenuSection> {
    return contactMenuSectionDefinitions.map { sectionDef ->
        ContactMenuSection(
            titleRes = sectionDef.titleRes,
            style = sectionDef.style,
            items = sectionDef.items.map { itemDef ->
                ContactMenuItem(
                    titleRes = itemDef.titleRes,
                    count = counts.countFor(itemDef.id),
                    route = itemDef.route,
                    countLabel = itemDef.countLabel,
                    iconRes = itemDef.iconRes,
                    palette = itemDef.palette,
                )
            },
        )
    }
}
