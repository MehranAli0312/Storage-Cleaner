package com.example.alldoccompose.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateClearingBackStack
import com.example.alldoccompose.ui.graph.navigateFromHomeClearingBackStack
import com.example.alldoccompose.ui.models.successItems
import com.example.alldoccompose.ui.screens.components.CleanerCard
import com.example.alldoccompose.util.formatStorageSize

private val SuccessGreen = Color(0xFF1A9352)
private val StatTrashTint = Color(0xFFE57373)
private val StatBroomTint = Color(0xFF4DB6AC)

@Composable
fun SuccessScreen(
    navController: NavHostController,
    deletedCount: Int,
    freedBytes: Long,
) {
    BackHandler {
        navController.navigateClearingBackStack(NavRoute.HomeScreenRoute.route)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        IconButton(
            onClick = {
                navController.navigateClearingBackStack(NavRoute.HomeScreenRoute.route)
            },
            modifier = Modifier.padding(start = 4.dp, top = 4.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LottieView(
                animationRes = R.raw.cleaner_success,
                modifier = Modifier
                    .size(150.dp)
            )

            Spacer(Modifier.height(5.dp))

            Row(
                modifier = Modifier
                    .wrapContentSize()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DeletionStatCard(
                    iconRes = R.drawable.ic_delete,
                    iconTint = StatTrashTint,
                    label = pluralStringResource(
                        R.plurals.deletion_success_deleted_items,
                        deletedCount
                    ),
                    value = "$deletedCount",
                    modifier = Modifier.wrapContentSize(),
                )
                DeletionStatCard(
                    iconRes = R.drawable.ic_cache_files,
                    iconTint = StatBroomTint,
                    label = stringResource(R.string.deletion_success_freed),
                    value = freedBytes.formatStorageSize(),
                    modifier = Modifier.wrapContentSize(),
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.deletion_success_title),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(30.dp))


            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(successItems) { item ->
                    CleanerCard(item = item) {
                        navController.navigateFromHomeClearingBackStack(item.route)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeletionStatCard(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.size(90.dp),
        shape = androidx.compose.foundation.shape.CircleShape,
        colors = CardDefaults.cardColors(
            containerColor = iconTint.copy(alpha = 0.2f),
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    fontSize = 10.sp,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}
