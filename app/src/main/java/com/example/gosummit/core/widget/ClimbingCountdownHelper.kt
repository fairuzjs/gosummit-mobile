package com.example.gosummit.core.widget

import com.example.gosummit.domain.model.Booking
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

data class ClimbingCountdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val isToday: Boolean = false,
    val isPast: Boolean = false
)

object ClimbingCountdownHelper {

    private val MONTH_MAP = mapOf(
        "januari" to 1, "jan" to 1,
        "februari" to 2, "feb" to 2,
        "maret" to 3, "mar" to 3,
        "april" to 4, "apr" to 4,
        "mei" to 5, "may" to 5,
        "juni" to 6, "jun" to 6,
        "juli" to 7, "jul" to 7,
        "agustus" to 8, "agu" to 8, "ags" to 8, "aug" to 8,
        "september" to 9, "sep" to 9,
        "oktober" to 10, "okt" to 10, "oct" to 10,
        "november" to 11, "nov" to 11,
        "desember" to 12, "des" to 12, "dec" to 12
    )

    fun parseDates(value: String): List<LocalDate> {
        val trimmed = value.trim()
        if (trimmed.isBlank()) return emptyList()

        val isoMatches = Regex("\\d{4}-\\d{2}-\\d{2}").findAll(trimmed).toList()
        if (isoMatches.isNotEmpty()) {
            return isoMatches.mapNotNull { runCatching { LocalDate.parse(it.value) }.getOrNull() }
        }

        return Regex("(\\d{1,2})(?:\\s*[–-]\\s*(\\d{1,2}))?\\s+([a-zA-Z]+)\\s+(\\d{4})")
            .findAll(trimmed)
            .flatMap { match ->
                val monthName = match.groupValues[3].lowercase(Locale.ROOT)
                val month = MONTH_MAP[monthName] ?: MONTH_MAP.entries.firstOrNull {
                    it.key.startsWith(monthName.take(3))
                }?.value ?: 0
                if (month !in 1..12) {
                    emptyList()
                } else {
                    listOf(match.groupValues[1], match.groupValues[2])
                        .filter { it.isNotBlank() }
                        .mapNotNull { day ->
                            runCatching {
                                LocalDate.of(match.groupValues[4].toInt(), month, day.toInt())
                            }.getOrNull()
                        }
                }
            }
            .toList()
    }

    fun calculate(
        dateString: String,
        nowMs: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): ClimbingCountdown? {
        val dates = parseDates(dateString)
        val startDate = dates.firstOrNull() ?: return null
        val endDate = dates.lastOrNull() ?: startDate

        val today = Instant.ofEpochMilli(nowMs).atZone(zoneId).toLocalDate()
        if (today.isAfter(endDate)) {
            return ClimbingCountdown(0, 0, 0, isToday = false, isPast = true)
        }

        val targetStartMs = startDate.atTime(6, 0).atZone(zoneId).toInstant().toEpochMilli()
        val isToday = !today.isBefore(startDate) && !today.isAfter(endDate)

        if (isToday) {
            if (nowMs >= targetStartMs) {
                return ClimbingCountdown(0, 0, 0, isToday = true, isPast = false)
            }
            val diffMs = (targetStartMs - nowMs).coerceAtLeast(0L)
            val totalMinutes = diffMs / 60_000L
            return ClimbingCountdown(
                days = 0,
                hours = totalMinutes / 60L,
                minutes = totalMinutes % 60L,
                isToday = true,
                isPast = false
            )
        }

        val diffMs = (targetStartMs - nowMs).coerceAtLeast(0L)
        val totalMinutes = diffMs / 60_000L
        val totalHours = totalMinutes / 60L
        val days = totalHours / 24L
        val hours = totalHours % 24L
        val minutes = totalMinutes % 60L

        return ClimbingCountdown(
            days = days,
            hours = hours,
            minutes = minutes,
            isToday = false,
            isPast = false
        )
    }

    fun selectActiveConfirmedBooking(
        bookings: List<Booking>,
        today: LocalDate = LocalDate.now()
    ): Booking? {
        return bookings
            .filter { booking ->
                if (booking.bookingStatus != "confirmed") return@filter false
                val dates = parseDates(booking.climbingDate)
                val end = dates.lastOrNull()
                end != null && !end.isBefore(today)
            }
            .minByOrNull { parseDates(it.climbingDate).first() }
    }

    fun formatShortCode(bookingId: String, ticketCode: String): String {
        if (ticketCode.isNotBlank()) return ticketCode
        val clean = bookingId.trim()
        return if (clean.isNotBlank()) "#${clean.takeLast(8).uppercase(Locale.ROOT)}" else "#CONFIRMED"
    }
}

