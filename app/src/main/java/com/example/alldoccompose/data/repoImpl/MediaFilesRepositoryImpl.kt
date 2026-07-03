package com.example.alldoccompose.data.repoImpl

import android.content.Context
import com.example.alldoccompose.data.local.ImageDataSource
import com.example.alldoccompose.data.local.VideoDataSource
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import kotlinx.coroutines.flow.Flow

class MediaFilesRepositoryImpl(
    private val context: Context,
    private val imageDataSource: ImageDataSource,
    private val videoDataSource: VideoDataSource
) : MediaFilesRepository {

    override fun getVideosFromStorage(): Flow<MediaFile> {
        return videoDataSource.getAllVideos(context.contentResolver)
    }

    override fun getImagesFromStorage(): Flow<MediaFile> {
        return imageDataSource.getAllImages(context.contentResolver)
    }
}
