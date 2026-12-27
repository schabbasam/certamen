package com.example.certamen.data

// i want more precise steps later
// for now one shade every 3 hours is fine
fun heatLevel(seconds: Long): Int =
    when {
        seconds <= 0 -> 0
        seconds < 10800 -> 2
        seconds < 21600 -> 3
        else -> 4
    }
