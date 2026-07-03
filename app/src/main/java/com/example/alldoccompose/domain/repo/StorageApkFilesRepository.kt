package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.AppInfo

interface StorageApkFilesRepository {
    fun scanStorageApkFiles(): List<AppInfo>
}
