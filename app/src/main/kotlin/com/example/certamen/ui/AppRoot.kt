package com.example.certamen.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.certamen.CertamenApp
import com.example.certamen.ui.onboarding.OnboardingScreen
import com.example.certamen.ui.theme.body
import com.example.certamen.ui.theme.title

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val container = (context.applicationContext as CertamenApp).container
    val sessionViewModel: SessionViewModel = viewModel { SessionViewModel(container) }
    val state by sessionViewModel.state.collectAsStateWithLifecycle()
    // a copy of the delegated property so we can access it multiple times
    val current = state

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (current) {
            is SessionState.Loading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "certamen",
                        style = MaterialTheme.typography.title,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is SessionState.SignedOut -> {
                OnboardingScreen(
                    state = current,
                    onSubmitKey = sessionViewModel::submitKey,
                )
            }
            is SessionState.SignedIn -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "certamen",
                        style = MaterialTheme.typography.title,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        "signed in as ${current.profile.displayName}",
                        style = MaterialTheme.typography.body,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
