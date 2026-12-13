
package com.example.certamen.hackatime.model

// these are the data objects actually used be the app
// completly seperate from the json and stuff

data class ProjectTime(
    val name: String,
    val seconds: Int,
)

data class LanguageTime(
    val name: String,
    val seconds: Int,
)

data class TodayStatus(
    val totalSeconds: Int
)

data class UserInfo(
    val displayName: String,
    val username: String,
    val zone: java.time.ZoneId,
)

data class ProjectDetails(
    val name: String,
    val totalSeconds: Int,
    val languages: List<String>,
    val repoUrl: String?,
    val firstHeartbeat: java.time.Instant?,
    val lastHeartbeat: java.time.Instant?,
    val archived: Boolean,
)
