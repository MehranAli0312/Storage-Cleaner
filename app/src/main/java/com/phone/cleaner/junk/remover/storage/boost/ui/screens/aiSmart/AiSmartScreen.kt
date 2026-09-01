package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.components.AI_SMART_GRID_SPANS
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.components.AiSmartCategoryCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aiSmart.components.AiSmartGridShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.SortByAiViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.SortByAiUiState
import org.koin.androidx.compose.koinViewModel

/**
 * The AI tab: every smart album the on-device labeller has sorted, as a grid.
 *
 * The screen is not permission-gated at the route, the same way the Contacts tab is not: the tab
 * has to be reachable for the dashboard's own notice card to explain what is missing, so a
 * refused scan is shown here as a message rather than as a tab that will not open.
 */
@Composable
fun AiSmartScreen(
    navController: NavHostController,
    viewModel: SortByAiViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasAllFilesAccess = permissionUiState.isGranted(AppPermission.AllFilesAccess)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // The scan is shared with whatever else reads it, so this only ever starts one that is not
    // already running — and never before the grant that lets it read the library at all.
    LaunchedEffect(hasAllFilesAccess) {
        if (hasAllFilesAccess) viewModel.ensureScan(context)
    }

    val openCategory: (SortByAiCategory) -> Unit = { category ->
        permissionManager.runWithRoute(NavRoute.ImageCategoryListScreenRoute.createRoute(category.id)) {
            navController.navigate(
                NavRoute.ImageCategoryListScreenRoute.createRoute(category.id),
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBarMixTitle(
            text = AnnotatedString(stringResource(R.string.ai_smart_title)),
            subTitle = stringResource(R.string.ai_smart_subtitle),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_menu_drawer),
                    contentDescription = stringResource(R.string.item_settings),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.bounceClick {
                        navController.navigate(NavRoute.SettingScreenRoute.route)
                    },
                )
            },
            menuItems = {},
        )

        // Without the grant no scan was ever started, so the state sits at Idle and the grid
        // would shimmer forever. The dashboard notice card above already says how to fix it;
        // this only has to say why there is nothing here.
        val state = uiState
        when {
            !hasAllFilesAccess || state is SortByAiUiState.PermissionRequired -> MediaEmptyHint(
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
        // Albums appear as the labeller works through the library, so the grid says how far
        // along it is rather than letting a half-sorted set read as the finished answer.
        if (state.isPartial && state.totalCount > 0) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "scan_progress") {
                Text(
                    text = stringResource(
                        R.string.ai_smart_scanning,
                        state.scannedCount,
                        state.totalCount,
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    ),
                    modifier = Modifier.padding(bottom = 4.dp),
                )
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
