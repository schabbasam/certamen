package com.example.certamen.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.data.toCachedProfile
import com.example.certamen.data.toUserInfo
import com.example.certamen.hackatime.domain.api.HackatimeError
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.model.UserInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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

            // read key and start fresh if empty
            val key = container.apiKeyStore.read()
            if (key == null) {
                // clear user data
                container.localStore.clearAllUserData()

                container.widgetRefresher.refreshWidgets()
                syncWork(false)

                _state.value = SessionState.SignedOut()
                return@launch
            }

            val cached = container.localStore.profile.first()

            // immediatly give the "signed in" to the ui,
            // even if it is still loading in the background
            if (cached != null) {
                _state.value = SessionState.SignedIn(cached.toUserInfo())
                syncWork(true)

                when (val result = container.repository.currentUser()) {
                    is HackatimeResult.Success -> {
                        // save and update because profile may have changed
                        container.localStore.saveProfile(result.value.toCachedProfile())
                        syncWork(true)
                        _state.value = SessionState.SignedIn(result.value)
                    }
                    is HackatimeResult.Failure -> {
                        // only if it is a 401 error it means the key is dead
                        if (result.error == HackatimeError.Unauthorized) {
                            container.apiKeyStore.clear()
                            container.localStore.clearAllUserData()
                            container.widgetRefresher.refreshWidgets()
                            syncWork(false)
                            _state.value =
                                SessionState.SignedOut(
                                    message = "Your key is no longer valid. Enter a new key.",
                                )
                        }
                        // doesn't to anything at other failures
                        // this way it will stay signed in without internet
                    }
                }
                return@launch
            }

            // if there is a key but no cached profile
            when (val result = container.repository.currentUser()) {
                is HackatimeResult.Success -> {
                    // key is good, save and continue
                    container.localStore.saveProfile(result.value.toCachedProfile())
                    syncWork(true)
                    _state.value = SessionState.SignedIn(result.value)
                }
                is HackatimeResult.Failure -> {
                    if (result.error == HackatimeError.Unauthorized) {
                        container.apiKeyStore.clear()
                        container.localStore.clearAllUserData()
                        container.widgetRefresher.refreshWidgets()
                        syncWork(false)
                        _state.value =
                            SessionState.SignedOut(
                                message = "Key doesn't work. Check it and try again.",
                            )
                    } else {
                        _state.value =
                            SessionState.SignedOut(
                                message =
                                    "Could not reach Hackatime. Check your connection and try again.",
                            )
                    }
                }
            }
        }
    }

    // called when user tries to connect
    fun submitKey(raw: String) {
        val key = raw.trim()

        if (key.isBlank()) {
            _state.value = SessionState.SignedOut(message = "Enter your API key.")
            return
        }

        // show status
        _state.value = SessionState.SignedOut(isChecking = true)

        viewModelScope.launch {
            when (val result = container.repository.currentUser(keyOverride = key)) {
                is HackatimeResult.Success -> {
                    // key is valid, make it persistant
                    try {
                        container.apiKeyStore.save(key)
                        container.localStore.saveProfile(result.value.toCachedProfile())
                        syncWork(true)
                        _state.value = SessionState.SignedIn(result.value)
                    } catch (e: Exception) {
                        container.apiKeyStore.clear()
                        _state.value =
                            SessionState.SignedOut(message = "Could not save the key. Try again.")
                    }
                }

                is HackatimeResult.Failure -> {
                    _state.value =
                        SessionState.SignedOut(
                            message =
                                when (val e = result.error) {
                                    HackatimeError.Unauthorized ->
                                        "Hackatime rejected this key. Check it and try again."
                                    is HackatimeError.Network ->
                                        "Could not reach Hackatime. Check your connection and try again."
                                    is HackatimeError.Parse ->
                                        "Hackatime sent data the app could not read. Try again."
                                    is HackatimeError.Http ->
                                        "Hackatime returned an error (${e.code}). Try again."
                                },
                        )
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            container.apiKeyStore.clear()
            container.localStore.clearAllUserData()
            container.widgetRefresher.refreshWidgets()
            syncWork(false)
            _state.value = SessionState.SignedOut()
        }
    }

    private fun syncWork(signedIn: Boolean) {
        if (signedIn) {
            container.workScheduler.scheduleWidgetRefresh()
        } else {
            container.workScheduler.cancelWidgetRefresh()
        }
    }
}
