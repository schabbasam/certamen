
package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class TotalSecondsDto(
    @SerialName("total_seconds") val totalSeconds: Long
)
