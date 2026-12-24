package com.example.certamen.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.certamen.ui.SessionState
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.body
import com.example.certamen.ui.theme.title

@Composable
fun OnboardingScreen(
    state: SessionState.SignedOut,
    onSubmitKey: (String) -> Unit,
) {
    OnboardingContent(
        isChecking = state.isChecking,
        message = state.message,
        onSubmitKey = onSubmitKey,
    )
}

@Composable
fun OnboardingContent(
    isChecking: Boolean,
    message: String?,
    onSubmitKey: (String) -> Unit,
) {
    Scaffold() {
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.s),
            modifier =
                Modifier.fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.xl, vertical = Dimens.l),
        ) {
            Text(
                "certamen",
                style = MaterialTheme.typography.title,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                "hackatime stats, on your phone",
                style = MaterialTheme.typography.body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Dimens.l))
        }
    }
}
