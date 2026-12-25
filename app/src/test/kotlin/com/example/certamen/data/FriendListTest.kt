package com.example.certamen.data

import org.junit.Assert.assertEquals
import org.junit.Test

class FriendListTest {

    @Test
    fun addFriendToEmptyList() {
        val result = addFriend(emptyList(), Friend(id = 1L, displayName = "testFriend"))

        assertEquals(1, result.size)
        assertEquals("testFriend", result.first().displayName)
    }
}
