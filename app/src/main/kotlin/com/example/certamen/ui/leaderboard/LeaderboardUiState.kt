package com.example.certamen.ui.leaderboard

import com.example.certamen.hackatime.domain.model.LeaderboardEntry
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import java.time.Instant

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

fun filterBoard(
    entries: List<LeaderboardEntry>,
    query: String,
    friendsOnly: Boolean,
    friendIds: Set<Long>,
): List<LeaderboardEntry> {
    val q = query.trim()

    return entries.filter { entry ->
        val matchesQuery = q.isEmpty() || entry.user.username.contains(q, ignoreCase = true)
        val matchesFriends = !friendsOnly || entry.user.id in friendIds
        matchesQuery && matchesFriends
    }
}
