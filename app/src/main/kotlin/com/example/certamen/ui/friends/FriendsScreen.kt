package com.example.certamen.ui.friends

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.data.Friend
import com.example.certamen.navigation.PersonKey
import com.example.certamen.ui.components.Avatar
import com.example.certamen.ui.components.CertamenCard
import com.example.certamen.ui.components.StateMessage
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.body
import com.example.certamen.ui.theme.name

@Composable
fun FriendsScreen(
    container: AppContainer,
    onOpenBoard: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenPerson: (PersonKey) -> Unit,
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
        onOpenPerson,
    )
}

@Composable
fun FriendsContent(
    modifier: Modifier,
    state: FriendsUiState,
    onOpenBoard: () -> Unit,
    onRequestRemove: (Friend) -> Unit,
    onCancelRemove: () -> Unit,
    onConfirmRemove: () -> Unit,
    onOpenPerson: (PersonKey) -> Unit,
) {

    // confirmation dialog
    state.pendingRemoval?.let { friend ->
        AlertDialog(
            onDismissRequest = onCancelRemove,
            title = { Text("Remove friend?") },
            text = { Text("Do you want to remove ${friend.displayName} from your friends list?") },
            confirmButton = { TextButton(onClick = onConfirmRemove) { Text("Remove") } },
            dismissButton = { TextButton(onClick = onCancelRemove) { Text("Cancel") } },
        )
    }

    if (state.isLoading) {
        Column(
            modifier = modifier.fillMaxSize(),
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
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            StateMessage(
                "No friends yet",
                "Add people from the leaderboard.",
                actionLabel = "Open Board",
                onAction = onOpenBoard,
            )
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(Dimens.l),
            verticalArrangement = Arrangement.spacedBy(Dimens.s),
            modifier = modifier.fillMaxSize(),
        ) {
            items(
                items = state.friends,
                key = { it.id },
            ) { friend ->
                CertamenCard(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier =
                            Modifier.fillMaxWidth().clickable(
                                onClickLabel = "open person",
                                role = Role.Button,
                            ) {
                                onOpenPerson(
                                    PersonKey(
                                        userId = friend.id,
                                        displayName = friend.displayName,
                                        avatarUrl = friend.avatarUrl,
                                    ),
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.m),
                    ) {
                        Avatar(
                            id = friend.id.toString(),
                            imageUrl = friend.avatarUrl,
                            size = 48.dp,
                        )
                        Text(
                            friend.displayName,
                            style = MaterialTheme.typography.name,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}
