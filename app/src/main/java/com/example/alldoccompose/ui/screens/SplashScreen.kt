package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.getActivity
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.theme.AppMainColor
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.common.Constants.splashEnd
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel


@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun SplashScreen(
    viewModel: SplashViewModel = koinViewModel(), navParentController: NavHostController
) {

    val activity = getActivity()
    val scope = rememberCoroutineScope()


    var startAnimation by remember { mutableStateOf(false) }
    var startProgress by rememberSaveable { mutableStateOf(true) }
    var bannerAdmob by rememberSaveable { mutableStateOf(false) }
    val screenHeightDp = LocalConfiguration.current.screenHeightDp.dp


    LaunchedEffect(Unit) {
        startAnimation = true
        delay(5000L)
        startProgress = false
    }

    val offsetX by animateDpAsState(
        targetValue = if (startAnimation) 0.dp else (-200).dp, // Start off-screen to the left
        animationSpec = tween(durationMillis = 1000), label = "" // Duration of the animation
    )

    val offsetBg by animateDpAsState(
        targetValue = if (startAnimation) 0.dp else screenHeightDp, // Start off-screen to the left
        animationSpec = tween(durationMillis = 1500), label = "" // Duration of the animation
    )


    Image(
        painter = painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = "",
        modifier = Modifier
            .fillMaxSize()
            .alpha(0.5f),
        contentScale = ContentScale.FillBounds
    )

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .statusBarsPadding()
    ) {
        // Create references for the elements
        val (topAd, textContent, bottomView) = createRefs()

        if (bannerAdmob) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
                    .constrainAs(topAd) {
                        top.linkTo(parent.top)
                    }) {
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
                .constrainAs(textContent) {
                    bottom.linkTo(bottomView.top)
                },
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(x = offsetX)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.padding(vertical = 10.dp))

            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = offsetBg)
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelMedium
                )
            }

        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
                .padding(vertical = 20.dp)
                .constrainAs(bottomView) {
                    bottom.linkTo(parent.bottom)
                }, horizontalAlignment = Alignment.CenterHorizontally
        ) {

            if (startProgress) {
                CircularProgressIndicator(
                    modifier = Modifier.width(40.dp),
                    color = AppMainColor,
                    trackColor = Color.White,
                )
            } else {
                AnimatedButton(onClick = {
                    scope.launch {
                        viewModel.getSplashStatus().collect {
                            if (it) {
                                activity?.goToHome(navParentController)
                            } else {
                                activity?.goToHome(navParentController)
                            }
                        }
                    }
                }, contentBlock = {
                    Text(
                        text = stringResource(R.string.continueTv),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                })

            }

            Spacer(Modifier.height(20.dp))

        }
    }
}


fun Activity.goToHome(navController: NavHostController) {
    splashEnd = true
    navController.popBackStack()
    navController.navigate(NavRoute.DashboardScreenRoute.route)
}