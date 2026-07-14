package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick

@Composable
fun ProScreen(navController: NavHostController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = "",
            mContainerColor = Color.Transparent,
            navItem = {},
            menuItems = {
                Icon(
                    modifier = Modifier.bounceClick {
                        navController.popBackStack()
                    },
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.surface

                )
            },
        )
    }

}