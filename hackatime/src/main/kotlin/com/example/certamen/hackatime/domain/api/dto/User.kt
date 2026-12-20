package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable data class UserEnvelope(val data: UserDto)

@Serializable
data class UserDto(
    val id: String,
    val username: String,
    @SerialName("display_name") val displayName: String,
    val timezone: String,
    val photo: String? = null,
)
