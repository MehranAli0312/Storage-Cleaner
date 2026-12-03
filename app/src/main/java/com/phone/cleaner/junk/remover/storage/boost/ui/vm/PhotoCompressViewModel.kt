package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.PhotoGroupScanKind
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.PhotoGroupScanRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.util.FileDeleter
import com.phone.cleaner.junk.remover.storage.boost.util.ImageCompressor
import com.phone.cleaner.junk.remover.storage.boost.util.photoJpegQuality
import com.phone.cleaner.junk.remover.storage.boost.util.refreshMediaStore
import com.phone.cleaner.junk.remover.storage.boost.util.states.CompressedPhoto
import com.phone.cleaner.junk.remover.storage.boost.util.states.PhotoCompressUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class PhotoCompressViewModel(
    photoGroupScanRepository: PhotoGroupScanRepository,
    cleanerSession: CleanerSession,
) : PhotoGroupViewModel(photoGroupScanRepository, PhotoGroupScanKind.ALL_PHOTOS, cleanerSession) {

    companion object {
        const val DEFAULT_COMPRESSION_LEVEL = 50
    }

    private var compressJob: Job? = null
    private var saveJob: Job? = null

    private val _selectedPhoto = MutableStateFlow<MediaFile?>(null)
    val selectedPhoto: StateFlow<MediaFile?> = _selectedPhoto.asStateFlow()

    private val _compressionLevel = MutableStateFlow(DEFAULT_COMPRESSION_LEVEL)
    val compressionLevel: StateFlow<Int> = _compressionLevel.asStateFlow()

    private val _compressUiState = MutableStateFlow<PhotoCompressUiState>(PhotoCompressUiState.Idle)
    val compressUiState: StateFlow<PhotoCompressUiState> = _compressUiState.asStateFlow()

    private val _errors = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    fun selectPhoto(photo: MediaFile) {
        _selectedPhoto.value = photo
        _compressUiState.value = PhotoCompressUiState.Idle
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
    }

    fun setCompressionLevel(level: Int) {
        _compressionLevel.value = level.coerceIn(0, 100)
    }

    fun clearCompressSelection() {
        _selectedPhoto.value = null
        _compressionLevel.value = DEFAULT_COMPRESSION_LEVEL
        _compressUiState.value = PhotoCompressUiState.Idle
    }

    fun compressPhoto(context: Context) {
        val original = _selectedPhoto.value ?: return
        if (_compressUiState.value is PhotoCompressUiState.Compressing) return

        val quality = _compressionLevel.value.photoJpegQuality()
        compressJob?.cancel()
        compressJob = viewModelScope.launch {
            _compressUiState.value = PhotoCompressUiState.Compressing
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
            _compressUiState.value = when (result) {
                null -> PhotoCompressUiState.Error("Compression failed")
                else -> PhotoCompressUiState.Ready(result)
            }
        }
    }

    fun cancelCompression() {
        compressJob?.cancel()
        compressJob = null
        _compressUiState.value = PhotoCompressUiState.Idle
    }

    fun saveCompressed(context: Context, deleteOriginal: Boolean = false) {
        val photo = (_compressUiState.value as? PhotoCompressUiState.Ready)?.photo ?: return
        if (_compressUiState.value is PhotoCompressUiState.Saving) return

        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _compressUiState.value = PhotoCompressUiState.Saving(photo)
            val saved = withContext(Dispatchers.IO) {
                val baseName = File(photo.original.path).nameWithoutExtension
                val name = "compressed_${baseName}_${System.currentTimeMillis()}.jpg"
                ImageCompressor.saveToPictures(context, photo.compressedPath, name) != null
            }
            if (!saved) {
                _errors.tryEmit("save_failed")
                _compressUiState.value = PhotoCompressUiState.Ready(photo)
                return@launch
            }
            if (deleteOriginal) {
                deleteOriginalPhoto(context, photo.original.path)
            }
            _compressUiState.value = PhotoCompressUiState.Saved
        }
    }

    private suspend fun deleteOriginalPhoto(context: Context, path: String) {
        val result = FileDeleter.deleteFiles(listOf(path), context.contentResolver)
        if (result.deletedCount == 0) return
        dropDeletedPaths(setOf(path))
        refreshMediaStore(context, path) {}
    }

    fun savedBytes(photo: CompressedPhoto): Long =
        (photo.original.sizeInBytes - photo.compressedSizeBytes).coerceAtLeast(0L)

    override fun onCleared() {
        compressJob?.cancel()
        saveJob?.cancel()
        super.onCleared()
    }
}
