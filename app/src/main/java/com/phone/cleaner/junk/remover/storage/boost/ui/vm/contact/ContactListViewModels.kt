package com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact

import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactFeatureFilter
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.DeleteContactsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.usecase.GetContactFeatureUseCase

class DuplicateContactNamesViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
) : DuplicateContactsViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    featureFilter = ContactFeatureFilter.DUPLICATE_BY_NAME,
)

class DuplicateContactNumbersViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
) : DuplicateContactsViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    featureFilter = ContactFeatureFilter.DUPLICATE_BY_NUMBER,
)

class DuplicateContactEmailsViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
) : DuplicateContactsViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    featureFilter = ContactFeatureFilter.DUPLICATE_BY_EMAIL,
)

class IncompleteContactNamesViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    featureFilter = ContactFeatureFilter.INCOMPLETE_BY_NAME,
)

class IncompleteContactNumbersViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    featureFilter = ContactFeatureFilter.INCOMPLETE_BY_NUMBER,
)

class ContactsWithoutNameViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    featureFilter = ContactFeatureFilter.WITHOUT_NAME,
)

class AllContactsViewModel(
    getContactFeatureUseCase: GetContactFeatureUseCase,
    deleteContactsUseCase: DeleteContactsUseCase,
) : ContactSelectionViewModel(
    getContactFeatureUseCase = getContactFeatureUseCase,
    deleteContactsUseCase = deleteContactsUseCase,
    featureFilter = ContactFeatureFilter.ALL_CONTACTS,
)
