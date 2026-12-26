package com.example.certamen.ui.leaderboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.title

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
    modifier: Modifier = Modifier,
    state: LeaderboardUiState,
    meId: String,
    onSelectPeriod: (LeaderboardPeriod) -> Unit,
    onRefresh: () -> Unit,
    onQueryChange: (String) -> Unit,
    onToggleFriendsNotice: () -> Unit,
    onOpenCountryNotice: () -> Unit,
    onDismissCountryNotice: () -> Unit,
    onRetry: () -> Unit,
) {
    Column(modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = Dimens.l)) {
            Text(
                "Header",
                style = MaterialTheme.typography.title,
            )
        }
        Column(
            Modifier.weight(1f) // stretch to fill everything
        ) {
            LazyColumn {
                items(count = 80) { number ->
                    Text("element number $number")
                }
            }
        }
    }
}
