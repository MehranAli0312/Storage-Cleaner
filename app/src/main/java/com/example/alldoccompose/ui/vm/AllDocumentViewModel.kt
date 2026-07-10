package com.example.alldoccompose.ui.vm

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.AllDocumentEntity
import com.example.alldoccompose.domain.usecase.AllDocumentsUseCase
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.FileDeleter
import com.example.alldoccompose.util.refreshMediaStore
import com.example.alldoccompose.util.states.AllDocumentsExtractionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AllDocumentViewModel(
    private val getAllDocumentsUseCase: AllDocumentsUseCase
) : ViewModel() {

    private var loadingJobDocuments: Job? = null
    private val _documentsState =
        MutableStateFlow<AllDocumentsExtractionState>(AllDocumentsExtractionState.Loading)
    val documentsState: StateFlow<AllDocumentsExtractionState> = _documentsState
    val allDocumentsCache = mutableListOf<AllDocumentEntity>()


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

    fun refreshMedia(
        myContext: Context,
        callback: () -> Unit
    ) {
        viewModelScope.launch {
            documentsStateUpdate()
            getAllDocuments(myContext)
            callback.invoke()
        }
    }

    fun refreshMediaByPath(myContext: Context, path: String, callback: () -> Unit) {
        viewModelScope.launch {
            refreshMediaStore(myContext, path) {
                documentsStateUpdate()
                getAllDocuments(myContext)
                callback.invoke()
            }
        }
    }

    /**
     * Deletes the given file paths (single item or bulk list) from document storage.
     * Removes successfully deleted entries from the in-memory cache and re-emits the updated state.
     * [onResult] is called on the main thread after deletion completes.
     */
    fun deleteFiles(
        paths: List<String>,
        onResult: (DeleteResult) -> Unit = {},
    ) {
        viewModelScope.launch {
            val result = FileDeleter.deleteFiles(paths)
            val deletedSet = result.deletedPaths.toHashSet()

            if (deletedSet.isNotEmpty()) {
                allDocumentsCache.removeAll { it.path in deletedSet }
                val snapshot = allDocumentsCache.toList()
                _documentsState.value = AllDocumentsExtractionState.Complete(
                    documents = snapshot,
                    isEmpty = snapshot.isEmpty(),
                )
            }

            onResult(result)
        }
    }

    fun cancelDocumentsLoading() {
        loadingJobDocuments?.cancel()
        loadingJobDocuments = null
    }

    fun documentsStateUpdate(
        clearCache: Boolean = true,
        newState: AllDocumentsExtractionState = AllDocumentsExtractionState.Loading
    ) {
        if (clearCache) {
            allDocumentsCache.clear()
        }
        _documentsState.value = newState
    }

    fun getAllDocuments(context: Context) {
        if (!isPermissionGranted(context)) {
            _documentsState.value = AllDocumentsExtractionState.Complete(emptyList(), true)
            return
        }

        if (_documentsState.value is AllDocumentsExtractionState.Complete) {
            viewModelScope.launch {
                val snapshot = allDocumentsCache.toList()
                _documentsState.value =
                    AllDocumentsExtractionState.Complete(snapshot, snapshot.isEmpty())
            }
            return
        }

        cancelDocumentsLoading()
        loadingJobDocuments = viewModelScope.launch {
            var lastUpdateTimestamp = 0L

            // Optimization: Create the set on background thread to avoid ANR if cache is already huge
            val existingPaths = withContext(Dispatchers.Default) {
                allDocumentsCache.map { it.path }.toMutableSet()
            }

            getAllDocumentsUseCase(context).onStart {
                if (allDocumentsCache.isNotEmpty()) {
                    val snapshot = allDocumentsCache.toList()
                    _documentsState.value = AllDocumentsExtractionState.Success(snapshot)
                } else {
                    _documentsState.value = AllDocumentsExtractionState.Loading
                }
            }.catch { e ->
                _documentsState.value =
                    AllDocumentsExtractionState.Error(e.message ?: "Unknown error")
            }.onCompletion {
                if (it == null) {
                    val snapshot = allDocumentsCache.toList()
                    _documentsState.value = AllDocumentsExtractionState.Complete(
                        snapshot, snapshot.isEmpty()
                    )
                }
            }.collect { document ->
                if (document == null) {
                    if (allDocumentsCache.isEmpty()) {
                        _documentsState.value =
                            AllDocumentsExtractionState.Complete(emptyList(), true)
                    }
                    return@collect
                }

                if (existingPaths.add(document.path)) {
                    allDocumentsCache.add(document)

                    val currentTime = System.currentTimeMillis()
                    // Throttle updates to every 200ms to keep the UI smooth
                    if (currentTime - lastUpdateTimestamp > 200) {
                        _documentsState.value =
                            AllDocumentsExtractionState.Success(allDocumentsCache.toList())
                        lastUpdateTimestamp = currentTime
                    }
                }
            }
        }
    }
}
