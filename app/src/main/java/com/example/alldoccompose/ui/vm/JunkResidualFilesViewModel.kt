package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.models.JunkFile
import com.example.alldoccompose.domain.usecase.JunkResidualFilesUseCase
import com.example.common.showLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class JunkResidualFilesViewModel(
    private val junkResidualFilesUseCase: JunkResidualFilesUseCase
) : ViewModel() {

    private val _junkResidualFiles = MutableStateFlow<List<JunkFile>>(emptyList())
    val junkResidualFiles: StateFlow<List<JunkFile>> = _junkResidualFiles.asStateFlow()

    fun scanJunkResidualFiles() {
        viewModelScope.launch {

            val files = withContext(Dispatchers.IO) {
                junkResidualFilesUseCase.scanJunkResidualFiles()
            }

            _junkResidualFiles.value = files
            showLog("JunkResidualFilesViewModel: result count=${files.size}")
            files.forEach { file ->
                showLog("JunkFile: ${file.name} | ${file.sizeBytes} bytes | ${file.path}")
            }
        }
    }
}
