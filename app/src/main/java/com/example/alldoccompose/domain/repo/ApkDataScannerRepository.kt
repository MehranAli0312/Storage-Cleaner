package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.PhoneApps

interface ApkDataScannerRepository {
    fun scanApkFiles(): List<PhoneApps>
}
