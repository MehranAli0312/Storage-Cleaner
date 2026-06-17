package com.example.alldoccompose.domain.repo

import kotlinx.coroutines.flow.Flow

interface VideoMediaRepository {

    fun getVideosFromStorage(): Flow<List<String>>
}
