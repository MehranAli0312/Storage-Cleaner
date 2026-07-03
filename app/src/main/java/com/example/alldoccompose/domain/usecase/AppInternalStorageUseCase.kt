package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.AppInternalStorageRepository

class AppInternalStorageUseCase(
    private val appInternalStorageRepository: AppInternalStorageRepository
) {
    fun scanAppInternalStorage() = appInternalStorageRepository.scanAppInternalStorage()
}
