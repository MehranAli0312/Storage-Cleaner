package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.JunkFile

interface AppInternalStorageRepository {
    fun scanAppInternalStorage(): List<JunkFile>
}
