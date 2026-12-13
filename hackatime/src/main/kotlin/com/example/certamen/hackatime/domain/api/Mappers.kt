
package com.example.certamen.hackatime.api

import java.time.LocalDate
import java.time.Instant

import com.example.certamen.hackatime.domain.api.dto.*
import com.example.certamen.hackatime.domain.model.DaySummary
import com.example.certamen.hackatime.domain.model.ProjectTime

// create a sorted list of DaySummarys 
fun SummaryEnvelope.toDays(): List<DaySummary> =
    data.map { day ->
        DaySummary(
            date = LocalDate.parse(day.range.date),
            totalSeconds = day.totalSeconds,
            projects = day.projects
                // same projects get unified
                .groupBy { it.name }
                .map { (name, slices) ->
                    ProjectTime(
                        name,
                        slices.sumOf { it.totalSeconds }
                    )
                }
                .sortedByDescending { it.seconds }
        )
    }.sortedBy { it.date }


