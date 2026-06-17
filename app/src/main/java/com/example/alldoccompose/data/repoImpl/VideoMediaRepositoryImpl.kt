package com.example.alldoccompose.data.repoImpl

import android.content.Context
import com.example.alldoccompose.domain.repo.VideoMediaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class VideoMediaRepositoryImpl(
    private val context: Context
) : VideoMediaRepository {

    override fun getVideosFromStorage(): Flow<List<String>> {
        return emptyFlow()
    }
}
