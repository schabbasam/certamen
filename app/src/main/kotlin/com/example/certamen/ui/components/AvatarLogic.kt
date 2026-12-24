package com.example.certamen.ui.components

fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }

    val result =
        when (parts.size) {
            0 -> "?"
            1 -> parts[0].take(2) // first two letters
            else -> parts[0].take(1) + parts[1].take(1)
        }

    return result.uppercase()
}

fun avatarColorIndex(id: String, paletteSize: Int): Int = id.sumOf { it.code }.mod(paletteSize)
