package com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.common.showToast
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPermissionRequest
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationPermissionStep
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet.ExitPopUp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.RateUsDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.SettingDivider
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.SettingGroupCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.SettingItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.SettingSectionLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.SettingToggleItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components.ThemeModeSelector
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.NotificationConsentViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ThemeViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.PRIVACY_POLICY
import com.phone.cleaner.junk.remover.storage.boost.util.contact
import com.phone.cleaner.junk.remover.storage.boost.util.getAppLink
import com.phone.cleaner.junk.remover.storage.boost.util.shareApp
import org.koin.compose.koinInject

@SuppressLint("LocalContextResourcesRead")
@Composable
fun SettingScreen(
    navController: NavHostController,
    themeViewModel: ThemeViewModel = koinInject(),
    notificationViewModel: NotificationConsentViewModel = koinInject(),
) {
    val context = LocalContext.current
    val activity = getActivity()
    val uriHandler = LocalUriHandler.current
    val isDarkTheme = themeViewModel.isDarkTheme

    val sendIntent: Intent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(
            Intent.EXTRA_TEXT, context.shareApp().trimIndent()
        )
        type = "text/plain"
    }

    val shareIntent = Intent.createChooser(sendIntent, stringResource(R.string.app_name))

    val showExitDialog = rememberSaveable {
        mutableStateOf(false)
    }

    ExitPopUp(showExitDialog) {
        showExitDialog.value = false
        activity?.finishAffinity()
    }

    // The switch shows consent AND system permission together, because either one alone
    // would let it sit on while nothing can actually be posted. Turning it on records the
    // consent and then asks for whatever is still missing.
    val notificationsEnabled by notificationViewModel.enabled.collectAsStateWithLifecycle()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        // The result is ignored in favour of re-reading the platform: the dialog reports
        // only the runtime grant, while the switch also depends on the app-info toggle.
        notificationViewModel.refreshPermission()
    }

    // Re-read on every return to the screen: the permission can also be changed from system
    // settings while the app is in the background, and the switch has to follow it back.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationViewModel.refreshPermission()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val rateUsDialog = rememberSaveable {
        mutableStateOf(false)
    }
    var rating by remember { mutableFloatStateOf(0f) }

    RateUsDialog(maxStars = 5, rating = rating, rateUsDialog, onRatingChanged = {
        rating = it
    }, onRatingCallback = {
        if (rating >= 4f) {
            val appLink = context.getAppLink()
            if (appLink.isNotEmpty()) {
                rateUsDialog.value = false
                uriHandler.openUri(appLink)
            }
        } else if (rating > 0f) {
            rateUsDialog.value = false
            context.contact()
        } else {
            context.showToast(context.resources.getString(R.string.please_rate))
        }
    })

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.item_settings),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick {
                        navController.popBackStack()
                    },
                )
            },
            menuItems = {},
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {

            SettingSectionLabel(text = stringResource(R.string.settings_appearance))

            SettingGroupCard {
                ThemeModeSelector(
                    isDarkTheme = isDarkTheme,
                    onThemeSelected = { dark -> themeViewModel.updateDarkTheme(dark) },
                )
            }

            SettingSectionLabel(text = stringResource(R.string.app_notification))

            SettingGroupCard {
                SettingToggleItem(
                    iconRes = R.drawable.ic_notifications,
                    title = stringResource(R.string.settings_notifications),
                    subtitle = stringResource(R.string.settings_notifications_desc),
                    checked = notificationsEnabled,
                    onCheckedChange = { isEnabled ->
                        notificationViewModel.setConsent(isEnabled)
                        if (isEnabled) {
                            when (notificationViewModel.permissionStep()) {
                                NotificationPermissionStep.NONE -> Unit

                                NotificationPermissionStep.SYSTEM_DIALOG -> {
                                    notificationViewModel.markPermissionAsked()
                                    notificationPermissionLauncher.launch(
                                        Manifest.permission.POST_NOTIFICATIONS,
                                    )
                                }

                                // The switch stays off until the user comes back having
                                // granted it; the resume observer is what turns it on.
                                NotificationPermissionStep.APP_SETTINGS ->
                                    NotificationPermissionRequest
                                        .openAppNotificationSettings(context)
                            }
                        }
                    },
                )
            }

            SettingSectionLabel(text = stringResource(R.string.settings_more))

            SettingGroupCard {
                SettingItem(
                    iconRes = R.drawable.ic_language,
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(R.string.settings_language_value),
                    showChevron = true,
                    onClick = {
                        navController.navigate(NavRoute.LanguageScreenRoute.route)
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_rate_us,
                    title = stringResource(R.string.settings_rate_us),
                    subtitle = stringResource(R.string.settings_rate_us_desc),
                    showChevron = true,
                    onClick = {
                        rateUsDialog.value = true
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_privacy_policy,
                    title = stringResource(R.string.settings_privacy_policy),
                    subtitle = stringResource(R.string.settings_privacy_policy_desc),
                    showChevron = true,
                    onClick = {
                        if (PRIVACY_POLICY.isNotEmpty()) {
                            uriHandler.openUri(PRIVACY_POLICY)
                        }
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_share_app,
                    title = stringResource(R.string.settings_share_app),
                    subtitle = stringResource(R.string.settings_share_app_desc),
                    showChevron = true,
                    onClick = {
                        val shareApp = context.shareApp()
                        if (shareApp.isNotEmpty()) {
                            context.startActivity(shareIntent)
                        }
                    },
                )
                SettingDivider()
                SettingItem(
                    iconRes = R.drawable.ic_exit,
                    title = stringResource(R.string.settings_exit),
                    subtitle = stringResource(R.string.settings_exit_desc),
                    showChevron = true,
                    onClick = {
                        showExitDialog.value = true
                    },
                )
            }
        }
    }
}

