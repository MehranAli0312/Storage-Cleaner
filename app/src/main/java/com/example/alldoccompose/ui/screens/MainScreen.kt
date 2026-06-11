package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.rememberNavController
import com.example.alldoccompose.ui.common.LightStatusBarContent
import com.example.alldoccompose.ui.graph.AppNavGraph
import com.example.alldoccompose.ui.theme.MyAppTheme
import com.example.alldoccompose.ui.vm.LanguageViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun MainScreen(
    languageChangeViewModel: LanguageViewModel = koinViewModel()
) {
    LightStatusBarContent()

    MyAppTheme(darkTheme = true) {

        val context = LocalContext.current

        languageChangeViewModel.getLanguageCode()
        val currentLanguageCode = languageChangeViewModel.currentLanguageCode
        LaunchedEffect(currentLanguageCode) {
            languageChangeViewModel.applyLanguage(context, currentLanguageCode)
        }

        val navParentController = rememberNavController()
        Box(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
            AppNavGraph(
                navParentController = navParentController
            )
        }
    }
}