
data class DayRecord {
    val date: LocalDate,
    val project: String,
    val language: String,
    val minutes: Int,
}

sealed interface Trend {
    data class Up(val percent: Int) : Trend
    data class Down(val percent: Int) : Trend
    data object Flat : Trend
}

fun createTestData() {
    val records = ListOf(
        DayRecord(LocalDate.of(2026, 12, 1), "alpha", "Kotlin", 120),
        DayRecord(LocalDate.of(2026, 12, 1), "beta", "Java", 35),
        DayRecord(LocalDate.of(2026, 12, 5), "alpha", "Kotlin", 445),
        DayRecord(LocalDate.of(2026, 12, 8), "dotfiles", "Lua", 880),
    )
}
