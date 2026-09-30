package com.phone.cleaner.junk.remover.storage.boost.permission.storage

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.ads.rememberMissedSplashAd
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.permission.StoragePermissionCompat
import com.phone.cleaner.junk.remover.storage.boost.permission.storage.components.StoragePermissionContent
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.onboard.components.OnboardBackdrop
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.splash.goToHome
import org.koin.compose.koinInject

@Composable
fun StoragePermissionScreen(
    navController: NavHostController,
    permissionManager: AppPermissionManager = koinInject(),
) {
    val context = LocalContext.current
    val activity = getActivity()
    var legacyRequestAttempted by rememberSaveable { mutableStateOf(false) }
    val missedSplashAd = rememberMissedSplashAd()

    fun goToDashboard() {
        missedSplashAd.showThen { goToHome(navController) }
    }

    fun continueIfGranted(): Boolean {
        permissionManager.refresh()
        val granted = StoragePermissionCompat.hasStorageAccess(context)
        if (granted) goToDashboard()
        return granted
    }

    val legacyStorageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        legacyRequestAttempted = true
        continueIfGranted()
    }

    LifecycleResumeEffect(Unit) {
        continueIfGranted()
        onPauseOrDispose { }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        OnboardBackdrop(modifier = Modifier.fillMaxSize())
        StoragePermissionContent(
            onSkipClick = ::goToDashboard,
            onContinueClick = {
                if (continueIfGranted()) return@StoragePermissionContent
                val shouldRequestRuntime = Build.VERSION.SDK_INT < Build.VERSION_CODES.R &&
                    activity != null &&
                    AppPermissionChecker.shouldRequestLegacyStorageRuntime(
                        activity = activity,
                        hasAttemptedRequest = legacyRequestAttempted,
                    )
                if (shouldRequestRuntime) {
                    legacyStorageLauncher.launch(StoragePermissionCompat.legacyStoragePermissions)
                } else {
                    permissionManager.openPermissionSettings(context, AppPermission.AllFilesAccess)
                }
            },
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding(),
        )
    }
}
