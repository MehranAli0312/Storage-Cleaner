package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SortByAiCategory
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaScanningIndicator
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.components.AI_SMART_GRID_SPANS
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.components.AiSmartCategoryCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.components.AiSmartGridShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SortByAiViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.SortByAiUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun AiSmartScreen(
    navController: NavHostController,
    viewModel: SortByAiViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasMediaAccess = permissionUiState.isGranted(AppPermission.MediaAccess)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(hasMediaAccess) {
        if (hasMediaAccess) viewModel.ensureScan(context)
    }

    val openCategory: (SortByAiCategory) -> Unit = { category ->
        if (navController.acceptNavigationClick()) {
            permissionManager.runWithRoute(NavRoute.ImageCategoryListScreenRoute.createRoute(category.id)) {
                navController.navigate(
                    NavRoute.ImageCategoryListScreenRoute.createRoute(category.id),
                )
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBarMixTitle(
            text = AnnotatedString(stringResource(R.string.ai_smart_title)),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_drawer),
                    contentDescription = stringResource(R.string.item_settings),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.bounceClick {
                        navController.navigateOnClick(NavRoute.SettingScreenRoute.route)
                    },
                )
            },
            menuItems = {},
        )

        val state = uiState
        when {
            !hasMediaAccess || state is SortByAiUiState.PermissionRequired -> MediaEmptyHint(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            state is SortByAiUiState.Idle || state is SortByAiUiState.Loading ->
                AiSmartGridShimmer(Modifier.weight(1f))

            state is SortByAiUiState.Error -> MediaEmptyHint(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            state is SortByAiUiState.Content -> if (state.isEmpty) {
                MediaEmptyHint(
                    modifier = Modifier.weight(1f),
                    message = stringResource(R.string.no_image_categories),
                )
            } else {
                CategoryGrid(state = state, onCategoryClick = openCategory)
            }
        }
    }
}

@Composable
private fun ColumnScope.CategoryGrid(
    state: SortByAiUiState.Content,
    onCategoryClick: (SortByAiCategory) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(AI_SMART_GRID_SPANS),
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.isPartial && state.totalCount > 0) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "scan_progress") {
                Row(
                    modifier = Modifier.padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MediaScanningIndicator()
                    Text(
                        text = stringResource(
                            R.string.ai_smart_scanning,
                            state.scannedCount,
                            state.totalCount,
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        ),
                    )
                }
            }
        }

        items(
            items = state.categories,
            key = { it.id },
            contentType = { "ai_smart_category" },
        ) { category ->
            AiSmartCategoryCard(
                category = category,
                onClick = { onCategoryClick(category) },
            )
        }
    }
}
