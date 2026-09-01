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

/**
 * Whether this device gets daily notifications, and the two separate facts that decide it.
 *
 * [consent] is the user's own choice and defaults to on, so nobody has to go and find the
 * switch. [systemPermissionGranted] is what the platform allows, and on Android 13 it is
 * *denied* on a fresh install. Neither one alone is the answer, which is why the switch
 * reads [enabled] — both together. A switch showing on while the platform is blocking every
 * post is the kind of thing that reaches the Play Store as "I enabled it and nothing
 * happens".
 *
 * Shared between the dashboard and Settings: it is a Koin `single`, so the permission granted
 * from the one-time ask on the dashboard is already reflected when Settings is opened later.
 */
class NotificationConsentViewModel(
    private val appDataStore: AppDataStore,
    private val scheduler: NotificationScheduler,
    private val poster: CleanerNotificationPoster,
) : ViewModel() {

    /** The recorded choice, on until the user turns it off. */
    val consent: StateFlow<Boolean> = appDataStore.getNotificationsEnabled().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = true,
    )

    private val _systemPermissionGranted = MutableStateFlow(poster.hasSystemPermission())

    val systemPermissionGranted: StateFlow<Boolean> = _systemPermissionGranted.asStateFlow()

    /**
     * What the switch shows, and the only honest reading of "are notifications on".
     *
     * Read eagerly from both current values rather than seeded with a guess, so the switch
     * is in its final position on the first frame instead of snapping across after one.
     */
    val enabled: StateFlow<Boolean> =
        combine(consent, _systemPermissionGranted) { hasConsent, hasPermission ->
            hasConsent && hasPermission
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = consent.value && _systemPermissionGranted.value,
        )

    /**
     * Whether the one-shot system dialog has been raised.
     *
     * Android allows it once per install. After a refusal a second request does nothing and
     * reports nothing, so everything afterwards has to route to system settings instead.
     */
    val permissionAsked: StateFlow<Boolean> =
        appDataStore.getNotificationPermissionAsked().stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = false,
        )

    /** What asking would do right now: nothing, the dialog, or the settings page. */
    fun permissionStep(): NotificationPermissionStep = NotificationPermissionRequest.nextStep(
        granted = _systemPermissionGranted.value,
        alreadyAsked = permissionAsked.value,
    )

    /**
     * The same question, but safe to ask the instant a screen appears.
     *
     * [permissionAsked] is seeded with `false` and only becomes true once the store has been
     * read, so a check that runs on the first frame would see "never asked" on a device that
     * has already answered. This reads the stored value instead of the seeded one, which
     * matters exactly once — the startup ask — and nowhere else.
     */
    suspend fun startupPermissionStep(): NotificationPermissionStep =
        NotificationPermissionRequest.nextStep(
            granted = poster.hasSystemPermission(),
            alreadyAsked = appDataStore.getNotificationPermissionAsked().first(),
        )

    /**
     * The switch moved.
     *
     * Turning it on records consent whether or not the permission follows — the choice is
     * the user's and it should survive a refused dialog, so that granting the permission
     * later brings notifications back without a second visit to this screen. Work is only
     * scheduled once the platform will actually allow a post.
     */
    fun setConsent(isEnabled: Boolean) {
        viewModelScope.launch {
            appDataStore.setNotificationsEnabled(isEnabled)
            when {
                !isEnabled -> scheduler.cancel()
                _systemPermissionGranted.value -> scheduler.onEnabled()
                else -> Unit // Waiting on the permission; refreshPermission schedules it.
            }
        }
    }

    /**
     * Re-reads the platform state and starts the work if that is what just changed.
     *
     * Called on every resume and after the dialog closes, because the permission can also
     * be changed from system settings while the app is in the background. Only the
     * transition into granted schedules anything: rescheduling on every resume would move
     * the slot each time the user glanced at the screen.
     */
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
