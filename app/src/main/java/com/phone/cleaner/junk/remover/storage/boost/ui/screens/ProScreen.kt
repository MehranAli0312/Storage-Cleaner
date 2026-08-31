package com.phone.cleaner.junk.remover.storage.boost.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick

@Composable
fun ProScreen(navController: NavHostController) {

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = "",
            navItem = {},
            menuItems = {
                Icon(
                    modifier = Modifier.bounceClick {
                        navController.popBackStack()
                    },
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = "",
                    tint = MaterialTheme.colorScheme.onBackground

                )
            },
        )
    }

}

