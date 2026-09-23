package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.util.states.AllDocumentsExtractionState

internal fun AllDocumentsExtractionState.documentItems(): List<AllDocumentEntity> = when (this) {
    is AllDocumentsExtractionState.Complete -> documents
    is AllDocumentsExtractionState.Loading,
    is AllDocumentsExtractionState.PermissionRequired,
    is AllDocumentsExtractionState.Error,
    -> emptyList()
}
