package com.example.certamen.ui.profile

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.model.UserInfo

@Composable
fun ProfileScreen(
    profile: UserInfo,
    container: AppContainer,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: ProfileViewModel = viewModel { ProfileViewModel(container, profile) }
    val state by vm.uiState.collectAsStateWithLifecycle()

    ProfileContent(
        modifier = modifier.fillMaxSize(),
        state = state,
        onRetryToday = vm::retryToday,
        onSignOut = onSignOut,
    )
}

@Composable
fun ProfileContent(
    modifier: Modifier = Modifier,
    state: ProfileUiState,
    onRetryToday: () -> Unit,
    onSignOut: () -> Unit,
) {
    // todo
}
