package com.example.alldoccompose.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AppInfo
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.AppManagerSortDropdownRow
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.AppsViewModel
import com.example.alldoccompose.util.AppManagerSortOption
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.sortedByAppManagerOption
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppCleanerScreen(
    navController: NavHostController,
    vm: AppsViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val hasUsageAccess = permissionUiState.isGranted(AppPermission.UsageAccess)
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, permissionManager) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionManager.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        permissionManager.refresh()
    }

    LaunchedEffect(hasUsageAccess) {
        if (hasUsageAccess) {
            vm.loadUserInstalledApps()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasUsageAccess) {
            permissionManager.requestAttention(AppPermission.UsageAccess)
        }
    }

    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val apps = uiState.installedApps
    val isLoading = uiState.isLoading
    var sortOption by remember { mutableStateOf(AppManagerSortOption.SIZE) }
    val listState = rememberLazyListState()
    val sortedApps = remember(apps, sortOption) {
        apps.sortedByAppManagerOption(
            option = sortOption,
            sizeSelector = { it.sizeKb.toLong() * 1024L },
            usageSelector = { it.lastUsedTimeMs },
        )
    }

    LaunchedEffect(sortOption) {
        listState.scrollToItem(0)
    }

    var selectedPath by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sortedApps) {
        if (selectedPath != null && sortedApps.none { it.path == selectedPath }) {
            selectedPath = null
        }
    }

    val uninstallLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        vm.loadUserInstalledApps()
        selectedPath = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.app_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = { },
        )

        when {
            !hasUsageAccess -> UsageAccessRequiredHint(
                modifier = Modifier.weight(1f),
                onAllowClick = { permissionManager.openPermissionSettings(context) },
            )
            isLoading -> ApkListShimmer(modifier = Modifier.weight(1f))
            sortedApps.isEmpty() -> ApkEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                AppManagerSortDropdownRow(
                    selected = sortOption,
                    onSelected = { sortOption = it },
                )
                ApkList(
                    modifier = Modifier.weight(1f),
                    listState = listState,
                    items = sortedApps,
                    selectedPath = selectedPath,
                    onSelect = { path -> selectedPath = if (selectedPath == path) null else path },
                )
            }
        }

        AnimatedVisibility(
            visible = selectedPath != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AnimatedButton(
                cornerRadius = 12.dp,
                onClick = {
                    val pkg = sortedApps.find { it.path == selectedPath }?.packageName.orEmpty()
                    if (pkg.isNotEmpty()) {
                        uninstallLauncher.launch(
                            Intent(Intent.ACTION_DELETE, Uri.fromParts("package", pkg, null))
                        )
                    }
                },
            ) {
                Text(
                    text = stringResource(R.string.uninstall_button),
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
private fun ApkList(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    items: List<AppInfo>,
    selectedPath: String?,
    onSelect: (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        items(items = items, key = { it.path }) { apk ->
            ApkListItem(
                apk = apk,
                isSelected = apk.path == selectedPath,
                onToggle = { onSelect(apk.path) },
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                thickness = 0.5.dp,
            )
        }
    }
}

@Composable
private fun ApkListItem(
    apk: AppInfo,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    val imageBitmap = remember(apk.icon) {
        apk.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppTheme.extendedColors.softAccent),
            contentAlignment = Alignment.Center,
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = apk.appName,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_apk_cache),
                    contentDescription = apk.appName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = apk.appName.ifBlank { apk.path.substringAfterLast("/") },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = buildString {
                    append(apk.lastUsedLabel.ifBlank { stringResource(R.string.app_not_in_use) })
                    append("  •  ")
                    append((apk.sizeKb.toLong() * 1024L).formatStorageSize())
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(8.dp))

        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() },
            modifier = Modifier.size(20.dp),
            checkmarkStroke = Stroke(5f),
            outlineStroke = Stroke(5f),
            colors = CheckboxDefaults.colors(
                checkmarkColor = Color.White,
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
            ),
        )
    }
}

@Composable
private fun ApkListShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmer),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        items(12) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppTheme.extendedColors.mediaPlaceholder),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .size(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AppTheme.extendedColors.mediaPlaceholder),
                    )
                    Spacer(Modifier.size(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .size(11.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AppTheme.extendedColors.mediaPlaceholder),
                    )
                }
            }
        }
    }
}

@Composable
private fun UsageAccessRequiredHint(
    modifier: Modifier = Modifier,
    onAllowClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.usage_access_permission_required),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                ),
            )
            Spacer(modifier = Modifier.size(16.dp))
            AnimatedButton(
                cornerRadius = 12.dp,
                onClick = onAllowClick,
            ) {
                Text(
                    text = stringResource(R.string.go),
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
private fun ApkEmptyHint(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.no_media_found, stringResource(R.string.apk_files)),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
        )
    }
}
