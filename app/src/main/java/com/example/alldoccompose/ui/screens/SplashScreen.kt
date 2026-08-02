package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.theme.AppSecondaryColor
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.alldoccompose.widget.WidgetNavigation
import com.example.common.Constants.splashEnd
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun SplashScreen(
    viewModel: SplashViewModel = koinViewModel(),
    navParentController: NavHostController
) {
    var startProgress by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        val splashDelay = if (WidgetNavigation.hasPendingDestination()) 0L else 7000L
        delay(splashDelay.milliseconds)

        if (WidgetNavigation.hasPendingDestination()) {
            goToHome(navParentController)
            return@LaunchedEffect
        }

        val isFirstSession = viewModel.getSplashStatus().first()
        if (isFirstSession) {
            goToLanguage(navParentController)
        } else {
            goToHome(navParentController)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        AppMainColor,
                        AppSecondaryColor
                    )
                )
            )
            .navigationBarsPadding()
    ) {
        val logoSize = 194.dp
        val logoToTextSpacing = 80.dp
        val logoVerticalOffset = (-100).dp

        Image(
            painter = painterResource(R.drawable.splash_vector),
            contentDescription = stringResource(R.string.splash_logo_content_description),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = logoVerticalOffset)
                .size(logoSize)
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = logoSize / 2 + logoToTextSpacing + logoVerticalOffset)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.surface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.splash_description),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.surface,
                textAlign = TextAlign.Center
            )
        }


        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(vertical = 30.dp, horizontal = 20.dp),
            color = Color.White,
            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.12f),
        )
    }
}

fun goToLanguage(navController: NavHostController) {
    splashEnd = true
    navController.navigate(NavRoute.LanguageScreenRoute.route) {
        popUpTo(NavRoute.SplashScreenRoute.route) { inclusive = true }
    }
}

fun goToHome(navController: NavHostController) {
    splashEnd = true
    navController.navigate(NavRoute.DashboardScreenRoute.route) {
        popUpTo(navController.graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

fun goToOnboard(navController: NavHostController) {
    navController.navigate(NavRoute.OnboardScreenRoute.route) {
        popUpTo(NavRoute.LanguageScreenRoute.route) { inclusive = true }
    }
}
