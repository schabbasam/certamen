
package com.example.certamen.hackatime.domain

import java.time.format.DateTimeFormatter
import java.util.Locale

// minutes -> HH:MM / HHh MMm (first one is compact)
fun formatDuration(duration: Int, compact: Boolean = false) : String {
    val hours = duration / 60
    val minutes = (duration % 60).toString().padStart(2, '0')
    
    return if (compact) {
        "${hours}:${minutes}"
    } else {
        "${hours}h ${minutes}m"
    }
}

private val shortDate: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH)
// dd MMM means padded day + short month name
