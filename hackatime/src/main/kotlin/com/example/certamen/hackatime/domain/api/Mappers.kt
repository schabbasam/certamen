package com.example.certamen.hackatime.domain.api

import com.example.certamen.hackatime.domain.api.dto.*
import com.example.certamen.hackatime.domain.model.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// create a sorted list of DaySummarys
fun SummaryEnvelope.toDays(): List<DaySummary> =
    data
        .map { day ->
            DaySummary(
                date = LocalDate.parse(day.range.date),
                totalSeconds = day.grandTotal.seconds,
                projects =
                    day.projects
                        // same projects get unified
                        .groupBy { it.name }
                        .map { (name, slices) ->
                            ProjectTime(
                                name,
                                slices.sumOf { it.total },
                            )
                        }
                        .sortedByDescending { it.seconds },
            )
        }
        .sortedBy { it.date }

fun TodayDto.toDomain(): TodayStatus = TodayStatus(totalSeconds = total.seconds.toLong())

fun UserDto.toDomain(): UserInfo =
    UserInfo(
        id = id,
        avatarUrl = photo?.takeIf { it.isNotBlank() },
        zone = runCatching { ZoneId.of(timezone) }.getOrDefault(ZoneId.systemDefault()),
        displayName = displayName,
        username = username,
    )

fun Last7Dto.toLanguages(): List<LanguageTime> =
    languages
        .map { LanguageTime(name = it.name, seconds = it.total) }
        .sortedByDescending { it.seconds }

fun ProjectDetailsDto.toDomain(): ProjectDetails =
    ProjectDetails(
        name = name,
        totalSeconds = total,
        languages = languages.distinctBy { it.lowercase() },
        repoUrl = repoUrl,
        // filter out blank heartbeats
        firstHeartbeat = firstHeartbeat?.takeIf { it.isNotBlank() }?.let(Instant::parse),
        lastHeartbeat = lastHeartbeat?.takeIf { it.isNotBlank() }?.let(Instant::parse),
        archived = archived,
    )

fun LeaderboardDto.toDomain(period: LeaderboardPeriod): LeaderboardBoard {

    val boardEntries: List<LeaderboardEntry> = entries.map { e ->
        LeaderboardEntry(
            rank = e.rank,
            user = LeaderboardUser(e.user.id, e.user.username, e.user.avatarUrl),
            totalSeconds = e.totalSeconds,
        )
    }

    return LeaderboardBoard(
        period = period,
        startDate = runCatching { LocalDate.parse(startDate) }.getOrDefault(LocalDate.now()),
        dateRange = dateRange,
        generatedAt = generatedAt?.let { runCatching { Instant.parse(it) }.getOrNull() },
        entries = boardEntries,
    )
}
