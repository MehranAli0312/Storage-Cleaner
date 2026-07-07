package com.example.alldoccompose.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.LottieView
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.junk.CleanableListItem
import com.example.alldoccompose.ui.common.junk.JunkCategoryHeaderRow
import com.example.alldoccompose.ui.vm.JunkCleanerViewModel
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.toStorageSizeDisplay
import org.koin.androidx.compose.koinViewModel

@Composable
fun JunkCleanerScreen(
    navController: NavHostController,
    viewModel: JunkCleanerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isCleanEnabled = uiState.totalSelectedSizeBytes > 0L && !uiState.isActionInProgress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.cleaner),
            mContainerColor = MaterialTheme.colorScheme.primary,
            mTitleColor = Color.White,
            navItem = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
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
                modifier = Modifier.fillMaxWidth(),
                isScanning = uiState.isScanning,
                totalSizeBytes = uiState.totalSelectedSizeBytes,
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp)
                            .padding(top = 14.dp),
                    ) {
                        item(key = "info_banner") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(7.dp),
                            ) {
                                Icon(
                                    painterResource(R.drawable.ic_red_info),
                                    tint = MaterialTheme.colorScheme.error,
                                    contentDescription = "Info",
                                )

                                Spacer(modifier = Modifier.width(4.dp))

                                Text(
                                    text = stringResource(R.string.no_personal_data),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }

                            Spacer(Modifier.height(14.dp))
                        }

                        for (category in uiState.categories) {
                            item(key = "header_${category.type.name}") {
                                JunkCategoryHeaderRow(
                                    category = category,
                                    onExpandClick = { viewModel.toggleCategoryExpand(category.type) },
                                    onSelectAllClick = { viewModel.toggleCategorySelectAll(category.type) },
                                )
                            }

                            if (category.type.isExpandable && category.isExpanded && category.items.isNotEmpty()) {
                                items(
                                    items = category.items,
                                    key = { it.id },
                                ) { item ->
                                    CleanableListItem(
                                        item = item,
                                        isSelected = item.id in category.selectedIds,
                                        onSelectionChange = { isSelected ->
                                            viewModel.toggleItemSelection(
                                                type = category.type,
                                                itemId = item.id,
                                                isSelected = isSelected,
                                            )
                                        },
                                        modifier = Modifier.padding(start = 8.dp),
                                        fallbackIconRes = category.type.iconRes,
                                    )
                                }
                            }

                            item(key = "spacer_${category.type.name}") {
                                AddSpacer()
                            }
                        }
                    }

                    AnimatedButton(
                        cornerRadius = 12.dp,
                        enabled = isCleanEnabled,
                        onClick = { viewModel.cleanSelected() },
                    ) {
                        Text(
                            text = when {
                                uiState.isCleaning -> stringResource(R.string.cleaning_in_progress)
                                else -> stringResource(
                                    R.string.clean_button,
                                    uiState.totalSelectedSizeBytes.formatStorageSize(),
                                )
                            },
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JunkStorageIndicator(
    modifier: Modifier = Modifier,
    isScanning: Boolean,
    totalSizeBytes: Long,
) {
    val sizeDisplay = totalSizeBytes.toStorageSizeDisplay()

    Box(
        modifier = modifier.height(200.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (isScanning) {
            LottieView(
                animationRes = R.raw.phone_cleaner,
                modifier = Modifier.size(200.dp),
            )
        } else {
            Column(
                modifier = Modifier
                    .size(120.dp)
                    .background(MaterialTheme.colorScheme.background, CircleShape),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row {
                    Text(
                        text = sizeDisplay.value,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                    )
                    Text(
                        text = sizeDisplay.unit,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.align(Alignment.Bottom),
                    )
                }
                Text(
                    text = stringResource(R.string.junkFiles),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 10.sp,
                    ),
                )
            }
        }
    }
}

@Composable
fun AddSpacer() {
    Spacer(Modifier.height(10.dp))
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
        thickness = 0.5.dp,
    )
    Spacer(Modifier.height(10.dp))
}
