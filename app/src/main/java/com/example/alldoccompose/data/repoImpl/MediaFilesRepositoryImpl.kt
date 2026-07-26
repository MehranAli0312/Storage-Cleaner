package com.example.alldoccompose.data.repoImpl

import android.content.Context
import com.example.alldoccompose.data.local.AudioDataSource
import com.example.alldoccompose.data.local.ImageDataSource
import com.example.alldoccompose.data.local.TrashMediaScanner
import com.example.alldoccompose.data.local.VideoDataSource
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.domain.repo.MediaFilesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers

class MediaFilesRepositoryImpl(
    private val context: Context,
    private val imageDataSource: ImageDataSource,
    private val videoDataSource: VideoDataSource,
    private val audioDataSource: AudioDataSource,
    private val trashMediaScanner: TrashMediaScanner,
) : MediaFilesRepository {

    override fun getVideosFromStorage(): Flow<MediaFile> {
        return videoDataSource.getAllVideos(context.contentResolver)
    }

    override fun getImagesFromStorage(): Flow<MediaFile> {
        return imageDataSource.getAllImages(context.contentResolver)
    }

    override fun getAudiosFromStorage(): Flow<MediaFile> {
        return audioDataSource.getAllAudios(context.contentResolver)
    }

    override fun getTrashedImagesFromStorage(): Flow<MediaFile> = flow {
        trashMediaScanner.scan(context.contentResolver).forEach { emit(it) }
    }.flowOn(Dispatchers.IO)
}
