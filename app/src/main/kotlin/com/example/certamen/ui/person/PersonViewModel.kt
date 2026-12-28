package com.example.certamen.ui.person

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.data.Friend
import com.example.certamen.hackatime.domain.api.HackatimeError
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.navigation.PersonKey
import com.example.certamen.ui.toMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PersonViewModel(
    private val container: AppContainer,
    private val personKey: PersonKey,
    meId: String,
) : ViewModel() {

    val isYou = personKey.userId.toString() == meId

    private val _uiState =
        MutableStateFlow(
            PersonUiState(person = personKey, isYou = isYou),
        )
    val uiState: StateFlow<PersonUiState> = _uiState.asStateFlow()

    init {
        // keeps isFriend and the saved name/avatar up to date
        viewModelScope.launch {
            container.localStore.friends.collect { list ->
                val friend = list.firstOrNull { it.id == personKey.userId }
                _uiState.update { current ->
                    current.copy(
                        isFriend = friend != null,
                        person =
                            if (friend == null) {
                                current.person
                            } else {
                                current.person.copy(
                                    displayName = friend.displayName,
                                    avatarUrl = friend.avatarUrl ?: current.person.avatarUrl,
                                )
                            },
                    )
                }
            }
        }
        load()
    }

    fun load() {
        viewModelScope.launch {
            when (val result = container.repository.personStats(personKey.userId)) {
                is HackatimeResult.Success ->
                    _uiState.update {
                        it.copy(
                            stats = result.value,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                        )
                    }
                is HackatimeResult.Failure ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = writeErrorMessage(result.error),
                        )
                    }
            }
        }
    }

    fun writeErrorMessage(error: HackatimeError): String =
        if (error is HackatimeError.Http) {
            when (error.code) {
                // there are only these two types
                403 -> "This person has turned off public stats."
                404 -> "This person could not be found."
                else -> error.toMessage()
            }
        } else {
            error.toMessage()
        }

    fun retry() {
        _uiState.update {
            it.copy(
                isLoading = it.stats == null,
                isRefreshing = it.stats != null,
                errorMessage = null,
            )
        }
        load()
    }

    fun toggleFriend() {
        // can't make yourself a friend
        if (isYou) {
            return
        }
        viewModelScope.launch {
            if (_uiState.value.isFriend) {
                container.localStore.removeFriend(personKey.userId)
            } else {
                container.localStore.addFriend(
                    Friend(
                        id = personKey.userId,
                        displayName = personKey.displayName,
                        avatarUrl = personKey.avatarUrl,
                    ),
                )
            }
        }
    }
}
