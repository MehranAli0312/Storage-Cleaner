package com.example.alldoccompose.ui.screens.contacts

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.data.contact.ContactPermissionHelper
import com.example.alldoccompose.permission.AppPermission
import com.example.alldoccompose.permission.AppPermissionChecker
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.common.getActivity
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.contacts.components.ContactMenuCard
import com.example.alldoccompose.ui.screens.contacts.components.ContactPermissionRequiredContent
import com.example.alldoccompose.ui.screens.contacts.components.ContactSectionHeader
import com.example.alldoccompose.ui.screens.contacts.model.buildContactMenuSections
import com.example.alldoccompose.ui.vm.contact.ContactsHubViewModel
import com.example.alldoccompose.util.states.contact.ContactsHubUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun ContactsScreen(
    navController: NavHostController,
    viewModel: ContactsHubViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val activity = getActivity()
    val permissionManager = LocalAppPermissionManager.current
    val permissionUiState by permissionManager.uiState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var contactsPermissionAttempted by rememberSaveable { mutableStateOf(false) }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        contactsPermissionAttempted = true
        permissionManager.refresh()
    }

    // Observe grant map (Settings return / dialog). Checker avoids empty-map PermissionRequired flash.
    LaunchedEffect(permissionUiState.grantedPermissions[AppPermission.ReadContacts]) {
        if (AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            contactsPermissionAttempted = false
        }
        viewModel.loadHub(context)
    }

    fun navigateBackToHome() {
        navController.navigate(NavRoute.HomeScreenRoute.route) {
            popUpTo(navController.graph.id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun onAllowAccessClick() {
        val hostActivity = activity
        if (hostActivity != null &&
            AppPermissionChecker.shouldRequestContactsRuntime(
                activity = hostActivity,
                hasAttemptedRequest = contactsPermissionAttempted,
            )
        ) {
            contactsPermissionLauncher.launch(ContactPermissionHelper.readWritePermissions)
        } else {
            permissionManager.openPermissionSettings(context, AppPermission.ReadContacts)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.contacts),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navigateBackToHome() },
                )
            },
            menuItems = {},
        )

        when (val state = uiState) {
            is ContactsHubUiState.PermissionRequired -> {
                ContactPermissionRequiredContent(
                    onAllowAccessClick = ::onAllowAccessClick,
                )
            }

            is ContactsHubUiState.Error -> {
                ContactsHubMessage(message = state.message)
            }

            is ContactsHubUiState.Content -> {
                val sections = buildContactMenuSections(state.counts)
                Column(modifier = Modifier.fillMaxSize()) {
                    if (state.isRefreshing) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        sections.forEach { section ->
                            item(key = "section_header_${section.titleRes}") {
                                ContactSectionHeader(titleRes = section.titleRes)
                            }
                            items(
                                items = section.items,
                                key = { item -> item.route },
                            ) { item ->
                                ContactMenuCard(
                                    item = item,
                                    isCountLoading = state.isRefreshing,
                                    onClick = {
                                        permissionManager.runWithRoute(item.route) {
                                            navController.navigate(item.route)
                                        }
                                    },
                                    modifier = Modifier.padding(bottom = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactsHubMessage(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            ),
        )
    }
}
