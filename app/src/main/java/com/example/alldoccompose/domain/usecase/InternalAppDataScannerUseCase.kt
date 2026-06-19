package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.InternalAppDataScannerRepository

class InternalAppDataScannerUseCase(
    private val internalAppDataScannerRepository: InternalAppDataScannerRepository
) {
    fun scanInternalAppData() = internalAppDataScannerRepository.scanInternalAppData()
}
