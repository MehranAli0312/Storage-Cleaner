package com.example.alldoccompose.ui.screens.contacts.duplicate

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.vm.contact.DuplicateContactEmailsViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicateContactEmailsScreen(
    navController: NavHostController,
    viewModel: DuplicateContactEmailsViewModel = koinViewModel(),
) {
    DuplicateContactsScreen(
        navController = navController,
        viewModel = viewModel,
        screenTitleRes = R.string.contact_duplicate_emails,
        emptyMessageRes = R.string.no_duplicate_contact_emails,
        successCallerRoute = NavRoute.ContactDuplicateEmailsScreenRoute.route,
    )
}
