package com.phone.cleaner.junk.remover.storage.boost.domain.contact.util

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactHubCounts
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord

object ContactHubStatsCalculator {

    fun calculate(contacts: List<ContactRecord>): ContactHubCounts {
        val duplicateByName =
            ContactDuplicateGrouper.group(contacts, ContactFeatureFilter.DUPLICATE_BY_NAME)
        val duplicateByNumber =
            ContactDuplicateGrouper.group(contacts, ContactFeatureFilter.DUPLICATE_BY_NUMBER)
        val duplicateByEmail =
            ContactDuplicateGrouper.group(contacts, ContactFeatureFilter.DUPLICATE_BY_EMAIL)

        return ContactHubCounts(
            duplicateByNameGroupCount = duplicateByName.size,
            duplicateByNumberGroupCount = duplicateByNumber.size,
            duplicateByEmailGroupCount = duplicateByEmail.size,
            incompleteNameContactCount = contacts.count { ContactIncompleteRules.hasIncompleteName(it) },
            incompleteNumberContactCount = contacts.count { ContactIncompleteRules.hasIncompleteNumber(it) },
            withoutNameContactCount = contacts.count { ContactIncompleteRules.hasMissingName(it) },
            allContactsCount = contacts.size,
            backupContactsCount = 0,
        )
    }
}
