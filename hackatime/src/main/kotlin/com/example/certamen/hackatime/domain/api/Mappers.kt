
package com.example.certamen.hackatime.api

import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId

import com.example.certamen.hackatime.domain.api.dto.*
import com.example.certamen.hackatime.domain.model.DaySummary
import com.example.certamen.hackatime.domain.model.ProjectTime
import com.example.certamen.hackatime.domain.model.TodayStatus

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

fun TodayDto.toDomain(): TodayStatus = TodayStatus(
    totalSeconds = Total.seconds.toLong()
)

fun UserDto.toDomain(): UserInfo = UserInfo(
    displayName = displayName,
    username = username,
    zone = ZoneId.of(timezone)
)

fun Last7Dto.toLanguages(): List<LanguageTime> =
    languages.map { lang ->
        LanguageTime(
            name = lang.name,
            seconds = lang.total,
        )
    }

fun ProjectDetailsDto.toDomain(): ProjectDetails = ProjectDetails(
    name = name,
    totalSeconds = total,
    languages = languages,
    repoUrl = repoUrl,
    firstHeartbeat = firstHeartbeat?.let(Instant::parse),
    lastHeartbeat = lastHeartbeat?.let(Instant::parse),
    archived = archived,
)

