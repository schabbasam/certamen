package com.example.certamen.hackatime.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// these are the data objects actually used be the app
// completly seperate from the json and stuff

data class ProjectTime(
    val name: String,
    val seconds: Long,
)

data class LanguageTime(
    val name: String,
    val seconds: Long,
)

data class TodayStatus(val totalSeconds: Long)

data class UserInfo(
    val id: String,
    val displayName: String,
    val username: String,
    val zone: java.time.ZoneId,
    val avatarUrl: String? = null,
)

data class ProjectDetails(
    val name: String,
    val totalSeconds: Long,
    val languages: List<String>,
    val repoUrl: String?,
    val firstHeartbeat: java.time.Instant?,
    val lastHeartbeat: java.time.Instant?,
    val archived: Boolean,
)

data class DaySummary(
    val date: java.time.LocalDate,
    val totalSeconds: Long,
    val projects: List<ProjectTime>,
)

enum class LeaderboardPeriod(
    val apiPath: String,
    val label: String,
) {
    Daily("daily", "Today"),
    Weekly("weekly", "7 days"),
}

data class LeaderboardUser(
    val id: Long,
    val username: String,
    val avatarUrl: String? = null,
)

data class LeaderboardEntry(
    val rank: Int,
    val user: LeaderboardUser,
    val totalSeconds: Long,
)

data class LeaderboardBoard(
    val period: LeaderboardPeriod,
    val startDate: LocalDate,
    val dateRange: String,
    val generatedAt: Instant?,
    val entries: List<LeaderboardEntry>,
)

data class PersonStats(
    val last24hSeconds: Long,
    val last7dSeconds: Long,
)
