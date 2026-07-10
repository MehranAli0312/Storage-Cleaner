package com.example.alldoccompose.ui.vm

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.domain.models.LargeFileEntity
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.domain.usecase.GetMediaFilesUseCase
import com.example.alldoccompose.domain.usecase.LargeFilesUseCase
import com.example.alldoccompose.domain.usecase.StorageApkFilesUseCase
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.FileDeleter
import com.example.alldoccompose.util.states.LargeFilesLoadingState
import com.example.alldoccompose.util.states.MediaLoadingState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AiCleanerViewModel(
    private val getMediaFilesUseCase: GetMediaFilesUseCase,
    private val storageApkFilesUseCase: StorageApkFilesUseCase,
    private val largeFilesUseCase: LargeFilesUseCase,
) : ViewModel() {

    // ── Images ────────────────────────────────────────────────────────────────
    private var loadImagesJob: Job? = null
    private val _imagesState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val imagesState: StateFlow<MediaLoadingState> = _imagesState.asStateFlow()
    val allImagesCache = mutableListOf<MediaFile>()

    // ── Videos ────────────────────────────────────────────────────────────────
    private var loadVideosJob: Job? = null
    private val _videosState = MutableStateFlow<MediaLoadingState>(MediaLoadingState.Idle)
    val videosState: StateFlow<MediaLoadingState> = _videosState.asStateFlow()
    val allVideosCache = mutableListOf<MediaFile>()

    // ── APK files ─────────────────────────────────────────────────────────────
    private val _apkFiles = MutableStateFlow<List<AppInfo>>(emptyList())
    val apkFiles: StateFlow<List<AppInfo>> = _apkFiles.asStateFlow()
    private val _apkLoading = MutableStateFlow(false)
    val apkLoading: StateFlow<Boolean> = _apkLoading.asStateFlow()

    // ── Large files ───────────────────────────────────────────────────────────
    private var loadLargeFilesJob: Job? = null
    private val _largeFilesState = MutableStateFlow<LargeFilesLoadingState>(LargeFilesLoadingState.Idle)
    val largeFilesState: StateFlow<LargeFilesLoadingState> = _largeFilesState.asStateFlow()
    val allLargeFilesCache = mutableListOf<LargeFileEntity>()

    // ── Load functions ────────────────────────────────────────────────────────

    fun loadImages(context: Context) {
        if (!isStoragePermissionGranted(context)) {
            _imagesState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }
        loadImagesJob?.cancel()
        allImagesCache.clear()
        loadImagesJob = viewModelScope.launch {
            var lastUpdate = 0L
            val seenPaths = mutableSetOf<String>()
            getMediaFilesUseCase.getImages()
                .onStart { _imagesState.value = MediaLoadingState.Loading }
                .catch { e -> _imagesState.value = MediaLoadingState.Error(e.message ?: "Error") }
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

    fun loadVideos(context: Context) {
        if (!isStoragePermissionGranted(context)) {
            _videosState.value = MediaLoadingState.Complete(emptyList(), true)
            return
        }
        loadVideosJob?.cancel()
        allVideosCache.clear()
        loadVideosJob = viewModelScope.launch {
            var lastUpdate = 0L
            val seenPaths = mutableSetOf<String>()
            getMediaFilesUseCase.getVideos()
                .onStart { _videosState.value = MediaLoadingState.Loading }
                .catch { e -> _videosState.value = MediaLoadingState.Error(e.message ?: "Error") }
                .onCompletion { cause ->
                    if (cause == null) {
                        _videosState.value = MediaLoadingState.Complete(allVideosCache.toList())
                    }
                }
                .collect { file ->
                    if (seenPaths.add(file.path)) {
                        allVideosCache.add(file)
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 200) {
                            _videosState.value = MediaLoadingState.Success(allVideosCache.toList())
                            lastUpdate = now
                        }
                    }
                }
        }
    }

    fun loadApks() {
        if (_apkLoading.value) return
        viewModelScope.launch {
            _apkLoading.value = true
            val files = withContext(Dispatchers.IO) {
                storageApkFilesUseCase.scanStorageApkFiles()
            }
            _apkFiles.value = files
            _apkLoading.value = false
        }
    }

    fun loadLargeFiles(context: Context) {
        if (!isStoragePermissionGranted(context)) {
            _largeFilesState.value = LargeFilesLoadingState.Complete(emptyList(), true)
            return
        }
        loadLargeFilesJob?.cancel()
        allLargeFilesCache.clear()
        loadLargeFilesJob = viewModelScope.launch {
            var lastUpdate = 0L
            val seenPaths = mutableSetOf<String>()
            largeFilesUseCase.getLargeFiles()
                .onStart { _largeFilesState.value = LargeFilesLoadingState.Loading }
                .catch { e -> _largeFilesState.value = LargeFilesLoadingState.Error(e.message ?: "Error") }
                .onCompletion { cause ->
                    if (cause == null) {
                        _largeFilesState.value = LargeFilesLoadingState.Complete(allLargeFilesCache.toList())
                    }
                }
                .collect { file ->
                    if (seenPaths.add(file.path)) {
                        allLargeFilesCache.add(file)
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 200) {
                            _largeFilesState.value = LargeFilesLoadingState.Success(allLargeFilesCache.toList())
                            lastUpdate = now
                        }
                    }
                }
        }
    }

    /**
     * Deletes the given file paths (single item or bulk list).
     * Removes successfully deleted entries from all in-memory caches and re-emits updated states.
     * [onResult] is called on the main thread after deletion completes.
     */
    fun deleteFiles(
        paths: List<String>,
        onResult: (DeleteResult) -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = FileDeleter.deleteFiles(paths)
            val deletedSet = result.deletedPaths.toHashSet()

            allImagesCache.removeAll { it.path in deletedSet }
            allVideosCache.removeAll { it.path in deletedSet }
            allLargeFilesCache.removeAll { it.path in deletedSet }
            _apkFiles.value = _apkFiles.value.filter { it.path !in deletedSet }

            if (deletedSet.isNotEmpty()) {
                _imagesState.value = MediaLoadingState.Complete(allImagesCache.toList())
                _videosState.value = MediaLoadingState.Complete(allVideosCache.toList())
                _largeFilesState.value = LargeFilesLoadingState.Complete(allLargeFilesCache.toList())
            }

            onResult(result)
        }
    }

    fun isStoragePermissionGranted(context: Context): Boolean {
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
}
