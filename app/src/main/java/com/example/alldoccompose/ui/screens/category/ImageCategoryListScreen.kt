package com.example.alldoccompose.ui.screens.category

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.MediaGrid
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.vm.ImageCategoryViewModel
import org.koin.androidx.compose.koinViewModel
import java.net.URLDecoder

@Composable
fun ImageCategoryListScreen(
    navController: NavHostController,
    categoryIdArg: String,
    viewModel: ImageCategoryViewModel = koinViewModel(),
) {
    val categoryId = remember(categoryIdArg) {
        URLDecoder.decode(categoryIdArg, Charsets.UTF_8.name())
    }
    val category = remember(categoryId) { viewModel.getCategory(categoryId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = category?.title ?: stringResource(R.string.image_categories),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        if (category == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.no_image_categories),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    ),
                )
            }
        } else {
            MediaGrid(
                modifier = Modifier.weight(1f),
                items = category.files,
                isVideo = false,
                selectedPaths = emptySet(),
                onToggle = {},
                showCheckbox = false,
            )
        }
    }
}
