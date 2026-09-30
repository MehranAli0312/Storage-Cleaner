package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.DeleteFilesUseCase
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.WhatsAppMediaUseCase
import com.phone.cleaner.junk.remover.storage.boost.util.states.WhatsAppMediaLoadingState
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WhatsAppMediaVM(
    private val whatsAppMediaUseCase: WhatsAppMediaUseCase,
    private val deleteFilesUseCase: DeleteFilesUseCase,
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    val selectedPaths = SnapshotStateSet<String>()

    private var loadingImagesJob: Job? = null
    private val _imagesState =
        MutableStateFlow<WhatsAppMediaLoadingState>(WhatsAppMediaLoadingState.Idle)
    val imagesState: StateFlow<WhatsAppMediaLoadingState> = _imagesState
    val receivedImagesCache = mutableListOf<WhatsAppMediaEntity>()
    val sentImagesCache = mutableListOf<WhatsAppMediaEntity>()

    private var loadingAudiosJob: Job? = null
    private val _audiosState =
        MutableStateFlow<WhatsAppMediaLoadingState>(WhatsAppMediaLoadingState.Idle)
    val audiosState: StateFlow<WhatsAppMediaLoadingState> = _audiosState
    val receivedAudiosCache = mutableListOf<WhatsAppMediaEntity>()
    val sentAudiosCache = mutableListOf<WhatsAppMediaEntity>()

    private var loadingVideosJob: Job? = null
    private val _videosState =
        MutableStateFlow<WhatsAppMediaLoadingState>(WhatsAppMediaLoadingState.Idle)
    val videosState: StateFlow<WhatsAppMediaLoadingState> = _videosState
    val receivedVideosCache = mutableListOf<WhatsAppMediaEntity>()
    val sentVideosCache = mutableListOf<WhatsAppMediaEntity>()

    private var loadingDocumentsJob: Job? = null
    private val _documentsState =
        MutableStateFlow<WhatsAppMediaLoadingState>(WhatsAppMediaLoadingState.Idle)
    val documentsState: StateFlow<WhatsAppMediaLoadingState> = _documentsState
    val receivedDocumentsCache = mutableListOf<WhatsAppMediaEntity>()
    val sentDocumentsCache = mutableListOf<WhatsAppMediaEntity>()

    fun cancelImagesLoading() {
        loadingImagesJob?.cancel()
        loadingImagesJob = null
    }

    fun loadImages(context: Context) {
        if (!isPermissionGranted(context)) {
            _imagesState.value = WhatsAppMediaLoadingState.Complete(
                isReceivedEmpty = true,
                isSentEmpty = true
            )
            return
        }

        cancelImagesLoading()
        loadingImagesJob = viewModelScope.launch {
            var lastUpdateTimestamp = 0L

            val existingPaths = withContext(Dispatchers.Default) {
                (receivedImagesCache + sentImagesCache).map { it.path }.toMutableSet()
            }

            whatsAppMediaUseCase.getImages()
                .onStart {
                    if (receivedImagesCache.isNotEmpty() || sentImagesCache.isNotEmpty()) {
                        _imagesState.value = WhatsAppMediaLoadingState.Success(
                            received = receivedImagesCache.toList(),
                            sent = sentImagesCache.toList()
                        )
                    } else {
                        _imagesState.value = WhatsAppMediaLoadingState.Loading
                    }
                }
                .catch { e ->
                    _imagesState.value =
                        WhatsAppMediaLoadingState.Error(e.message ?: "Unknown error")
                }
                .onCompletion {
                    if (it == null) {
                        val received = receivedImagesCache.toList()
                        val sent = sentImagesCache.toList()
                        _imagesState.value = WhatsAppMediaLoadingState.Complete(
                            received = received,
                            sent = sent,
                            isReceivedEmpty = received.isEmpty(),
                            isSentEmpty = sent.isEmpty()
                        )
                    }
                }
                .collect { entity ->
                    if (existingPaths.add(entity.path)) {
                        if (entity.isSent) {
                            sentImagesCache.add(entity)
                        } else {
                            receivedImagesCache.add(entity)
                        }

                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastUpdateTimestamp > 200) {
                            _imagesState.value = WhatsAppMediaLoadingState.Success(
                                received = receivedImagesCache.toList(),
                                sent = sentImagesCache.toList()
                            )
                            lastUpdateTimestamp = currentTime
                        }
                    }
                }
        }
    }

    fun cancelAudiosLoading() {
        loadingAudiosJob?.cancel()
        loadingAudiosJob = null
    }

    fun loadAudios(context: Context) {
        if (!isPermissionGranted(context)) {
            _audiosState.value = WhatsAppMediaLoadingState.Complete(
                isReceivedEmpty = true,
                isSentEmpty = true
            )
            return
        }

        cancelAudiosLoading()
        loadingAudiosJob = viewModelScope.launch {
            var lastUpdateTimestamp = 0L

            val existingPaths = withContext(Dispatchers.Default) {
                (receivedAudiosCache + sentAudiosCache).map { it.path }.toMutableSet()
            }

            whatsAppMediaUseCase.getAudios()
                .onStart {
                    if (receivedAudiosCache.isNotEmpty() || sentAudiosCache.isNotEmpty()) {
                        _audiosState.value = WhatsAppMediaLoadingState.Success(
                            received = receivedAudiosCache.toList(),
                            sent = sentAudiosCache.toList()
                        )
                    } else {
                        _audiosState.value = WhatsAppMediaLoadingState.Loading
                    }
                }
                .catch { e ->
                    _audiosState.value =
                        WhatsAppMediaLoadingState.Error(e.message ?: "Unknown error")
                }
                .onCompletion {
                    if (it == null) {
                        val received = receivedAudiosCache.toList()
                        val sent = sentAudiosCache.toList()
                        _audiosState.value = WhatsAppMediaLoadingState.Complete(
                            received = received,
                            sent = sent,
                            isReceivedEmpty = received.isEmpty(),
                            isSentEmpty = sent.isEmpty()
                        )
                    }
                }
                .collect { entity ->
                    if (existingPaths.add(entity.path)) {
                        if (entity.isSent) {
                            sentAudiosCache.add(entity)
                        } else {
                            receivedAudiosCache.add(entity)
                        }

                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastUpdateTimestamp > 200) {
                            _audiosState.value = WhatsAppMediaLoadingState.Success(
                                received = receivedAudiosCache.toList(),
                                sent = sentAudiosCache.toList()
                            )
                            lastUpdateTimestamp = currentTime
                        }
                    }
                }
        }
    }

    fun cancelVideosLoading() {
        loadingVideosJob?.cancel()
        loadingVideosJob = null
    }

    fun loadVideos(context: Context) {
        if (!isPermissionGranted(context)) {
            _videosState.value = WhatsAppMediaLoadingState.Complete(
                isReceivedEmpty = true,
                isSentEmpty = true
            )
            return
        }

        cancelVideosLoading()
        loadingVideosJob = viewModelScope.launch {
            var lastUpdateTimestamp = 0L

            val existingPaths = withContext(Dispatchers.Default) {
                (receivedVideosCache + sentVideosCache).map { it.path }.toMutableSet()
            }

            whatsAppMediaUseCase.getVideos()
                .onStart {
                    if (receivedVideosCache.isNotEmpty() || sentVideosCache.isNotEmpty()) {
                        _videosState.value = WhatsAppMediaLoadingState.Success(
                            received = receivedVideosCache.toList(),
                            sent = sentVideosCache.toList()
                        )
                    } else {
                        _videosState.value = WhatsAppMediaLoadingState.Loading
                    }
                }
                .catch { e ->
                    _videosState.value =
                        WhatsAppMediaLoadingState.Error(e.message ?: "Unknown error")
                }
                .onCompletion {
                    if (it == null) {
                        val received = receivedVideosCache.toList()
                        val sent = sentVideosCache.toList()
                        _videosState.value = WhatsAppMediaLoadingState.Complete(
                            received = received,
                            sent = sent,
                            isReceivedEmpty = received.isEmpty(),
                            isSentEmpty = sent.isEmpty()
                        )
                    }
                }
                .collect { entity ->
                    if (existingPaths.add(entity.path)) {
                        if (entity.isSent) {
                            sentVideosCache.add(entity)
                        } else {
                            receivedVideosCache.add(entity)
                        }

                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastUpdateTimestamp > 200) {
                            _videosState.value = WhatsAppMediaLoadingState.Success(
                                received = receivedVideosCache.toList(),
                                sent = sentVideosCache.toList()
                            )
                            lastUpdateTimestamp = currentTime
                        }
                    }
                }
        }
    }

    fun cancelDocumentsLoading() {
        loadingDocumentsJob?.cancel()
        loadingDocumentsJob = null
    }

    fun loadDocuments(context: Context) {
        if (!isPermissionGranted(context)) {
            _documentsState.value = WhatsAppMediaLoadingState.Complete(
                isReceivedEmpty = true,
                isSentEmpty = true
            )
            return
        }

        cancelDocumentsLoading()
        loadingDocumentsJob = viewModelScope.launch {
            var lastUpdateTimestamp = 0L

            val existingPaths = withContext(Dispatchers.Default) {
                (receivedDocumentsCache + sentDocumentsCache).map { it.path }.toMutableSet()
            }

            whatsAppMediaUseCase.getDocuments()
                .onStart {
                    if (receivedDocumentsCache.isNotEmpty() || sentDocumentsCache.isNotEmpty()) {
                        _documentsState.value = WhatsAppMediaLoadingState.Success(
                            received = receivedDocumentsCache.toList(),
                            sent = sentDocumentsCache.toList()
                        )
                    } else {
                        _documentsState.value = WhatsAppMediaLoadingState.Loading
                    }
                }
                .catch { e ->
                    _documentsState.value =
                        WhatsAppMediaLoadingState.Error(e.message ?: "Unknown error")
                }
                .onCompletion {
                    if (it == null) {
                        val received = receivedDocumentsCache.toList()
                        val sent = sentDocumentsCache.toList()
                        _documentsState.value = WhatsAppMediaLoadingState.Complete(
                            received = received,
                            sent = sent,
                            isReceivedEmpty = received.isEmpty(),
                            isSentEmpty = sent.isEmpty()
                        )
                    }
                }
                .collect { entity ->
                    if (existingPaths.add(entity.path)) {
                        if (entity.isSent) {
                            sentDocumentsCache.add(entity)
                        } else {
                            receivedDocumentsCache.add(entity)
                        }

                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastUpdateTimestamp > 200) {
                            _documentsState.value = WhatsAppMediaLoadingState.Success(
                                received = receivedDocumentsCache.toList(),
                                sent = sentDocumentsCache.toList()
                            )
                            lastUpdateTimestamp = currentTime
                        }
                    }
                }
        }
    }

    fun deleteFiles(paths: List<String>): Boolean =
        cleanerSession.start(CleanerOperationKind.WHATSAPP_MEDIA, paths.size) { onProgress ->
            val result = deleteFilesUseCase(paths, onProgress)
            val deletedSet = result.deletedPaths.toHashSet()

            receivedImagesCache.removeAll { it.path in deletedSet }
            sentImagesCache.removeAll { it.path in deletedSet }
            receivedVideosCache.removeAll { it.path in deletedSet }
            sentVideosCache.removeAll { it.path in deletedSet }
            receivedAudiosCache.removeAll { it.path in deletedSet }
            sentAudiosCache.removeAll { it.path in deletedSet }
            receivedDocumentsCache.removeAll { it.path in deletedSet }
            sentDocumentsCache.removeAll { it.path in deletedSet }

            if (deletedSet.isNotEmpty()) {
                _imagesState.value = WhatsAppMediaLoadingState.Complete(
                    received = receivedImagesCache.toList(),
                    sent = sentImagesCache.toList(),
                )
                _videosState.value = WhatsAppMediaLoadingState.Complete(
                    received = receivedVideosCache.toList(),
                    sent = sentVideosCache.toList(),
                )
                _audiosState.value = WhatsAppMediaLoadingState.Complete(
                    received = receivedAudiosCache.toList(),
                    sent = sentAudiosCache.toList(),
                )
                _documentsState.value = WhatsAppMediaLoadingState.Complete(
                    received = receivedDocumentsCache.toList(),
                    sent = sentDocumentsCache.toList(),
                )
            }

            result.toCleanResult()
        }

    fun isPermissionGranted(context: Context): Boolean {
        return StoragePermissionCompat.hasStorageAccess(context)
    }
}
