package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.data.contact.ContactPermissionHelper
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermissionChecker
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBarMixTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.getActivity
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactMenuSectionContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactPermissionRequiredContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactSectionHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactSummaryCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactsHubMessage
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.buildContactMenuSections
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactsHubViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.ContactsHubUiState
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

    LaunchedEffect(permissionUiState.grantedPermissions[AppPermission.ReadContacts]) {
        if (AppPermissionChecker.isGranted(context, AppPermission.ReadContacts)) {
            contactsPermissionAttempted = false
        }
        viewModel.loadHub(context)
    }

    LifecycleResumeEffect(Unit) {
        viewModel.loadHub(context)
        onPauseOrDispose { }
    }

    fun onAllowAccessClick() {
        if (navController.acceptNavigationClick()) {
            if (activity != null &&
                AppPermissionChecker.shouldRequestContactsRuntime(
                    activity = activity,
                    hasAttemptedRequest = contactsPermissionAttempted,
                )
            ) {
                contactsPermissionLauncher.launch(ContactPermissionHelper.readWritePermissions)
            } else {
                permissionManager.openPermissionSettings(context, AppPermission.ReadContacts)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBarMixTitle(
            text = AnnotatedString(stringResource(R.string.contacts)),
            subTitle = stringResource(R.string.contacts_subtitle),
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
                            trackColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f),
                        )
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        item(key = "contact_summary") {
                            ContactSummaryCard(
                                counts = state.counts,
                                isLoading = state.isRefreshing,
                                modifier = Modifier.padding(bottom = 16.dp),
                            )
                        }
                        sections.forEach { section ->
                            item(key = "section_header_${section.titleRes}") {
                                ContactSectionHeader(titleRes = section.titleRes)
                            }
                            item(key = "section_content_${section.titleRes}") {
                                ContactMenuSectionContent(
                                    section = section,
                                    isCountLoading = state.isRefreshing,
                                    onItemClick = { item ->
                                        if (navController.acceptNavigationClick()) {
                                            permissionManager.runWithRoute(item.route) {
                                                navController.navigate(item.route)
                                            }
                                        }
                                    },
                                    modifier = Modifier.padding(bottom = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
