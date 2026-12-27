package com.example.certamen.data

fun heatLevel(seconds: Long): Int =
    when {
        seconds <= 0 -> 0
        seconds < 10800 -> 2
        seconds < 21600 -> 3
        else -> 4
    }
