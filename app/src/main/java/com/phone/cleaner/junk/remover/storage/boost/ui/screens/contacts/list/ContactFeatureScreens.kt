package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.list

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.AllContactsViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactsWithoutNameViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.IncompleteContactNamesViewModel
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.IncompleteContactNumbersViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun IncompleteContactNamesScreen(
    navController: NavHostController,
    viewModel: IncompleteContactNamesViewModel = koinViewModel(),
) {
    ContactListScreen(
        navController = navController,
        viewModel = viewModel,
        screenTitleRes = R.string.contact_incomplete_names,
        emptyMessageRes = R.string.no_incomplete_contact_names,
        successCallerRoute = NavRoute.ContactIncompleteNamesScreenRoute.route,
    )
}

@Composable
fun IncompleteContactNumbersScreen(
    navController: NavHostController,
    viewModel: IncompleteContactNumbersViewModel = koinViewModel(),
) {
    ContactListScreen(
        navController = navController,
        viewModel = viewModel,
        screenTitleRes = R.string.contact_incomplete_numbers,
        emptyMessageRes = R.string.no_incomplete_contact_numbers,
        successCallerRoute = NavRoute.ContactIncompleteNumbersScreenRoute.route,
    )
}

@Composable
fun ContactsWithoutNameScreen(
    navController: NavHostController,
    viewModel: ContactsWithoutNameViewModel = koinViewModel(),
) {
    ContactListScreen(
        navController = navController,
        viewModel = viewModel,
        screenTitleRes = R.string.contact_without_name,
        emptyMessageRes = R.string.no_contacts_without_name,
        successCallerRoute = NavRoute.ContactWithoutNameScreenRoute.route,
    )
}

@Composable
fun AllContactsScreen(
    navController: NavHostController,
    viewModel: AllContactsViewModel = koinViewModel(),
) {
    ContactListScreen(
        navController = navController,
        viewModel = viewModel,
        screenTitleRes = R.string.contact_all_contacts,
        emptyMessageRes = R.string.no_contacts_found,
        successCallerRoute = NavRoute.ContactAllContactsScreenRoute.route,
    )
}
