
package com.example.certamen.hackatime.domain

import java.time.LocalDate

data class DayRecord (
    val date: LocalDate,
    val project: String,
    val language: String,
    val minutes: Int,
)
