
package com.example.certamen.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StatsTest {

    // ---- test data ----
    val records = listOf(
        DayRecord(LocalDate.of(2026, 12, 1), "alpha", "Kotlin", 120),
        DayRecord(LocalDate.of(2026, 12, 1), "beta", "TypeScript", 45),
        DayRecord(LocalDate.of(2026, 12, 2), "alpha", "Kotlin", 90),
        DayRecord(LocalDate.of(2026, 12, 4), "alpha", "Kotlin", 200),
        DayRecord(LocalDate.of(2026, 12, 4), "beta", "TypeScript", 30),
        DayRecord(LocalDate.of(2026, 12, 5), "alpha", "Kotlin", 60),
        DayRecord(LocalDate.of(2026, 12, 5), "beta", "TypeScript", 60),
        DayRecord(LocalDate.of(2026, 12, 6), "alpha", "Kotlin", 150),
        DayRecord(LocalDate.of(2026, 12, 6), "configs", "Lua", 20),
    )
    private val dec1 = LocalDate.of(2026, 12, 1)
    private val dec6 = LocalDate.of(2026, 12, 6)
    

    // ---- test functions ----
    @Test fun 'total minutes'() {
        assertEquals(775, computeStats(testRecords, dec1, dec6).totalMinutes)
    }
}
