package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.ui.screens.states.BatteryUiState
import kotlinx.coroutines.flow.Flow

interface BatteryRepository {

    fun observeBattery():
            Flow<BatteryUiState>

    fun getBatteryCapacity(): Int
}