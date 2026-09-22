package com.phone.cleaner.junk.remover.storage.boost.util.states

import androidx.annotation.Keep
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity

@Keep
sealed interface AllDocumentsExtractionState {

    @Keep
    data object Loading : AllDocumentsExtractionState

    @Keep
    data object PermissionRequired : AllDocumentsExtractionState

    @Keep
    data class Error(val message: String) : AllDocumentsExtractionState

    @Keep
    data class Complete(
        val documents: List<AllDocumentEntity>,
        val isEmpty: Boolean = documents.isEmpty()
    ) : AllDocumentsExtractionState
}
