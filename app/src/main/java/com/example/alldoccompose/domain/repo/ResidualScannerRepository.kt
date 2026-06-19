package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.ResidualFile

interface ResidualScannerRepository {

    fun scanResidualFiles(): List<ResidualFile>
}