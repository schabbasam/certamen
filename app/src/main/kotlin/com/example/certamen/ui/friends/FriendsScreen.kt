package com.example.certamen.ui.friends

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingKt.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.ui.components.StateMessage
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.body

@Composable
fun FriendsScreen(
    container: AppContainer,
    onOpenBoard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: FriendsViewModel = viewModel { FriendsViewModel(container) }
    val state by vm.uiState.collectAsStateWithLifecycle()

    FriendsContent(
        modifier,
        state,
        onOpenBoard,
        vm::requestRemove,
        vm::cancelRemove,
        vm::confirmRemove,
    )
}

@Composable
fun FriendsContent(
    modifier: Modifier,
    state: FriendsUiState,
    onOpenBoard: () -> Unit,
    onRequestRemove: () -> Unit,
    onCancelRemove: () -> Unit,
    onConfirmRemove: () -> Unit,
) {
    if (state.isLoading) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Dimens.m, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp),
            )
            Text(
                "Loading friends...",
                style = MaterialTheme.typography.body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else if (state.friends.isEmpty()) {
        StateMessage(
            "No friends yet",
            "Add people from the leaderboard.",
            actionLabel = "Open Board",
            onAction = onOpenBoard,
            modifier = Modifier.fillMaxSize(),
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(Dimens.l),
            verticalArrangement = Arrangement.spacedBy(Dimens.s),
            modifier = modifier.weight(1f).fillMaxSize(),
        ) {
            items(
                items = state.friends,
                key = { it.id },
            ) { entry ->
                // todo
            }
        }
    }
}
