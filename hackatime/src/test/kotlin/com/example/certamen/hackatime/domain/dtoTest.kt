
package com.example.certamen.hackatime.domain

import org.junit.Test
import org.junit.Assert.assertEquals
import kotlinx.serialization.decodeFromString

import com.example.certamen.hackatime.domain.api.HackatimeJson as HJ
import com.example.certamen.hackatime.domain.api.dto.ErrorDto
import com.example.certamen.hackatime.domain.api.dto.Last7Dto
import com.example.certamen.hackatime.domain.api.dto.ProjectDetailsDto
import com.example.certamen.hackatime.domain.api.dto.SummaryEnvelope
import com.example.certamen.hackatime.domain.api.dto.TodayEnvelope
import com.example.certamen.hackatime.domain.api.dto.UserEnvelope

class dtoTest {

    @Test
    fun errorTest() {
        val e = HJ.decodeFromString<ErrorDto>(
            fixture("error401.json")
        )

        assertEquals("Unauthorized", e.error)
    }

    @Test
    fun last7Test() {
        val d = HJ.decodeFromString<Last7Dto>(
            fixture("last7.json")
        )

        assertEquals(66635L, d.seconds)
        assertEquals(9519.3, d.dailyAverage, 0.0001)
        assertEquals(3, d.languages.size)
        assertEquals("Slint", d.languages[0].name)
        assertEquals(7, d.languages[0].seconds)
        assertEquals(5, d.languages[0].minutes)
        assertEquals("schraubim", d.projects[0].name)
    }

    @Test
    fun projectDetailsTest() {
        val p = HJ.decodeFromString<List<ProjectDetailsDto>>(
            fixture("projects_details.json")
        )

        assertEquals(2, p.size)
        assertEquals("aevum", p[0].name)
        assertEquals("2026-11-02T17:17:10Z", p[0].firstHeartbeat)
        assertEquals(false, p[1].archived)
    }

    @Test
    fun summariesTest() {
        val s = HJ.decodeFromString<SummaryEnvelope>(
            fixture("summaries.json")
        )

        // the test file has 3 days
        assertEquals(3, s.data.size)
        assertEquals("2026-11-15", s.data.first().range.date)
        assertEquals(22712L, s.data.first().grandTotal.seconds)
    }

    @Test
    fun todayTest() {
        val t = HJ.decodeFromString<TodayEnvelope>(
            fixture("today.json")
        ).data

        assertEquals(10414, t.total.seconds)
        assertEquals("2h 53m", t.total.text)
    }

    @Test
    fun userTest() {
        val u = HJ.decodeFromString<UserEnvelope>(
            fixture("user.json")
        ).data

        assertEquals("testuser", u.username)
        assertEquals("Europe/Berlin", u.timezone)
        assertEquals("schabbasäm", u.displayName)
    }

}
