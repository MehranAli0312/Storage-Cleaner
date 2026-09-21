package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.AudioDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.ImageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.SimilarImageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.TrashMediaScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.VideoDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.lang.ref.SoftReference

class MediaFilesRepositoryImpl(
    private val context: Context,
    private val imageDataSource: ImageDataSource,
    private val videoDataSource: VideoDataSource,
    private val audioDataSource: AudioDataSource,
    private val trashMediaScanner: TrashMediaScanner,
    private val similarImageScanner: SimilarImageScanner,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
) : MediaFilesRepository {

    private class Snapshot(val libraryKind: MediaLibraryKind) {
        val mutex = Mutex()
        var version: Long? = null
        var files: SoftReference<List<MediaFile>>? = null
    }

    private val images = Snapshot(MediaLibraryKind.IMAGES)
    private val videos = Snapshot(MediaLibraryKind.VIDEOS)
    private val audios = Snapshot(MediaLibraryKind.AUDIOS)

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

    override fun similarImageGroups(): Flow<List<DuplicateGroup>> = flow {
        emitAll(similarImageScanner.scan(imagesSnapshot()))
    }

    override suspend fun imagesSnapshot(): List<MediaFile> =
        images.cached { getImagesFromStorage().toList() }

    override suspend fun videosSnapshot(): List<MediaFile> =
        videos.cached { getVideosFromStorage().toList() }

    override suspend fun audiosSnapshot(): List<MediaFile> =
        audios.cached { getAudiosFromStorage().toList() }

    private suspend fun Snapshot.cached(load: suspend () -> List<MediaFile>): List<MediaFile> {
        val requestedVersion = mediaLibraryVersionTracker.version(libraryKind)
        cachedFiles(requestedVersion)?.let { return it }

        return mutex.withLock {
            cachedFiles(requestedVersion)?.let { return@withLock it }

            val loaded = withContext(Dispatchers.IO) { load() }
            files = SoftReference(loaded)
            version = requestedVersion
            loaded
        }
    }

    private fun Snapshot.cachedFiles(requestedVersion: Long): List<MediaFile>? =
        if (version == requestedVersion) files?.get() else null
}
