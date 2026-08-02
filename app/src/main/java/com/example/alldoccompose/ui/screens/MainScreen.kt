package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import com.example.alldoccompose.ui.common.DarkStatusBarContent
import com.example.alldoccompose.ui.common.LightStatusBarContent
import com.example.alldoccompose.ui.graph.AppNavGraph
import com.example.alldoccompose.ui.theme.MyAppTheme
import com.example.alldoccompose.ui.vm.LanguageViewModel
import com.example.alldoccompose.ui.vm.ThemeViewModel
import com.example.common.showLog
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun MainScreen(
    languageChangeViewModel: LanguageViewModel = koinInject(),
    themeViewModel: ThemeViewModel = koinInject()
) {
    themeViewModel.loadTheme()
    val isDarkTheme = themeViewModel.isDarkTheme

    if (isDarkTheme) {
        LightStatusBarContent()
    } else {
        DarkStatusBarContent()
    }

    MyAppTheme(darkTheme = isDarkTheme) {

        val context = LocalContext.current
        val currentLanguageCode = languageChangeViewModel.currentLanguageCode
        val isLanguageLoaded = languageChangeViewModel.isLanguageLoaded

        if (isLanguageLoaded) {
            // Apply language synchronously before composing the navigation graph
            androidx.compose.runtime.remember(currentLanguageCode) {
                if (currentLanguageCode.isNotBlank()) {
                    languageChangeViewModel.applyLanguage(context, currentLanguageCode)
                }
                true
            }

            val navParentController = rememberNavController()
            Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                AppNavGraph(
                    navParentController = navParentController
                )
            }
        } else {
            // Placeholder background to match Splash Screen gradient while loading settings
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                com.example.alldoccompose.ui.theme.AppMainColor,
                                com.example.alldoccompose.ui.theme.AppSecondaryColor
                            )
                        )
                    )
            )
        }
    }
}
