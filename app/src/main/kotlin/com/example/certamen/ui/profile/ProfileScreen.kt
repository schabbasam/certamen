package com.example.certamen.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.data.WidgetStyle
import com.example.certamen.hackatime.domain.formatDuration
import com.example.certamen.hackatime.domain.model.UserInfo
import com.example.certamen.ui.components.Avatar
import com.example.certamen.ui.components.CertamenCard
import com.example.certamen.ui.components.MetricCard
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.body
import com.example.certamen.ui.theme.label
import com.example.certamen.ui.theme.section
import com.example.certamen.ui.theme.title
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.collections.forEachIndexed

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
        onRefreshWidgets = vm::refreshWidgets,
        onToggleProject = vm::toggleProject,
        onSetWidgetStyle = vm::setWidgetStyle,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileContent(
    modifier: Modifier = Modifier,
    state: ProfileUiState,
    onRetryToday: () -> Unit,
    onSignOut: () -> Unit,
    onRefreshWidgets: () -> Unit,
    onToggleProject: (String) -> Unit,
    onSetWidgetStyle: (WidgetStyle) -> Unit,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(Dimens.l),
        verticalArrangement = Arrangement.spacedBy(Dimens.l),
    ) {

        // header with picture and stuff
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.m),
        ) {
            Avatar(
                id = state.profile.id,
                imageUrl = state.profile.avatarUrl,
                size = 64.dp,
            )
            Column {
                Text(
                    state.profile.displayName,
                    style = MaterialTheme.typography.title,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    "@${state.profile.username}",
                    style = MaterialTheme.typography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    state.profile.zone.id,
                    style = MaterialTheme.typography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // if it is still loading
        if (state.isTodayLoading) {
            CertamenCard {
                Text(
                    "Today",
                    style = MaterialTheme.typography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            // if fetching failed
        } else if (state.todayError != null) {
            CertamenCard {
                Text(
                    "Today",
                    style = MaterialTheme.typography.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    state.todayError,
                    style = MaterialTheme.typography.label,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = onRetryToday) {
                    Text("Retry")
                }
            }
            // on success
        } else {
            MetricCard(
                label = "Today",
                value = formatDuration(state.todaySeconds ?: 0L),
            )
        }

        CertamenCard {
            Text(
                "Widgets",
                style = MaterialTheme.typography.section,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(Dimens.xs))
            val statusText =
                if (state.widgets.updatedAt == null) "No widget data yet."
                else
                    buildList {
                            add(
                                "updated " +
                                    DateTimeFormatter.ofPattern("HH:mm")
                                        .withZone(ZoneId.systemDefault())
                                        .format(state.widgets.updatedAt),
                            )
                            add("${state.widgets.dayCount} days")
                            if (state.widgets.rank == null) {
                                add("unranked")
                            } else {
                                add("rank ${state.widgets.rank}")
                            }
                        }
                        .joinToString(" · ")
            Text(
                statusText,
                style = MaterialTheme.typography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(Dimens.s))

            Text(
                "Widget style",
                style = MaterialTheme.typography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.xs))
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth(),
            ) {
                WidgetStyle.entries.forEachIndexed { index, style ->
                    SegmentedButton(
                        selected = (style == state.widgets.style),
                        onClick = {
                            onSetWidgetStyle(style)
                        },
                        shape =
                            SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = WidgetStyle.entries.size,
                            ),
                        label = { Text(style.name) },
                    )
                }
            }
            Spacer(Modifier.height(Dimens.s))

            Text(
                "Today widget projects",
                style = MaterialTheme.typography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.xs))
            // reminder: these are just List<Strings> with names
            val projects = (state.widgets.knownProjects + state.widgets.selectedProjects).distinct()
            if (projects.isEmpty()) {
                Text(
                    "No projects yet. Refresh after you track time.",
                    style = MaterialTheme.typography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                // scrollable row with little selectors like friendsOnly chip
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.s),
                    verticalArrangement = Arrangement.spacedBy(Dimens.s),
                ) {
                    projects.forEach { name ->
                        FilterChip(
                            selected = name in state.widgets.selectedProjects,
                            onClick = { onToggleProject(name) },
                            label = { Text(name, maxLines = 1) },
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor =
                                        MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor =
                                        MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                        )
                    }
                }
            }
            Spacer(Modifier.height(Dimens.s))
            // refresh button
            OutlinedButton(
                onClick = onRefreshWidgets,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                enabled = !state.widgets.isRefreshing,
            ) {
                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(Dimens.s, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (state.widgets.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                    Text("Refresh widget data")
                }
            }
            Spacer(Modifier.height(Dimens.xs))
            state.widgets.message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // sign out button
        OutlinedButton(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text("Sign out")
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Sign out?") },
                text = {
                    Text(
                        "This removes your API key, cached profile, and local data from this device. " +
                            "Friends are cleared too.",
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                            onSignOut()
                        },
                    ) {
                        Text(
                            "Sign out",
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                        },
                    ) {
                        Text("Cancel")
                    }
                },
            )
        }
    }
}
