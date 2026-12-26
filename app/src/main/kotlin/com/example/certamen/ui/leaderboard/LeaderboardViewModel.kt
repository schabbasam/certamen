package com.example.certamen.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.hackatime.domain.model.LeaderboardEntry
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LeaderboardViewModel(
    private val container: AppContainer,
    private val meId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(LeaderboardUiState())
    val state: StateFlow<LeaderboardUiState> = _state.asStateFlow()

    private var fullEntries: List<LeaderboardEntry> = emptyList()
    private var loadJob: Job? = null // coroutine job

    init {
        viewModelScope.launch {
            container.localStore.friends.collect { list ->
                _state.update {
                    it.copy(friendIds = list.map { f -> f.id }.toSet())
                }
                applyFilter()
            }
        }

        load(LeaderboardPeriod.Daily, keepContent = false)
    }

    private fun applyFilter() {
        // atomic update, same pattern as in PersonViewModel
        _state.update { current ->
            current.copy(
                entries =
                    filterBoard(
                        fullEntries,
                        current.query,
                        current.friendsOnly,
                        current.friendIds,
                    ),
                totalCount = fullEntries.size,
                myEntry =
                    fullEntries.firstOrNull { e ->
                        e.user.id.toString() == meId
                    },
            )
        }
    }

    private fun load(period: LeaderboardPeriod, keepContent: Boolean) {}
}
