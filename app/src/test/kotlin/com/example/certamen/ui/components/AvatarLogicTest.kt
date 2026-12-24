package com.example.certamen.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class AvatarLogicTest {

    @Test
    fun `avatarColorIndex returns values in 0 until 6 for several ids`() {
        val ids = listOf("abc", "user1", "hello-world", "12345", "", "z")
        for (id in ids) {
            val index = avatarColorIndex(id, 6)
            assert(index in 0 until 6) { "Index $index for id '$id' was out of range 0 until 6" }
        }
    }

    @Test
    fun `avatarColorIndex gives the same index for the same id every time`() {
        val id = "deterministic-id"
        val first = avatarColorIndex(id, 6)
        repeat(10) {
            assertEquals(first, avatarColorIndex(id, 6))
        }
    }

    @Test
    fun `avatarColorIndex returns 0 when paletteSize is 1`() {
        val ids = listOf("abc", "user1", "hello-world", "")
        for (id in ids) {
            assertEquals(0, avatarColorIndex(id, 1))
        }
    }

    @Test
    fun `avatarColorIndex is independent of character order`() {
        assertEquals(avatarColorIndex("abc", 6), avatarColorIndex("cba", 6))
    }
}
