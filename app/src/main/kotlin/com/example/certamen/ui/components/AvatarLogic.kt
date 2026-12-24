package com.example.certamen.ui.components

fun avatarColorIndex(id: String, paletteSize: Int): Int = id.sumOf { it.code }.mod(paletteSize)
