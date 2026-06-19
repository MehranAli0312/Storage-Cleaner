package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.ResidualFile

interface InternalAppDataScannerRepository {
    fun scanInternalAppData(): List<ResidualFile>
}
