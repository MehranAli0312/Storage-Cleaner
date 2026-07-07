package com.example.alldoccompose.util.states

import androidx.annotation.Keep
import com.example.alldoccompose.domain.models.AllDocumentEntity

@Keep
sealed interface AllDocumentsExtractionState {

    @Keep
    object Loading : AllDocumentsExtractionState

    @Keep
    data class Success(val documents: List<AllDocumentEntity>) : AllDocumentsExtractionState

    @Keep
    data class Error(val message: String) : AllDocumentsExtractionState

    @Keep
    data class Complete(
        val documents: List<AllDocumentEntity>,
        val isEmpty: Boolean = documents.isEmpty()
    ) : AllDocumentsExtractionState
}