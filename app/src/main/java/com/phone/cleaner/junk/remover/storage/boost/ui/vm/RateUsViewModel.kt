package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RateUsOutcome
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.RateUsUseCase
import kotlinx.coroutines.launch

class RateUsViewModel(private val rateUsUseCase: RateUsUseCase) : ViewModel() {

    suspend fun shouldPrompt(cleanedItems: Int, freedBytes: Long): Boolean =
        rateUsUseCase.shouldPrompt(cleanedItems, freedBytes)

    fun markPrompted() {
        viewModelScope.launch { rateUsUseCase.markPrompted() }
    }

    fun submitRating(rating: Float): RateUsOutcome {
        val outcome = rateUsUseCase.outcomeFor(rating)
        if (outcome != RateUsOutcome.NotRated) {
            viewModelScope.launch { rateUsUseCase.markSubmitted() }
        }
        return outcome
    }
}
