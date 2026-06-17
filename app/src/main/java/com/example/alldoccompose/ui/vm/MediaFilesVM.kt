package com.example.alldoccompose.ui.vm

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.MediaFilesEntity
import com.example.alldoccompose.domain.usecase.GetMediaFilesUseCase
import com.example.alldoccompose.util.MediaType
import com.example.alldoccompose.util.refreshMediaStore
import com.example.alldoccompose.util.states.MediaLoadingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MediaFilesVM(
    private val getMediaFilesUseCase: GetMediaFilesUseCase
) : ViewModel() {

    private var loadingVideosJob: Job? = null
    private val _videosState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val videosState: StateFlow<MediaLoadingState> = _videosState
    val allVideosCache = mutableListOf<MediaFilesEntity>()

    private var loadingImagesJob: Job? = null
    private val _imagesState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val imagesState: StateFlow<MediaLoadingState> = _imagesState
    val allImagesCache = mutableListOf<MediaFilesEntity>()


    fun videosStateUpdate(
        clearCache: Boolean = true,
        newState: MediaLoadingState = MediaLoadingState.Loading
    ) {
        if (clearCache) {
            allVideosCache.clear()
        }
        _videosState.value = newState
    }

    fun cancelVideosLoading() {
        loadingVideosJob?.cancel()
        loadingVideosJob = null
    }

    fun loadVideos(context: Context) {
        if (!isPermissionGranted(context)) {
            _videosState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }

        cancelVideosLoading()
        loadingVideosJob = viewModelScope.launch {
            var lastUpdateTimestamp = 0L

            // Optimization: Create the set on background thread to avoid ANR if cache is already huge
            val existingPaths = withContext(Dispatchers.Default) {
                allVideosCache.map { it.path }.toMutableSet()
            }

            getMediaFilesUseCase(MediaType.VIDEO)
                .onStart {
                    if (allVideosCache.isNotEmpty()) {
                        _videosState.value = MediaLoadingState.Success(allVideosCache.toList())
                    } else {
                        _videosState.value = MediaLoadingState.Loading
                    }
                }
                .catch { e ->
                    _videosState.value = MediaLoadingState.Error(e.message ?: "Unknown error")
                }
                .onCompletion {
                    if (it == null) {
                        val snapshot = allVideosCache.toList()
                        _videosState.value =
                            MediaLoadingState.Complete(snapshot, snapshot.isEmpty())
                    }
                }
                .collect { entity ->
                    if (existingPaths.add(entity.path)) {
                        allVideosCache.add(entity)

                        val currentTime = System.currentTimeMillis()
                        // Throttle updates to every 200ms to keep the UI smooth
                        if (currentTime - lastUpdateTimestamp > 200) {
                            _videosState.value = MediaLoadingState.Success(allVideosCache.toList())
                            lastUpdateTimestamp = currentTime
                        }
                    }
                }
        }
    }

    fun imageStateUpdate(
        clearCache: Boolean = true,
        newState: MediaLoadingState = MediaLoadingState.Loading
    ) {
        if (clearCache) {
            allImagesCache.clear()
        }
        _imagesState.value = newState
    }

    fun cancelImagesLoading() {
        loadingImagesJob?.cancel()
        loadingImagesJob = null
    }

    fun loadImages(context: Context) {
        if (!isPermissionGranted(context)) {
            _imagesState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }

        cancelImagesLoading()
        loadingImagesJob = viewModelScope.launch {
            var lastUpdateTimestamp = 0L

            // Optimization: Create the set on background thread to avoid ANR if cache is already huge
            val existingPaths = withContext(Dispatchers.Default) {
                allImagesCache.map { it.path }.toMutableSet()
            }

            getMediaFilesUseCase(MediaType.IMAGE)
                .onStart {
                    if (allImagesCache.isNotEmpty()) {
                        _imagesState.value = MediaLoadingState.Success(allImagesCache.toList())
                    } else {
                        _imagesState.value = MediaLoadingState.Loading
                    }
                }
                .catch { e ->
                    _imagesState.value = MediaLoadingState.Error(e.message ?: "Unknown error")
                }
                .onCompletion {
                    if (it == null) {
                        val snapshot = allImagesCache.toList()
                        _imagesState.value =
                            MediaLoadingState.Complete(snapshot, snapshot.isEmpty())
                    }
                }
                .collect { entity ->
                    if (existingPaths.add(entity.path)) {
                        allImagesCache.add(entity)

                        val currentTime = System.currentTimeMillis()
                        // Throttle updates to every 200ms to keep the UI smooth
                        if (currentTime - lastUpdateTimestamp > 200) {
                            _imagesState.value = MediaLoadingState.Success(allImagesCache.toList())
                            lastUpdateTimestamp = currentTime
                        }
                    }
                }
        }
    }

    fun refreshMedia(
        myContext: Context,
        callback: () -> Unit
    ) {
        viewModelScope.launch {
            videosStateUpdate()
            imageStateUpdate()
            loadVideos(myContext)
            loadImages(myContext)
            callback.invoke()
        }
    }

    fun refreshMediaByPath(myContext: Context, path: String, callback: () -> Unit) {
        viewModelScope.launch {
            refreshMediaStore(myContext, path) {
                videosStateUpdate()
                imageStateUpdate()
                loadVideos(myContext)
                loadImages(myContext)
                callback.invoke()
            }
        }
    }

    fun isPermissionGranted(activity: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()) {
            true
        } else {
            listOf(
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ).all { permission ->
                ContextCompat.checkSelfPermission(
                    activity, permission
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
    }
}
