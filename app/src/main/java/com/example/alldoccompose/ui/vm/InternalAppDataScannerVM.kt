package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.ResidualFile
import com.example.alldoccompose.domain.usecase.InternalAppDataScannerUseCase
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InternalAppDataScannerVM(
    private val internalAppDataScannerUseCase: InternalAppDataScannerUseCase
) : ViewModel() {

    private val _internalAppDataFiles = MutableStateFlow<List<ResidualFile>>(emptyList())
    val internalAppDataFiles: StateFlow<List<ResidualFile>> = _internalAppDataFiles.asStateFlow()

    fun scanInternalAppData() {
        viewModelScope.launch {
            val files = withContext(Dispatchers.IO) {
                internalAppDataScannerUseCase.scanInternalAppData()
            }

            _internalAppDataFiles.value = files
            showLog("InternalAppDataScanner: result count=${files.size}")
            files.forEach { file ->
                showLog("InternalAppDataFile: ${file.name} | ${file.sizeBytes} bytes | ${file.path}")
            }
        }
    }
}
