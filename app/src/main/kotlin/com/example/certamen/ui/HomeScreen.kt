package com.example.certamen.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.model.UserInfo
import com.example.certamen.navigation.PersonKey

enum class HomeTab(
    val label: String,
    val icon: ImageVector,
) {
    Board("Board", Icons.Default.Home),
    Friends("Friends", Icons.Default.Favorite),
    Stats("Stats", Icons.Default.DateRange),
    Profile("Profile", Icons.Default.AccountCircle),
}

@Composable
fun HomeScreen(
    profile: UserInfo,
    container: AppContainer,
    onSignOut: () -> Unit,
    onOpenPerson: (PersonKey) -> Unit,
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Board) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                HomeTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tab == selectedTab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        }
    ) { inner ->
        {
            when (selectedTab) {
                is HomeTab.Board ->
                    Box(
                        Modifier.fillMaxSize().padding(inner),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "boards will be added later",
                            style = MaterialTheme.typography.body,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                is HomeTab.Friends -> {
                    Text(
                        "placeholder",
                        sytle = MaterialTheme.typography.body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = {
                            onOpenPerson(
                                PersonKey(
                                    userId = 1L,
                                    displayName = "Test Person",
                                    sourceRank = 3,
                                )
                            )
                        }
                    ) {
                        Text(
                            "Open test person",
                            style = MaterialTheme.typography.label,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                is HomeTab.Stats -> {
                    Text(
                        "this is the home tab",
                        style = MaterialTheme.typography.body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                is HomeTab.Profile -> {
                    ProfileScreen(
                        profile = profile,
                        container = container,
                        onSignOut = onSignOut,
                        modifier = Modifier.padding(inner),
                    )
                }
            }
        }
    }
}
