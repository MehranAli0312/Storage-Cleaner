package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.ApkDataScanner
import com.example.alldoccompose.domain.models.PhoneApps
import com.example.alldoccompose.domain.repo.ApkDataScannerRepository

class ApkDataScannerRepoImpl(
    private val apkDataScanner: ApkDataScanner
) : ApkDataScannerRepository {
    override fun scanApkFiles(): List<PhoneApps> {
        return apkDataScanner.scanApkFiles()
    }
}
