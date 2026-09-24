package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.DeleteContactsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactFeatureUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession

class DuplicateContactNamesViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
    cleanerSession: CleanerSession,
) : DuplicateContactsViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    cleanerSession = cleanerSession,
    featureFilter = ContactFeatureFilter.DUPLICATE_BY_NAME,
)

class DuplicateContactNumbersViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
    cleanerSession: CleanerSession,
) : DuplicateContactsViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    cleanerSession = cleanerSession,
    featureFilter = ContactFeatureFilter.DUPLICATE_BY_NUMBER,
)

class DuplicateContactEmailsViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
    cleanerSession: CleanerSession,
) : DuplicateContactsViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    cleanerSession = cleanerSession,
    featureFilter = ContactFeatureFilter.DUPLICATE_BY_EMAIL,
)

class IncompleteContactNamesViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
    cleanerSession: CleanerSession,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    cleanerSession = cleanerSession,
    featureFilter = ContactFeatureFilter.INCOMPLETE_BY_NAME,
)

class IncompleteContactNumbersViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
    cleanerSession: CleanerSession,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    cleanerSession = cleanerSession,
    featureFilter = ContactFeatureFilter.INCOMPLETE_BY_NUMBER,
)

class ContactsWithoutNameViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
    cleanerSession: CleanerSession,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    cleanerSession = cleanerSession,
    featureFilter = ContactFeatureFilter.WITHOUT_NAME,
)

class AllContactsViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
    cleanerSession: CleanerSession,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    cleanerSession = cleanerSession,
    featureFilter = ContactFeatureFilter.ALL_CONTACTS,
)
