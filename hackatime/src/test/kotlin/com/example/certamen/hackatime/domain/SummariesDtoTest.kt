
package com.example.certamen.hackatime.domain

import org.junit.Test
import org.junit.Assert.assertEquals
import kotlinx.serialization.decodeFromString

import com.example.certamen.hackatime.domain.api.HackatimeJson
import com.example.certamen.hackatime.domain.api.dto.SummaryEnvelope

class SummaryDtoTest {
    
    @Test
    fun `check loaded days`() {
        val s = HackatimeJson.decodeFromString<SummaryEnvelope>(
            fixture("summaries.json")
        )

        // the test file has 3 days
        assertEquals(3, s.data.size)
        assertEquals("2026-11-15", s.data.first().range.date)
        assertEquals(22712L, s.data.first().grandTotal.seconds)
    }
}
