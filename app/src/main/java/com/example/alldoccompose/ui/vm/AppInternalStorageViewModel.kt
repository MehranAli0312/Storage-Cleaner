package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.JunkFile
import com.example.alldoccompose.domain.usecase.AppInternalStorageUseCase
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppInternalStorageViewModel(
    private val appInternalStorageUseCase: AppInternalStorageUseCase
) : ViewModel() {

    private val _appInternalStorageFiles = MutableStateFlow<List<JunkFile>>(emptyList())
    val appInternalStorageFiles: StateFlow<List<JunkFile>> = _appInternalStorageFiles.asStateFlow()

    fun scanAppInternalStorage() {
        viewModelScope.launch {
            val files = withContext(Dispatchers.IO) {
                appInternalStorageUseCase.scanAppInternalStorage()
            }

            _appInternalStorageFiles.value = files
            showLog("AppInternalStorageViewModel: result count=${files.size}")
            files.forEach { file ->
                showLog("AppInternalStorageFile: ${file.name} | ${file.sizeBytes} bytes | ${file.path}")
            }
        }
    }
}
