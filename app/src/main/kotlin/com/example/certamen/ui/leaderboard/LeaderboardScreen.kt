package com.example.certamen.ui.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.formatDuration
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import com.example.certamen.navigation.PersonKey
import com.example.certamen.ui.components.Avatar
import com.example.certamen.ui.components.RankBadge
import com.example.certamen.ui.components.StateMessage
import com.example.certamen.ui.theme.CertamenShapes
import com.example.certamen.ui.theme.CertamenTheme
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.body
import com.example.certamen.ui.theme.button
import com.example.certamen.ui.theme.label
import com.example.certamen.ui.theme.name
import com.example.certamen.ui.theme.rank
import com.example.certamen.ui.theme.time
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun LeaderboardScreen(
    container: AppContainer,
    meId: String,
    onOpenPerson: (PersonKey) -> Unit,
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
        onOpenPerson,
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
    onToggleFriendsOnly: () -> Unit,
    onOpenCountryNotice: () -> Unit,
    onDismissCountryNotice: () -> Unit,
    onRetry: () -> Unit,
    onOpenPerson: (PersonKey) -> Unit,
) {

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // instantly reset list when search query changes
    LaunchedEffect(state.query) {
        listState.scrollToItem(0)
    }

    // for the search field
    val fieldState = rememberTextFieldState(initialText = state.query)
    // starts a coroutine
    LaunchedEffect(fieldState) {
        // stream that emits the current text whenever it changes
        snapshotFlow { fieldState.text.toString() }
            // filter out conscutive dupes and launch callback every time
            .distinctUntilChanged()
            .collect { onQueryChange(it) }
    }

    Column(modifier.fillMaxSize()) {
        Column(
            Modifier.padding(horizontal = Dimens.l),
            verticalArrangement = Arrangement.spacedBy(Dimens.m),
        ) {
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
                            style = MaterialTheme.typography.button,
                        )
                    }
                }
            }
            // info line
            val info = buildList {
                if (state.dateRange.isNotBlank()) add(state.dateRange)
                if (state.totalCount > 0) add("${state.totalCount} people")

                // automatically skips if null with .let
                state.lastUpdated?.let {
                    add(
                        "updated " +
                            DateTimeFormatter.ofPattern("HH:mm")
                                .withZone(ZoneId.systemDefault())
                                .format(it),
                    )
                }
            }
                .joinToString(" · ")

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.s),
                modifier = Modifier.fillMaxWidth().padding(start = Dimens.s),
            ) {
                Text(
                    info,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.label.copy(fontSize = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                IconButton(onOpenCountryNotice, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "country filter unavailable",
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    enabled = !state.isRefreshing && !state.isLoading,
                    modifier = Modifier.size(32.dp),
                ) {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "refresh board")
                    }
                }
            }

            // information popup
            if (state.showCountryNotice)
                AlertDialog(
                    onDismissRequest = onDismissCountryNotice,
                    title = { Text("Country filter") },
                    text = {
                        Text(
                            "Hackatime API's public leaderboard does not give country data," +
                                " so the app cannot filter by country. I tried.",
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = onDismissCountryNotice) { Text("OK") }
                    },
                )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // my rank strip
                val myEntryIndex =
                    state.entries.indexOfFirst {
                        it.user.id.toString() == meId
                    }
                Box(
                    modifier =
                        Modifier.weight(1f) // takes the remaining width
                            .background(
                                shape = CertamenShapes.medium,
                                color = MaterialTheme.colorScheme.primaryContainer,
                            )
                            .padding(Dimens.m)
                            // animated scroll to your entry at tap
                            .clickable(enabled = myEntryIndex >= 0) {
                                coroutineScope.launch {
                                    // first teleports to the entry 5 on the path before yours
                                    // then animates the thing
                                    val preScrollIndex =
                                        if (listState.firstVisibleItemIndex > myEntryIndex) {
                                            (myEntryIndex + 4).coerceAtMost(state.entries.lastIndex)
                                        } else {
                                            (myEntryIndex - 4).coerceAtLeast(0)
                                        }

                                    listState.scrollToItem(preScrollIndex)
                                    listState.animateScrollToItem(myEntryIndex)
                                }
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    val myEntryText =
                        if (state.myEntry != null) {
                            "You are rank ${state.myEntry.rank} with ${formatDuration(state.myEntry.totalSeconds)}."
                        } else {
                            "You are not on this board yet."
                        }

                    Text(
                        myEntryText,
                        style = MaterialTheme.typography.button,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }

                // friends only filter
                FilterChip(
                    selected = state.friendsOnly,
                    onClick = onToggleFriendsOnly,
                    label = { Text("Friends only", style = MaterialTheme.typography.label) },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            // icon color can be configured here too
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    // there is also a border styling option
                )
            }
            // search field
            val focusManager = LocalFocusManager.current
            OutlinedTextField(
                state = fieldState,
                modifier = Modifier.fillMaxWidth().heightIn(min = 36.dp),
                placeholder = { Text("Search people") },
                shape = CertamenShapes.medium,
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = { focusManager.clearFocus() },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                // trailingIcon needs a () -> Unit?, meaning null or a lambda in {}
                trailingIcon =
                    if (fieldState.text.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = {
                                    fieldState.clearText()
                                    onQueryChange("")
                                },
                            ) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = "clear search",
                                )
                            }
                        }
                    } else {
                        null
                    },
                colors =
                    OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                        focusedTrailingIconColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        // there are lots of other colors, but i have to draw the line somewhere
                    ),
                contentPadding =
                    PaddingValues(
                        vertical = Dimens.s,
                        horizontal = Dimens.m,
                    ),
            )
        }
        Column(
            Modifier.weight(1f), // stretch to fill everything
        ) {
            // loading indicator
            if (state.isRefreshing && state.entries.isNotEmpty()) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }

            // error banner
            if (state.errorMessage != null && state.entries.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = Dimens.l),
                ) {
                    Text(
                        state.errorMessage,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.label,
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }

            // offline banner
            if (state.isOffline && state.entries.isNotEmpty()) {
                Text(
                    "Offline, showing saved board.",
                    modifier = Modifier.padding(horizontal = Dimens.l, vertical = Dimens.s),
                    style = MaterialTheme.typography.label,
                    color = CertamenTheme.colors.warning,
                )
            }

            if (state.isLoading && state.entries.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement =
                        Arrangement.spacedBy(Dimens.m, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(64.dp))
                    Text(
                        "Loading board...",
                        style = MaterialTheme.typography.body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (state.errorMessage != null && state.entries.isEmpty()) {
                StateMessage(
                    "Could not load board",
                    state.errorMessage,
                    actionLabel = "Retry",
                    onAction = onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (state.entries.isEmpty() && state.query.isNotBlank()) {
                StateMessage(
                    "No matches",
                    "No one matches \"${state.query.trim()}\".",
                    actionLabel = "Clear search",
                    onAction = {
                        fieldState.clearText()
                        onQueryChange("")
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (state.entries.isEmpty() && state.friendsOnly) {
                StateMessage(
                    "No friends on this board",
                    "Open a person from the board and add them as a friend.",
                    actionLabel = "Show all people",
                    onAction = onToggleFriendsOnly,
                    modifier = Modifier.fillMaxSize(),
                )
            } else if (state.entries.isEmpty()) {
                StateMessage(
                    "No one on this board yet",
                    "Somehow there is nobody here. Maybe this board hasn't been published yet.",
                    actionLabel = "Refresh",
                    onAction = onRefresh,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), state = listState) {
                    items(
                        items = state.entries,
                        key = { it.user.id },
                        contentType = { "board_row" },
                    ) { entry ->
                        val isMe = entry.user.id.toString() == meId
                        val isFriend = entry.user.id in state.friendIds

                        val rowColor =
                            when {
                                isMe -> MaterialTheme.colorScheme.primaryContainer
                                isFriend -> MaterialTheme.colorScheme.secondaryContainer
                                else -> Color.Transparent
                            }

                        val textColor =
                            when {
                                isMe -> MaterialTheme.colorScheme.onPrimaryContainer
                                isFriend -> MaterialTheme.colorScheme.onSecondaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .defaultMinSize(minHeight = 64.dp)
                                    .background(rowColor)
                                    .clickable(onClickLabel = "open person", role = Role.Button) {
                                        onOpenPerson(
                                            PersonKey(
                                                userId = entry.user.id,
                                                displayName = entry.user.username,
                                                avatarUrl = entry.user.avatarUrl,
                                                sourceRank = entry.rank,
                                                sourcePeriodLabel = state.period.label,
                                            ),
                                        )
                                    }
                                    .padding(horizontal = Dimens.l, vertical = Dimens.s),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Dimens.m),
                        ) {
                            RankBadge(rank = entry.rank)
                            Avatar(
                                id = entry.user.id.toString(),
                                imageUrl = entry.user.avatarUrl,
                                size = 45.dp,
                            )
                            // name
                            Text(
                                entry.user.username,
                                modifier = Modifier.weight(1f), // always takes the space
                                style = MaterialTheme.typography.name,
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            // time
                            Text(
                                formatDuration(entry.totalSeconds, compact = false),
                                modifier = Modifier.width(100.dp),
                                style = MaterialTheme.typography.time,
                                color = textColor.copy(alpha = 0.85f),
                                textAlign = TextAlign.End,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
