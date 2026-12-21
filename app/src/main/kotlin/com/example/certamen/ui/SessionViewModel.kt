package com.example.certamen.ui

import androidx.lifecycle.ViewModel
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.model.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SessionState {
    data object Loading : SessionState

    data class SignedOut(
        val isChecking: Boolean = false,
        val message: String? = null,
    ) : SessionState

    data class SignedIn(val profile: UserInfo) : SessionState
}

class SessionViewModel(private val container: AppContainer) : ViewModel() {
    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()
}
