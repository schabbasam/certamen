
package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class ProjectEnvelope(
    val projects: List<ProjectDetailsDto> = emptyList()
)

@Serializable
data class ProjectDetailsDto(
    val name: String,
    @SerialName("total_seconds") val total: Long,
    val languages: List<String>,
    @SerialName("repo_url") val repoUrl: String?,
    @SerialName("first_heartbeat") val firstHeartbeat: String?,
    @SerialName("last_heartbeat") val lastHeartbeat: String?,
    val archived: Boolean,
)
