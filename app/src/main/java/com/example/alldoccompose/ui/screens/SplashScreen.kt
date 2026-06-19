package com.example.alldoccompose.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.getActivity
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.vm.SplashViewModel
import com.example.common.Constants.splashEnd
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel


@SuppressLint("UseOfNonLambdaOffsetOverload")
@Composable
fun SplashScreen(
    viewModel: SplashViewModel = koinViewModel(),
    navParentController: NavHostController
) {

    val activity = getActivity()
    val scope = rememberCoroutineScope()


    var startAnimation by remember { mutableStateOf(false) }
    var startProgress by rememberSaveable { mutableStateOf(true) }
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



    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .statusBarsPadding()
    ) {

        Image(
            painter = painterResource(R.drawable.splash_vector),
            contentDescription = "",
            modifier = Modifier
                .fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.labelMedium
        )

        /*   Column(
               modifier = Modifier
                   .fillMaxWidth()
                   .wrapContentHeight()
                   .padding(vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally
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

               }*/

        Spacer(Modifier.height(20.dp))

    }
}


fun Activity.goToHome(navController: NavHostController) {
    splashEnd = true
    navController.popBackStack()
    navController.navigate(NavRoute.DashboardScreenRoute.route)
}