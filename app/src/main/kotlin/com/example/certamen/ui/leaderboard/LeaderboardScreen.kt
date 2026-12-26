package com.example.certamen.ui.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.formatDuration
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import com.example.certamen.ui.theme.CertamenShapes
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.button
import com.example.certamen.ui.theme.label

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
            // period selector buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            ) {
                val periods = LeaderboardPeriod.entries
                LeaderboardPeriod.entries.forEachIndexed { index, period ->
                    ToggleButton(
                        checked = state.period == period,
                        onCheckedChange = { onSelectPeriod(period) },
                        shapes =
                            // in this case there are only two elements, but lets do it like this
                            when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                periods.lastIndex ->
                                    ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                        colors =
                            ToggleButtonDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                checkedContainerColor = MaterialTheme.colorScheme.primary,
                                checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
                    ) {
                        Text(
                            period.label,
                            style = MaterialTheme.typography.label,
                        )
                    }
                }
            }
            // info line
            val info =
                if (state.lastUpdated != null) {
                    "${state.dateRange}, ${state.totalCount} people, last updated ${state.lastUpdated}"
                } else {
                    "${state.dateRange}, ${state.totalCount} people"
                }
            Text(
                info,
                style = MaterialTheme.typography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // my rank strip
            Box(
                modifier =
                    Modifier.fillMaxWidth()
                        .background(
                            shape = CertamenShapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        )
                        .padding(Dimens.m),
                contentAlignment = Alignment.Center,
            ) {
                val myEntryText =
                    if (state.myEntry != null) {
                        "You · ${state.myEntry.rank} · ${formatDuration(state.myEntry.totalSeconds)}"
                    } else {
                        "You are not on this board yet."
                    }

                Text(
                    myEntryText,
                    style = MaterialTheme.typography.button,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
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
