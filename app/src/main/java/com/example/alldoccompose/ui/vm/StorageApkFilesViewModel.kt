package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.domain.usecase.StorageApkFilesUseCase
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class StorageApkFilesViewModel(
    private val storageApkFilesUseCase: StorageApkFilesUseCase
) : ViewModel() {

    private val _apkFiles = MutableStateFlow<List<AppInfo>>(emptyList())
    val apkFiles: StateFlow<List<AppInfo>> = _apkFiles.asStateFlow()

    fun scanStorageApkFiles() {
        viewModelScope.launch {
            val files = withContext(Dispatchers.IO) {
                storageApkFilesUseCase.scanStorageApkFiles()
            }

            _apkFiles.value = files
            showLog("StorageApkFilesViewModel: result count=${files.size}")
            files.forEach { file ->
                showLog(
                    "ApkFile: ${file.appName} | ${file.sizeKb} KB | " +
                            "installed=${file.installed} | ${file.path}"
                )
            }
        }
    }
}
