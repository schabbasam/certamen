package com.example.certamen.ui.person

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.AppContainer
import com.example.certamen.navigation.PersonKey

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonScreen(
    key: PersonKey,
    container: AppContainer,
    myId: String,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        key.displayName,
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
        val vm: PersonViewModel = viewModel { PersonViewModel(container, key, myId) }
        val state by vm.uiState.collectAsStateWithLifecycle()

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
) {}
