package com.example.certamen.ui.person

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.formatDuration
import com.example.certamen.navigation.PersonKey
import com.example.certamen.ui.components.Avatar
import com.example.certamen.ui.components.MetricCard
import com.example.certamen.ui.components.StateMessage
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.PillShape
import com.example.certamen.ui.theme.body
import com.example.certamen.ui.theme.label

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonScreen(
    key: PersonKey,
    container: AppContainer,
    myId: String,
    onBack: () -> Unit,
) {
    val vm: PersonViewModel = viewModel { PersonViewModel(container, key, myId) }
    val state by vm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        state.person.displayName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { inner ->
        PersonContent(
            state,
            vm::retry,
            vm::toggleFriend,
            Modifier.fillMaxSize().padding(inner),
        )
    }
}

@Composable
fun PersonContent(
    state: PersonUiState,
    onRetry: () -> Unit,
    onToggleFriend: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier =
            modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.l, vertical = Dimens.m),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.l),
    ) {
        Avatar(
            id = state.person.userId.toString(),
            imageUrl = state.person.avatarUrl,
            size = 72.dp,
        )

        // a little pill with rank
        val rank = state.person.sourceRank
        val period = state.person.sourcePeriodLabel
        if (rank != null && period != null) {
            Surface(
                shape = PillShape,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    "rank $rank on $period",
                    modifier = Modifier.padding(horizontal = Dimens.m, vertical = Dimens.xs),
                    style = MaterialTheme.typography.label,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        if (state.isYou) {
            Text(
                "this is you",
                style = MaterialTheme.typography.body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            FilledTonalButton(
                onClick = onToggleFriend,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(if (state.isFriend) "Remove friend" else "Add friend")
            }
        }

        if (state.isLoading && state.stats == null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Dimens.m, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator(
                    Modifier.size(40.dp),
                )
                Text(
                    "Loading stats...",
                    style = MaterialTheme.typography.body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else if (state.errorMessage != null && state.stats == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                StateMessage(
                    "Could not load stats",
                    state.errorMessage,
                    actionLabel = "Retry",
                    onAction = onRetry,
                )
            }
        } else if (state.stats != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.m),
            ) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Last 24 hours",
                    value = formatDuration(state.stats.last24hSeconds),
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    label = "Last 7 days",
                    value = formatDuration(state.stats.last7dSeconds),
                )
            }
            Text(
                "Public stats from Hackatime. Updated when you open this screen.",
                style = MaterialTheme.typography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            if (state.errorMessage != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        state.errorMessage,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.label,
                        color = MaterialTheme.colorScheme.error,
                    )
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
            }
        }
    }
}
