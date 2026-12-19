package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.example.gosummit.core.widget.ClimbingCountdownHelper
import java.util.Locale

@Immutable
data class OriginPostPreset(
    val code: String,
    val name: String,
    val gate: String = "POSKO 01"
)

@Immutable
data class ResolvedOriginPost(
    val code: String,
    val name: String,
    val gate: String
)

@Immutable
data class DestinationRouteInfo(
    val code: String,
    val shortName: String,
    val fullName: String,
    val elevationMeters: Int,
    val elevationBadge: String
)

@Immutable
data class ManifestPassenger(
    val indexNumber: String,
    val name: String,
    val formattedNik: String,
    val isLeader: Boolean,
    val seatTag: String
)

object OriginPostCatalog {

    private data class MountainCatalogMeta(
        val keyword: String,
        val code: String,
        val shortName: String,
        val elevationMeters: Int,
        val presets: List<OriginPostPreset>
    )

    private val MOUNTAIN_CATALOG = listOf(
        MountainCatalogMeta(
            keyword = "Rinjani",
            code = "RNJ",
            shortName = "G. Rinjani",
            elevationMeters = 3726,
            presets = listOf(
                OriginPostPreset("SBL", "Via Sembalun", "POSKO 01"),
                OriginPostPreset("SNR", "Via Senaru", "POSKO 02"),
                OriginPostPreset("TRN", "Via Torean", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Agung",
            code = "AGN",
            shortName = "G. Agung",
            elevationMeters = 3142,
            presets = listOf(
                OriginPostPreset("BSK", "Via Besakih", "POSKO 01"),
                OriginPostPreset("PSA", "Via Pasar Agung", "POSKO 02"),
                OriginPostPreset("PGB", "Via Pengubengan", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Semeru",
            code = "SMR",
            shortName = "G. Semeru",
            elevationMeters = 3676,
            presets = listOf(
                OriginPostPreset("RNP", "Via Ranupani", "POSKO 01"),
                OriginPostPreset("SDR", "Via Senduro", "POSKO 02")
            )
        ),
        MountainCatalogMeta(
            keyword = "Merbabu",
            code = "MRB",
            shortName = "G. Merbabu",
            elevationMeters = 3145,
            presets = listOf(
                OriginPostPreset("SLO", "Via Selo", "POSKO 01"),
                OriginPostPreset("SWT", "Via Suwanting", "POSKO 02"),
                OriginPostPreset("TKL", "Via Thekelan", "POSKO 03"),
                OriginPostPreset("WKS", "Via Wekas", "POSKO 04")
            )
        ),
        MountainCatalogMeta(
            keyword = "Sumbing",
            code = "SMB",
            shortName = "G. Sumbing",
            elevationMeters = 3371,
            presets = listOf(
                OriginPostPreset("GRG", "Via Garung", "POSKO 01"),
                OriginPostPreset("BWG", "Via Bowongso", "POSKO 02"),
                OriginPostPreset("KLR", "Via Kaliangkrik", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Sindoro",
            code = "SND",
            shortName = "G. Sindoro",
            elevationMeters = 3153,
            presets = listOf(
                OriginPostPreset("KLD", "Via Kledung", "POSKO 01"),
                OriginPostPreset("ALN", "Via Alang-Alang Sewu", "POSKO 02"),
                OriginPostPreset("NDR", "Via Ndoro Arum", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Gede",
            code = "GDE",
            shortName = "G. Gede",
            elevationMeters = 2958,
            presets = listOf(
                OriginPostPreset("CBD", "Via Cibodas", "POSKO 01"),
                OriginPostPreset("GPT", "Via Gunung Putri", "POSKO 02"),
                OriginPostPreset("SLB", "Via Selabintana", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Prau",
            code = "PRA",
            shortName = "G. Prau",
            elevationMeters = 2565,
            presets = listOf(
                OriginPostPreset("PTK", "Via Patak Banteng", "POSKO 01"),
                OriginPostPreset("DNG", "Via Dieng", "POSKO 02"),
                OriginPostPreset("KLM", "Via Kalilembu", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Arjuno",
            code = "ARJ",
            shortName = "G. Arjuno",
            elevationMeters = 3339,
            presets = listOf(
                OriginPostPreset("TRT", "Via Tretes", "POSKO 01"),
                OriginPostPreset("LWG", "Via Lawang", "POSKO 02"),
                OriginPostPreset("PRW", "Via Purwosari", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Slamet",
            code = "SLM",
            shortName = "G. Slamet",
            elevationMeters = 3428,
            presets = listOf(
                OriginPostPreset("BMB", "Via Bambangan", "POSKO 01"),
                OriginPostPreset("GCI", "Via Guci", "POSKO 02"),
                OriginPostPreset("KLI", "Via Kaliwadas", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Lawu",
            code = "LWU",
            shortName = "G. Lawu",
            elevationMeters = 3265,
            presets = listOf(
                OriginPostPreset("CMS", "Via Cemoro Sewu", "POSKO 01"),
                OriginPostPreset("CMK", "Via Cemoro Kandang", "POSKO 02"),
                OriginPostPreset("CTH", "Via Cetho", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Kerinci",
            code = "KRC",
            shortName = "G. Kerinci",
            elevationMeters = 3805,
            presets = listOf(
                OriginPostPreset("KST", "Via Kersik Tuo", "POSKO 01"),
                OriginPostPreset("SGL", "Via Solok Selatan", "POSKO 02")
            )
        ),
        MountainCatalogMeta(
            keyword = "Ciremai",
            code = "CRM",
            shortName = "G. Ciremai",
            elevationMeters = 3078,
            presets = listOf(
                OriginPostPreset("APD", "Via Apuy", "POSKO 01"),
                OriginPostPreset("PLT", "Via Palutungan", "POSKO 02"),
                OriginPostPreset("LGR", "Via Linggarjati", "POSKO 03")
            )
        ),
        MountainCatalogMeta(
            keyword = "Papandayan",
            code = "PPD",
            shortName = "G. Papandayan",
            elevationMeters = 2665,
            presets = listOf(
                OriginPostPreset("CDP", "Via Camp David", "POSKO 01"),
                OriginPostPreset("PGN", "Via Pangalengan", "POSKO 02")
            )
        ),
        MountainCatalogMeta(
            keyword = "Ijen",
            code = "IJN",
            shortName = "Kawah Ijen",
            elevationMeters = 2386,
            presets = listOf(
                OriginPostPreset("PLT", "Via Paltuding", "POSKO 01")
            )
        ),
        MountainCatalogMeta(
            keyword = "Bromo",
            code = "BRM",
            shortName = "G. Bromo",
            elevationMeters = 2329,
            presets = listOf(
                OriginPostPreset("CML", "Via Cemoro Lawang", "POSKO 01"),
                OriginPostPreset("WKB", "Via Wonokitri", "POSKO 02")
            )
        )
    )

    private val KNOWN_POST_CODES = mapOf(
        "sembalun" to "SBL",
        "senaru" to "SNR",
        "torean" to "TRN",
        "besakih" to "BSK",
        "pasar agung" to "PSA",
        "pengubengan" to "PGB",
        "ranupani" to "RNP",
        "senduro" to "SDR",
        "selo" to "SLO",
        "suwanting" to "SWT",
        "thekelan" to "TKL",
        "wekas" to "WKS",
        "garung" to "GRG",
        "bowongso" to "BWG",
        "kaliangkrik" to "KLR",
        "kledung" to "KLD",
        "alang-alang" to "ALN",
        "cibodas" to "CBD",
        "gunung putri" to "GPT",
        "selabintana" to "SLB",
        "patak banteng" to "PTK",
        "dieng" to "DNG",
        "kalilembu" to "KLM",
        "tretes" to "TRT",
        "lawang" to "LWG",
        "bambangan" to "BMB",
        "guci" to "GCI",
        "cemoro sewu" to "CMS",
        "cemoro kandang" to "CMK",
        "cetho" to "CTH",
        "kersik tuo" to "KST",
        "paltuding" to "PLT",
        "apuy" to "APD"
    )

    private val TELEMETRY_MONTHS = listOf(
        "JAN", "FEB", "MAR", "APR", "MEI", "JUN",
        "JUL", "AGU", "SEP", "OKT", "NOV", "DES"
    )

    fun getOriginPresetsForMountain(
        mountainName: String,
        mountainLocation: String = ""
    ): List<OriginPostPreset> {
        val catalogHit = MOUNTAIN_CATALOG.firstOrNull { meta ->
            mountainName.contains(meta.keyword, ignoreCase = true)
        }
        if (catalogHit != null) return catalogHit.presets

        val contactMatches = STATIC_BASECAMP_CONTACTS.filter { contact ->
            contact.mountainName.equals(mountainName, ignoreCase = true) ||
                mountainName.contains(contact.mountainName.removePrefix("Gunung ").trim(), ignoreCase = true)
        }
        if (contactMatches.isNotEmpty()) {
            return contactMatches.mapIndexed { idx, contact ->
                val cleanName = contact.trailName
                    .substringBefore("(")
                    .trim()
                    .replace(Regex("^Jalur\\s+", RegexOption.IGNORE_CASE), "")
                    .trim()
                val viaName = if (cleanName.startsWith("Via ", ignoreCase = true)) cleanName else "Via $cleanName"
                OriginPostPreset(
                    code = suggestThreeLetterCode(viaName),
                    name = viaName,
                    gate = String.format(Locale.US, "POSKO %02d", idx + 1)
                )
            }
        }

        val locBase = mountainLocation.substringBefore(",").trim().ifBlank { "Basecamp Utama" }
        val fallbackName = if (locBase.startsWith("Via ", ignoreCase = true)) locBase else "Via $locBase"
        return listOf(
            OriginPostPreset(
                code = suggestThreeLetterCode(fallbackName),
                name = fallbackName,
                gate = "POSKO 01"
            )
        )
    }

    fun resolveDefaultOriginPost(
        mountainName: String,
        mountainLocation: String = ""
    ): ResolvedOriginPost {
        val first = getOriginPresetsForMountain(mountainName, mountainLocation).first()
        return ResolvedOriginPost(
            code = first.code,
            name = first.name,
            gate = first.gate
        )
    }

    fun resolveOriginPost(
        mountainName: String,
        storedCode: String,
        storedName: String,
        storedGate: String,
        mountainLocation: String = ""
    ): ResolvedOriginPost {
        val fallback = resolveDefaultOriginPost(mountainName, mountainLocation)
        val cleanName = storedName.trim().ifBlank { fallback.name }
        val cleanCode = sanitizeThreeLetterCode(storedCode).ifBlank {
            if (storedName.isNotBlank()) suggestThreeLetterCode(storedName) else fallback.code
        }
        val cleanGate = storedGate.trim().uppercase(Locale.ROOT).ifBlank { fallback.gate }
        return ResolvedOriginPost(
            code = cleanCode,
            name = cleanName,
            gate = cleanGate
        )
    }

    fun resolveDestinationRoute(
        mountainName: String,
        elevationMeters: Int = 0
    ): DestinationRouteInfo {
        val trimmed = mountainName.trim().ifBlank { "Gunung Tujuan" }
        val catalogHit = MOUNTAIN_CATALOG.firstOrNull { meta ->
            trimmed.contains(meta.keyword, ignoreCase = true)
        }
        val effectiveMeters = when {
            elevationMeters > 0 -> elevationMeters
            catalogHit != null -> catalogHit.elevationMeters
            else -> 0
        }
        val code = catalogHit?.code ?: suggestThreeLetterCode(trimmed)
        val shortName = catalogHit?.shortName ?: formatCompactMountainName(trimmed)
        val fullName = if (trimmed.startsWith("Gunung", ignoreCase = true) || trimmed.startsWith("Kawah", ignoreCase = true)) {
            trimmed
        } else {
            "Gunung $trimmed"
        }
        return DestinationRouteInfo(
            code = code,
            shortName = shortName,
            fullName = fullName,
            elevationMeters = effectiveMeters,
            elevationBadge = formatElevationMetersBadge(effectiveMeters)
        )
    }

    fun formatCompactMountainName(rawName: String): String {
        val clean = rawName.trim().ifBlank { "Gunung Tujuan" }
        return when {
            clean.startsWith("Gunung ", ignoreCase = true) -> "G. ${clean.substring(7).trim()}"
            clean.length > 16 -> clean.take(16).trimEnd()
            else -> clean
        }
    }

    fun formatElevationMetersBadge(meters: Int): String {
        if (meters <= 0) return "-- M"
        val digits = meters.toString()
        val withDots = buildString {
            digits.forEachIndexed { idx, ch ->
                append(ch)
                val remaining = digits.length - 1 - idx
                if (remaining > 0 && remaining % 3 == 0) append('.')
            }
        }
        return "${withDots}M"
    }

    fun sanitizeThreeLetterCode(rawCode: String): String {
        val lettersOnly = rawCode.uppercase(Locale.ROOT).filter { it in 'A'..'Z' }
        return lettersOnly.take(3)
    }

    fun suggestThreeLetterCode(rawName: String): String {
        val normalized = rawName
            .trim()
            .replace(Regex("^(Via|Posko|Basecamp|Jalur|Resort|Pos|Gunung|G\\.)\\s+", RegexOption.IGNORE_CASE), "")
            .trim()

        if (normalized.isBlank()) return "PSK"

        KNOWN_POST_CODES.entries.firstOrNull { (k, _) ->
            normalized.contains(k, ignoreCase = true)
        }?.let { return it.value }

        val words = normalized.split(Regex("[\\s\\-]+"))
            .map { word -> word.uppercase(Locale.ROOT).filter { it in 'A'..'Z' } }
            .filter { it.isNotEmpty() }

        if (words.isEmpty()) return "PSK"
        if (words.size >= 3) {
            return words.take(3).joinToString("") { it.first().toString() }
        }
        if (words.size == 2) {
            val w1 = words[0]
            val w2 = words[1]
            val c1 = w1.first()
            val c2 = w2.first()
            val c3 = (w2.drop(1) + w1.drop(1))
                .firstOrNull { it !in setOf('A', 'E', 'I', 'O', 'U') }
                ?: w2.getOrNull(1)
                ?: w1.getOrNull(1)
                ?: 'X'
            return "$c1$c2$c3"
        }

        val single = words[0]
        if (single.length <= 3) return single.padEnd(3, 'X')
        val firstChar = single.first()
        val restConsonants = single.drop(1).filter { it !in setOf('A', 'E', 'I', 'O', 'U') }
        val codeChars = buildString {
            append(firstChar)
            append(restConsonants.take(2))
            if (length < 3) {
                for (ch in single.drop(1)) {
                    if (ch !in this) append(ch)
                    if (length == 3) break
                }
            }
            while (length < 3) append('X')
        }
        return codeChars.take(3)
    }

    fun formatTelemetryDate(rawDate: String): String {
        val dates = ClimbingCountdownHelper.parseDates(rawDate)
        val first = dates.firstOrNull()
        if (first != null) {
            val day = String.format(Locale.US, "%02d", first.dayOfMonth)
            val month = TELEMETRY_MONTHS.getOrElse(first.monthValue - 1) { "NOV" }
            val yearShort = String.format(Locale.US, "%02d", first.year % 100)
            return "$day $month $yearShort"
        }
        val clean = rawDate.trim()
        return if (clean.isNotBlank()) clean.take(10).uppercase(Locale.ROOT) else "SEGERA"
    }

    fun formatPaxLabel(quantity: Int): String {
        return String.format(Locale.US, "%02d ORG", quantity.coerceAtLeast(1))
    }

    fun formatNikGrouped(rawNik: String): String {
        val digitsOnly = rawNik.filter { it.isDigit() }
        if (digitsOnly.isNotEmpty()) {
            return digitsOnly.chunked(4).joinToString(" ")
        }
        val clean = rawNik.trim()
        return if (clean.isNotBlank()) clean else "BELUM TERCATAT"
    }

    fun buildManifestPassengers(ticket: Ticket): List<ManifestPassenger> {
        val sourceMembers = if (ticket.members.isNotEmpty()) {
            ticket.members
        } else {
            listOf(
                HikerMember(
                    id = "leader_fallback",
                    name = ticket.hikerName.ifBlank { "Ketua Rombongan" },
                    idNumber = ticket.hikerIdNumber,
                    isLeader = true
                )
            )
        }

        return sourceMembers.mapIndexed { index, member ->
            val resolvedName = member.name.ifBlank {
                if (index == 0) ticket.hikerName.ifBlank { "Ketua Rombongan" }
                else "Anggota ${index + 1}"
            }
            val resolvedNik = member.idNumber.ifBlank {
                if (index == 0) ticket.hikerIdNumber else ""
            }
            ManifestPassenger(
                indexNumber = String.format(Locale.US, "%02d.", index + 1),
                name = resolvedName,
                formattedNik = formatNikGrouped(resolvedNik),
                isLeader = member.isLeader || index == 0,
                seatTag = "PAX ${index + 1}A"
            )
        }
    }

    /**
     * Canonical scannable string encoded into the E-Ticket QR Code.
     * Matches Firestore `tickets.qrTokenHash` (with fallback to `ticketCode` / `id`)
     * so Admin QR check-in scanners can verify tickets reliably.
     */
    fun resolveQrPayload(ticket: Ticket): String {
        return ticket.qrTokenHash.trim()
            .ifBlank { ticket.ticketCode.trim() }
            .ifBlank { ticket.id.trim() }
    }
}

