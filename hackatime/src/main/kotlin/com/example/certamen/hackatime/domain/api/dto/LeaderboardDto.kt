package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LeaderboardDto(
    val period: String,
    @SerialName("start_date") val startDate: String,
    @SerialName("generated_at") val generatedAt: String? = null,
    @SerialName("date_range") val dateRange: String = "",
    val entries: List<LeaderboardEntryDto> = emptyList(),
)

@Serializable
data class LeaderboardEntryDto(
    val rank: Int,
    val user: LeaderboardUserDto,
    @SerialName("total_seconds") val totalSeconds: Long,
)

@Serializable
data class LeaderboardUserDto(
    val id: Long,
    val username: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
)
