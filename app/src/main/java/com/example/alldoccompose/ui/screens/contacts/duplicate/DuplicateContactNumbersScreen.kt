package com.example.alldoccompose.ui.screens.contacts.duplicate

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.vm.contact.DuplicateContactNumbersViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicateContactNumbersScreen(
    navController: NavHostController,
    viewModel: DuplicateContactNumbersViewModel = koinViewModel(),
) {
    DuplicateContactsScreen(
        navController = navController,
        viewModel = viewModel,
        screenTitleRes = R.string.contact_duplicate_numbers,
        emptyMessageRes = R.string.no_duplicate_contact_numbers,
        successCallerRoute = NavRoute.ContactDuplicateNumbersScreenRoute.route,
    )
}
