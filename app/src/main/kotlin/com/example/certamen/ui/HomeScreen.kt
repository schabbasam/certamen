package com.example.certamen.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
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
) {}
