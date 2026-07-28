package com.example.alldoccompose.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.alldoccompose.config.FeatureFlags
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.util.formatStorageSize

private val SuccessGreen = Color(0xFF1A9352)
private val StatTrashTint = Color(0xFFE57373)
private val StatBroomTint = Color(0xFF4DB6AC)

@Composable
fun DeletionSuccessScreen(
    navController: NavHostController,
    deletedCount: Int,
    freedBytes: Long,
    callerRoute: String,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        IconButton(
            onClick = {
                navController.popBackStack(
                    route = NavRoute.HomeScreenRoute.route,
                    inclusive = false,
                )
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
                .padding(horizontal = 10.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen),
                contentAlignment = Alignment.Center,
            ) {
                LottieView(
                    animationRes = R.raw.cleaner_success,
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.deletion_success_congrats),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 15.sp,
                ),
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.deletion_success_title),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                DeletionStatCard(
                    iconRes = R.drawable.ic_delete,
                    iconTint = StatTrashTint,
                    label = pluralStringResource(
                        R.plurals.deletion_success_deleted_items,
                        deletedCount,
                        deletedCount,
                    ),
                    modifier = Modifier.weight(1f),
                )
                DeletionStatCard(
                    iconRes = R.drawable.ic_cache_files,
                    iconTint = StatBroomTint,
                    label = stringResource(
                        R.string.deletion_success_freed,
                        freedBytes.formatStorageSize(),
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        AnimatedButton(horizontal = 20.dp, onClick = {
            val targetRoute = when (callerRoute) {
                NavRoute.AiCleanerScreenRoute.route,
                NavRoute.AiMediaSeeAllScreenRoute.route,
                NavRoute.AiApkSeeAllScreenRoute.route,
                NavRoute.AiLargeFilesSeeAllScreenRoute.route,
                    -> if (FeatureFlags.isAiCleanerEnabled) {
                    NavRoute.AiCleanerScreenRoute.route
                } else {
                    NavRoute.HomeScreenRoute.route
                }

                NavRoute.WACleanerScreenRoute.route,
                NavRoute.WASeeAllScreenRoute.route,
                NavRoute.WAAudioSeeAllScreenRoute.route,
                NavRoute.WADocSeeAllScreenRoute.route,
                    -> NavRoute.WACleanerScreenRoute.route

                NavRoute.FileCleanerScreenRoute.route -> NavRoute.FileCleanerScreenRoute.route
                NavRoute.RemoveDuplicateScreenRoute.route,
                NavRoute.DuplicatePhotoScreenRoute.route,
                NavRoute.SimilarPhotoScreenRoute.route,
                NavRoute.DuplicateVideoScreenRoute.route,
                NavRoute.DuplicateAudioScreenRoute.route,
                NavRoute.DuplicateFileScreenRoute.route,
                NavRoute.AllVideosScreenRoute.route,
                    -> NavRoute.RemoveDuplicateScreenRoute.route

                else -> NavRoute.HomeScreenRoute.route
            }
            navController.navigate(targetRoute) {
                popUpTo(NavRoute.HomeScreenRoute.route) { inclusive = false }
                launchSingleTop = true
            }
        }, contentBlock = {
            Text(
                text = stringResource(R.string.deletion_success_clean_more),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = MaterialTheme.colorScheme.onPrimary,
                ),
                textAlign = TextAlign.Center
            )
        })
        Spacer(Modifier.height(20.dp))

    }
}

@Composable
private fun DeletionStatCard(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    label: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.height(120.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
                textAlign = TextAlign.Center,
            )
        }
    }
}
