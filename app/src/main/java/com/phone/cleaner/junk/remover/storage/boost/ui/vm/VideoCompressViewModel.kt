package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.FileDeleter
import com.phone.cleaner.junk.remover.storage.boost.util.VideoCompressor
import com.phone.cleaner.junk.remover.storage.boost.util.refreshMediaStore
import com.phone.cleaner.junk.remover.storage.boost.util.states.COMPRESS_PROGRESS_COMPLETE
import com.phone.cleaner.junk.remover.storage.boost.util.states.CompressedVideo
import com.phone.cleaner.junk.remover.storage.boost.util.states.MediaLoadingState
import com.phone.cleaner.junk.remover.storage.boost.util.states.VideoCompressUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class VideoCompressViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
) : ViewModel() {

    companion object {
        const val DEFAULT_COMPRESSION_LEVEL = 50
    }

    private var loadJob: Job? = null
    private var compressJob: Job? = null
    private var saveJob: Job? = null

    private val videosCache = mutableListOf<MediaFile>()

    private var settledWithoutPermission = false

    private val _videosState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val videosState: StateFlow<MediaLoadingState> = _videosState.asStateFlow()

    private val _selectedVideo = MutableStateFlow<MediaFile?>(null)
    val selectedVideo: StateFlow<MediaFile?> = _selectedVideo.asStateFlow()

    private val _compressionLevel = MutableStateFlow(DEFAULT_COMPRESSION_LEVEL)
    val compressionLevel: StateFlow<Int> = _compressionLevel.asStateFlow()

    private val _uiState = MutableStateFlow<VideoCompressUiState>(VideoCompressUiState.Idle)
    val uiState: StateFlow<VideoCompressUiState> = _uiState.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    fun loadVideos(context: Context) {
        if (!hasStoragePermission(context)) {
            settledWithoutPermission = true
            _videosState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }
        if (settledWithoutPermission) {
            settledWithoutPermission = false
            _videosState.value = MediaLoadingState.Idle
        }
        if (_videosState.value !is MediaLoadingState.Idle &&
            _videosState.value !is MediaLoadingState.Error
        ) {
            return
        }

        loadJob?.cancel()
        videosCache.clear()
        loadJob = viewModelScope.launch {
            var lastUpdate = 0L
            val seen = mutableSetOf<String>()
            getMediaFilesUseCase.getVideos()
                .onStart { _videosState.value = MediaLoadingState.Loading }
                .catch { e ->
                    _videosState.value = MediaLoadingState.Error(e.message ?: "Error")
                }
                .onCompletion { cause ->
                    if (cause == null) {
                        _videosState.value = MediaLoadingState.Complete(videosCache.toList())
                    }
                }
                .collect { file ->
                    if (seen.add(file.path)) {
                        videosCache.add(file)
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 200) {
                            _videosState.value = MediaLoadingState.Success(videosCache.toList())
                            lastUpdate = now
                        }
                    }
                }
        }
    }

    fun selectVideo(video: MediaFile) {
        _selectedVideo.value = video
        _uiState.value = VideoCompressUiState.Idle
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
    }

    fun setCompressionLevel(level: Int) {
        _compressionLevel.value = level.coerceIn(0, 100)
    }

    fun clearSelection() {
        _selectedVideo.value = null
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
        _uiState.value = VideoCompressUiState.Idle
    }

    fun compressVideo(context: Context) {
        val original = _selectedVideo.value ?: return
        if (_uiState.value is VideoCompressUiState.Compressing) return

        compressJob?.cancel()
        compressJob = viewModelScope.launch {
            _uiState.value = VideoCompressUiState.Compressing()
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
            _uiState.value = when (result) {
                null -> VideoCompressUiState.Error("Compression failed")
                else -> VideoCompressUiState.Ready(result)
            }
        }
    }

    private fun updateCompressProgress(progress: Int) {
        _uiState.update { current ->
            if (current is VideoCompressUiState.Compressing) {
                val capped = progress.coerceIn(0, COMPRESS_PROGRESS_COMPLETE - 1)
                VideoCompressUiState.Compressing(maxOf(current.progress, capped))
            } else {
                current
            }
        }
    }

    fun saveCompressed(context: Context, deleteOriginal: Boolean = false) {
        val video = (_uiState.value as? VideoCompressUiState.Ready)?.video ?: return
        if (_uiState.value is VideoCompressUiState.Saving) return

        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _uiState.value = VideoCompressUiState.Saving(video)
            val saved = withContext(Dispatchers.IO) {
                val baseName = File(video.original.path).nameWithoutExtension
                val name = "compressed_${baseName}_${System.currentTimeMillis()}.mp4"
                VideoCompressor.saveToMovies(context, video.compressedPath, name) != null
            }
            if (!saved) {
                _errors.tryEmit("save_failed")
                _uiState.value = VideoCompressUiState.Ready(video)
                return@launch
            }
            if (deleteOriginal) {
                deleteOriginalVideo(context, video.original.path)
            }
            _uiState.value = VideoCompressUiState.Saved
        }
    }

    private suspend fun deleteOriginalVideo(context: Context, path: String) {
        val result = FileDeleter.deleteFiles(listOf(path), context.contentResolver)
        if (result.deletedCount == 0) return
        removeFromVideos(path)
        refreshMediaStore(context, path) {}
    }

    private fun removeFromVideos(path: String) {
        if (!videosCache.removeAll { it.path == path }) return
        val remaining = videosCache.toList()
        _videosState.update { current ->
            when (current) {
                is MediaLoadingState.Success -> MediaLoadingState.Success(remaining)
                is MediaLoadingState.Complete -> MediaLoadingState.Complete(remaining)
                else -> current
            }
        }
    }

    fun savedBytes(video: CompressedVideo): Long =
        (video.original.sizeInBytes - video.compressedSizeBytes).coerceAtLeast(0L)

    private fun hasStoragePermission(context: Context): Boolean {
        return StoragePermissionCompat.hasStorageAccess(context)
    }

    override fun onCleared() {
        loadJob?.cancel()
        compressJob?.cancel()
        saveJob?.cancel()
        super.onCleared()
    }
}
