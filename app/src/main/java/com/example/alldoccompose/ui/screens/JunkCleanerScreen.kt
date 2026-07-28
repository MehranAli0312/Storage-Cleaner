package com.example.alldoccompose.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.junk.CleanableListItem
import com.example.alldoccompose.ui.common.junk.JunkCategoryHeaderRow
import com.example.alldoccompose.ui.graph.NavRoute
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
    val isCleanEnabled = uiState.hasSelectedItems && !uiState.isActionInProgress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.cleaner),
            mContainerColor = Color.Transparent,
            navItem = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = {},
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .background(MaterialTheme.colorScheme.background),
        ) {
            JunkStorageIndicator(
                modifier = Modifier.fillMaxWidth(),
                isScanning = uiState.isScanning,
                totalSizeBytes = uiState.totalSelectedSizeBytes,
            )

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                contentPadding = PaddingValues(top = 14.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = uiState.categories,
                    key = { "category_card_${it.type.name}" },
                ) { category ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp, vertical = 12.dp),
                        ) {
                            JunkCategoryHeaderRow(
                                category = category,
                                onExpandClick = { viewModel.toggleCategoryExpand(category.type) },
                                onSelectAllClick = { viewModel.toggleCategorySelectAll(category.type) },
                            )

                            if (category.type.isExpandable && category.isExpanded && category.items.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 360.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    userScrollEnabled = category.items.size > 5,
                                ) {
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
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedButton(
                cornerRadius = 12.dp,
                enabled = isCleanEnabled,
                onClick = {
                    navController.navigate(NavRoute.CleanerProcessingScreenRoute.route)
                },
            ) {
                Text(
                    text = stringResource(
                        R.string.clean_button,
                        uiState.totalSelectedSizeBytes.formatStorageSize(),
                    ),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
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

    Card(
        modifier = modifier
            .padding(horizontal = 10.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .background(
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.8f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (isScanning) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(72.dp),
                        strokeWidth = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                    )
                }
                Text(
                    text = if (isScanning) "..." else sizeDisplay.value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.surface,
                    ),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = if (isScanning) stringResource(R.string.scanning) else stringResource(R.string.junkFiles),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.surface,
                    ),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isScanning) {
                        stringResource(R.string.home_junk_scanning_hint)
                    } else {
                        stringResource(
                            R.string.clean_button,
                            "${sizeDisplay.value} ${sizeDisplay.unit}",
                        )
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                    ),
                )
            }
        }
    }
}

