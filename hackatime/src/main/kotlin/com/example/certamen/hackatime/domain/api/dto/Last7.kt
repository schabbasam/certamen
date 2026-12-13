
package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Last7Envelope(
    val data: Last7Dto
)

@Serializable
data class Last7Dto(
    @SerialName("total_seconds") val seconds: Long,
    @SerialName("daily_average") val dailyAverage: Double,
    val languages: List<SliceDto> = emptyList(),
    val projects: List<SliceDto> = emptyList(),
)

// the values for Languages and Projects are the same
@Serializable
data class SliceDto(
    val name: String,
    val percent: Float,

    val hours: Int,
    val minutes: Int,
    val seconds: Int,
)

