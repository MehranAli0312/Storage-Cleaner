package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.ResidualScanner
import com.example.alldoccompose.domain.models.ResidualFile
import com.example.alldoccompose.domain.repo.ResidualScannerRepository

class ResidualScannerRepoImpl(private val residualScanner: ResidualScanner) :
    ResidualScannerRepository {
    override fun scanResidualFiles(): List<ResidualFile> {
        return residualScanner.scanResidualFiles()
    }


}