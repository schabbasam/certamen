
package com.example.certamen.hackatime.domain

import org.junit.Test
import org.junit.Assert.assertEquals
import kotlinx.serialization.decodeFromString

import com.example.certamen.hackatime.domain.api.HackatimeJson as HJ
import com.example.certamen.hackatime.domain.api.toDays
import com.example.certamen.hackatime.domain.api.toDomain
import com.example.certamen.hackatime.domain.api.toLanguages
import com.example.certamen.hackatime.domain.api.dto.Last7Dto
import com.example.certamen.hackatime.domain.api.dto.ProjectDetailsDto
import com.example.certamen.hackatime.domain.api.dto.SummaryEnvelope
import com.example.certamen.hackatime.domain.api.dto.TodayEnvelope
import com.example.certamen.hackatime.domain.api.dto.UserEnvelope

class dtoTest {

    @Test
    fun last7Test() {
        val l = HJ.decodeFromString<Last7Dto>(
            fixture("last7.json")
        ).toLanguages()

        assertEquals("Slint", l[0].name)
        assertEquals(18307L, l[0].seconds)
        assertEquals(l.sortedByDescending { it.seconds }, l)
    }

    @Test
    fun projectDetailsTest() {
        val p = HJ.decodeFromString<List<ProjectDetailsDto>>(
            fixture("projects_details.json")
        ).map { it.toDomain() }
        
        val aevum = p.first { it.name == "aevum" }
        assertEquals(7, aevum.languages.size)
        assertEquals("2026-11-02T17:17:10Z", aevum.firstHeartbeat.toString())
    }

    @Test
    fun summariesTest() {
        val s = HJ.decodeFromString<SummaryEnvelope>(
            fixture("summaries.json")
        ).toDays()

        assertEquals(3, s.data.size)
        assertEquals("2026-11-15", s.data.first().range.date)
        assertEquals(22712L, s[0].totalSeconds)
        assertEquals(22257L, s[0].projects.first { it.name == "aevum" }.seconds)
        assertEquals(s.sortedBy { it.date }, s) // check if it was sorted properly
    }

    @Test
    fun todayTest() {
        val t = HJ.decodeFromString<TodayEnvelope>(
            fixture("today.json")
        ).data.toDomain()

        assertEquals(10414L, t.seconds)
    }

    @Test
    fun userTest() {
        val u = HJ.decodeFromString<UserEnvelope>(
            fixture("user.json")
        ).data.toDomain()

        assertEquals("schabbasäm", u.displayName)
        assertEquals("Europe/Berlin", u.zone.id)
    }

}
