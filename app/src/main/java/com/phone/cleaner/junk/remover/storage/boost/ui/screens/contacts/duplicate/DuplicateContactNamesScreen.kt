package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.DuplicateContactNamesViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DuplicateContactNamesScreen(
    navController: NavHostController,
    viewModel: DuplicateContactNamesViewModel = koinViewModel(),
) {
    DuplicateContactsScreen(
        navController = navController,
        viewModel = viewModel,
        screenTitleRes = R.string.contact_duplicate_names,
        emptyMessageRes = R.string.no_duplicate_contact_names,
        successCallerRoute = NavRoute.ContactDuplicateNamesScreenRoute.route,
    )
}
