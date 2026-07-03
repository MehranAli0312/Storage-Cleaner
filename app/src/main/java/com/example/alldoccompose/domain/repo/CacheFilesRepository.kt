package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.JunkFile

interface CacheFilesRepository {
    fun scanCacheFiles(): List<JunkFile>
}
