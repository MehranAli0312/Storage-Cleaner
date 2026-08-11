package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.alldoccompose.widget.WidgetNavigation
import com.example.common.Constants.splashEnd
import kotlinx.coroutines.flow.first
import org.koin.androidx.compose.koinViewModel

private const val SplashDurationMs = 7000

@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun SplashScreen(
    viewModel: SplashViewModel = koinViewModel(),
    navParentController: NavHostController
) {
    val progress = remember { Animatable(0f) }
    val colorScheme = MaterialTheme.colorScheme

    LaunchedEffect(Unit) {
        val skipSplash = WidgetNavigation.hasPendingDestination()
        if (skipSplash) {
            progress.snapTo(1f)
            goToHome(navParentController)
            return@LaunchedEffect
        }

        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = SplashDurationMs,
                easing = LinearEasing,
            ),
        )

        val isFirstSession = viewModel.getSplashStatus().first()
        if (isFirstSession) {
            goToLanguage(navParentController)
        } else {
            goToHome(navParentController)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SplashAmbientBackground(modifier = Modifier.fillMaxSize())

        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            val logoSize = 200.dp
            val logoToTextSpacing = 80.dp
            val logoVerticalOffset = (-100).dp

            Image(
                painter = painterResource(R.drawable.splash_logo),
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
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = colorScheme.onBackground,
                                fontWeight = FontWeight.Bold,
                            )
                        ) {
                            append(stringResource(R.string.splash_brand_smart))
                        }
                        append(" ")
                        withStyle(
                            SpanStyle(
                                color = colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        ) {
                            append(stringResource(R.string.splash_brand_cleaner))
                        }
                    },
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 32.sp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                SplashTagline(
                    mutedColor = colorScheme.onSurface,
                    accentColor = colorScheme.primary,
                )
            }

            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(vertical = 40.dp, horizontal = 30.dp),
                color = colorScheme.primary,
                trackColor = colorScheme.onSurface.copy(alpha = 0.12f),
            )
        }
    }
}

/**
 * White/black base with soft brand glows:
 * top-right = tertiary (purple), bottom-left = primary (blue).
 * Alphas differ for light vs dark so the atmosphere matches each theme.
 */
@Composable
private fun SplashAmbientBackground(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f
    val primary = colorScheme.primary
    val tertiary = colorScheme.tertiary

    val topRightAlpha = if (isDark) 0.50f else 0.28f
    val bottomLeftAlpha = if (isDark) 0.42f else 0.22f
    val midGlowAlpha = if (isDark) 0.12f else 0.06f

    Box(
        modifier = modifier
            .background(colorScheme.background)
            .drawBehind {
                val w = size.width
                val h = size.height
                val glowRadius = maxOf(w, h) * 0.72f

                // Top-right purple glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            tertiary.copy(alpha = topRightAlpha),
                            tertiary.copy(alpha = topRightAlpha * 0.35f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.92f, h * 0.06f),
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = Offset(w * 0.92f, h * 0.06f),
                )

                // Bottom-left blue glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = bottomLeftAlpha),
                            primary.copy(alpha = bottomLeftAlpha * 0.35f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.08f, h * 0.94f),
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = Offset(w * 0.08f, h * 0.94f),
                )

                // Soft center wash so corners blend into the base
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = midGlowAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.5f, h * 0.42f),
                        radius = maxOf(w, h) * 0.45f,
                    ),
                    radius = maxOf(w, h) * 0.45f,
                    center = Offset(w * 0.5f, h * 0.42f),
                )
            }
    )
}

@Composable
private fun SplashTagline(
    mutedColor: Color,
    accentColor: Color,
) {
    val taglineStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium)
    val words = listOf(
        stringResource(R.string.splash_tagline_boost),
        stringResource(R.string.splash_tagline_clean),
        stringResource(R.string.splash_tagline_protect),
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        words.forEachIndexed { index, word ->
            if (index > 0) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(accentColor, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = word,
                style = taglineStyle,
                color = mutedColor,
            )
        }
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

