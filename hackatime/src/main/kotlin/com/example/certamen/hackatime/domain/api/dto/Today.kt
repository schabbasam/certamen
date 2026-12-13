
package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class TodayEnvelope(
    val data: TodayDto
)

@Serializable
data class TodayDto(
    @SerialName("grand_total") val total: Total,
)

@Serializable
data class Total(
    val text: String,
    // 86k seconds in a day is still way below the max Int size
    @SerialName("total_seconds") val seconds: Int,
)
