package com.example.certamen.hackatime.domain

import com.example.certamen.hackatime.domain.api.HackatimeJson as HJ
import com.example.certamen.hackatime.domain.api.dto.Last7Dto
import com.example.certamen.hackatime.domain.api.dto.LeaderboardDto
import com.example.certamen.hackatime.domain.api.dto.ProjectDetailsDto
import com.example.certamen.hackatime.domain.api.dto.SummaryEnvelope
import com.example.certamen.hackatime.domain.api.dto.TodayEnvelope
import com.example.certamen.hackatime.domain.api.dto.UserEnvelope
import com.example.certamen.hackatime.domain.api.toDays
import com.example.certamen.hackatime.domain.api.toDomain
import com.example.certamen.hackatime.domain.api.toLanguages
import com.example.certamen.hackatime.domain.model.LeaderboardPeriod
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class MapperTest {

    @Test
    fun last7Test() {
        val l = HJ.decodeFromString<Last7Dto>(fixture("last7.json")).toLanguages()

        assertEquals("Slint", l[0].name)
        assertEquals(18307L, l[0].seconds)
        assertEquals(l.sortedByDescending { it.seconds }, l)
    }

    @Test
    fun projectDetailsTest() {
        val p =
            HJ.decodeFromString<List<ProjectDetailsDto>>(fixture("projects_details.json")).map {
                it.toDomain()
            }

        val aevum = p.first { it.name == "aevum" }
        assertEquals(7, aevum.languages.size)
        assertEquals("2026-11-02T17:17:10Z", aevum.firstHeartbeat.toString())
    }

    @Test
    fun summariesTest() {
        val days = HJ.decodeFromString<SummaryEnvelope>(fixture("summaries.json")).toDays()

        assertEquals(3, days.size)
        assertEquals("2026-11-15", days[0].date.toString())
        assertEquals(22712L, days[0].totalSeconds)
        assertEquals(days.sortedBy { it.date }, days) // check if it was sorted properly
    }

    @Test
    fun todayTest() {
        val t = HJ.decodeFromString<TodayEnvelope>(fixture("today.json")).data.toDomain()

        assertEquals(10414L, t.totalSeconds)
    }

    @Test
    fun userTest() {
        val u = HJ.decodeFromString<UserEnvelope>(fixture("user.json")).data.toDomain()

        assertEquals("schabbasäm", u.displayName)
        assertEquals("Europe/Berlin", u.zone.id)
    }

    @Test
    fun dailyLeaderboardTest() {

        val lb =
            HJ.decodeFromString<LeaderboardDto>(fixture("leaderboard_daily.json"))
                .toDomain(LeaderboardPeriod.Daily)

        assertEquals(LeaderboardPeriod.Daily, lb.period)
        assertEquals(10, lb.entries.size)

        assertEquals("Last 24 hours", lb.dateRange)
        assertEquals("jayovv", lb.entries[0].user.username)
        assertEquals("Shaurya Khari", lb.entries[4].user.username)

        assertEquals(10, lb.entries.map { it.user.id }.distinct().size)
        assertNotNull(lb.generatedAt)
    }

    @Test
    fun weeklyLeaderboardTest() {
        var lb =
            HJ.decodeFromString<LeaderboardDto>(fixture("leaderboard_weekly.json"))
                .toDomain(LeaderboardPeriod.Weekly)

        assertEquals(LeaderboardPeriod.Weekly, lb.period)
        assertEquals(10, lb.entries.size)
        assertEquals("Dec 08 - Dec 14, 2026", lb.dateRange)
        assertEquals("semi-jolly vim", lb.entries[4].user.username)
        assertEquals(10, lb.entries.map { it.user.id }.distinct().size)
        assertNotNull(lb.generatedAt)
    }
}
