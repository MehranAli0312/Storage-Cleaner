package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.PhoneApps
import com.example.alldoccompose.domain.usecase.ApkDataScannerUseCase
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ApkDataScannerVM(
    private val apkDataScannerUseCase: ApkDataScannerUseCase
) : ViewModel() {

    private val _apkFiles = MutableStateFlow<List<PhoneApps>>(emptyList())
    val apkFiles: StateFlow<List<PhoneApps>> = _apkFiles.asStateFlow()

    fun scanApkFiles() {
        viewModelScope.launch {
            val files = withContext(Dispatchers.IO) {
                apkDataScannerUseCase.scanApkFiles()
            }

            _apkFiles.value = files
            showLog("ApkDataScanner: result count=${files.size}")
            files.forEach { file ->
                showLog(
                    "ApkFile: ${file.appName} | ${file.sizeKb} KB | " +
                            "installed=${file.installed} | ${file.path}"
                )
            }
        }
    }
}
