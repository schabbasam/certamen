package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable data class TotalSecondsDto(@SerialName("total_seconds") val totalSeconds: Long)
