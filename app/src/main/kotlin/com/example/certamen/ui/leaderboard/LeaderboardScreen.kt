package com.example.certamen.ui.leaderboard

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod

@Composable
fun LeaderboardScreen(
    container: AppContainer,
    meId: String,
    modifier: Modifier = Modifier,
) {
    val vm: LeaderboardViewModel = viewModel { LeaderboardViewModel(container, meId) }
    val state by vm.uiState.collectAsStateWithLifecycle()

    LeaderboardContent(
        modifier,
        state,
        meId,
        vm::selectPeriod,
        vm::refresh,
        vm::setQuery,
        vm::toggleFriendsOnly,
        vm::openCountryNotice,
        vm::dismissCountryNotice,
        vm::refresh,
    )
}

@Composable
fun LeaderboardContent(
    modifier: Modifier,
    state: LeaderboardUiState,
    meId: String,
    onSelectPeriod: (LeaderboardPeriod) -> Unit,
    onRefresh: () -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleFriendsNotice: () -> Unit,
    onOpenCountryNotice: () -> Unit,
    onDismissCountryNotice: () -> Unit,
    onRetry: () -> Unit,
) {}
