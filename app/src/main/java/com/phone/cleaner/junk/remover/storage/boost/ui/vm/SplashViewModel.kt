package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.SplashStatusUseCase

class SplashViewModel(private val getSplashStatusUseCase: SplashStatusUseCase) :
    ViewModel() {


    suspend fun getSplashStatus() = getSplashStatusUseCase.getSplashStatus()

    // Suspends until stored: callers navigate away right after, which clears this ViewModel's scope.
    suspend fun writeSplashStatus() = getSplashStatusUseCase.writeSplashStatus()

}