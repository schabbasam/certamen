
package com.example.certamen.domain

import java.time.LocalDate

data class Stats(
    val totalMinutes: Int,
    // a map is a unique key + value
    val minutesByDay: Map<LocalDate, Int>,
    val bestDay: Pair<LocalDate, Int>?,
    val averagePerDay: Double,
    val streak: Int,
    // using list because it is ordered (map isn't)
    val minutesByLanguage: List<Pair<String, Int>>,
    val minutesByProject: List<Pair<String, Int>>,
)
