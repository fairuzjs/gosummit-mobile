package com.example.gosummit

import com.example.gosummit.feature.basecamp.ui.computeBasecampProgressFraction
import com.example.gosummit.feature.basecamp.ui.formatBasecampOccupancyPercent
import org.junit.Assert.assertEquals
import org.junit.Test

class BasecampAtelierLogicTest {

    @Test
    fun computeBasecampProgressFraction_handlesNormalZeroAndOverflow() {
        assertEquals(0f, computeBasecampProgressFraction(occupied = 0L, capacity = 100L), 0.0001f)
        assertEquals(0.68f, computeBasecampProgressFraction(occupied = 68L, capacity = 100L), 0.0001f)
        assertEquals(1f, computeBasecampProgressFraction(occupied = 120L, capacity = 100L), 0.0001f)
        assertEquals(0f, computeBasecampProgressFraction(occupied = 10L, capacity = 0L), 0.0001f)
    }

    @Test
    fun formatBasecampOccupancyPercent_roundsAndClampsCleanly() {
        assertEquals("0%", formatBasecampOccupancyPercent(0f))
        assertEquals("68%", formatBasecampOccupancyPercent(0.68f))
        assertEquals("100%", formatBasecampOccupancyPercent(1.25f))
        assertEquals("0%", formatBasecampOccupancyPercent(-0.1f))
    }
}
