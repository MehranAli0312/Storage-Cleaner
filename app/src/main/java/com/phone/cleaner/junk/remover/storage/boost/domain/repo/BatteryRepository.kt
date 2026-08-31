package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryUiState
import kotlinx.coroutines.flow.Flow

interface BatteryRepository {

    fun observeBattery():
            Flow<BatteryUiState>

    fun getBatteryCapacity(): Int
}