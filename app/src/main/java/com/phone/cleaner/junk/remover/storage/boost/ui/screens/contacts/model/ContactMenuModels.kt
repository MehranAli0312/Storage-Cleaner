package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactMenuEntryId
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute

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
)

data class ContactMenuSection(
    @param:StringRes @get:StringRes val titleRes: Int,
    val items: List<ContactMenuItem>,
)

data class ContactMenuItemDefinition(
    val id: ContactMenuEntryId,
    @param:StringRes @get:StringRes val titleRes: Int,
    val route: String,
    val countLabel: ContactCountLabel = ContactCountLabel.Contacts,
    @param:DrawableRes @get:DrawableRes val iconRes: Int = R.drawable.ic_contact,
)

data class ContactMenuSectionDefinition(
    @param:StringRes @get:StringRes val titleRes: Int,
    val items: List<ContactMenuItemDefinition>,
)

/** Static menu structure — counts come from [ContactHubCounts] via ViewModel. */
val contactMenuSectionDefinitions: List<ContactMenuSectionDefinition> = listOf(
    ContactMenuSectionDefinition(
        titleRes = R.string.contact_section_duplicates,
        items = listOf(
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.DUPLICATE_NAMES,
                titleRes = R.string.contact_duplicate_names,
                route = NavRoute.ContactDuplicateNamesScreenRoute.route,
                countLabel = ContactCountLabel.Groups,
                iconRes = R.drawable.ic_contact_duplicate_names,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.DUPLICATE_NUMBERS,
                titleRes = R.string.contact_duplicate_numbers,
                route = NavRoute.ContactDuplicateNumbersScreenRoute.route,
                countLabel = ContactCountLabel.Groups,
                iconRes = R.drawable.ic_contact_duplicate_numbers,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.DUPLICATE_EMAILS,
                titleRes = R.string.contact_duplicate_emails,
                route = NavRoute.ContactDuplicateEmailsScreenRoute.route,
                countLabel = ContactCountLabel.Groups,
                iconRes = R.drawable.ic_contact_duplicate_emails,
            ),
        ),
    ),
    ContactMenuSectionDefinition(
        titleRes = R.string.contact_section_incomplete,
        items = listOf(
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.INCOMPLETE_NAMES,
                titleRes = R.string.contact_incomplete_names,
                route = NavRoute.ContactIncompleteNamesScreenRoute.route,
                iconRes = R.drawable.ic_contact_incomplete_names,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.INCOMPLETE_NUMBERS,
                titleRes = R.string.contact_incomplete_numbers,
                route = NavRoute.ContactIncompleteNumbersScreenRoute.route,
                iconRes = R.drawable.ic_contact_incomplete_numbers,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.WITHOUT_NAME,
                titleRes = R.string.contact_without_name,
                route = NavRoute.ContactWithoutNameScreenRoute.route,
                iconRes = R.drawable.ic_contact_without_name,
            ),
        ),
    ),
    ContactMenuSectionDefinition(
        titleRes = R.string.contact_section_general,
        items = listOf(
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.ALL_CONTACTS,
                titleRes = R.string.contact_all_contacts,
                route = NavRoute.ContactAllContactsScreenRoute.route,
                iconRes = R.drawable.ic_contact_all_contacts,
            ),
            ContactMenuItemDefinition(
                id = ContactMenuEntryId.BACKUP_CONTACTS,
                titleRes = R.string.contact_backup_contacts,
                countLabel = ContactCountLabel.Backup,
                route = NavRoute.ContactBackupContactsScreenRoute.route,
                iconRes = R.drawable.ic_contact_backup_contacts,
            ),
        ),
    ),
)

fun buildContactMenuSections(counts: ContactHubCounts): List<ContactMenuSection> {
    return contactMenuSectionDefinitions.map { sectionDef ->
        ContactMenuSection(
            titleRes = sectionDef.titleRes,
            items = sectionDef.items.map { itemDef ->
                ContactMenuItem(
                    titleRes = itemDef.titleRes,
                    count = counts.countFor(itemDef.id),
                    route = itemDef.route,
                    countLabel = itemDef.countLabel,
                    iconRes = itemDef.iconRes,
                )
            },
        )
    }
}
