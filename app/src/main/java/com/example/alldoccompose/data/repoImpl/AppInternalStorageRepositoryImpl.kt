package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.AppInternalStorageScanner
import com.example.alldoccompose.domain.models.JunkFile
import com.example.alldoccompose.domain.repo.AppInternalStorageRepository

class AppInternalStorageRepositoryImpl(
    private val appInternalStorageScanner: AppInternalStorageScanner
) : AppInternalStorageRepository {
    override fun scanAppInternalStorage(): List<JunkFile> {
        return appInternalStorageScanner.scanAppInternalStorage()
    }
}
