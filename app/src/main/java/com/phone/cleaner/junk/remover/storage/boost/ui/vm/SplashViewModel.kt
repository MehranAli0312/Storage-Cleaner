package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.SplashStatusUseCase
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