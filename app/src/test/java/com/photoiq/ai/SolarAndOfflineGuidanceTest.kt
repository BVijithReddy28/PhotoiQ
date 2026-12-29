package com.photoiq.ai

import com.photoiq.ai.core.util.SolarCalculator
import com.photoiq.ai.data.repository.PhotographyCatalog
import com.photoiq.ai.domain.model.AiSource
import com.photoiq.ai.domain.model.PhotographyMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class SolarAndOfflineGuidanceTest {

    @Test
    fun `solar calculator computes valid AM sunrise and PM sunset for Hyderabad`() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.DECEMBER, 29, 12, 0, 0)
        }
        val info = SolarCalculator.calculateForLocation(17.3850, 78.4867, cal)
        assertTrue(info.sunriseLocal.endsWith("AM"))
        assertTrue(info.sunsetLocal.endsWith("PM"))
        assertTrue(info.eveningGoldenHour.contains("PM"))
    }

    @Test
    fun `offline guidance detects moon photography query and stays transparent`() {
        val guidance = PhotographyCatalog.buildOfflineGuidance(
            question = "How do I shoot the full moon cleanly?",
            modeHint = PhotographyMode.MOON,
            metrics = null
        )
        assertEquals(AiSource.ON_DEVICE, guidance.source)
        assertTrue(guidance.lighting.contains("Moon", ignoreCase = true))
        assertTrue(guidance.confidenceNote.contains("Offline Mode"))
    }
}
