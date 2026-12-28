package com.example.certamen.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.data.Friend
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FriendsViewModel(private val container: AppContainer) : ViewModel() {
    private val _uiState = MutableStateFlow(FriendsUiState())
    val uiState: StateFlow<FriendsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            container.localStore.friends.collect { list ->
                _uiState.update {
                    it.copy(
                        friends =
                            list.sortedWith(
                                compareBy(
                                    { it.displayName.lowercase() },
                                    { it.id },
                                ),
                            ),
                        isLoading = false,
                    )
                }
            }
        }
        // refresh saved friends from the daily and weekly boards
        viewModelScope.launch {
            for (period in LeaderboardPeriod.entries) {
                when (val result = container.repository.leaderboard(period, force = true)) {
                    is HackatimeResult.Success ->
                        container.localStore.syncFriendsFromBoard(result.value.entries)
                    is HackatimeResult.Failure -> Unit
                }
            }
        }
    }

    fun requestRemove(friend: Friend) {
        _uiState.update { it.copy(pendingRemoval = friend) }
    }

    fun cancelRemove() {
        _uiState.update { it.copy(pendingRemoval = null) }
    }

    fun confirmRemove() {
        val pending = _uiState.value.pendingRemoval
        if (pending == null) {
            return
        }
        cancelRemove()
        viewModelScope.launch { container.localStore.removeFriend(pending.id) }
    }
}
