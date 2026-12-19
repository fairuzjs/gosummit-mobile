package com.example.gosummit.feature.home.viewmodel

import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Schedule
import java.time.LocalDate
import java.util.Locale

/** Strict parsing for stored ISO dates and Indonesian display dates; never invent a date. */
internal fun homeDates(value: String): List<LocalDate> {
    val iso = Regex("\\d{4}-\\d{2}-\\d{2}").findAll(value).toList()
    if (iso.isNotEmpty()) return iso.mapNotNull { runCatching { LocalDate.parse(it.value) }.getOrNull() }
    val months = listOf("januari", "februari", "maret", "april", "mei", "juni", "juli", "agustus", "september", "oktober", "november", "desember")
    return Regex("(\\d{1,2})(?:\\s*[–-]\\s*(\\d{1,2}))?\\s+([a-zA-Z]+)\\s+(\\d{4})")
        .findAll(value).flatMap { match ->
            val monthName = match.groupValues[3].lowercase(Locale.ROOT)
            val month = months.indexOfFirst { it == monthName || it.take(3) == monthName } + 1
            listOf(match.groupValues[1], match.groupValues[2]).filter { it.isNotBlank() }.mapNotNull { day ->
                runCatching { LocalDate.of(match.groupValues[4].toInt(), month, day.toInt()) }.getOrNull()
            }
        }.toList()
}

internal fun selectHomeBooking(bookings: List<Booking>, today: LocalDate, now: Long): Booking? {
    val eligible = bookings.filter { booking ->
        val dates = homeDates(booking.climbingDate)
        val start = dates.firstOrNull()
        val end = dates.lastOrNull()
        when (booking.resolveEffectiveStatus(now)) {
            "pending_payment" -> start != null && !start.isBefore(today) && booking.isPayable(now)
            "confirmed" -> end != null && !end.isBefore(today)
            else -> false
        }
    }
    // A payment deadline needs attention before an already confirmed trip.
    return eligible.filter { it.resolveEffectiveStatus(now) == "pending_payment" }.minByOrNull { it.paymentDeadline }
        ?: eligible.minByOrNull { homeDates(it.climbingDate).first() }
}

internal fun homeStartingPrices(schedules: List<Schedule>, today: LocalDate): Map<String, Double> =
    schedules.filter { schedule ->
        val date = homeDates(schedule.startDate).firstOrNull()
        val deadline = homeDates(schedule.bookingDeadline).firstOrNull()
        schedule.isAvailable && schedule.price.isFinite() && schedule.price >= 0 &&
            date != null && !date.isBefore(today) &&
            (schedule.bookingDeadline.isBlank() || (deadline != null && !deadline.isBefore(today)))
    }.groupBy { it.mountainId }.mapValues { (_, entries) -> entries.minOf { it.price } }
