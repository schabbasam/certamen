
package com.example.certamen.domain

import java.time.LocalDate

data class DayRecord (
    val date: LocalDate,
    val project: String,
    val language: String,
    val minutes: Int,
)
