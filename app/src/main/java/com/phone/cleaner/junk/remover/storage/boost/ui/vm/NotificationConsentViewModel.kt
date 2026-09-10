package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.CleanerNotificationPoster
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPermissionRequest
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPermissionStep
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationConsentViewModel(
    private val appDataStore: AppDataStore,
    private val scheduler: NotificationScheduler,
    private val poster: CleanerNotificationPoster,
) : ViewModel() {

    val consent: StateFlow<Boolean> = appDataStore.getNotificationsEnabled().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = true,
    )

    private val _systemPermissionGranted = MutableStateFlow(poster.hasSystemPermission())

    val systemPermissionGranted: StateFlow<Boolean> = _systemPermissionGranted.asStateFlow()

    val enabled: StateFlow<Boolean> =
        combine(consent, _systemPermissionGranted) { hasConsent, hasPermission ->
            hasConsent && hasPermission
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = consent.value && _systemPermissionGranted.value,
        )

    val permissionAsked: StateFlow<Boolean> =
        appDataStore.getNotificationPermissionAsked().stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false,
        )

    fun permissionStep(): NotificationPermissionStep = NotificationPermissionRequest.nextStep(
        granted = _systemPermissionGranted.value,
        alreadyAsked = permissionAsked.value,
    )

    suspend fun startupPermissionStep(): NotificationPermissionStep =
        NotificationPermissionRequest.nextStep(
            granted = poster.hasSystemPermission(),
            alreadyAsked = appDataStore.getNotificationPermissionAsked().first(),
        )

    fun setConsent(isEnabled: Boolean) {
        viewModelScope.launch {
            appDataStore.setNotificationsEnabled(isEnabled)
            when {
                !isEnabled -> scheduler.cancel()
                _systemPermissionGranted.value -> scheduler.onEnabled()
                else -> Unit
            }
        }
    }

    fun refreshPermission() {
        val wasGranted = _systemPermissionGranted.value
        val granted = poster.hasSystemPermission()
        _systemPermissionGranted.value = granted

        if (granted && !wasGranted && consent.value) {
            viewModelScope.launch { scheduler.onEnabled() }
        }
    }

    fun markPermissionAsked() {
        viewModelScope.launch { appDataStore.setNotificationPermissionAsked(true) }
    }
}
