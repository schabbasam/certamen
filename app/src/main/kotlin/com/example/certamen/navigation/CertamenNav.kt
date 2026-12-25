package com.example.certamen.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.model.UserInfo
import com.example.certamen.ui.HomeScreen
import com.example.certamen.ui.person.PersonScreen

@Composable
fun CertamenNav(
    profile: UserInfo,
    container: AppContainer,
    onSignOut: () -> Unit,
) {
    // backStack survives rotation and process death
    val backStack = rememberNavBackStack(HomeKey)

    NavDisplay(
        backStack = backStack,
        // entryDecorator saves the current selected tab
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        onBack = { backStack.removeLastOrNull() },
        // entryProvider maps keys to their according screens
        entryProvider =
            entryProvider {
                entry<HomeKey> {
                    HomeScreen(
                        profile = profile,
                        container = container,
                        onSignOut = onSignOut,
                        onOpenPerson = { personKey ->
                            // double tap guard
                            if (backStack.lastOrNull() != personKey) backStack.add(personKey)
                        },
                    )
                }
                entry<PersonKey> { key ->
                    PersonScreen(
                        key = key,
                        container = container,
                        myId = profile.id,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
            },
    )
}
