package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.InternalAppDataScanner
import com.example.alldoccompose.domain.models.ResidualFile
import com.example.alldoccompose.domain.repo.InternalAppDataScannerRepository

class InternalAppDataScannerRepoImpl(
    private val internalAppDataScanner: InternalAppDataScanner
) : InternalAppDataScannerRepository {
    override fun scanInternalAppData(): List<ResidualFile> {
        return internalAppDataScanner.scanInternalAppData()
    }
}
