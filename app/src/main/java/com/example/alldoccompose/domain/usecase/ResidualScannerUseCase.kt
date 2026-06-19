package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.ResidualScannerRepository

class ResidualScannerUseCase(private val residualScannerRepository: ResidualScannerRepository) {

    fun scanResidualFiles() = residualScannerRepository.scanResidualFiles()
}