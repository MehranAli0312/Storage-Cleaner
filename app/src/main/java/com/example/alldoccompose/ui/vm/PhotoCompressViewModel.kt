package com.example.alldoccompose.ui.vm

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.domain.usecase.GetMediaFilesUseCase
import com.example.alldoccompose.util.ImageCompressor
import com.example.alldoccompose.util.states.MediaLoadingState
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

data class PhotoCompressResult(
    val original: MediaFile,
    val compressedPath: String,
    val compressedSizeBytes: Long,
)

sealed interface PhotoCompressWorkState {
    data object Idle : PhotoCompressWorkState
    data object Compressing : PhotoCompressWorkState
    data class Success(val results: List<PhotoCompressResult>) : PhotoCompressWorkState
    data class Saving(val results: List<PhotoCompressResult>) : PhotoCompressWorkState
    data class Saved(val savedCount: Int) : PhotoCompressWorkState
    data class Error(val message: String) : PhotoCompressWorkState
}

sealed interface PhotoCompressEvent {
    data object SaveFailed : PhotoCompressEvent
}

class PhotoCompressViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
) : ViewModel() {

    companion object {
        const val MAX_SELECTION = 10
        const val DEFAULT_COMPRESSION_LEVEL = 30
    }

    private var loadImagesJob: Job? = null
    private var compressJob: Job? = null
    private var saveJob: Job? = null

    private val allImagesCache = mutableListOf<MediaFile>()

    private val _imagesState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val imagesState: StateFlow<MediaLoadingState> = _imagesState.asStateFlow()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    private val _selectedPhotos = MutableStateFlow<List<MediaFile>>(emptyList())
    val selectedPhotos: StateFlow<List<MediaFile>> = _selectedPhotos.asStateFlow()

    private val _compressionLevel = MutableStateFlow(DEFAULT_COMPRESSION_LEVEL)
    val compressionLevel: StateFlow<Int> = _compressionLevel.asStateFlow()

    private val _workState = MutableStateFlow<PhotoCompressWorkState>(PhotoCompressWorkState.Idle)
    val workState: StateFlow<PhotoCompressWorkState> = _workState.asStateFlow()

    private val _events = MutableSharedFlow<PhotoCompressEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<PhotoCompressEvent> = _events.asSharedFlow()

    fun loadImages(context: Context) {
        if (!isStoragePermissionGranted(context)) {
            _imagesState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }
        if (_imagesState.value !is MediaLoadingState.Idle &&
            _imagesState.value !is MediaLoadingState.Error
        ) return

        loadImagesJob?.cancel()
        allImagesCache.clear()
        loadImagesJob = viewModelScope.launch {
            var lastUpdate = 0L
            val seenPaths = mutableSetOf<String>()
            getMediaFilesUseCase.getImages()
                .onStart { _imagesState.value = MediaLoadingState.Loading }
                .catch { e ->
                    _imagesState.value = MediaLoadingState.Error(e.message ?: "Error")
                }
                .onCompletion { cause ->
                    if (cause == null) {
                        _imagesState.value = MediaLoadingState.Complete(allImagesCache.toList())
                    }
                }
                .collect { file ->
                    if (seenPaths.add(file.path)) {
                        allImagesCache.add(file)
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 200) {
                            _imagesState.value = MediaLoadingState.Success(allImagesCache.toList())
                            lastUpdate = now
                        }
                    }
                }
        }
    }

    /** @return false when selection was rejected because the max limit was reached */
    fun toggleSelection(photo: MediaFile): Boolean {
        var accepted = true
        _selectedPaths.update { current ->
            when {
                photo.path in current -> current - photo.path
                current.size >= MAX_SELECTION -> {
                    accepted = false
                    current
                }
                else -> current + photo.path
            }
        }
        syncSelectedPhotos()
        return accepted
    }

    fun prepareForPreview() {
        syncSelectedPhotos()
        _workState.value = PhotoCompressWorkState.Idle
    }

    fun setCompressionLevel(level: Int) {
        _compressionLevel.value = level.coerceIn(0, 100)
    }

    fun clearSelection() {
        _selectedPaths.value = emptySet()
        _selectedPhotos.value = emptyList()
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
        _workState.value = PhotoCompressWorkState.Idle
    }

    fun compressSelected(context: Context) {
        val photos = _selectedPhotos.value
        if (photos.isEmpty() || _workState.value is PhotoCompressWorkState.Compressing) return

        // Higher compression level → lower JPEG quality → smaller file.
        val quality = (100 - _compressionLevel.value).coerceIn(1, 100)

        compressJob?.cancel()
        compressJob = viewModelScope.launch {
            _workState.value = PhotoCompressWorkState.Compressing
            val results = withContext(Dispatchers.IO) {
                photos.mapNotNull { original ->
                    val compressed = ImageCompressor.compressImage(
                        context = context,
                        sourcePath = original.path,
                        quality = quality,
                    ) ?: return@mapNotNull null
                    PhotoCompressResult(
                        original = original,
                        compressedPath = compressed.absolutePath,
                        compressedSizeBytes = compressed.length(),
                    )
                }
            }
            _workState.value = if (results.isEmpty()) {
                PhotoCompressWorkState.Error("Compression failed")
            } else {
                PhotoCompressWorkState.Success(results)
            }
        }
    }

    fun saveCompressed(context: Context) {
        val results = (_workState.value as? PhotoCompressWorkState.Success)?.results.orEmpty()
        if (results.isEmpty() || _workState.value is PhotoCompressWorkState.Saving) return

        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _workState.value = PhotoCompressWorkState.Saving(results)
            val savedCount = withContext(Dispatchers.IO) {
                var count = 0
                results.forEachIndexed { index, result ->
                    val baseName = File(result.original.path).nameWithoutExtension
                    val displayName =
                        "compressed_${baseName}_${System.currentTimeMillis()}_$index.jpg"
                    val uri = ImageCompressor.saveToPictures(
                        context = context,
                        sourcePath = result.compressedPath,
                        displayName = displayName,
                    )
                    if (uri != null) count++
                }
                count
            }
            _workState.value = if (savedCount > 0) {
                PhotoCompressWorkState.Saved(savedCount)
            } else {
                _events.tryEmit(PhotoCompressEvent.SaveFailed)
                PhotoCompressWorkState.Success(results)
            }
        }
    }

    fun onSavedNavigated() {
        clearSelection()
    }

    private fun syncSelectedPhotos() {
        val paths = _selectedPaths.value
        val lookup = allImagesCache.associateBy { it.path }
        _selectedPhotos.value = paths.mapNotNull { lookup[it] }
    }

    private fun isStoragePermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ).all { perm ->
                ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            }
        }
    }

    override fun onCleared() {
        loadImagesJob?.cancel()
        compressJob?.cancel()
        saveJob?.cancel()
        super.onCleared()
    }
}
