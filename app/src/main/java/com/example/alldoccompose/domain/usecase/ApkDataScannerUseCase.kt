package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.ApkDataScannerRepository

class ApkDataScannerUseCase(
    private val apkDataScannerRepository: ApkDataScannerRepository
) {
    fun scanApkFiles() = apkDataScannerRepository.scanApkFiles()
}
