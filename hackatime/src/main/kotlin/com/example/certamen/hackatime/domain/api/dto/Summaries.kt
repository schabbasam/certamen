
package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class SummaryEnvelope(
    val data: List<DayDto> = emptyList()
)

@Serializable
data class DayDto(
    @SerialName("grand_total") val grandTotal: GrandTotalDto = GrandTotalDto(),
    val projects: List<SliceDto> = emptyList(),
    val range: RangeDto,
)

@Serializable
data class RangeDto(
    // no default since a day without date is unusable
    val date: String,    
)

@Serializable
data class GrandTotalDto(
    @SerialName("total_seconds") val seconds: Long = 0,
    val text: String = "",
)

@Serializable
data class SliceDto(
    val name: String = "",
    @SerialName("total_seconds") val seconds: Long = 0,
    val percent: Double = 0.0,
)
