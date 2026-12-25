package com.example.certamen.ui.leaderboard

data class LeaderboardUiState(
    val period: LeaderboardPeriod = LeaderboardPeriod.Daily,
    val query: String = "",
    val friendsOnly: Boolean = false,
    val entries: List<LeaderboardEntry> = emptyList(),
    val myEntry: LeaderboardEntry? = null,
    val friendIds: Set<Long> = emptySet(),
    val totalCount: Int = 0,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val errorMessage: String? = null,
    val showCountryNotice: Boolean = false,
    val dateRange: String = "",
    val lastUpdated: Instant? = null,
)
