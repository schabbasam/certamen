package com.example.certamen.data

fun heatLevel(seconds: Long): Int {
    // 3600s = 1 hours
    val step = 3600L
    return when {
        seconds <= 0L -> 0
        seconds < 1 * step -> 2
        seconds < 2 * step -> 3
        seconds < 3 * step -> 4
        seconds < 4 * step -> 5
        seconds < 5 * step -> 6
        seconds < 6 * step -> 7
        seconds < 8 * step -> 8
        else -> 9
    }
}
