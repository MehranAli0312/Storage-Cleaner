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
import com.example.alldoccompose.util.states.CompressedPhoto
import com.example.alldoccompose.util.states.MediaLoadingState
import com.example.alldoccompose.util.states.PhotoCompressUiState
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

class PhotoCompressViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
) : ViewModel() {

    companion object {
        const val MAX_SELECTION = 10
        const val DEFAULT_COMPRESSION_LEVEL = 30
    }

    private var loadJob: Job? = null
    private var compressJob: Job? = null
    private var saveJob: Job? = null

    private val imagesCache = mutableListOf<MediaFile>()

    private val _imagesState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val imagesState: StateFlow<MediaLoadingState> = _imagesState.asStateFlow()

    private val _selectedPaths = MutableStateFlow<Set<String>>(emptySet())
    val selectedPaths: StateFlow<Set<String>> = _selectedPaths.asStateFlow()

    private val _selectedPhotos = MutableStateFlow<List<MediaFile>>(emptyList())
    val selectedPhotos: StateFlow<List<MediaFile>> = _selectedPhotos.asStateFlow()

    private val _compressionLevel = MutableStateFlow(DEFAULT_COMPRESSION_LEVEL)
    val compressionLevel: StateFlow<Int> = _compressionLevel.asStateFlow()

    private val _uiState = MutableStateFlow<PhotoCompressUiState>(PhotoCompressUiState.Idle)
    val uiState: StateFlow<PhotoCompressUiState> = _uiState.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    fun loadImages(context: Context) {
        if (!hasStoragePermission(context)) {
            _imagesState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }
        if (_imagesState.value !is MediaLoadingState.Idle &&
            _imagesState.value !is MediaLoadingState.Error
        ) return

        loadJob?.cancel()
        imagesCache.clear()
        loadJob = viewModelScope.launch {
            var lastUpdate = 0L
            val seen = mutableSetOf<String>()
            getMediaFilesUseCase.getImages()
                .onStart { _imagesState.value = MediaLoadingState.Loading }
                .catch { e ->
                    _imagesState.value = MediaLoadingState.Error(e.message ?: "Error")
                }
                .onCompletion { cause ->
                    if (cause == null) {
                        _imagesState.value = MediaLoadingState.Complete(imagesCache.toList())
                    }
                }
                .collect { file ->
                    if (seen.add(file.path)) {
                        imagesCache.add(file)
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 200) {
                            _imagesState.value = MediaLoadingState.Success(imagesCache.toList())
                            lastUpdate = now
                        }
                    }
                }
        }
    }

    fun selectForPreview(photo: MediaFile) {
        _selectedPaths.value = setOf(photo.path)
        syncSelectedPhotos()
        resetCompressState()
    }

    /** @return false when max selection limit was reached */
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

    fun setCompressionLevel(level: Int) {
        _compressionLevel.value = level.coerceIn(0, 100)
    }

    fun resetCompressState() {
        syncSelectedPhotos()
        _uiState.value = PhotoCompressUiState.Idle
    }

    fun clearSelection() {
        _selectedPaths.value = emptySet()
        _selectedPhotos.value = emptyList()
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
        _uiState.value = PhotoCompressUiState.Idle
    }

    fun compressSelected(context: Context) {
        val photos = _selectedPhotos.value
        if (photos.isEmpty() || _uiState.value is PhotoCompressUiState.Compressing) return

        val quality = (100 - _compressionLevel.value).coerceIn(1, 100)
        compressJob?.cancel()
        compressJob = viewModelScope.launch {
            _uiState.value = PhotoCompressUiState.Compressing
            val results = withContext(Dispatchers.IO) {
                photos.mapNotNull { original ->
                    val file = ImageCompressor.compressImage(
                        context = context,
                        sourcePath = original.path,
                        quality = quality,
                    ) ?: return@mapNotNull null
                    CompressedPhoto(
                        original = original,
                        compressedPath = file.absolutePath,
                        compressedSizeBytes = file.length(),
                    )
                }
            }
            _uiState.value = if (results.isEmpty()) {
                PhotoCompressUiState.Error("Compression failed")
            } else {
                PhotoCompressUiState.Ready(results)
            }
        }
    }

    fun saveCompressed(context: Context) {
        val photos = (_uiState.value as? PhotoCompressUiState.Ready)?.photos.orEmpty()
        if (photos.isEmpty() || _uiState.value is PhotoCompressUiState.Saving) return

        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _uiState.value = PhotoCompressUiState.Saving(photos)
            val savedCount = withContext(Dispatchers.IO) {
                var count = 0
                photos.forEachIndexed { index, photo ->
                    val baseName = File(photo.original.path).nameWithoutExtension
                    val name = "compressed_${baseName}_${System.currentTimeMillis()}_$index.jpg"
                    if (ImageCompressor.saveToPictures(context, photo.compressedPath, name) != null) {
                        count++
                    }
                }
                count
            }
            if (savedCount > 0) {
                _uiState.value = PhotoCompressUiState.Saved
            } else {
                _errors.tryEmit("save_failed")
                _uiState.value = PhotoCompressUiState.Ready(photos)
            }
        }
    }

    private fun syncSelectedPhotos() {
        val lookup = imagesCache.associateBy { it.path }
        _selectedPhotos.value = _selectedPaths.value.mapNotNull { lookup[it] }
    }

    private fun hasStoragePermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ).all { perm ->
                ContextCompat.checkSelfPermission(context, perm) ==
                    PackageManager.PERMISSION_GRANTED
            }
        }
    }

    override fun onCleared() {
        loadJob?.cancel()
        compressJob?.cancel()
        saveJob?.cancel()
        super.onCleared()
    }
}
