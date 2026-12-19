package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import java.time.OffsetDateTime
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

enum class EarthquakeFeedTab(
    val title: String,
    val subtitle: String
) {
    LATEST("Terbaru", "Gempa utama BMKG beserta peta guncangan"),
    MAGNITUDE_5_PLUS("M 5.0+", "15 gempa terkini berkekuatan magnitudo ≥ 5,0"),
    FELT("Dirasakan", "15 gempa terbaru yang dirasakan masyarakat")
}

enum class EarthquakeSeverity(
    val label: String,
    val shortLabel: String,
    val explanation: String
) {
    LIGHT(
        label = "Gempa Ringan",
        shortLabel = "Ringan",
        explanation = "Magnitudo di bawah 4,0. Umumnya terasa ringan di sekitar pusat gempa dan jarang menyebabkan kerusakan berarti."
    ),
    MODERATE(
        label = "Gempa Sedang",
        shortLabel = "Sedang",
        explanation = "Magnitudo 4,0–4,9. Dapat dirasakan cukup jelas di dalam maupun luar ruangan; tetap waspada terhadap benda jatuh atau lereng labil."
    ),
    STRONG(
        label = "Gempa Kuat",
        shortLabel = "Kuat",
        explanation = "Magnitudo 5,0–5,9. Guncangan kuat berpotensi memicu guguran batu (rockfall) dan longsor di jalur pendakian curam."
    ),
    MAJOR(
        label = "Gempa Sangat Kuat",
        shortLabel = "Sangat Kuat",
        explanation = "Magnitudo 6,0 ke atas. Berpotensi menimbulkan kerusakan luas, gempa susulan kuat, dan longsor signifikan di wilayah pegunungan."
    ),
    UNKNOWN(
        label = "Belum Diklasifikasi",
        shortLabel = "—",
        explanation = "Nilai magnitudo gempa belum tersedia atau tidak dalam format numerik standar."
    )
}

enum class DepthCategory(
    val label: String,
    val explanation: String
) {
    SHALLOW(
        label = "Dangkal",
        explanation = "Kedalaman ≤ 60 km. Gempa dangkal umumnya menghasilkan guncangan permukaan yang lebih terasa dibanding gempa dalam pada magnitudo yang sama."
    ),
    INTERMEDIATE(
        label = "Menengah",
        explanation = "Kedalaman 61–300 km. Energi getaran menyebar lebih luas, namun intensitas di permukaan cenderung lebih teredam."
    ),
    DEEP(
        label = "Dalam",
        explanation = "Kedalaman > 300 km. Umumnya berasal dari zona subduksi dalam dan relatif jarang menimbulkan kerusakan besar di permukaan."
    ),
    UNKNOWN(
        label = "Tidak Diketahui",
        explanation = "Informasi kedalaman hiposentrum gempa belum tersedia."
    )
}

enum class TsunamiStatus(
    val label: String
) {
    TSUNAMI_WARNING("Berpotensi Tsunami"),
    NO_TSUNAMI("Tidak Berpotensi Tsunami"),
    FELT_INFO("Dirasakan Masyarakat"),
    UNKNOWN("Informasi Potensi")
}

@Immutable
data class FeltArea(
    val mmiScale: String,
    val region: String
)

@Immutable
data class NearbyMountainDistance(
    val name: String,
    val province: String,
    val distanceKm: Double,
    val mountainId: String? = null,
    val elevationMeters: Int = 0,
    val isCatalogMountain: Boolean = false
)

@Immutable
data class Earthquake(
    val tanggal: String,
    val jam: String,
    val dateTimeIso: String,
    val occurredAtEpochMillis: Long?,
    val coordinatesRaw: String,
    val latitude: Double?,
    val longitude: Double?,
    val lintang: String,
    val bujur: String,
    val magnitudeRaw: String,
    val magnitudeValue: Double?,
    val kedalamanRaw: String,
    val depthKm: Int?,
    val wilayah: String,
    val potensi: String?,
    val dirasakanRaw: String?,
    val feltAreas: List<FeltArea>,
    val shakemapFile: String?,
    val shakemapUrl: String?,
    val fetchedAt: Long
) {
    val id: String
        get() = "${dateTimeIso.ifBlank { "$tanggal-$jam" }}_${coordinatesRaw}_${magnitudeRaw}_${wilayah.hashCode()}"

    val severity: EarthquakeSeverity
        get() = classifyMagnitude(magnitudeValue)

    val depthCategory: DepthCategory
        get() = classifyDepth(depthKm)

    val tsunamiStatus: TsunamiStatus
        get() = classifyTsunamiPotential(potensi)

    val hasValidCoordinates: Boolean
        get() = validCoordinates(latitude, longitude)

    val coordinateDisplay: String
        get() = when {
            lintang.isNotBlank() && bujur.isNotBlank() -> "$lintang, $bujur"
            hasValidCoordinates -> String.format(Locale.US, "%.2f, %.2f", latitude, longitude)
            else -> "—"
        }

    val magnitudeDisplay: String
        get() = magnitudeValue?.let { String.format(Locale.US, "%.1f", it) }
            ?: magnitudeRaw.takeIf { it.isNotBlank() }
            ?: "—"
}

private val SAFE_SHAKEMAP_PATTERN = Regex("^[A-Za-z0-9._-]+\\.(jpg|jpeg|png|webp)$", RegexOption.IGNORE_CASE)
private val DEPTH_NUMBER_PATTERN = Regex("(\\d+(?:[.,]\\d+)?)")
private val MMI_AREA_PATTERN = Regex("^([IVX]+(?:\\s*[-–]\\s*[IVX]+)?)\\s+(.+)$", RegexOption.IGNORE_CASE)
private val DIRECTIONAL_COORD_PATTERN = Regex("^([0-9]+(?:[.,][0-9]+)?)\\s*([A-Za-z]+)$")

const val BMKG_SHAKEMAP_CDN_BASE = "https://cdn.bmkg.go.id/"

fun parseBmkgCoordinates(
    coordinatesRaw: String?,
    lintangRaw: String? = null,
    bujurRaw: String? = null
): Pair<Double, Double>? {
    if (!coordinatesRaw.isNullOrBlank()) {
        val parts = coordinatesRaw.split(",")
        if (parts.size == 2) {
            val lat = parts[0].trim().replace(',', '.').toDoubleOrNull()
            val lon = parts[1].trim().replace(',', '.').toDoubleOrNull()
            if (validCoordinates(lat, lon)) {
                return lat!! to lon!!
            }
        }
    }
    val lat = parseDirectionalCoordinate(lintangRaw, positiveTokens = setOf("LU", "N"), negativeTokens = setOf("LS", "S"))
    val lon = parseDirectionalCoordinate(bujurRaw, positiveTokens = setOf("BT", "E"), negativeTokens = setOf("BB", "W"))
    return if (validCoordinates(lat, lon)) lat!! to lon!! else null
}

private fun parseDirectionalCoordinate(
    raw: String?,
    positiveTokens: Set<String>,
    negativeTokens: Set<String>
): Double? {
    val clean = raw?.trim().orEmpty()
    if (clean.isBlank()) return null
    val match = DIRECTIONAL_COORD_PATTERN.matchEntire(clean) ?: return null
    val number = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
    val dir = match.groupValues[2].uppercase(Locale.ROOT)
    return when {
        dir in positiveTokens -> number
        dir in negativeTokens -> -number
        else -> null
    }
}

fun parseBmkgDepthKm(raw: String?): Int? {
    if (raw.isNullOrBlank()) return null
    val match = DEPTH_NUMBER_PATTERN.find(raw) ?: return null
    val value = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
    if (!value.isFinite() || value < 0.0) return null
    return value.roundToInt()
}

fun parseBmkgDateTimeMillis(iso: String?): Long? {
    val clean = iso?.trim().orEmpty()
    if (clean.isBlank()) return null
    return runCatching { OffsetDateTime.parse(clean).toInstant().toEpochMilli() }.getOrNull()
}

fun classifyMagnitude(magnitude: Double?): EarthquakeSeverity {
    if (magnitude == null || !magnitude.isFinite() || magnitude <= 0.0) {
        return EarthquakeSeverity.UNKNOWN
    }
    return when {
        magnitude < 4.0 -> EarthquakeSeverity.LIGHT
        magnitude < 5.0 -> EarthquakeSeverity.MODERATE
        magnitude < 6.0 -> EarthquakeSeverity.STRONG
        else -> EarthquakeSeverity.MAJOR
    }
}

fun classifyDepth(depthKm: Int?): DepthCategory {
    if (depthKm == null || depthKm < 0) return DepthCategory.UNKNOWN
    return when {
        depthKm <= 60 -> DepthCategory.SHALLOW
        depthKm <= 300 -> DepthCategory.INTERMEDIATE
        else -> DepthCategory.DEEP
    }
}

fun classifyTsunamiPotential(potensi: String?): TsunamiStatus {
    val normalized = potensi?.trim()?.lowercase(Locale.ROOT).orEmpty()
    if (normalized.isBlank() || normalized == "-") return TsunamiStatus.UNKNOWN
    return when {
        normalized.contains("tidak berpotensi tsunami") || normalized.contains("tidak berpotensi") ->
            TsunamiStatus.NO_TSUNAMI
        normalized.contains("tsunami") ->
            TsunamiStatus.TSUNAMI_WARNING
        normalized.contains("dirasakan") ->
            TsunamiStatus.FELT_INFO
        else ->
            TsunamiStatus.UNKNOWN
    }
}

fun parseFeltAreas(raw: String?): List<FeltArea> {
    val clean = raw?.trim().orEmpty()
    if (clean.isBlank() || clean == "-" || clean == "--") return emptyList()
    return clean.split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() && it != "-" }
        .map { entry ->
            val match = MMI_AREA_PATTERN.matchEntire(entry)
            if (match != null) {
                FeltArea(
                    mmiScale = match.groupValues[1].replace(" ", "").uppercase(Locale.ROOT),
                    region = match.groupValues[2].trim()
                )
            } else {
                FeltArea(mmiScale = "", region = entry)
            }
        }
}

fun buildBmkgShakemapUrl(shakemapFile: String?): String? {
    val clean = shakemapFile?.trim().orEmpty()
    if (clean.isBlank() || clean == "-") return null
    if (clean.contains("/") || clean.contains("\\") || clean.contains("..")) return null
    if (!SAFE_SHAKEMAP_PATTERN.matches(clean)) return null
    return "$BMKG_SHAKEMAP_CDN_BASE$clean"
}

fun haversineDistanceKm(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val radLat1 = Math.toRadians(lat1)
    val radLat2 = Math.toRadians(lat2)
    val a = sin(dLat / 2).pow(2) + cos(radLat1) * cos(radLat2) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
    return earthRadiusKm * c
}

fun formatRelativeTimeIndonesian(
    occurredAtMillis: Long?,
    nowMillis: Long = System.currentTimeMillis()
): String? {
    if (occurredAtMillis == null || occurredAtMillis <= 0L) return null
    val diffMs = nowMillis - occurredAtMillis
    if (diffMs < 0L) return "Baru saja"
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
        minutes < 1L -> "Baru saja"
        minutes < 60L -> "$minutes menit lalu"
        hours < 24L -> "$hours jam lalu"
        days < 7L -> "$days hari lalu"
        else -> null
    }
}

fun formatEarthquakeShareText(earthquake: Earthquake): String = buildString {
    appendLine("Info Gempa BMKG (via GoSummit)")
    appendLine("Magnitudo: M ${earthquake.magnitudeDisplay} (${earthquake.severity.shortLabel})")
    appendLine("Waktu: ${earthquake.tanggal}, ${earthquake.jam}")
    appendLine("Kedalaman: ${earthquake.kedalamanRaw.ifBlank { "—" }} (${earthquake.depthCategory.label})")
    appendLine("Lokasi: ${earthquake.wilayah}")
    appendLine("Koordinat: ${earthquake.coordinateDisplay}")
    earthquake.potensi?.takeIf { it.isNotBlank() && it != "-" }?.let {
        appendLine("Potensi: $it")
    }
    earthquake.dirasakanRaw?.takeIf { it.isNotBlank() && it != "-" }?.let {
        appendLine("Dirasakan (MMI): $it")
    }
    append("Sumber resmi: BMKG (https://www.bmkg.go.id/)")
}

@Immutable
data class ReferenceMountainCoordinate(
    val keyword: String,
    val displayName: String,
    val province: String,
    val elevationMeters: Int,
    val latitude: Double,
    val longitude: Double
)

val KNOWN_INDONESIAN_MOUNTAIN_COORDS: List<ReferenceMountainCoordinate> = listOf(
    ReferenceMountainCoordinate("rinjani", "Gunung Rinjani", "Nusa Tenggara Barat", 3726, -8.4113, 116.4573),
    ReferenceMountainCoordinate("semeru", "Gunung Semeru", "Jawa Timur", 3676, -8.1077, 112.9224),
    ReferenceMountainCoordinate("kerinci", "Gunung Kerinci", "Jambi / Sumatera Barat", 3805, -1.6967, 101.2644),
    ReferenceMountainCoordinate("slamet", "Gunung Slamet", "Jawa Tengah", 3428, -7.2425, 109.2083),
    ReferenceMountainCoordinate("sumbing", "Gunung Sumbing", "Jawa Tengah", 3371, -7.3842, 110.0703),
    ReferenceMountainCoordinate("arjuno", "Gunung Arjuno", "Jawa Timur", 3339, -7.7633, 112.5892),
    ReferenceMountainCoordinate("raung", "Gunung Raung", "Jawa Timur", 3332, -8.1250, 114.0420),
    ReferenceMountainCoordinate("lawu", "Gunung Lawu", "Jawa Tengah / Jawa Timur", 3265, -7.6250, 111.1920),
    ReferenceMountainCoordinate("sindoro", "Gunung Sindoro", "Jawa Tengah", 3153, -7.3000, 109.9920),
    ReferenceMountainCoordinate("merbabu", "Gunung Merbabu", "Jawa Tengah", 3145, -7.4550, 110.4400),
    ReferenceMountainCoordinate("agung", "Gunung Agung", "Bali", 3142, -8.3433, 115.5071),
    ReferenceMountainCoordinate("ciremai", "Gunung Ciremai", "Jawa Barat", 3078, -6.8920, 108.4070),
    ReferenceMountainCoordinate("pangrango", "Gunung Pangrango", "Jawa Barat", 3019, -6.7690, 106.9650),
    ReferenceMountainCoordinate("gede", "Gunung Gede", "Jawa Barat", 2958, -6.7880, 106.9820),
    ReferenceMountainCoordinate("merapi", "Gunung Merapi", "DI Yogyakarta / Jawa Tengah", 2930, -7.5407, 110.4457),
    ReferenceMountainCoordinate("tambora", "Gunung Tambora", "Nusa Tenggara Barat", 2850, -8.2500, 118.0000),
    ReferenceMountainCoordinate("cikuray", "Gunung Cikuray", "Jawa Barat", 2821, -7.3220, 107.8600),
    ReferenceMountainCoordinate("papandayan", "Gunung Papandayan", "Jawa Barat", 2665, -7.3190, 107.7310),
    ReferenceMountainCoordinate("prau", "Gunung Prau", "Jawa Tengah", 2565, -7.1870, 109.9220),
    ReferenceMountainCoordinate("ijen", "Gunung Ijen", "Jawa Timur", 2386, -8.0580, 114.2420),
    ReferenceMountainCoordinate("bawakaraeng", "Gunung Bawakaraeng", "Sulawesi Selatan", 2830, -5.3170, 119.9460),
    ReferenceMountainCoordinate("latimojong", "Gunung Latimojong", "Sulawesi Selatan", 3478, -3.3850, 120.0240),
    ReferenceMountainCoordinate("kelimutu", "Gunung Kelimutu", "Nusa Tenggara Timur", 1639, -8.7660, 121.8140),
    ReferenceMountainCoordinate("inerie", "Gunung Inerie", "Nusa Tenggara Timur", 2245, -8.8750, 120.9500),
    ReferenceMountainCoordinate("dempo", "Gunung Dempo", "Sumatera Selatan", 3173, -4.0160, 103.1280),
    ReferenceMountainCoordinate("marapi", "Gunung Marapi", "Sumatera Barat", 2891, -0.3810, 100.4730),
    ReferenceMountainCoordinate("sibayak", "Gunung Sibayak", "Sumatera Utara", 2094, 3.2330, 98.5000),
    ReferenceMountainCoordinate("soputan", "Gunung Soputan", "Sulawesi Utara", 1785, 1.1120, 124.7370),
    ReferenceMountainCoordinate("gamalama", "Gunung Gamalama", "Maluku Utara", 1715, 0.8080, 127.3330),
    ReferenceMountainCoordinate("binaiya", "Gunung Binaiya", "Maluku", 3027, -3.1730, 129.4550)
)

fun resolveMountainCoordinates(mountain: Mountain): Pair<Double, Double>? {
    if (validCoordinates(mountain.summitLatitude, mountain.summitLongitude)) {
        return mountain.summitLatitude!! to mountain.summitLongitude!!
    }
    if (validCoordinates(mountain.basecampLatitude, mountain.basecampLongitude)) {
        return mountain.basecampLatitude!! to mountain.basecampLongitude!!
    }
    val lowerName = mountain.name.lowercase(Locale.ROOT)
    val matched = KNOWN_INDONESIAN_MOUNTAIN_COORDS.firstOrNull { lowerName.contains(it.keyword) }
    return matched?.let { it.latitude to it.longitude }
}

fun findNearestMountains(
    epicenterLat: Double?,
    epicenterLon: Double?,
    catalogMountains: List<Mountain>,
    limit: Int = 3
): List<NearbyMountainDistance> {
    if (!validCoordinates(epicenterLat, epicenterLon) || limit <= 0) return emptyList()
    val lat = epicenterLat!!
    val lon = epicenterLon!!

    val catalogEntries = catalogMountains
        .filter { !it.isDeleted && it.name.isNotBlank() }
        .mapNotNull { mountain ->
            val coords = resolveMountainCoordinates(mountain) ?: return@mapNotNull null
            val displayName = if (mountain.name.startsWith("Gunung", ignoreCase = true)) {
                mountain.name.trim()
            } else {
                "Gunung ${mountain.name.trim()}"
            }
            val province = mountain.province.ifBlank { mountain.location }.ifBlank { "Indonesia" }
            NearbyMountainDistance(
                name = displayName,
                province = province,
                distanceKm = haversineDistanceKm(lat, lon, coords.first, coords.second),
                mountainId = mountain.id.takeIf { it.isNotBlank() },
                elevationMeters = mountain.elevationMeters,
                isCatalogMountain = true
            )
        }
        .sortedBy { it.distanceKm }

    if (catalogEntries.isNotEmpty()) {
        return catalogEntries.take(limit)
    }

    return KNOWN_INDONESIAN_MOUNTAIN_COORDS
        .map { ref ->
            NearbyMountainDistance(
                name = ref.displayName,
                province = ref.province,
                distanceKm = haversineDistanceKm(lat, lon, ref.latitude, ref.longitude),
                mountainId = null,
                elevationMeters = ref.elevationMeters,
                isCatalogMountain = false
            )
        }
        .sortedBy { it.distanceKm }
        .take(limit)
}
