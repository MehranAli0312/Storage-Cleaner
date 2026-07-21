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
import com.example.alldoccompose.util.states.MediaLoadingState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class VideoCompressViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
) : ViewModel() {

    private var loadJob: Job? = null
    private val videosCache = mutableListOf<MediaFile>()

    private val _videosState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val videosState: StateFlow<MediaLoadingState> = _videosState.asStateFlow()

    private val _previewVideo = MutableStateFlow<MediaFile?>(null)
    val previewVideo: StateFlow<MediaFile?> = _previewVideo.asStateFlow()

    fun loadVideos(context: Context) {
        if (!hasStoragePermission(context)) {
            _videosState.value = MediaLoadingState.Complete(emptyList(), true)
            return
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

    fun setPreviewVideo(video: MediaFile) {
        _previewVideo.value = video
    }

    fun clearPreviewVideo() {
        _previewVideo.value = null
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
        super.onCleared()
    }
}
