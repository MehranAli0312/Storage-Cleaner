package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AppInternalStorageRepository

class AppInternalStorageUseCase(
    private val appInternalStorageRepository: AppInternalStorageRepository
) {
    fun scanAppInternalStorage() = appInternalStorageRepository.scanAppInternalStorage()
}
