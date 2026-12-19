package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

enum class HikingTimeMethod(
    val label: String,
    val shortDescription: String
) {
    NAISMITH("Naismith", "Standar pendaki (5 km/jam + 600 m/jam + koreksi Langmuir)"),
    TOBLER("Tobler", "Fungsi eksponensial berbasis gradien lereng aktual")
}

enum class HikerPaceProfile(
    val label: String,
    val multiplier: Double
) {
    RELAXED("Santai / Pemula", 1.25),
    NORMAL("Normal", 1.0),
    FAST("Cepat / Trail", 0.82)
}

enum class PackLoadCategory(
    val label: String,
    val multiplier: Double
) {
    LIGHT("Ringan (< 8 kg)", 1.0),
    MEDIUM("Sedang (8–14 kg)", 1.10),
    HEAVY("Berat (> 14 kg)", 1.22)
}

enum class TrailSurfaceCondition(
    val label: String,
    val multiplier: Double
) {
    GOOD("Jalur Baik", 1.0),
    TECHNICAL("Berbatu / Licin / Pasir", 1.15)
}

enum class SchedulePlanMode(val label: String) {
    FROM_DEPARTURE("Dari Jam Berangkat"),
    FOR_SUNRISE_TARGET("Target Jam Puncak")
}

enum class SlopeCategory(val label: String) {
    GENTLE("Landai"),
    MODERATE("Menanjak"),
    STEEP("Curam"),
    EXTREME("Sangat Curam")
}

@Immutable
data class TrailPreset(
    val id: String,
    val name: String,
    val trailSubtitle: String,
    val oneWayDistanceKm: Double,
    val elevationGainMeters: Int,
    val basecampElevationMeters: Int,
    val summitElevationMeters: Int
)

val INDONESIAN_TRAIL_PRESETS: List<TrailPreset> = listOf(
    TrailPreset("merbabu_selo", "Gunung Merbabu", "Via Selo (Sabana)", 5.6, 1345, 1800, 3145),
    TrailPreset("prau_patak", "Gunung Prau", "Via Patak Banteng", 3.2, 695, 1870, 2565),
    TrailPreset("gede_cibodas", "Gunung Gede", "Via Cibodas", 9.6, 1558, 1400, 2958),
    TrailPreset("sumbing_garung", "Gunung Sumbing", "Via Garung", 6.8, 1971, 1400, 3371),
    TrailPreset("sindoro_kledung", "Gunung Sindoro", "Via Kledung", 6.4, 1753, 1400, 3153),
    TrailPreset("slamet_bambangan", "Gunung Slamet", "Via Bambangan", 7.8, 1928, 1500, 3428),
    TrailPreset("lawu_cemoro", "Gunung Lawu", "Via Cemoro Sewu", 6.7, 1365, 1900, 3265),
    TrailPreset("semeru_ranupani", "Gunung Semeru", "Via Ranupani (ke Kalimati)", 15.5, 1576, 2100, 3676),
    TrailPreset("rinjani_sembalun", "Gunung Rinjani", "Via Sembalun", 14.2, 2576, 1150, 3726),
    TrailPreset("agung_besakih", "Gunung Agung", "Via Pura Besakih", 7.5, 2042, 1100, 3142)
)

@Immutable
data class HikingTimeInput(
    val trailName: String = "Gunung Merbabu (Via Selo)",
    val oneWayDistanceKm: Double = 5.6,
    val elevationGainMeters: Int = 1345,
    val method: HikingTimeMethod = HikingTimeMethod.NAISMITH,
    val pace: HikerPaceProfile = HikerPaceProfile.NORMAL,
    val packLoad: PackLoadCategory = PackLoadCategory.MEDIUM,
    val terrain: TrailSurfaceCondition = TrailSurfaceCondition.GOOD,
    val restMinutesPerHour: Int = 10,
    val summitBreakMinutes: Int = 45,
    val scheduleMode: SchedulePlanMode = SchedulePlanMode.FROM_DEPARTURE,
    val anchorTimeMinutesOfDay: Int = 7 * 60 // 07:00 or 05:30 target
)

@Immutable
data class HikingTimeResult(
    val ascentMinutes: Int,
    val descentMinutes: Int,
    val totalRoundTripMinutes: Int,
    val naismithRoundTripMinutes: Int,
    val toblerRoundTripMinutes: Int,
    val averageSlopePercent: Double,
    val averageSlopeDegrees: Double,
    val slopeCategory: SlopeCategory,
    val departureMinutesOfDay: Int,
    val summitArrivalMinutesOfDay: Int,
    val summitDepartureMinutesOfDay: Int,
    val basecampReturnMinutesOfDay: Int,
    val turnAroundMinutesOfDay: Int,
    val finishesAfterDark: Boolean
)

/**
 * Computes round-trip hiking time using Naismith-Langmuir and Tobler's Hiking Function,
 * applying pace/load/terrain multipliers, rest breaks, and itinerary clock scheduling.
 */
fun calculateHikingTime(input: HikingTimeInput): HikingTimeResult {
    val distanceKm = input.oneWayDistanceKm.coerceIn(0.2, 80.0)
    val gainM = input.elevationGainMeters.coerceIn(0, 5000)
    val restPerHr = input.restMinutesPerHour.coerceIn(0, 30)
    val summitBreak = input.summitBreakMinutes.coerceIn(0, 240)
    val multiplier = input.pace.multiplier * input.packLoad.multiplier * input.terrain.multiplier

    val slopeRatio = gainM / (distanceKm * 1000.0)
    val slopePercent = slopeRatio * 100.0
    val slopeDegrees = Math.toDegrees(atan(slopeRatio))
    val slopeCategory = when {
        slopeDegrees < 10.0 -> SlopeCategory.GENTLE
        slopeDegrees < 20.0 -> SlopeCategory.MODERATE
        slopeDegrees < 30.0 -> SlopeCategory.STEEP
        else -> SlopeCategory.EXTREME
    }

    // 1. Naismith + Langmuir descent correction
    val naismithUpBaseHours = (distanceKm / 5.0) + (gainM / 600.0)
    val naismithDownBaseHours = when {
        slopeDegrees < 5.0 -> distanceKm / 5.0
        slopeDegrees <= 12.0 -> max(distanceKm / 6.5, (distanceKm / 5.0) - (gainM / 1800.0))
        else -> (distanceKm / 5.0) + (gainM / 1800.0)
    }

    // 2. Tobler's Hiking Function (1993): v = 6 * exp(-3.5 * |s + 0.05|) km/h
    val toblerUpSpeed = 6.0 * exp(-3.5 * abs(slopeRatio + 0.05))
    val toblerDownSpeed = 6.0 * exp(-3.5 * abs(-slopeRatio + 0.05))
    val toblerUpBaseHours = distanceKm / toblerUpSpeed.coerceAtLeast(0.4)
    val toblerDownBaseHours = distanceKm / toblerDownSpeed.coerceAtLeast(0.4)

    val naismithUpMin = applyMultiplierAndRest(naismithUpBaseHours, multiplier, restPerHr)
    val naismithDownMin = applyMultiplierAndRest(naismithDownBaseHours, multiplier, restPerHr)
    val toblerUpMin = applyMultiplierAndRest(toblerUpBaseHours, multiplier, restPerHr)
    val toblerDownMin = applyMultiplierAndRest(toblerDownBaseHours, multiplier, restPerHr)

    val (ascentMin, descentMin) = when (input.method) {
        HikingTimeMethod.NAISMITH -> naismithUpMin to naismithDownMin
        HikingTimeMethod.TOBLER -> toblerUpMin to toblerDownMin
    }

    val naismithTotal = naismithUpMin + naismithDownMin + summitBreak
    val toblerTotal = toblerUpMin + toblerDownMin + summitBreak
    val totalRoundTrip = ascentMin + descentMin + summitBreak

    val normalizedAnchor = normalizeMinutesOfDay(input.anchorTimeMinutesOfDay)
    val departureRaw: Int
    val summitArrivalRaw: Int
    when (input.scheduleMode) {
        SchedulePlanMode.FROM_DEPARTURE -> {
            departureRaw = normalizedAnchor
            summitArrivalRaw = departureRaw + ascentMin
        }
        SchedulePlanMode.FOR_SUNRISE_TARGET -> {
            summitArrivalRaw = normalizedAnchor
            departureRaw = summitArrivalRaw - ascentMin
        }
    }
    val summitDepartureRaw = summitArrivalRaw + summitBreak
    val basecampReturnRaw = summitDepartureRaw + descentMin

    // Safe daylight return target: 17:30 WIB (1050 min) -> latest turn-around time = 17:30 - descentMin
    val safeDaylightCutoff = 17 * 60 + 30
    val turnAroundMin = normalizeMinutesOfDay(safeDaylightCutoff - descentMin)

    val returnClock = normalizeMinutesOfDay(basecampReturnRaw)
    val finishesAfterDark = returnClock >= 18 * 60 || returnClock < 5 * 60

    return HikingTimeResult(
        ascentMinutes = ascentMin,
        descentMinutes = descentMin,
        totalRoundTripMinutes = totalRoundTrip,
        naismithRoundTripMinutes = naismithTotal,
        toblerRoundTripMinutes = toblerTotal,
        averageSlopePercent = slopePercent,
        averageSlopeDegrees = slopeDegrees,
        slopeCategory = slopeCategory,
        departureMinutesOfDay = normalizeMinutesOfDay(departureRaw),
        summitArrivalMinutesOfDay = normalizeMinutesOfDay(summitArrivalRaw),
        summitDepartureMinutesOfDay = normalizeMinutesOfDay(summitDepartureRaw),
        basecampReturnMinutesOfDay = returnClock,
        turnAroundMinutesOfDay = turnAroundMin,
        finishesAfterDark = finishesAfterDark
    )
}

private fun applyMultiplierAndRest(
    baseHours: Double,
    multiplier: Double,
    restMinutesPerHour: Int
): Int {
    val walkingHours = baseHours * multiplier
    val restHours = floor(walkingHours) * (restMinutesPerHour / 60.0)
    return ((walkingHours + restHours) * 60.0).roundToInt().coerceAtLeast(1)
}

fun normalizeMinutesOfDay(minutes: Int): Int = ((minutes % 1440) + 1440) % 1440

fun formatDurationMinutesId(totalMinutes: Int): String {
    val safe = totalMinutes.coerceAtLeast(0)
    val hours = safe / 60
    val mins = safe % 60
    return when {
        hours == 0 -> "$mins mnt"
        mins == 0 -> "$hours jam"
        else -> "$hours j $mins mnt"
    }
}

fun formatClockTime(minutesOfDay: Int): String {
    val norm = normalizeMinutesOfDay(minutesOfDay)
    val h = norm / 60
    val m = norm % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
}

fun formatHikingTimeShareText(
    input: HikingTimeInput,
    result: HikingTimeResult
): String = buildString {
    val idLocale = Locale.forLanguageTag("id-ID")
    appendLine("Estimasi Waktu Tempuh — ${input.trailName}")
    appendLine("Jarak: ${String.format(idLocale, "%.1f", input.oneWayDistanceKm)} km (1 arah) · Elevasi: +${input.elevationGainMeters} m")
    appendLine("Metode: ${input.method.label} · Kemiringan: ${String.format(idLocale, "%.1f", result.averageSlopeDegrees)}° (${result.slopeCategory.label})")
    appendLine("---------------------------------")
    appendLine("• Estimasi Naik: ${formatDurationMinutesId(result.ascentMinutes)}")
    appendLine("• Estimasi Turun: ${formatDurationMinutesId(result.descentMinutes)}")
    appendLine("• Total PP (+ istirahat puncak): ${formatDurationMinutesId(result.totalRoundTripMinutes)}")
    appendLine("• Jadwal: Berangkat ${formatClockTime(result.departureMinutesOfDay)} → Puncak ${formatClockTime(result.summitArrivalMinutesOfDay)} → Basecamp ${formatClockTime(result.basecampReturnMinutesOfDay)}")
    appendLine("• Batas Aman Putar Balik (Turn-Around): ${formatClockTime(result.turnAroundMinutesOfDay)}")
    append("_Dihitung otomatis via GoSummit_")
}
