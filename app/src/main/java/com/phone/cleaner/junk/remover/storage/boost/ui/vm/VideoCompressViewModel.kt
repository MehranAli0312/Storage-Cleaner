package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.util.FileDeleter
import com.phone.cleaner.junk.remover.storage.boost.util.VideoCompressor
import com.phone.cleaner.junk.remover.storage.boost.util.refreshMediaStore
import com.phone.cleaner.junk.remover.storage.boost.util.states.COMPRESS_PROGRESS_COMPLETE
import com.phone.cleaner.junk.remover.storage.boost.util.states.CompressedVideo
import com.phone.cleaner.junk.remover.storage.boost.util.states.VideoCompressUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class VideoCompressViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
    cleanerSession: CleanerSession,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.ALL_VIDEOS, cleanerSession) {

    companion object {
        const val DEFAULT_COMPRESSION_LEVEL = 50
    }

    private var compressJob: Job? = null
    private var saveJob: Job? = null

    private val _selectedVideo = MutableStateFlow<MediaFile?>(null)
    val selectedVideo: StateFlow<MediaFile?> = _selectedVideo.asStateFlow()

    private val _compressionLevel = MutableStateFlow(DEFAULT_COMPRESSION_LEVEL)
    val compressionLevel: StateFlow<Int> = _compressionLevel.asStateFlow()

    private val _compressUiState = MutableStateFlow<VideoCompressUiState>(VideoCompressUiState.Idle)
    val compressUiState: StateFlow<VideoCompressUiState> = _compressUiState.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    fun selectVideo(video: MediaFile) {
        _selectedVideo.value = video
        _compressUiState.value = VideoCompressUiState.Idle
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
    }

    fun setCompressionLevel(level: Int) {
        _compressionLevel.value = level.coerceIn(0, 100)
    }

    fun clearCompressSelection() {
        _selectedVideo.value = null
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
        _compressUiState.value = VideoCompressUiState.Idle
    }

    fun compressVideo(context: Context) {
        val original = _selectedVideo.value ?: return
        if (_compressUiState.value is VideoCompressUiState.Compressing) return

        compressJob?.cancel()
        compressJob = viewModelScope.launch {
            _compressUiState.value = VideoCompressUiState.Compressing()
            val result = withContext(Dispatchers.Main) {
                VideoCompressor.compressVideo(
                    context = context,
                    sourcePath = original.path,
                    compressionLevel = _compressionLevel.value,
                    onProgress = ::updateCompressProgress,
                )
            }?.let { file ->
                CompressedVideo(
                    original = original,
                    compressedPath = file.absolutePath,
                    compressedSizeBytes = file.length(),
                )
            }
            _compressUiState.value = when (result) {
                null -> VideoCompressUiState.Error("Compression failed")
                else -> VideoCompressUiState.Ready(result)
            }
        }
    }

    fun cancelCompression() {
        compressJob?.cancel()
        compressJob = null
        _compressUiState.value = VideoCompressUiState.Idle
    }

    private fun updateCompressProgress(progress: Int) {
        _compressUiState.update { current ->
            if (current is VideoCompressUiState.Compressing) {
                val capped = progress.coerceIn(0, COMPRESS_PROGRESS_COMPLETE - 1)
                VideoCompressUiState.Compressing(maxOf(current.progress, capped))
            } else {
                current
            }
        }
    }

    fun saveCompressed(context: Context, deleteOriginal: Boolean = false) {
        val video = (_compressUiState.value as? VideoCompressUiState.Ready)?.video ?: return
        if (_compressUiState.value is VideoCompressUiState.Saving) return

        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _compressUiState.value = VideoCompressUiState.Saving(video)
            val saved = withContext(Dispatchers.IO) {
                val baseName = File(video.original.path).nameWithoutExtension
                val name = "compressed_${baseName}_${System.currentTimeMillis()}.mp4"
                VideoCompressor.saveToMovies(context, video.compressedPath, name) != null
            }
            if (!saved) {
                _errors.tryEmit("save_failed")
                _compressUiState.value = VideoCompressUiState.Ready(video)
                return@launch
            }
            if (deleteOriginal) {
                deleteOriginalVideo(context, video.original.path)
            }
            _compressUiState.value = VideoCompressUiState.Saved
        }
    }

    private suspend fun deleteOriginalVideo(context: Context, path: String) {
        val result = FileDeleter.deleteFiles(listOf(path), context.contentResolver)
        if (result.deletedCount == 0) return
        dropDeletedPaths(setOf(path))
        refreshMediaStore(context, path) {}
    }

    fun savedBytes(video: CompressedVideo): Long =
        (video.original.sizeInBytes - video.compressedSizeBytes).coerceAtLeast(0L)

    override fun onCleared() {
        compressJob?.cancel()
        saveJob?.cancel()
        super.onCleared()
    }
}
