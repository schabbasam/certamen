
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

fun computeStats(records: List<DayRecords>, from: LocalDate, to: LocalDate) : Stats {
    val totalMinutes = records.sumOf { it.minutes }

    // this is better than 'associate' because multiple
    // records with the same date don't overwrite each other
    val minutesByDay = records
        .groupBy { it.date }
        .mapValues { (_, dayRecord) -> {
            dayRecord.sumOf { it.minutes }
        }

    val bestDay = minutesByDay.maxByOrNull { it.value }
        ?.let { it.key to it.value }

    val streak = 0 // idk how to do that rn

    val minutesByLanguage = records
        .groupBy { it.language }
        .map { (language, record) -> {
            language to record.sumOf { it.minutes }
        }

    val minutesByProject = records
        .groupBy { it.project }
        .map { (project, record) -> {
            project to record.sumOf { it.minutes }
        }
}
