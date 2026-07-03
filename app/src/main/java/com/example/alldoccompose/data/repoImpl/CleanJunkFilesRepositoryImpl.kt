package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.CleanJunkFilesDeleter
import com.example.alldoccompose.domain.models.CleanJunkResult
import com.example.alldoccompose.domain.repo.CleanJunkFilesRepository

class CleanJunkFilesRepositoryImpl(
    private val cleanJunkFilesDeleter: CleanJunkFilesDeleter,
) : CleanJunkFilesRepository {
    override fun deleteFiles(paths: List<String>): CleanJunkResult =
        cleanJunkFilesDeleter.deleteFiles(paths)
}
