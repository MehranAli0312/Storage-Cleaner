package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.BatteryRepository
import com.example.alldoccompose.ui.screens.states.BatteryUiState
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