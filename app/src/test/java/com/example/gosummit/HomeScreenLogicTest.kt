package com.example.gosummit

import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.feature.home.ui.calculateHomeCountdown
import com.example.gosummit.feature.home.ui.formatDisplayClimbingDate
import com.example.gosummit.feature.home.ui.resolveActiveTrailLabel
import com.example.gosummit.feature.home.ui.resolveElevationLabel
import com.example.gosummit.feature.home.ui.resolveMountainDisplayTitle
import com.example.gosummit.feature.home.viewmodel.HomeUiState
import com.example.gosummit.feature.home.viewmodel.computeHomeQuotas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class HomeScreenLogicTest {

    private val zone: ZoneId = ZoneId.of("Asia/Jakarta")

    @Test
    fun computeHomeQuotas_sumsUpcomingOpenSchedulesAndHandlesMissingSchedules() {
        val today = LocalDate.of(2026, 11, 10)
        val agung = Mountain(id = "agung", name = "Gunung Agung", elevationMeters = 3142)
        val arjuno = Mountain(id = "arjuno", name = "Gunung Arjuno", elevationMeters = 3339)
        val semeru = Mountain(id = "semeru", name = "Gunung Semeru", elevationMeters = 3676)

        val schedules = listOf(
            Schedule(
                id = "s1",
                mountainId = "agung",
                startDate = "2026-11-14",
                capacity = 50,
                reservedCount = 5,
                confirmedCount = 15,
                status = "open"
            ),
            Schedule(
                id = "s2",
                mountainId = "agung",
                startDate = "2026-11-21",
                capacity = 40,
                reservedCount = 0,
                confirmedCount = 10,
                status = "open"
            ),
            Schedule(
                id = "s_past",
                mountainId = "agung",
                startDate = "2026-11-01",
                capacity = 50,
                status = "open"
            ),
            Schedule(
                id = "s_arjuno_closed",
                mountainId = "arjuno",
                startDate = "2026-11-15",
                capacity = 30,
                status = "closed"
            )
        )

        val quotas = computeHomeQuotas(listOf(agung, arjuno, semeru), schedules, today)
        val uiState = HomeUiState(availableQuotas = quotas)

        // Agung has 2 upcoming open schedules: (50-20) + (40-10) = 60
        assertEquals(60, uiState.getQuotaForMountain(agung))
        // Arjuno has an upcoming schedule that is closed -> 0
        assertEquals(0, uiState.getQuotaForMountain(arjuno))
        // Semeru has no schedule records -> null (fallback to "Kuota Tersedia")
        assertNull(uiState.getQuotaForMountain(semeru))
    }

    @Test
    fun homeUiState_findMountainForBooking_matchesByIdOrName() {
        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", elevationMeters = 3726)
        val state = HomeUiState(allMountains = listOf(rinjani))

        assertEquals(rinjani, state.findMountainForBooking(Booking(mountainId = "rinjani")))
        assertEquals(rinjani, state.findMountainForBooking(Booking(mountainId = "other", mountainName = "Rinjani")))
        assertNull(state.findMountainForBooking(Booking(mountainId = "unknown", mountainName = "Gunung Kerinci")))
    }

    @Test
    fun resolveMountainDisplayTitle_avoidsDuplicatePrefix() {
        assertEquals("Gunung Rinjani", resolveMountainDisplayTitle("Gunung Rinjani"))
        assertEquals("Gunung Rinjani", resolveMountainDisplayTitle("Rinjani"))
        assertEquals("Gunung Rinjani", resolveMountainDisplayTitle(""))
    }

    @Test
    fun resolveActiveTrailAndElevation_formatsRinjaniAgungArjunoCleanly() {
        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", elevationMeters = 3726)
        val agung = Mountain(id = "agung", name = "Gunung Agung", elevationMeters = 3142)
        val arjuno = Mountain(id = "arjuno", name = "Gunung Arjuno", elevationMeters = 3339)

        assertEquals("Via Sembalun", resolveActiveTrailLabel("Gunung Rinjani", rinjani))
        assertEquals("3.726 mdpl", resolveElevationLabel("Gunung Rinjani", rinjani))
        assertEquals("3.142 mdpl", resolveElevationLabel("Gunung Agung", agung))
        assertEquals("3.339 mdpl", resolveElevationLabel("Gunung Arjuno", arjuno))
    }

    @Test
    fun calculateHomeCountdown_targetsPosko0700CheckIn() {
        // Target: 14 Nov 2026 07:00
        // Current: 10 Nov 2026 01:19 -> 4 days, 5 hours, 41 minutes
        val now = LocalDateTime.of(2026, 11, 10, 1, 19).atZone(zone).toInstant().toEpochMilli()
        val countdown = calculateHomeCountdown("14 Nov 2026", now, zone)

        assertEquals(4L, countdown.days)
        assertEquals(5L, countdown.hours)
        assertEquals(41L, countdown.minutes)
        assertFalse(countdown.isToday)
        assertFalse(countdown.isPast)

        // Past date
        val pastNow = LocalDateTime.of(2026, 11, 16, 10, 0).atZone(zone).toInstant().toEpochMilli()
        val past = calculateHomeCountdown("14 Nov 2026", pastNow, zone)
        assertTrue(past.isPast)
    }

    @Test
    fun formatDisplayClimbingDate_handlesIsoAndDisplayStrings() {
        assertEquals("14 Nov 2026", formatDisplayClimbingDate("2026-11-14"))
        assertEquals("14 Nov 2026", formatDisplayClimbingDate("14 Nov 2026"))
    }

    @Test
    fun homeUiState_usesPrecomputedRatingsAndCountsWhenAvailable() {
        val rinjani = Mountain(id = "rinjani", name = "Gunung Rinjani", elevationMeters = 3726)
        val agung = Mountain(id = "agung", name = "Gunung Agung", elevationMeters = 3142)
        val state = HomeUiState(
            allMountains = listOf(rinjani, agung),
            mountainRatings = mapOf("rinjani" to 4.8, "gunung rinjani" to 4.8),
            mountainReviewCounts = mapOf("rinjani" to 12, "gunung rinjani" to 12)
        )

        assertEquals(4.8, state.getRatingForMountain(rinjani), 0.001)
        assertEquals(12, state.getReviewCountForMountain(rinjani))
        assertEquals(0.0, state.getRatingForMountain(agung), 0.001)
        assertEquals(0, state.getReviewCountForMountain(agung))
    }
}

