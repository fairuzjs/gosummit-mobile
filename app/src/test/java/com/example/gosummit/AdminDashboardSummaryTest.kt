package com.example.gosummit

import com.example.gosummit.domain.model.*
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class AdminDashboardSummaryTest {
    private val thursday = LocalDate.of(2026, 11, 5)

    @Test fun bookingPeriodUsesJakartaMidnightAndExclusiveEnd() {
        val start = Instant.parse("2026-11-04T17:00:00Z").toEpochMilli()
        assertFalse(AdminPeriod.TODAY.contains(start - 1, thursday))
        assertTrue(AdminPeriod.TODAY.contains(start, thursday))
        assertTrue(AdminPeriod.TODAY.contains(start + 86_400_000 - 1, thursday))
        assertFalse(AdminPeriod.TODAY.contains(start + 86_400_000, thursday))
        val monday = Instant.parse("2026-11-01T17:00:00Z").toEpochMilli()
        assertTrue(AdminPeriod.WEEK.contains(monday, thursday))
        assertFalse(AdminPeriod.WEEK.contains(monday - 1, thursday))
        assertFalse(AdminPeriod.WEEK.contains(monday + 7 * 86_400_000, thursday))
    }

    @Test fun bookingSummaryReconcilesAllStatusesWithoutCountingParticipantsAsBookings() {
        val statuses = listOf("pending_payment", "confirmed", "completed", "cancelled", "expired", "unknown")
        val bookings = statuses.map { Booking(bookingStatus = it, totalAmount = 250000.0, ticketQuantity = 4) }
        val result = summarizeBookings(bookings, AdminPeriod.ALL, thursday)
        assertEquals(6, result.total)
        assertEquals(result.total, result.pending + result.confirmed + result.completed + result.cancelled + result.expired + result.other)
        assertEquals(250000.0, result.confirmedValue, 0.0)
        val old = Booking(createdAt = 1L, bookingStatus = "confirmed", totalAmount = 900000.0)
        assertEquals(0, summarizeBookings(listOf(old), AdminPeriod.TODAY, thursday).total)

        val baseTime = 1_700_000_000_000L
        val overduePending = Booking(
            bookingStatus = "pending_payment",
            paymentDeadline = baseTime - 1_000L,
            totalAmount = 150000.0
        )
        val activePending = Booking(
            bookingStatus = "pending_payment",
            paymentDeadline = baseTime + 60_000L,
            totalAmount = 150000.0
        )
        val effectiveSummary = summarizeBookings(
            listOf(overduePending, activePending),
            AdminPeriod.ALL,
            thursday,
            nowMs = baseTime
        )
        assertEquals(1, effectiveSummary.pending)
        assertEquals(1, effectiveSummary.expired)
    }

    @Test fun weekendStaysOnCurrentWeekendUntilMondayAndHandlesYearBoundary() {
        val saturday = LocalDate.of(2026, 11, 7)
        assertEquals(saturday, weekendStart(thursday))
        assertEquals(saturday, weekendStart(saturday))
        assertEquals(saturday, weekendStart(saturday.plusDays(1)))
        assertEquals(saturday.plusWeeks(1), weekendStart(saturday.plusDays(2)))
        assertEquals(LocalDate.of(2027, 1, 2), weekendStart(LocalDate.of(2026, 12, 31)))
    }

    @Test fun parsesExistingIndonesianAndIsoDatesWithoutAcceptingInvalidDates() {
        listOf("07 November 2026", "7 November 2026", "7 Nov 2026", "2026-11-07", "07/11/2026").forEach {
            assertEquals(it, LocalDate.of(2026, 11, 7), parseAdminScheduleDate(it))
        }
        assertNull(parseAdminScheduleDate("31 Februari 2026"))
        assertNull(parseAdminScheduleDate("2026-02-30"))
        assertNull(parseAdminScheduleDate(""))
    }

    @Test fun weekendExcludesClosedInactiveAndOtherDatesAndRanksByWeightedOccupancy() {
        val mountains = listOf(Mountain(id = "a", name = "A"), Mountain(id = "b", name = "B"), Mountain(id = "c", status = "inactive"))
        fun schedule(id: String, booked: Int, capacity: Int = 100, date: String = "07 November 2026", status: String = "open") =
            Schedule(mountainId = id, startDate = date, capacity = capacity, confirmedCount = booked, status = status)
        val schedules = listOf(schedule("a", 95), schedule("a", 5), schedule("b", 60),
            schedule("b", 100, status = "closed"), schedule("c", 100), schedule("b", 100, date = "09 November 2026"))
        val result = summarizeWeekend(mountains, schedules, thursday)
        assertEquals(3, result.scheduleCount)
        assertEquals(300L, result.capacity)
        assertEquals(160L, result.occupied)
        assertEquals(140L, result.remaining)
        assertEquals(1, result.closedCount)
        assertEquals(listOf("b", "a"), result.busiest.map { it.mountainId })
        assertEquals(.5f, result.busiest.last().ratio, .0001f)
    }

    @Test fun invalidDatesAndOverCapacityAreVisibleAndZeroCapacityIsFinite() {
        val mountain = Mountain(id = "a")
        val base = Schedule(mountainId = "a", startDate = "2026-11-07", capacity = 10)
        val result = summarizeWeekend(listOf(mountain), listOf(
            base.copy(reservedCount = 5, confirmedCount = 8), base.copy(capacity = 0), base.copy(startDate = "invalid")
        ), thursday)
        assertEquals(1, result.invalidDateCount)
        assertEquals(2, result.inconsistentCount)
        assertEquals(13L, result.occupied)
        assertEquals(0L, result.remaining)
        assertTrue(result.ratio > 1f)
        val empty = summarizeWeekend(listOf(mountain), emptyList(), thursday)
        assertEquals(0f, empty.ratio, 0f)
        assertEquals(0, empty.scheduleCount)
    }
}
