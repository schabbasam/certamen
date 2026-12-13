
package com.example.certamen.hackatime.api.dto

// convert into data transfer objects (DTOs) for summaries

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
    
)

@Serializable
data class GrandTotalDto(

)

@Serializable
data class SliceDto(

)
