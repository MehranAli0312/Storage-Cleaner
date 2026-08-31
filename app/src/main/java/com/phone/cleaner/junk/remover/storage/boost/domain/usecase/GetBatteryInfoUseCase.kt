package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.BatteryRepository
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
import kotlinx.coroutines.flow.Flow

class GetBatteryInfoUseCase(
    private val repository: BatteryRepository
) {

    operator fun invoke(): Flow<BatteryUiState> {

        return repository
            .observeBattery()
    }

    fun getBatteryCapacity():
            Int {

        return repository
            .getBatteryCapacity()
    }
}