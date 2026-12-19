package com.example.gosummit

import com.example.gosummit.domain.model.HikerPaceProfile
import com.example.gosummit.domain.model.HikingTimeInput
import com.example.gosummit.domain.model.HikingTimeMethod
import com.example.gosummit.domain.model.PackLoadCategory
import com.example.gosummit.domain.model.SchedulePlanMode
import com.example.gosummit.domain.model.SlopeCategory
import com.example.gosummit.domain.model.TrailSurfaceCondition
import com.example.gosummit.domain.model.calculateHikingTime
import com.example.gosummit.domain.model.formatClockTime
import com.example.gosummit.domain.model.formatDurationMinutesId
import com.example.gosummit.domain.model.formatHikingTimeShareText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HikingTimeTest {

    @Test
    fun naismithBaseline_matchesStandardFormulaWithoutRest() {
        // 5 km horizontal (1 hr) + 600 m gain (1 hr) = 120 min ascent
        // Slope = 600 / 5000 = 0.12 (~6.84 deg -> moderate descent: 60 - 20 = 40 min -> clamped to 5/6.5*60 = 46 min)
        val input = HikingTimeInput(
            oneWayDistanceKm = 5.0,
            elevationGainMeters = 600,
            method = HikingTimeMethod.NAISMITH,
            pace = HikerPaceProfile.NORMAL,
            packLoad = PackLoadCategory.LIGHT,
            terrain = TrailSurfaceCondition.GOOD,
            restMinutesPerHour = 0,
            summitBreakMinutes = 0,
            scheduleMode = SchedulePlanMode.FROM_DEPARTURE,
            anchorTimeMinutesOfDay = 7 * 60
        )

        val result = calculateHikingTime(input)
        assertEquals(120, result.ascentMinutes)
        assertEquals(46, result.descentMinutes)
        assertEquals(166, result.totalRoundTripMinutes)
        assertEquals(SlopeCategory.GENTLE, result.slopeCategory)
        assertEquals("07:00", formatClockTime(result.departureMinutesOfDay))
        assertEquals("09:00", formatClockTime(result.summitArrivalMinutesOfDay))
        assertFalse(result.finishesAfterDark)
    }

    @Test
    fun toblerAndMultipliers_slowDownOnSteepTerrainAndHeavyPack() {
        val lightNormal = calculateHikingTime(
            HikingTimeInput(
                oneWayDistanceKm = 6.0,
                elevationGainMeters = 1800,
                method = HikingTimeMethod.TOBLER,
                pace = HikerPaceProfile.NORMAL,
                packLoad = PackLoadCategory.LIGHT,
                terrain = TrailSurfaceCondition.GOOD
            )
        )
        val heavyTechnical = calculateHikingTime(
            HikingTimeInput(
                oneWayDistanceKm = 6.0,
                elevationGainMeters = 1800,
                method = HikingTimeMethod.TOBLER,
                pace = HikerPaceProfile.RELAXED,
                packLoad = PackLoadCategory.HEAVY,
                terrain = TrailSurfaceCondition.TECHNICAL
            )
        )

        assertTrue(heavyTechnical.ascentMinutes > lightNormal.ascentMinutes)
        assertTrue(heavyTechnical.totalRoundTripMinutes > lightNormal.totalRoundTripMinutes)
        assertEquals(SlopeCategory.MODERATE, lightNormal.slopeCategory)
    }

    @Test
    fun sunriseTargetMode_calculatesBackwardDepartureAcrossMidnight() {
        val input = HikingTimeInput(
            trailName = "Gunung Prau (Via Patak Banteng)",
            oneWayDistanceKm = 5.0,
            elevationGainMeters = 1200, // Naismith up = 1 + 2 = 3h = 180m (no rest)
            method = HikingTimeMethod.NAISMITH,
            pace = HikerPaceProfile.NORMAL,
            packLoad = PackLoadCategory.LIGHT,
            terrain = TrailSurfaceCondition.GOOD,
            restMinutesPerHour = 0,
            summitBreakMinutes = 30,
            scheduleMode = SchedulePlanMode.FOR_SUNRISE_TARGET,
            anchorTimeMinutesOfDay = 5 * 60 + 30 // 05:30 target
        )

        val result = calculateHikingTime(input)
        assertEquals("05:30", formatClockTime(result.summitArrivalMinutesOfDay))
        assertEquals("02:30", formatClockTime(result.departureMinutesOfDay))
        assertEquals("06:00", formatClockTime(result.summitDepartureMinutesOfDay))

        // Check midnight wraparound (target 01:00 with 3h ascent -> depart 22:00)
        val wrap = calculateHikingTime(input.copy(anchorTimeMinutesOfDay = 60))
        assertEquals("22:00", formatClockTime(wrap.departureMinutesOfDay))

        assertEquals("3 jam", formatDurationMinutesId(180))
        assertEquals("2 j 15 mnt", formatDurationMinutesId(135))
        assertEquals("45 mnt", formatDurationMinutesId(45))

        val share = formatHikingTimeShareText(input, result)
        assertTrue(share.contains("Gunung Prau"))
        assertTrue(share.contains("Turn-Around"))
    }
}
