package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.CleanJunkResult

interface CleanJunkFilesRepository {
    fun deleteFiles(paths: List<String>): CleanJunkResult
}
