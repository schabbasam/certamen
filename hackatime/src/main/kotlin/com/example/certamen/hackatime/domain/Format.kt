
package com.example.certamen.hackatime.domain

import java.time.format.DateTimeFormatter
import java.util.Locale

// seconds -> HH:MM / HHh MMm (first one is compact)
fun formatDuration(seconds: Long, compact: Boolean = false) : String {
    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    
    return if (compact) {
        "${hours}:${minutes.toString().padStart(2, '0')}"
    } else {
        if (hours == 0L) {
            "${minutes}m"
        } else {
            "${hours}h ${minutes}m"
        }
    }
}

private val shortDate: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH)
// dd MMM means padded day + short month name
