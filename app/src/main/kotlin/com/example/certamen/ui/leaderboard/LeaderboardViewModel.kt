package com.example.certamen.ui.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.certamen.AppContainer
import com.example.certamen.data.toBoard
import com.example.certamen.data.toCachedBoard
import com.example.certamen.hackatime.domain.api.HackatimeError
import com.example.certamen.hackatime.domain.api.HackatimeResult
import com.example.certamen.hackatime.domain.model.LeaderboardBoard
import com.example.certamen.hackatime.domain.model.LeaderboardEntry
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import com.example.certamen.ui.toMessage
import java.time.Instant
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
            when (val result = container.repository.leaderboard(period, force)) {
                is HackatimeResult.Success -> showLoadedBoard(period, result.value)
                is HackatimeResult.Failure -> loadFailed(period, result.error)
            }
        }
    }

    private suspend fun showLoadedBoard(period: LeaderboardPeriod, board: LeaderboardBoard) {
        // stale guard: ignore an old answer after a period switch
        if (_uiState.value.period != period) {
            return
        }

        showBoard(board, lastUpdated = Instant.now(), isOffline = false)

        // save a copy for offline use
        container.localStore.saveCachedBoard(board.toCachedBoard(System.currentTimeMillis()))
        // keep saved friends' names and avatars up to date
        container.localStore.syncFriendsFromBoard(board.entries)
    }

    private suspend fun loadFailed(period: LeaderboardPeriod, error: HackatimeError) {
        // stale guard: ignore an old answer after a period switch
        if (_uiState.value.period != period) {
            return
        }

        val message = messageFor(error)

        // a refresh failed while rows are shown: keep the rows
        if (_uiState.value.entries.isNotEmpty()) {
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    isRefreshing = false,
                    errorMessage = message,
                )
            }
            return
        }

        // first load failed: try the saved board
        val cached = container.localStore.cachedBoard(period).first()
        if (cached != null) {
            showBoard(
                board = cached.toBoard(),
                lastUpdated = Instant.ofEpochMilli(cached.fetchedAtEpochMillis),
                isOffline = true,
            )
        } else {
            fullEntries = emptyList()
            _uiState.update { current ->
                current.copy(
                    entries = emptyList(),
                    myEntry = null,
                    totalCount = 0,
                    dateRange = "",
                    lastUpdated = null,
                    isLoading = false,
                    isRefreshing = false,
                    isOffline = false,
                    errorMessage = message,
                )
            }
        }
    }

    private fun showBoard(board: LeaderboardBoard, lastUpdated: Instant, isOffline: Boolean) {
        fullEntries = board.entries

        _uiState.update { current ->
            current.copy(
                entries =
                    filterBoard(
                        board.entries,
                        current.query,
                        current.friendsOnly,
                        current.friendIds,
                    ),
                totalCount = board.entries.size,
                myEntry =
                    board.entries.firstOrNull { e ->
                        e.user.id.toString() == meId
                    },
                dateRange = board.dateRange,
                lastUpdated = lastUpdated,
                isLoading = false,
                isRefreshing = false,
                isOffline = isOffline,
                errorMessage = null,
            )
        }
    }

    private fun messageFor(error: HackatimeError): String {
        // 503 = the leaderboard is being generated
        if (error is HackatimeError.Http && error.code == 503) {
            return "The leaderboard is being generated. Try again in a moment."
        }
        return error.toMessage()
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
