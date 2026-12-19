package com.example.gosummit

import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.feature.booking.ui.components.*
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class BookingFlowFormattingTest {
    @Test fun feesScaleWithPartyAndReconcileWithTotal() {
        val single = bookingFees(Booking(totalAmount = 50000.0))
        assertEquals(45000.0, single.simaksi, 0.0)
        assertEquals(5000.0, single.insurance, 0.0)
        val party = bookingFees(Booking(totalAmount = 250000.0, ticketQuantity = 5))
        assertEquals(25000.0, party.insurance, 0.0)
        assertEquals(250000.0, party.simaksi + party.insurance, 0.0)
        val discounted = bookingFees(Booking(totalAmount = 3000.0))
        assertEquals(3000.0, discounted.simaksi + discounted.insurance, 0.0)
    }

    @Test fun timerNeverGoesNegativeAndDoesNotResetBetweenSteps() {
        assertEquals("01:59:12", bookingCountdown(7152000L, 0L))
        assertEquals("00:00:01", bookingCountdown(1000L, 999L))
        assertEquals("00:00:00", bookingCountdown(1000L, 1001L))
    }

    @Test fun deadlineUsesJakartaAndPriceUsesIndonesianNotation() {
        assertEquals("14:57 WIB", bookingDeadline(Instant.parse("2026-11-12T07:57:00Z").toEpochMilli()))
        assertEquals("Rp 50.000,00", bookingMoney(50000.0))
        assertEquals("12 November 2026", bookingDate("2026-11-12"))
        assertEquals("#HBFIJNAQ", bookingCode("booking_HBFIJNAQ"))
    }

    @Test fun manifestDeduplicatesLeaderEvenWhenIsLeaderFlagIsMissing() {
        val booking = Booking(
            hikerName = "Fairuzeazy",
            hikerIdNumber = "1234567891234567",
            ticketQuantity = 3,
            members = listOf(
                HikerMember(id = "m1", name = "Fairuzeazy", idNumber = "1234-5678-9123-4567", isLeader = false),
                HikerMember(id = "m2", name = "Ambagus Dapa", idNumber = "9874563212345678", isLeader = false),
                HikerMember(id = "m3", name = "Maulana Rusdi", idNumber = "1234567898765432", isLeader = false)
            )
        )
        val additional = bookingAdditionalMembers(booking)
        assertEquals(listOf("Ambagus Dapa", "Maulana Rusdi"), additional.map { it.name })

        val solo = Booking(
            hikerName = "Ambagus Dapa",
            hikerIdNumber = "9874563212345678",
            ticketQuantity = 1,
            members = listOf(
                HikerMember(id = "m1", name = "Ambagus Dapa", idNumber = "9874563212345678", isLeader = true)
            )
        )
        assertEquals(emptyList<HikerMember>(), bookingAdditionalMembers(solo))
    }
}
