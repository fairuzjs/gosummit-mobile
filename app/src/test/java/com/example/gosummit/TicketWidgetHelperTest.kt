package com.example.gosummit

import com.example.gosummit.core.widget.ClimbingCountdown
import com.example.gosummit.core.widget.ClimbingCountdownHelper
import com.example.gosummit.core.widget.SummitWidgetRenderHelper
import com.example.gosummit.core.widget.WidgetCountdownMode
import com.example.gosummit.core.widget.WidgetTicketSnapshot
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.ui.theme.ThemeMode
import com.example.gosummit.ui.theme.resolveIsDarkTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class TicketWidgetHelperTest {

    private val zone: ZoneId = ZoneId.of("Asia/Jakarta")

    @Test
    fun testParseDatesSupportsIsoAndIndonesianFormats() {
        assertEquals(
            listOf(LocalDate.of(2026, 11, 14)),
            ClimbingCountdownHelper.parseDates("2026-11-14")
        )
        assertEquals(
            listOf(LocalDate.of(2026, 11, 14), LocalDate.of(2026, 11, 15)),
            ClimbingCountdownHelper.parseDates("14-15 November 2026")
        )
        assertEquals(
            listOf(LocalDate.of(2026, 8, 17)),
            ClimbingCountdownHelper.parseDates("17 Agu 2026")
        )
        assertEquals(
            listOf(LocalDate.of(2026, 12, 5)),
            ClimbingCountdownHelper.parseDates("5 Des 2026")
        )
    }

    @Test
    fun testCalculateCountdownUpcomingTodayAndPast() {
        // Target: 14 Nov 2026 06:00
        // Now: 12 Nov 2026 00:30 -> 2 days, 5 hours, 30 minutes
        val nowUpcoming = LocalDateTime.of(2026, 11, 12, 0, 30).atZone(zone).toInstant().toEpochMilli()
        val upcoming = ClimbingCountdownHelper.calculate("14 November 2026", nowUpcoming, zone)
        assertNotNull(upcoming)
        assertEquals(2L, upcoming!!.days)
        assertEquals(5L, upcoming.hours)
        assertEquals(30L, upcoming.minutes)
        assertFalse(upcoming.isToday)
        assertFalse(upcoming.isPast)

        // Same day at 04:15 -> before 06:00 start, isToday = true, 1h 45m
        val nowSameMorning = LocalDateTime.of(2026, 11, 14, 4, 15).atZone(zone).toInstant().toEpochMilli()
        val sameMorning = ClimbingCountdownHelper.calculate("2026-11-14", nowSameMorning, zone)
        assertNotNull(sameMorning)
        assertTrue(sameMorning!!.isToday)
        assertFalse(sameMorning.isPast)
        assertEquals(0L, sameMorning.days)
        assertEquals(1L, sameMorning.hours)
        assertEquals(45L, sameMorning.minutes)

        // Ongoing multi-day hike: 14-15 Nov 2026, now = 15 Nov 2026 10:00 -> isToday = true, isPast = false
        val nowSecondDay = LocalDateTime.of(2026, 11, 15, 10, 0).atZone(zone).toInstant().toEpochMilli()
        val secondDay = ClimbingCountdownHelper.calculate("14-15 November 2026", nowSecondDay, zone)
        assertNotNull(secondDay)
        assertTrue(secondDay!!.isToday)
        assertFalse(secondDay.isPast)

        // Past hike: 16 Nov 2026 -> isPast = true
        val nowPast = LocalDateTime.of(2026, 11, 16, 8, 0).atZone(zone).toInstant().toEpochMilli()
        val past = ClimbingCountdownHelper.calculate("14-15 November 2026", nowPast, zone)
        assertNotNull(past)
        assertTrue(past!!.isPast)
        assertFalse(past.isToday)

        // Unparseable or blank returns null
        assertNull(ClimbingCountdownHelper.calculate("", nowUpcoming, zone))
        assertNull(ClimbingCountdownHelper.calculate("Jadwal Segera", nowUpcoming, zone))
    }

    @Test
    fun testSelectActiveConfirmedBookingFiltersOnlyUpcomingConfirmed() {
        val today = LocalDate.of(2026, 11, 10)
        val bookings = listOf(
            Booking(id = "b_pending", bookingStatus = "pending_payment", climbingDate = "2026-11-11"),
            Booking(id = "b_cancelled", bookingStatus = "cancelled", climbingDate = "2026-11-11"),
            Booking(id = "b_completed", bookingStatus = "completed", climbingDate = "2026-11-11"),
            Booking(id = "b_past", bookingStatus = "confirmed", climbingDate = "2026-11-08"),
            Booking(id = "b_far", bookingStatus = "confirmed", climbingDate = "25 November 2026"),
            Booking(id = "b_nearest", bookingStatus = "confirmed", climbingDate = "14 November 2026")
        )

        val selected = ClimbingCountdownHelper.selectActiveConfirmedBooking(bookings, today)
        assertNotNull(selected)
        assertEquals("b_nearest", selected!!.id)
    }

    @Test
    fun testFormatShortCode() {
        assertEquals("GOSUMMIT-2026-AB12CD", ClimbingCountdownHelper.formatShortCode("bk_123", "GOSUMMIT-2026-AB12CD"))
        assertEquals("#34567890", ClimbingCountdownHelper.formatShortCode("booking_1234567890", ""))
    }

    @Test
    fun testBuildRenderModelFormatsRouteOriginElevationAndTelemetry() {
        val snapshot = WidgetTicketSnapshot(
            bookingId = "bk_rinjani_01",
            ticketId = "tk_01",
            ticketCode = "GOSUMMIT-2026-CFE5D4",
            mountainName = "Gunung Rinjani",
            climbingDate = "04 November 2026",
            hikerName = "Fairuzeazy",
            ticketQuantity = 3,
            updatedAt = 1000L,
            originPostCode = "SBL",
            originPostName = "Via Sembalun",
            originGate = "POSKO 01",
            elevationMeters = 3726
        )

        val upcomingModel = SummitWidgetRenderHelper.buildRenderModel(
            snapshot = snapshot,
            countdown = ClimbingCountdown(days = 3, hours = 8, minutes = 17, isToday = false, isPast = false)
        )
        assertEquals("#CFE5D4", upcomingModel.shortCode)
        assertEquals("SBL", upcomingModel.originCode)
        assertEquals("RNJ", upcomingModel.destCode)
        assertEquals(" • 3.726M", upcomingModel.elevationText)
        assertEquals("Via Sembalun • G. Rinjani • POSKO 01", upcomingModel.routeSubtitle)
        assertEquals("H-3 Hari", upcomingModel.hBadgeText)
        assertEquals(WidgetCountdownMode.COUNTDOWN, upcomingModel.countdownMode)
        assertEquals("03", upcomingModel.daysText)
        assertEquals("08", upcomingModel.hoursText)
        assertEquals("17", upcomingModel.minutesText)
        assertEquals("04 NOV 26", upcomingModel.extraDateText)
        assertEquals("03 ORG", upcomingModel.extraPaxText)
        assertEquals("Fairuzeazy", upcomingModel.extraHikerText)

        val customOriginModel = SummitWidgetRenderHelper.buildRenderModel(
            snapshot = snapshot.copy(
                ticketCode = "",
                originPostCode = "SNR",
                originPostName = "Via Senaru",
                originGate = "POSKO 02"
            ),
            countdown = ClimbingCountdown(days = 0, hours = 0, minutes = 0, isToday = true, isPast = false)
        )
        assertEquals("#NJANI_01", customOriginModel.shortCode)
        assertEquals("SNR", customOriginModel.originCode)
        assertEquals("Via Senaru • G. Rinjani • POSKO 02", customOriginModel.routeSubtitle)
        assertEquals("HARI INI", customOriginModel.hBadgeText)
        assertEquals(WidgetCountdownMode.TODAY, customOriginModel.countdownMode)

        val scheduledModel = SummitWidgetRenderHelper.buildRenderModel(
            snapshot = snapshot,
            countdown = null
        )
        assertEquals("TERJADWAL", scheduledModel.hBadgeText)
        assertEquals(WidgetCountdownMode.SCHEDULED, scheduledModel.countdownMode)
    }

    @Test
    fun testResponsiveExtraDetailsThresholdFor4x2Vs4x3() {
        assertFalse(SummitWidgetRenderHelper.shouldShowExtraDetails(0))
        assertFalse(SummitWidgetRenderHelper.shouldShowExtraDetails(110))
        assertFalse(SummitWidgetRenderHelper.shouldShowExtraDetails(140))
        assertFalse(SummitWidgetRenderHelper.shouldShowExtraDetails(179))

        assertTrue(SummitWidgetRenderHelper.shouldShowExtraDetails(180))
        assertTrue(SummitWidgetRenderHelper.shouldShowExtraDetails(200))
        assertTrue(SummitWidgetRenderHelper.shouldShowExtraDetails(240))
    }

    @Test
    fun testProfileThemeModeResolutionAppliesToWidget() {
        assertTrue(resolveIsDarkTheme(ThemeMode.DARK, systemInDarkTheme = false))
        assertTrue(resolveIsDarkTheme(ThemeMode.DARK, systemInDarkTheme = true))

        assertFalse(resolveIsDarkTheme(ThemeMode.LIGHT, systemInDarkTheme = true))
        assertFalse(resolveIsDarkTheme(ThemeMode.LIGHT, systemInDarkTheme = false))

        assertTrue(resolveIsDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = true))
        assertFalse(resolveIsDarkTheme(ThemeMode.SYSTEM, systemInDarkTheme = false))
    }

    @Test
    fun testWidgetTicketSnapshotHasSameContentIgnoresUpdatedAtAndDetectsChanges() {
        val base = WidgetTicketSnapshot(
            bookingId = "bk_1",
            ticketId = "tk_1",
            ticketCode = "GOSUMMIT-2026-CFE5D4",
            mountainName = "Gunung Rinjani",
            climbingDate = "04 November 2026",
            hikerName = "Fairuzeazy",
            ticketQuantity = 3,
            updatedAt = 1_000L,
            originPostCode = "SBL",
            originPostName = "Via Sembalun",
            originGate = "POSKO 01",
            elevationMeters = 3726
        )

        assertFalse(base.hasSameContent(null))
        assertTrue(base.hasSameContent(base.copy(updatedAt = 9_999L)))
        assertFalse(base.hasSameContent(base.copy(originPostCode = "SNR")))
        assertFalse(base.hasSameContent(base.copy(ticketQuantity = 4)))
        assertFalse(base.hasSameContent(base.copy(climbingDate = "05 November 2026")))
    }
}
