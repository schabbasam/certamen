package com.example.certamen.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.certamen.ui.SessionState
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.body
import com.example.certamen.ui.theme.label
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
    val fieldState = rememberTextFieldState()
    var showKey by rememberSaveable { mutableStateOf(false) }
    val canSubmit = fieldState.text.isNotBlank() && !isChecking

    // innerPadding = space consumed by Scaffold's frame (e. g. system bars)
    // applying this makes the content start inside the visible area
    Scaffold { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.s),
            modifier =
                Modifier.fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.xl, vertical = Dimens.l),
        ) {
            // text on top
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

            // text field for api key
            OutlinedSecureTextField(
                state = fieldState,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isChecking,
                label = {
                    Text("Hackatime API key")
                },
                textObfuscationMode =
                    if (showKey) TextObfuscationMode.Visible else TextObfuscationMode.Hidden,
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        // imeAction is the little button on the software keyboard
                        imeAction = ImeAction.Done,
                        autoCorrectEnabled = false,
                    ),
                onKeyboardAction = { if (canSubmit) onSubmitKey(fieldState.text.toString()) },
                trailingIcon = {
                    TextButton(onClick = { showKey = !showKey }) {
                        Text(if (showKey) "hide" else "show")
                    }
                },
            )

            // error message if necessary
            if (message != null) {
                Text(
                    message,
                    style = MaterialTheme.typography.body,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            // submit button
            Button(
                onClick = {
                    onSubmitKey(fieldState.text.toString())
                },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                if (isChecking) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Dimens.s),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator(
                            Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text("Checking...")
                    }
                } else {
                    Text("Connect")
                }
            }

            Text(
                "Get a key:",
                style = MaterialTheme.typography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SelectionContainer {
                Text(
                    "https://hackatime.hackclub.com/api-key",
                    style = MaterialTheme.typography.label,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                "Your key is checked with Hackatime, then encrypted and stored only on this phone.",
                style = MaterialTheme.typography.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
