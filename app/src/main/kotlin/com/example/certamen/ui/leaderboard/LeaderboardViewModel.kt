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

    private val _uiState = MutableStateFlow(LeaderboardUiState())
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    private var fullEntries: List<LeaderboardEntry> = emptyList()
    private var loadJob: Job? = null // coroutine job

    init {
        viewModelScope.launch {
            container.localStore.friends.collect { list ->
                _uiState.update {
                    it.copy(friendIds = list.map { f -> f.id }.toSet())
                }
                applyFilter()
            }
        }

        load(LeaderboardPeriod.Daily, force = false)
    }

    private fun applyFilter() {
        // atomic update, same pattern as in PersonViewModel
        _uiState.update { current ->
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

    private fun load(period: LeaderboardPeriod, force: Boolean) {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            // todo
        }
    }

    // public methods

    fun selectPeriod(period: LeaderboardPeriod) {
        if (period == uiState.value.period) {
            return
        }

        loadJob?.cancel()
        fullEntries = emptyList()
        _uiState.update { current ->
            current.copy(
                // empty every value
                period = period,
                entries = emptyList(),
                myEntry = null,
                totalCount = 0,
                errorMessage = null,
                dateRange = "",
                lastUpdated = null,
                isOffline = false,
                isLoading = true,
                isRefreshing = false,
                // the search queries and filters stay untouched
            )
        }

        load(period, true)
    }

    fun refresh() {
        _uiState.update { current ->
            current.copy(
                isRefreshing = true,
                errorMessage = null,
            )
        }
        load(uiState.value.period, true)
    }

    fun setQuery(text: String) {
        _uiState.update { current ->
            current.copy(query = text)
        }
        applyFilter()
    }

    fun toggleFriendsOnly() {
        _uiState.update { current ->
            current.copy(friendsOnly = !uiState.value.friendsOnly)
        }
        applyFilter()
    }

    fun openCountryNotice() {
        _uiState.update { current ->
            current.copy(showCountryNotice = true)
        }
    }

    fun dismissCountryNotice() {
        _uiState.update { current ->
            current.copy(showCountryNotice = false)
        }
    }
}
