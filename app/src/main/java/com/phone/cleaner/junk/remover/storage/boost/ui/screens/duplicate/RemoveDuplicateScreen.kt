package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.OnResumeEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateCategoryCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateHubHero
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components.DuplicateHubTipCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCategoryItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.toCategoryStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateAudioViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateFileViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicatePhotoViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.DuplicateVideoViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun RemoveDuplicateScreen(
    navController: NavHostController,
    duplicatePhotoViewModel: DuplicatePhotoViewModel = koinViewModel(),
    duplicateVideoViewModel: DuplicateVideoViewModel = koinViewModel(),
    duplicateAudioViewModel: DuplicateAudioViewModel = koinViewModel(),
    duplicateFileViewModel: DuplicateFileViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current

    val photoState by duplicatePhotoViewModel.uiState.collectAsStateWithLifecycle()
    val videoState by duplicateVideoViewModel.uiState.collectAsStateWithLifecycle()
    val audioState by duplicateAudioViewModel.uiState.collectAsStateWithLifecycle()
    val fileState by duplicateFileViewModel.uiState.collectAsStateWithLifecycle()

    OnResumeEffect {
        duplicatePhotoViewModel.loadGroups(context)
        duplicateVideoViewModel.loadGroups(context)
        duplicateAudioViewModel.loadDuplicates(context)
        duplicateFileViewModel.loadDuplicates(context)
    }

    val items = remember(photoState, videoState, audioState, fileState) {
        listOf(
            DuplicateCategoryItem(DuplicateCategory.PHOTOS, photoState.toCategoryStatus()),
            DuplicateCategoryItem(DuplicateCategory.VIDEOS, videoState.toCategoryStatus()),
            DuplicateCategoryItem(DuplicateCategory.AUDIO, audioState.toCategoryStatus()),
            DuplicateCategoryItem(DuplicateCategory.FILES, fileState.toCategoryStatus()),
        )
    }
    val totalReclaimableBytes = items.sumOf { it.reclaimableBytes }

    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.tool_remove_duplicate),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = null,
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
                DuplicateHubHero(items = items)
            }
            item(key = "categories_title", span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = stringResource(R.string.dup_hub_categories),
                    modifier = Modifier.padding(top = 4.dp),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            }
            items(items = items, key = { it.category.name }) { item ->
                DuplicateCategoryCard(
                    item = item,
                    totalReclaimableBytes = totalReclaimableBytes,
                    onClick = {
                        if (navController.acceptNavigationClick()) {
                            permissionManager.runWithRoute(item.category.route) {
                                navController.navigate(item.category.route)
                            }
                        }
                    },
                )
            }
            item(key = "tip", span = { GridItemSpan(maxLineSpan) }) {
                DuplicateHubTipCard()
            }
        }
    }
}
