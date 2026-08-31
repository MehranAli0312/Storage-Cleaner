package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetMediaFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.ImageCompressor
import com.phone.cleaner.junk.remover.storage.boost.util.states.CompressedPhoto
import com.phone.cleaner.junk.remover.storage.boost.util.states.MediaLoadingState
import com.phone.cleaner.junk.remover.storage.boost.util.states.PhotoCompressUiState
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PhotoCompressViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
) : ViewModel() {

    companion object {
        const val DEFAULT_COMPRESSION_LEVEL = 50
    }

    private var loadJob: Job? = null
    private var compressJob: Job? = null
    private var saveJob: Job? = null

    private val imagesCache = mutableListOf<MediaFile>()

    /** True while the last load bailed out because storage access was missing. */
    private var settledWithoutPermission = false

    private val _imagesState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val imagesState: StateFlow<MediaLoadingState> = _imagesState.asStateFlow()

    private val _selectedPhoto = MutableStateFlow<MediaFile?>(null)
    val selectedPhoto: StateFlow<MediaFile?> = _selectedPhoto.asStateFlow()

    private val _compressionLevel = MutableStateFlow(DEFAULT_COMPRESSION_LEVEL)
    val compressionLevel: StateFlow<Int> = _compressionLevel.asStateFlow()

    private val _uiState = MutableStateFlow<PhotoCompressUiState>(PhotoCompressUiState.Idle)
    val uiState: StateFlow<PhotoCompressUiState> = _uiState.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    fun loadImages(context: Context) {
        if (!hasStoragePermission(context)) {
            settledWithoutPermission = true
            _imagesState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }
        // The empty result above is a Complete state, so the guard below would treat it as a
        // finished load and never rescan once the user grants access. Reset back to Idle first.
        if (settledWithoutPermission) {
            settledWithoutPermission = false
            _imagesState.value = MediaLoadingState.Idle
        }
        if (_imagesState.value !is MediaLoadingState.Idle &&
            _imagesState.value !is MediaLoadingState.Error
        ) {
            return
        }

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

    fun selectPhoto(photo: MediaFile) {
        _selectedPhoto.value = photo
        _uiState.value = PhotoCompressUiState.Idle
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
    }

    fun setCompressionLevel(level: Int) {
        _compressionLevel.value = level.coerceIn(0, 100)
    }

    fun clearSelection() {
        _selectedPhoto.value = null
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
        _uiState.value = PhotoCompressUiState.Idle
    }

    fun compressPhoto(context: Context) {
        val original = _selectedPhoto.value ?: return
        if (_uiState.value is PhotoCompressUiState.Compressing) return

        val quality = (100 - _compressionLevel.value).coerceIn(1, 100)
        compressJob?.cancel()
        compressJob = viewModelScope.launch {
            _uiState.value = PhotoCompressUiState.Compressing
            val result = withContext(Dispatchers.IO) {
                val file = ImageCompressor.compressImage(
                    context = context,
                    sourcePath = original.path,
                    quality = quality,
                ) ?: return@withContext null
                CompressedPhoto(
                    original = original,
                    compressedPath = file.absolutePath,
                    compressedSizeBytes = file.length(),
                )
            }
            _uiState.value = when (result) {
                null -> PhotoCompressUiState.Error("Compression failed")
                else -> PhotoCompressUiState.Ready(result)
            }
        }
    }

    fun saveCompressed(context: Context, deleteOriginal: Boolean = false) {
        val photo = (_uiState.value as? PhotoCompressUiState.Ready)?.photo ?: return
        if (_uiState.value is PhotoCompressUiState.Saving) return

        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _uiState.value = PhotoCompressUiState.Saving(photo)
            val saved = withContext(Dispatchers.IO) {
                val baseName = File(photo.original.path).nameWithoutExtension
                val name = "compressed_${baseName}_${System.currentTimeMillis()}.jpg"
                val savedUri = ImageCompressor.saveToPictures(context, photo.compressedPath, name)
                if (savedUri != null && deleteOriginal) {
                    runCatching { File(photo.original.path).delete() }
                }
                savedUri != null
            }
            _uiState.value = if (saved) {
                PhotoCompressUiState.Saved
            } else {
                _errors.tryEmit("save_failed")
                PhotoCompressUiState.Ready(photo)
            }
        }
    }

    fun savedBytes(photo: CompressedPhoto): Long =
        (photo.original.sizeInBytes - photo.compressedSizeBytes).coerceAtLeast(0L)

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
