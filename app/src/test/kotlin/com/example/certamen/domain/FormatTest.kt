
package com.example.certamen.domain

import org.junit.Test

class DomainTest {
    @Test
    fun test() {
        println("the test started")
    }
}

/*
fun createTestData() {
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

    val total = records.sumOf { it.minutes }
    println("total minutes: ${total} min")
    val perDate = records
        .groupBy { it.date }
        .mapValue { (_, a) -> a.sumOf { it.minutes } }
    println("total per ")
}
*/

