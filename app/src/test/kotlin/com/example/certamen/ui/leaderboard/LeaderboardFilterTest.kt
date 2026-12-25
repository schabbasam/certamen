package com.example.certamen.ui.leaderboard

import com.example.certamen.hackatime.domain.model.LeaderboardEntry
import com.example.certamen.hackatime.domain.model.LeaderboardUser

class LeaderboardFilterTest {

    // helper functions
    private fun entry(rank: Int, id: Long, name: String) =
        LeaderboardEntry(
            rank = rank,
            user = LeaderboardUser(id = id, username = name),
            totalSeconds = 0L, // irrelevant here
        )

    private val board =
        listOf(
            entry(1, 11L, "first random person"),
            entry(2, 12L, "second random person"),
            entry(3, 13L, "third random person"),
            entry(4, 14L, "fourth random person"),
        )
}
