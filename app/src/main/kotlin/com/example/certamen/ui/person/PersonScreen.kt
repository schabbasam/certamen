package com.example.certamen.ui.person

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.example.certamen.AppContainer
import com.example.certamen.navigation.PersonKey
import com.example.certamen.ui.theme.Dimens
import com.example.certamen.ui.theme.body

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
        }
    ) { inner ->
        Text(
            "${key.displayName} (details will be added later)",
            modifier = Modifier.padding(inner).padding(Dimens.l),
            style = MaterialTheme.typography.body,
        )
    }
}
