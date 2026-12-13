
package com.example.certamen.hackatime.domain.model

data class RangeStats(
    val totalSeconds: Long,
    val activeDays: Int,
    val aveargeSecondsPerActiveDay: Long,
    val bestDay: DaySummary?,
)

fun fillDays(days: List<DaySummary>, from: LocalDate, to: LocalDate): List<DaySummary> {
    val byDate = days.associateBy { it.date } // Map<date, DaySummary>
    val resultMap = byDate.toMutableMap() 
    
    var current = from
    while (!current.isAfter(to)) {
        resultMap.putIfAbsent(
            current,
            DaySummary(
                date = current,
                projects = emptyList(),
                totalSeconds = 0L
            )
        )
        current = current.plusDays(1)
    }

    return resultMap
        .filterKeys { it in from..to }
        .toSortedMap()
        .values
        .toList()
}

