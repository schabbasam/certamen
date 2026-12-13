
package com.example.certamen.hackatime.domain.api.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorDto(
    val error: String = ""
)
