package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.DuplicateContactEmailsViewModel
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
