package com.example.alldoccompose.domain.usecase

import android.content.Context
import com.example.alldoccompose.domain.repo.AllDocumentRepository

class AllDocumentsUseCase(private val repository: AllDocumentRepository) {
    suspend operator fun invoke(context: Context) = repository.getAllDocuments(context)
}