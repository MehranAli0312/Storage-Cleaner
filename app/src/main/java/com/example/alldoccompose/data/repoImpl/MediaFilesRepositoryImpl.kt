package com.example.alldoccompose.data.repoImpl

import android.content.Context
import com.example.alldoccompose.data.local.ImageDataSource
import com.example.alldoccompose.data.local.VideoDataSource
import com.example.alldoccompose.domain.models.MediaFilesEntity
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import kotlinx.coroutines.flow.Flow

class MediaFilesRepositoryImpl(
    private val context: Context,
    private val imageDataSource: ImageDataSource,
    private val videoDataSource: VideoDataSource
) : MediaFilesRepository {

    override fun getVideosFromStorage(): Flow<MediaFilesEntity> {
        return videoDataSource.getAllVideos(context.contentResolver)
    }

    override fun getImagesFromStorage(): Flow<MediaFilesEntity> {
        return imageDataSource.getAllImages(context.contentResolver)
    }
}
