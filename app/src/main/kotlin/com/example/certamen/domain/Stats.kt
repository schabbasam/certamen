
package com.example.certamen.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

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

    // for the average
    // between() counts the day changes, but because we are including both
    // start and end, we need to add one
    val dayCount = ChronoUnit.DAYS.between(from, to) + 1
    val average = if (dayCount > 0) {
        totalMinutes.toDouble() / dayCount
    } else {
        0.0
    }

    // streak
    val longestStreak = 0
    val currentStreak = 0
    val yesterday: LocalDate? = null

    for (date in minutesByDay.keys.sorted()) {
        // '!!' tells kotlin that I'm sure this isn't null
        if (yesterday != null && date == yesterday!!.plusDays(1)) {
            currentStreak++
        } else {
            currentStreak = 1
        }

        longestStreak = maxOf(longestStreak, currentStreak)
        yesterday = date
    }

    val minutesByLanguage = records
        .groupBy { it.language }
        .map { (language, record) -> {
            language to record.sumOf { it.minutes }
        }
        .sortedByDescending { it.minutes }

    val minutesByProject = records
        .groupBy { it.project }
        .map { (project, record) -> {
            project to record.sumOf { it.minutes }
        }
        .sortedByDescending { it.minutes }

    return Stats {
        totalMinutes = totalMinutes,
        minutesByDay = minutesByDay,
        bestDay = bestDay,
        averagePerDay = average,
        streak = currentStreak,
        minutesByLanguage = minutesByLanguage,
        minutesByProject = minutesByProject,
    }
}
