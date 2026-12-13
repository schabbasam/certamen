
package com.example.certamen.hackatime

import org.junit.Test
import org.junit.Assert.assertEquals
import kotlinx.serialization.decodeFromString

import com.example.certamen.hackatime.api.HackatimeJson
import com.example.certamen.hackatime.api.dto.SummaryEnvelope

class SummaryDtoTest(
    
    val s = HackatimeJson.decodeFromString<SummaryEnvelope>(
        fixture("summaries.json")
    )
    
    @Test
    fun `check loaded days`() {
        // the test file has 3 days
        assertEquals(3, s.data.size)
    }
)
