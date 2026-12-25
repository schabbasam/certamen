package com.example.certamen.data

import com.example.certamen.hackatime.domain.api.HackatimeJson
import kotlinx.serialization.encodeToString
import org.junit.Assert.assertEquals
import org.junit.Test

class FriendListTest {

    @Test
    fun addFriendToEmptyList() {
        val result = addFriend(emptyList(), Friend(id = 1L, displayName = "Alice"))
        assertEquals(1, result.size)
        assertEquals("Alice", result.first().displayName)
    }

    @Test
    fun addFriendWithDuplicateIdKeepsOriginal() {
        val original = listOf(Friend(id = 1L, displayName = "Alice"))
        val result = addFriend(original, Friend(id = 1L, displayName = "Bob"))

        assertEquals(1, result.size)
        assertEquals("Alice", result.first().displayName) // first add wins
    }

    @Test
    fun addFriendWithDifferentIdsPreservesOrder() {
        val original = listOf(Friend(id = 1L, displayName = "Alice"))
        val result = addFriend(original, Friend(id = 2L, displayName = "Bob"))

        assertEquals(2, result.size)
        assertEquals(listOf(1L, 2L), result.map { it.id })
    }

    @Test
    fun removeFriendExistingId() {
        val original =
            listOf(
                Friend(id = 1L, displayName = "Alice"),
                Friend(id = 2L, displayName = "Bob"),
            )
        val result = removeFriend(original, 1L)

        assertEquals(1, result.size)
        assertEquals(2L, result.first().id)
    }

    @Test
    fun removeFriendMissingIdLeavesListUnchanged() {
        val original = listOf(Friend(id = 1L, displayName = "Alice"))
        val result = removeFriend(original, 99L)

        assertEquals(original, result)
    }

    @Test
    fun removeFriendFromEmptyListStaysEmpty() {
        val result = removeFriend(emptyList(), 1L)
        assertEquals(emptyList<Friend>(), result)
    }

    @Test
    fun friendListJsonRoundTrip() {
        val original =
            listOf(
                Friend(id = 1L, displayName = "Alice", avatarUrl = "https://example.com/a.png"),
                Friend(id = 2L, displayName = "Bob", avatarUrl = null),
            )
        val json = HackatimeJson.encodeToString(original)
        val decoded = HackatimeJson.decodeFromString<List<Friend>>(json)

        assertEquals(original, decoded)
    }
}
