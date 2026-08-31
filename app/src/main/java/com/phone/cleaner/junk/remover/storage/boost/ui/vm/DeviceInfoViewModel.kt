package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkThroughput
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProcessorLoad
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoTab
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.DeviceInfoUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.NetworkThroughputUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.ProcessorLoadUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Loads each tab's information the first time that tab is opened, and keeps only the
 * visible tab's live readings running.
 *
 * Three of the six tabs watch something that changes — CPU load, battery, traffic — and
 * each costs a sample a second. Running all three while one is on screen would spend that
 * on data nobody is looking at, so the sampling job follows the selection.
 */
class DeviceInfoViewModel(
    private val getDeviceInfoUseCase: GetDeviceInfoUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeviceInfoUiState())
    val uiState = _uiState.asStateFlow()

    /** Tabs whose one-off read has already been started, so it is not repeated. */
    private val loadedTabs = mutableSetOf<DeviceInfoTab>()

    /** The live readings of the tab on screen; replaced whenever the selection changes. */
    private var liveJob: Job? = null

    private var selectedTab: DeviceInfoTab? = null

    fun selectTab(tab: DeviceInfoTab) {
        if (tab == selectedTab) return
        selectedTab = tab

        loadSpecs(tab)
        startLiveReadings(tab)
    }

    /**
     * Re-reads what the user may have changed elsewhere and come back to.
     *
     * Brightness, screen timeout and the current network are all changed from Settings or
     * the notification shade, so the values on screen can be stale by the time the user
     * returns to the app.
     */
    fun refresh() {
        val tab = selectedTab ?: return
        if (tab != DeviceInfoTab.DISPLAY && tab != DeviceInfoTab.NETWORK) return

        loadedTabs.remove(tab)
        loadSpecs(tab)
    }

    override fun onCleared() {
        liveJob?.cancel()
        super.onCleared()
    }

    private fun loadSpecs(tab: DeviceInfoTab) {
        if (!loadedTabs.add(tab)) return

        viewModelScope.launch {
            when (tab) {
                DeviceInfoTab.DEVICE -> {
                    val content = read { getDeviceInfoUseCase.deviceSpecs() }
                    _uiState.update { it.copy(device = content) }
                }

                DeviceInfoTab.PROCESSOR -> {
                    val content = read { getDeviceInfoUseCase.processorSpecs() }
                    _uiState.update { it.copy(processor = content) }
                }

                DeviceInfoTab.CAMERA -> {
                    val content = read {
                        getDeviceInfoUseCase.cameraSpecs().takeIf { specs -> specs.isNotEmpty() }
                    }
                    _uiState.update { it.copy(cameras = content) }
                }

                DeviceInfoTab.DISPLAY -> {
                    val content = read { getDeviceInfoUseCase.displaySpecs() }
                    _uiState.update { it.copy(display = content) }
                }

                DeviceInfoTab.NETWORK -> {
                    val content = read { getDeviceInfoUseCase.networkSpecs() }
                    _uiState.update { it.copy(network = content) }
                }

                // Battery has nothing fixed to read: every value it shows is live.
                DeviceInfoTab.BATTERY -> Unit
            }
        }
    }

    private fun startLiveReadings(tab: DeviceInfoTab) {
        liveJob?.cancel()

        liveJob = when (tab) {
            DeviceInfoTab.PROCESSOR -> viewModelScope.launch { observeProcessorLoad() }
            DeviceInfoTab.BATTERY -> viewModelScope.launch { observeBattery() }
            DeviceInfoTab.NETWORK -> viewModelScope.launch { observeNetwork() }
            else -> null
        }
    }

    private suspend fun observeProcessorLoad() {
        getDeviceInfoUseCase.processorLoad().collect { load -> publish(load) }
    }

    private suspend fun observeBattery() {
        getDeviceInfoUseCase.batterySpecs().collect { specs ->
            _uiState.update { it.copy(battery = DeviceInfoContent.Ready(specs)) }
        }
    }

    /**
     * Traffic every second, and the link itself every few.
     *
     * The link description is a heavier read than the byte counters and changes far less
     * often, so it is refreshed on its own slower beat rather than with every sample.
     */
    private suspend fun observeNetwork() = coroutineScope {
        launch {
            while (true) {
                delay(NETWORK_SPECS_REFRESH_MS)
                val content = read { getDeviceInfoUseCase.networkSpecs() }
                _uiState.update { it.copy(network = content) }
            }
        }

        getDeviceInfoUseCase.networkThroughput().collect { throughput -> publish(throughput) }
    }

    private fun publish(load: ProcessorLoad) {
        _uiState.update { state ->
            val samples = state.processorLoad.frequencySamplesKHz
                .appendSample(load.currentFrequencyKHz ?: 0L)

            state.copy(
                processorLoad = ProcessorLoadUiState(
                    utilizationPercent = load.utilizationPercent,
                    currentFrequencyKHz = load.currentFrequencyKHz,
                    frequencySamplesKHz = samples,
                ),
            )
        }
    }

    private fun publish(throughput: NetworkThroughput) {
        _uiState.update { state ->
            state.copy(
                networkThroughput = NetworkThroughputUiState(
                    receivedBytesPerSecond = throughput.receivedBytesPerSecond,
                    sentBytesPerSecond = throughput.sentBytesPerSecond,
                    receivedSamples = state.networkThroughput.receivedSamples
                        .appendSample(throughput.receivedBytesPerSecond),
                    sentSamples = state.networkThroughput.sentSamples
                        .appendSample(throughput.sentBytesPerSecond),
                ),
            )
        }
    }

    /** Keeps the series to the span the chart draws, dropping the oldest reading. */
    private fun List<Long>.appendSample(sample: Long): List<Long> =
        (this + sample).takeLast(DeviceInfoUiState.CHART_SAMPLE_COUNT)

    /**
     * A read that the platform is allowed to refuse.
     *
     * Anything the device declines to describe — no camera, an unreadable `/proc` — comes
     * back as unavailable, which the tab renders as such instead of as an empty card.
     */
    private suspend fun <T : Any> read(block: suspend () -> T?): DeviceInfoContent<T> =
        runCatching { block() }
            .fold(
                onSuccess = { value ->
                    if (value == null) {
                        DeviceInfoContent.Unavailable
                    } else {
                        DeviceInfoContent.Ready(value)
                    }
                },
                onFailure = { throwable ->
                    if (throwable is CancellationException) throw throwable
                    DeviceInfoContent.Unavailable
                },
            )

    private companion object {

        /** How often the Network tab re-reads the link while it is on screen. */
        const val NETWORK_SPECS_REFRESH_MS = 5_000L
    }
}
