package com.example.certamen.hackatime.domain

import com.example.certamen.hackatime.domain.model.DaySummary
import com.example.certamen.hackatime.domain.model.ProjectTime
import com.example.certamen.hackatime.domain.model.fillDays
import com.example.certamen.hackatime.domain.model.rangeStats
import com.example.certamen.hackatime.domain.model.projectTotals
import com.example.certamen.hackatime.domain.model.lastDays
import com.example.certamen.hackatime.domain.model.currentStreak
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StatsTest {
    private fun day(date: String, seconds: Long, projects: List<ProjectTime> = emptyList()) =
        DaySummary(LocalDate.parse(date), seconds, projects)

    @Test
    fun `fillDays fills empty range edges`() {
        val days = listOf(day("2026-12-01", 100))
        val filled = fillDays(days, LocalDate.parse("2026-11-30"), LocalDate.parse("2026-12-02"))
        assertEquals(3, filled.size)
        assertEquals(0L, filled.first().totalSeconds)
        assertEquals(0L, filled.last().totalSeconds)
    }

    @Test
    fun `fillDays two gaps and zero day`() {
        val days = listOf(day("2026-12-01", 100), day("2026-12-04", 0))
        val filled = fillDays(days, LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-04"))
        assertEquals(4, filled.size)
        assertTrue(filled.all { it.date in LocalDate.parse("2026-12-01")..LocalDate.parse("2026-12-04") })
    }

    @Test
    fun `rangeStats empty`() {
        val s = rangeStats(emptyList())
        assertEquals(0L, s.totalSeconds)
        assertEquals(0, s.activeDays)
        assertEquals(null, s.bestDay)
    }

    @Test
    fun `rangeStats averages over active days only`() {
        val s = rangeStats(listOf(day("2026-12-01", 100), day("2026-12-02", 0), day("2026-12-03", 300)))
        assertEquals(400L, s.totalSeconds)
        assertEquals(2, s.activeDays)
        assertEquals(200L, s.averageSecondsPerActiveDay)
        assertEquals("2026-12-03", s.bestDay!!.date.toString())
    }

    @Test
    fun `projectTotals merges duplicate names in one day`() {
        val days = listOf(
            day("2026-12-01", 300, listOf(
                ProjectTime("aevum", 160),
                ProjectTime("aevum", 50),
                ProjectTime("x", 150),
            ))
        )
        val totals = projectTotals(days)
        assertEquals(2, totals.size)
        assertEquals(ProjectTime("aevum", 210), totals[0])
        assertEquals(ProjectTime("x", 150), totals[1])
    }

    @Test
    fun `lastDays n larger than list`() {
        val days = listOf(day("2026-12-01", 1), day("2026-12-02", 2))
        assertEquals(days, lastDays(days, 10, LocalDate.parse("2026-12-02")))
    }

    @Test
    fun `lastDays inclusive of today and newest n`() {
        val days = (1..5).map { day("2026-12-0$it", it.toLong()) }
        val last = lastDays(days, 2, LocalDate.parse("2026-12-05"))
        assertEquals(listOf("2026-12-04", "2026-12-05"), last.map { it.date.toString() })
    }

    @Test
    fun `streak stops at first gap, ignores later active days`() {
        val days = listOf(
            day("2026-12-01", 100),  // active but after the gap -> must NOT count
            day("2026-12-02", 0),    // gap -> stops here
            day("2026-12-03", 100),  // active
            day("2026-12-04", 100),  // active (today)
        )
        assertEquals(2, currentStreak(days, LocalDate.parse("2026-12-04")))
    }

    @Test
    fun `streak today zero starts from yesterday`() {
        val days = listOf(
            day("2026-12-01", 100), day("2026-12-02", 100), day("2026-12-03", 100),
            day("2026-12-04", 0),   // today, zero
        )
        assertEquals(3, currentStreak(days, LocalDate.parse("2026-12-04")))
    }

    @Test
    fun `streak empty list is zero`() {
        assertEquals(0, currentStreak(emptyList(), LocalDate.parse("2026-12-04")))
    }
}
