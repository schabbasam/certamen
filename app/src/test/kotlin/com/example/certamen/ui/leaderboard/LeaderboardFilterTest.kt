package com.example.certamen.ui.leaderboard

import com.example.certamen.hackatime.domain.model.LeaderboardEntry
import com.example.certamen.hackatime.domain.model.LeaderboardUser
import org.junit.Assert.assertEquals
import org.junit.Test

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
            entry(4, 14L, "fourth rändom person"),
        )

    // actual tests
    @Test
    fun blankQuery() {
        val result = filterBoard(board, "", false, emptySet())
        assertEquals(board, result)
    }

    @Test
    fun trimAndIgnoreCase() {
        val result = filterBoard(board, "  IRs ", false, emptySet())
        assertEquals(listOf(board.first()), result)
    }

    @Test
    fun noMatch() {
        val result = filterBoard(board, "blabla", false, emptySet())
        assertEquals(emptyList<LeaderboardEntry>(), result)
    }

    @Test
    fun unicodeNames() {
        val result = filterBoard(board, "ÄndO ", false, emptySet())
        assertEquals(listOf(board[3]), result)
    }

    @Test
    fun friendsAndQuery() {
        val result = filterBoard(board, "  erson", true, setOf(12L, 13L))
        assertEquals(listOf(board[1], board[2]), result)
    }

    @Test
    fun nonExistentFriends() {
        val result = filterBoard(board, "", true, setOf(23123423L))
        assertEquals(emptyList<LeaderboardEntry>(), result)
    }
}
