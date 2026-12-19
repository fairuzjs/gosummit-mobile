package com.example.gosummit

import com.example.gosummit.domain.model.Schedule
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleQuotaTest {

    @Test
    fun schedule_availableQuota_calculatesCorrectly() {
        val schedule = Schedule(
            capacity = 50,
            reservedCount = 10,
            confirmedCount = 25
        )

        // 50 - 10 - 25 = 15
        assertEquals(15, schedule.availableQuota)
        assertTrue(schedule.isAvailable)
    }

    @Test
    fun schedule_availableQuotaWhenFull_returnsZeroAndNotAvailable() {
        val schedule = Schedule(
            capacity = 50,
            reservedCount = 20,
            confirmedCount = 30
        )

        assertEquals(0, schedule.availableQuota)
        assertFalse(schedule.isAvailable)
    }

    @Test
    fun schedule_availableQuotaWhenOverbooked_coercesToZero() {
        val schedule = Schedule(
            capacity = 50,
            reservedCount = 30,
            confirmedCount = 30
        )

        assertEquals(0, schedule.availableQuota)
        assertFalse(schedule.isAvailable)
    }

    @Test
    fun schedule_whenDateInPast_isPastReturnsTrueAndNotAvailable() {
        val referenceToday = LocalDate.of(2026, 11, 6)
        val pastSchedule = Schedule(
            startDate = "15 Mei 2026",
            endDate = "17 Mei 2026",
            capacity = 50,
            reservedCount = 5,
            status = "open"
        )

        assertTrue(pastSchedule.isPast(referenceToday))
        // Even though status is open and quota remains, isAvailable must be false for past dates
        assertFalse(pastSchedule.isAvailable)
    }

    @Test
    fun schedule_whenDateInFuture_isPastReturnsFalseAndAvailable() {
        val referenceToday = LocalDate.of(2026, 11, 6)
        val futureSchedule = Schedule(
            startDate = "20 Desember 2026",
            endDate = "22 Desember 2026",
            capacity = 50,
            reservedCount = 5,
            status = "open"
        )

        assertFalse(futureSchedule.isPast(referenceToday))
        assertTrue(futureSchedule.isAvailable)
    }
}
