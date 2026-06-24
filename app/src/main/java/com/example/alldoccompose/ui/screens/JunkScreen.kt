package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView

@Composable
fun JunkScreen(navController: NavHostController) {

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.cleaner),
            navItem = {
                Image(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "",
                )
            },
            menuItems = { },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .background(MaterialTheme.colorScheme.primary),
        ) {

            JunkStorageIndicator(
                modifier = Modifier
                    .fillMaxWidth(),
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {

            }

        }

    }
}

@Composable
private fun JunkStorageIndicator(
    modifier: Modifier = Modifier,
    junkSize: String = stringResource(R.string.junk_size),
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {

        LottieView(
            animationRes = R.raw.rocket_loop,
            modifier = Modifier.size(250.dp)
        )

        Column(
            modifier = Modifier
                .size(80.dp)
                .background(MaterialTheme.colorScheme.background, CircleShape),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row() {
                Text(
                    text = junkSize,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.surface,
                    ),
                )
                Text(
                    text = "GB",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier.align(Alignment.Bottom)
                )
            }
            Text(
                text = stringResource(R.string.junk_files),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}