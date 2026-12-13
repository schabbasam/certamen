
package com.example.certamen.hackatime.domain.model

import java.time.LocalDate

data class RangeStats(
    val totalSeconds: Long,
    val activeDays: Int,
    val averageSecondsPerActiveDay: Long,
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

fun rangeStats(days: List<DaySummary>): RangeStats {
    val total = days.sumOf { it.totalSeconds }
    val active = days.filter { it.totalSeconds > 0 }
    val best = days.maxByOrNull { it.totalSeconds }
        ?.takeIf { it.totalSeconds > 0 }
    val average = if (active.isEmpty()) 0L else total / active.size

    return RangeStats(
        totalSeconds = total,
        activeDays = active.size,
        averageSecondsPerActiveDay = average,
        bestDay = best,
    )
}

fun projectTotals(days: List<DaySummary>): List<ProjectTime> =
    days
        .flatMap { it.projects }
        .groupBy { it.name }
        .map { (name, group) -> ProjectTime(name, group.sumOf { it.seconds }) }
        .sortedByDescending { it.seconds }

fun lastDays(days: List<DaySummary>, n: Int, today: LocalDate): List<DaySummary> =
    days
        .filter { it.date <= today }
        .sortedBy { it.date }
        .takeLast(n)

fun currentStreak(days: List<DaySummary>, today: LocalDate): Int {
    val byDate = days.associateBy { it.date }
    val start = if ((byDate[today]?.totalSeconds ?: 0L) > 0) today else today.minusDays(1)

    return generateSequence(start) { it.minusDays(1) }
        .map { byDate[it] }
        // the moment a condition is false, takeWhile moves on
        // it stops when a today isn't in days or if everything is 0
        .takeWhile { (it?.totalSeconds ?: 0L) > 0 }
        .count()
}
