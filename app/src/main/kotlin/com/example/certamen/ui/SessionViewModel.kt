package com.example.certamen.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.model.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState

    data class SignedOut(
        val isChecking: Boolean = false,
        val message: String? = null,
    ) : SessionState

    data class SignedIn(val profile: UserInfo) : SessionState
}

class SessionViewModel(private val container: AppContainer) : ViewModel() {
    // private mutable and public read-only states
    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        restoreSession()
    }

    private fun restoreSession() {
        // inside this viewModelScope so it cancels automatically
        // and a slow internet connection doesn't drag things
        viewModelScope.launch {
            val key = container.apiKeyStore.read()
            if (key == null) {
                container.localStore.clearAllUserData()
                _state.value = SessionState.SignedIn()
                return@launch
            }

            val cached = container.localStore.profile.first()

            if (cached != null) {
                _state.value = SessionState.SignedIn(cached.toUserInfo())

                when (val result = container.repository.currentUser()) {
                    is HackatimeResult.Success -> {
                        container.localStore.profile.first()
                        _state.value = SessionState.SignedIn(result.value)
                    }
                    is HackatimeResult.Failure -> {
                        if (result.error == HackatimeError.Unauthorized) {
                            container.apiKeyState.clear()
                            container.localStore.clearAllUserData()
                            _state.value =
                                SessionState.SignedOut(
                                    message = "Your key is no longer valid. Enter a new key."
                                )
                        }
                    }
                }
                return@launch
            }
        }
    }
}
