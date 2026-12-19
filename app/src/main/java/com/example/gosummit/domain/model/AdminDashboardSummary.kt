package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.ResolverStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

enum class AdminPeriod(val label: String) {
    TODAY("Hari Ini"), WEEK("Minggu Ini"), ALL("Semua");

    fun contains(createdAt: Long, today: LocalDate): Boolean {
        if (this == ALL) return true
        val start = if (this == TODAY) today else today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val end = if (this == TODAY) start.plusDays(1) else start.plusWeeks(1)
        return createdAt >= start.atStartOfDay(ADMIN_ZONE).toInstant().toEpochMilli() &&
            createdAt < end.atStartOfDay(ADMIN_ZONE).toInstant().toEpochMilli()
    }

    companion object {
        fun fromRoute(value: String?) = entries.find { it.name == value } ?: ALL
    }
}

val ADMIN_ZONE: ZoneId = ZoneId.of("Asia/Jakarta")
fun adminToday(): LocalDate = Instant.now().atZone(ADMIN_ZONE).toLocalDate()

@Immutable
data class BookingOverview(
    val total: Int = 0, val pending: Int = 0, val confirmed: Int = 0,
    val completed: Int = 0, val cancelled: Int = 0, val expired: Int = 0,
    val other: Int = 0, val confirmedValue: Double = 0.0
)

fun summarizeBookings(
    bookings: List<Booking>,
    period: AdminPeriod,
    today: LocalDate,
    nowMs: Long = System.currentTimeMillis()
): BookingOverview {
    val selected = bookings.filter { !it.isDeleted && period.contains(it.createdAt, today) }
    val statuses = selected.groupingBy { it.resolveEffectiveStatus(nowMs) }.eachCount()
    val known = setOf("pending_payment", "confirmed", "completed", "cancelled", "expired")
    return BookingOverview(
        total = selected.size, pending = statuses["pending_payment"] ?: 0,
        confirmed = statuses["confirmed"] ?: 0, completed = statuses["completed"] ?: 0,
        cancelled = statuses["cancelled"] ?: 0, expired = statuses["expired"] ?: 0,
        other = selected.count { it.resolveEffectiveStatus(nowMs) !in known },
        confirmedValue = selected.filter { it.resolveEffectiveStatus(nowMs) == "confirmed" }.sumOf { it.totalAmount }
    )
}

private val idDateFormats = listOf("uuuu-MM-dd", "d MMMM uuuu", "d MMM uuuu", "dd/MM/uuuu", "d/M/uuuu", "dd-MM-uuuu", "d-M-uuuu").map {
    DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(it)
        .toFormatter(Locale.forLanguageTag("id-ID")).withResolverStyle(ResolverStyle.STRICT)
}

private val enDateFormats = listOf("d MMMM uuuu", "d MMM uuuu").map {
    DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(it)
        .toFormatter(Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT)
}

private val scheduleDateFormats = idDateFormats + enDateFormats

fun parseAdminScheduleDate(value: String): LocalDate? = scheduleDateFormats.firstNotNullOfOrNull {
    runCatching { LocalDate.parse(value.trim(), it) }.getOrNull()
}

fun weekendStart(today: LocalDate): LocalDate =
    if (today.dayOfWeek == DayOfWeek.SUNDAY) today.minusDays(1)
    else today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))

fun Schedule.isInWeekend(start: LocalDate): Boolean = parseAdminScheduleDate(startDate)?.let {
    !it.isBefore(start) && it.isBefore(start.plusDays(2))
} ?: false

@Immutable
data class MountainOccupancy(
    val mountainId: String, val name: String, val capacity: Long,
    val occupied: Long, val remaining: Long
) {
    val ratio: Float get() = if (capacity > 0) occupied.toFloat() / capacity else 0f
}

@Immutable
data class WeekendOverview(
    val start: LocalDate, val scheduleCount: Int = 0, val capacity: Long = 0,
    val occupied: Long = 0, val remaining: Long = 0,
    val busiest: List<MountainOccupancy> = emptyList(), val closedCount: Int = 0,
    val invalidDateCount: Int = 0, val inconsistentCount: Int = 0
) {
    val ratio: Float get() = if (capacity > 0) occupied.toFloat() / capacity else 0f
    val dateLabel: String get() {
        val format = DateTimeFormatter.ofPattern("d MMM uuuu", Locale.forLanguageTag("id-ID"))
        return "${start.format(format)} – ${start.plusDays(1).format(format)}"
    }
}

fun summarizeWeekend(mountains: List<Mountain>, schedules: List<Schedule>, today: LocalDate): WeekendOverview {
    val start = weekendStart(today)
    val active = mountains.filter { !it.isDeleted && it.status == "active" }.associateBy { it.id }
    val relevant = schedules.filter { !it.isDeleted && it.mountainId in active }
    val dated = relevant.filter { it.isInWeekend(start) }
    val offered = dated.filter { it.status == "open" || it.status == "full" }
    val grouped = offered.groupBy { it.mountainId }.map { (id, entries) ->
        MountainOccupancy(id, active.getValue(id).name,
            entries.sumOf { it.capacity.toLong() },
            entries.sumOf { it.reservedCount.toLong() + it.confirmedCount },
            entries.sumOf { (it.capacity.toLong() - it.reservedCount - it.confirmedCount).coerceAtLeast(0) })
    }
    return WeekendOverview(
        start = start, scheduleCount = offered.size,
        capacity = grouped.sumOf { it.capacity }, occupied = grouped.sumOf { it.occupied },
        remaining = grouped.sumOf { it.remaining },
        busiest = grouped.filter { it.capacity > 0 }.sortedWith(
            compareByDescending<MountainOccupancy> { it.ratio }.thenByDescending { it.occupied }
        ).take(3),
        closedCount = dated.count { it.status == "closed" },
        invalidDateCount = relevant.count { parseAdminScheduleDate(it.startDate) == null },
        inconsistentCount = offered.count {
            it.capacity <= 0 || it.reservedCount < 0 || it.confirmedCount < 0 ||
                it.reservedCount.toLong() + it.confirmedCount > it.capacity
        }
    )
}
