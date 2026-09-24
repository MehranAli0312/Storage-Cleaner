package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.AudioDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.BlurImageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.ImageDataSource
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.data.local.SimilarImageScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SimilarVideoScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.SnapshotCache
import com.phone.cleaner.junk.remover.storage.boost.data.local.TrashMediaScanner
import com.phone.cleaner.junk.remover.storage.boost.data.local.VideoDataSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.MediaFilesRepository
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult
import com.phone.cleaner.junk.remover.storage.boost.util.FileDeleter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.withContext

class MediaFilesRepositoryImpl(
    private val context: Context,
    private val imageDataSource: ImageDataSource,
    private val videoDataSource: VideoDataSource,
    private val audioDataSource: AudioDataSource,
    private val trashMediaScanner: TrashMediaScanner,
    private val similarImageScanner: SimilarImageScanner,
    private val similarVideoScanner: SimilarVideoScanner,
    private val blurImageScanner: BlurImageScanner,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
) : MediaFilesRepository {

    private val images = SnapshotCache<List<MediaFile>>()

    private val videos = SnapshotCache<List<MediaFile>>()

    private val audios = SnapshotCache<List<MediaFile>>()

    private val trashedMedia = SnapshotCache<List<MediaFile>>(
        timeToLiveMs = SnapshotCache.FOLDER_SCAN_TTL_MS,
    )

    override fun getVideosFromStorage(): Flow<MediaFile> {
        return videoDataSource.getAllVideos(context.contentResolver)
    }

    override fun getImagesFromStorage(): Flow<MediaFile> {
        return imageDataSource.getAllImages(context.contentResolver)
    }

    override fun getAudiosFromStorage(): Flow<MediaFile> {
        return audioDataSource.getAllAudios(context.contentResolver)
    }

    override fun similarImageGroups(): Flow<List<DuplicateGroup>> = flow {
        emitAll(similarImageScanner.scan(imagesSnapshot()))
    }

    override fun similarVideoGroups(): Flow<List<DuplicateGroup>> = flow {
        emitAll(similarVideoScanner.scan(videosSnapshot()))
    }

    override fun blurImageGroups(): Flow<List<DuplicateGroup>> = flow {
        emitAll(blurImageScanner.scan(imagesSnapshot()))
    }

    override suspend fun imagesSnapshot(): List<MediaFile> =
        images.get(versionOf(MediaLibraryKind.IMAGES)) {
            withContext(Dispatchers.IO) { getImagesFromStorage().toList() }
        }

    override suspend fun videosSnapshot(): List<MediaFile> =
        videos.get(versionOf(MediaLibraryKind.VIDEOS)) {
            withContext(Dispatchers.IO) { getVideosFromStorage().toList() }
        }

    override suspend fun audiosSnapshot(): List<MediaFile> =
        audios.get(versionOf(MediaLibraryKind.AUDIOS)) {
            withContext(Dispatchers.IO) { getAudiosFromStorage().toList() }
        }

    override suspend fun trashedMediaSnapshot(): List<MediaFile> =
        trashedMedia.get(mediaLibraryVersionTracker.version) {
            trashMediaScanner.scan(context.contentResolver)
        }

    override suspend fun deleteFiles(
        paths: List<String>,
        onProgress: (processed: Int) -> Unit,
    ): DeleteResult = FileDeleter.deleteFiles(paths, context.contentResolver, onProgress)

    private fun versionOf(kind: MediaLibraryKind): Long = mediaLibraryVersionTracker.version(kind)
}
