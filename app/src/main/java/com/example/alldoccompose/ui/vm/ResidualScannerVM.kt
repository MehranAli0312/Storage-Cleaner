package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.ResidualFile
import com.example.alldoccompose.domain.usecase.ResidualScannerUseCase
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResidualScannerVM(
    private val residualScannerUseCase: ResidualScannerUseCase
) : ViewModel() {

    private val _residualFiles = MutableStateFlow<List<ResidualFile>>(emptyList())
    val residualFiles: StateFlow<List<ResidualFile>> = _residualFiles.asStateFlow()

    fun scanResidualFiles() {
        viewModelScope.launch {

            val files = withContext(Dispatchers.IO) {
                residualScannerUseCase.scanResidualFiles()
            }

            _residualFiles.value = files
            showLog("ResidualScanner: result count=${files.size}")
            files.forEach { file ->
                showLog("ResidualFile: ${file.name} | ${file.sizeBytes} bytes | ${file.path}")
            }
        }
    }
}
