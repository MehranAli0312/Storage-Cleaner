package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.data.local.MediaLibraryVersionTracker
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaLibraryKind
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.AllDocumentsUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DeleteFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.util.states.AllDocumentsExtractionState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AllDocumentViewModel(
    private val getAllDocumentsUseCase: AllDocumentsUseCase,
    private val mediaLibraryVersionTracker: MediaLibraryVersionTracker,
    private val deleteFilesUseCase: DeleteFilesUseCase,
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    private var loadingJobDocuments: Job? = null

    private val _documentsState =
        MutableStateFlow<AllDocumentsExtractionState>(AllDocumentsExtractionState.Loading)
    val documentsState: StateFlow<AllDocumentsExtractionState> = _documentsState.asStateFlow()

    private val allDocumentsCache = mutableListOf<AllDocumentEntity>()

    private var scannedVersion: Long? = null

    fun isPermissionGranted(activity: Context): Boolean {
        return StoragePermissionCompat.hasStorageAccess(activity)
    }

    fun deleteFiles(paths: List<String>): Boolean =
        cleanerSession.start(CleanerOperationKind.FILES, paths.size) { onProgress ->
            val result = deleteFilesUseCase(paths, onProgress)
            val deletedSet = result.deletedPaths.toHashSet()

            if (deletedSet.isNotEmpty()) {
                allDocumentsCache.removeAll { it.path in deletedSet }
                publishCachedDocuments()
            }

            result.toCleanResult()
        }

    fun cancelDocumentsLoading() {
        loadingJobDocuments?.cancel()
        loadingJobDocuments = null
    }

    fun getAllDocuments(context: Context) {
        if (!isPermissionGranted(context)) {
            _documentsState.value = AllDocumentsExtractionState.PermissionRequired
            return
        }

        val currentVersion = mediaLibraryVersionTracker.version(MediaLibraryKind.FILES)
        val isStale = scannedVersion != currentVersion
        if (!isStale && _documentsState.value is AllDocumentsExtractionState.Complete) return

        cancelDocumentsLoading()
        loadingJobDocuments = viewModelScope.launch {
            if (allDocumentsCache.isEmpty()) {
                _documentsState.value = AllDocumentsExtractionState.Loading
            }

            runCatching { getAllDocumentsUseCase() }
                .onSuccess { documents ->
                    scannedVersion = currentVersion
                    allDocumentsCache.clear()
                    allDocumentsCache.addAll(documents)
                    publishCachedDocuments()
                }
                .onFailure { error ->
                    if (error is CancellationException) throw error
                    _documentsState.value = AllDocumentsExtractionState.Error(
                        error.message ?: "Something went wrong",
                    )
                }
        }
    }

    private fun publishCachedDocuments() {
        val snapshot = allDocumentsCache.toList()
        _documentsState.value =
            AllDocumentsExtractionState.Complete(snapshot, snapshot.isEmpty())
    }
}
