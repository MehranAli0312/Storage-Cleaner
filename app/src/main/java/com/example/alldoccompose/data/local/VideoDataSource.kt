package com.example.alldoccompose.data.local

import android.content.ContentResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class VideoDataSource {

    suspend fun getImagesFromFolder(
        contentResolver: ContentResolver,
        bucketId: Long
    ): List<VideoEntity> =withContext(Dispatchers.IO){

    }
}