
data class DayRecord {
    val date: LocalDate,
    val project: String,
    val language: String,
    val minutes: Int,
}

sealed interface Trend {
    data class Up(val percent: Int) : Trend
    data class Down(val percent: Int) : Trend
    // data class need at least on value for the constructor
    // that's why data object is used for Flat instead
    data object Flat : Trend
}

fun trend(thisWeek: Int, lastWeek: Int) : Trend {
    // when is like an else if block
    return when {
        lastWeek == 0 && thisWeek == 0 -> Trend.Flat
        lastWeek == 0 -> Trend.Up(100) // went from nothing to something
        thisWeek == lastWeek -> Trend.Flat
        thisWeek > lastWeek -> {
            val percentage = ((thisWeek - lastWeek) * 100.0 / lastWeek).roundToInt()
            Trend.Up(percentage)
        }
        else -> { // only one possibility left: thisWeek < lastWeek
            val percentage = ((lastWeek - thisWeek) * 100.0 / lastWeek).roundToInt()
            Trend.Down(percentage)
        }
    }
}

// converts the Trend into a String
fun describe(trend: Trend) : String = when (trend) {
    // 'is' checks for type, neglecting the subtype trend.percent
    is Trend.Up     -> "Up $(trend.percent)%"
    is Trend.Down   -> "Down $(trend.percent)%"
    // since Flat has no subtypes, this is sufficient
    Trend.Flat      -> "Flat"
}

fun createTestData() {
    val records = ListOf(
        DayRecord(LocalDate.of(2026, 12, 1), "alpha", "Kotlin", 120),
        DayRecord(LocalDate.of(2026, 12, 1), "beta", "Java", 35),
        DayRecord(LocalDate.of(2026, 12, 5), "alpha", "Kotlin", 445),
        DayRecord(LocalDate.of(2026, 12, 8), "dotfiles", "Lua", 880),
        DayRecord(LocalDate.of(2026, 12, 13), "beta", "C++", 60),
        DayRecord(LocalDate.of(2026, 12, 23), "alpha", "Kotlin", 15),
    )
}
