package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.usecase.SplashStatusUseCase
import kotlinx.coroutines.launch

class SplashViewModel(private val getSplashStatusUseCase: SplashStatusUseCase) :
    ViewModel() {


    suspend fun getSplashStatus() = getSplashStatusUseCase.getSplashStatus()

    fun writeSplashStatus() {
        viewModelScope.launch {
            getSplashStatusUseCase.writeSplashStatus()
        }
    }

}