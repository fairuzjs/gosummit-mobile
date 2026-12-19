package com.example.gosummit

import com.example.gosummit.feature.mountain_detail.ui.buildReviewSummaryLabels
import com.example.gosummit.feature.mountain_detail.ui.formatFullIndonesianDate
import com.example.gosummit.feature.mountain_detail.ui.formatHeroMdpl
import com.example.gosummit.feature.mountain_detail.ui.formatRupiahAmount
import com.example.gosummit.feature.mountain_detail.ui.formatStatMeters
import com.example.gosummit.feature.mountain_detail.ui.resolveEmergencySarPhone
import com.example.gosummit.feature.mountain_detail.ui.resolveIndonesianTimezone
import com.example.gosummit.feature.mountain_detail.ui.resolveMountainDisplayLocation
import com.example.gosummit.feature.mountain_detail.ui.resolveMountainRequirements
import com.example.gosummit.feature.mountain_detail.ui.toDialablePhoneNumber
import org.junit.Assert.assertEquals
import org.junit.Test

class MountainDetailLogicTest {

    @Test
    fun elevationFormatters_formatHeroMdplAndStatMetersProperly() {
        assertEquals("3.142 mdpl", formatHeroMdpl(3142))
        assertEquals("3.726 mdpl", formatHeroMdpl(3726))
        assertEquals("950 mdpl", formatHeroMdpl(950))
        assertEquals("3142 m", formatStatMeters(3142))
    }

    @Test
    fun formatRupiahAmount_formatsWithSpaceAndIndonesianSeparators() {
        assertEquals("Rp 40.000,00", formatRupiahAmount(40000.0))
        assertEquals("Rp 250.000,00", formatRupiahAmount(250000.0))
        assertEquals("Rp 40.000", formatRupiahAmount(40000.0, includeDecimals = false))
    }

    @Test
    fun formatFullIndonesianDate_handlesIsoShortAndFullFormats() {
        assertEquals("22 November 2026", formatFullIndonesianDate("2026-11-22"))
        assertEquals("22 November 2026", formatFullIndonesianDate("22 Nov 2026"))
        assertEquals("22 November 2026", formatFullIndonesianDate("22 November 2026"))
    }

    @Test
    fun resolveMountainDisplayLocation_avoidsDuplicateProvinceAndHandlesBlank() {
        assertEquals("Bali", resolveMountainDisplayLocation("Bali", "Bali"))
        assertEquals("Boyolali, Jawa Tengah", resolveMountainDisplayLocation("Boyolali, Jawa Tengah", "Jawa Tengah"))
        assertEquals("Karangasem, Bali", resolveMountainDisplayLocation("Karangasem", "Bali"))
        assertEquals("Indonesia", resolveMountainDisplayLocation("", ""))
    }

    @Test
    fun buildReviewSummaryLabels_handlesEmptyAndRatedStates() {
        val emptySummary = buildReviewSummaryLabels(totalReviews = 0, averageRating = 0.0, satisfactionPercent = 100)
        assertEquals("Baru", emptySummary.ratingText)
        assertEquals("(Belum Ada Ulasan)", emptySummary.countText)
        assertEquals("Jadilah Pertama", emptySummary.satisfactionText)

        val ratedSummary = buildReviewSummaryLabels(totalReviews = 12, averageRating = 4.8, satisfactionPercent = 92)
        assertEquals("4.8", ratedSummary.ratingText)
        assertEquals("(12 Ulasan)", ratedSummary.countText)
        assertEquals("92% Puas", ratedSummary.satisfactionText)
    }

    @Test
    fun resolveMountainRequirements_preservesAdminListAndProvidesThreeDefaults() {
        val adminRequirements = listOf("Wajib bawa Surat Sehat", "Bawa KTP asli")
        assertEquals(adminRequirements, resolveMountainRequirements(adminRequirements))

        val defaults = resolveMountainRequirements(emptyList())
        assertEquals(3, defaults.size)
    }

    @Test
    fun resolveIndonesianTimezone_mapsRegionToCorrectZone() {
        assertEquals("WITA", resolveIndonesianTimezone("Bali"))
        assertEquals("WITA", resolveIndonesianTimezone("Nusa Tenggara Barat"))
        assertEquals("WIB", resolveIndonesianTimezone("Jawa Timur"))
        assertEquals("WIT", resolveIndonesianTimezone("Papua Tengah"))
    }

    @Test
    fun resolveEmergencySarPhone_extractsExplicitOrFallbackPhoneNumbersCleanly() {
        val extracted = resolveEmergencySarPhone(
            mountainName = "Gunung Agung",
            safetyInformation = "Hubungi posko Besakih di (0363) 21113 saat darurat."
        )
        assertEquals("(0363) 21113", extracted)
        assertEquals("036321113", toDialablePhoneNumber(extracted))

        val fallbackAgung = resolveEmergencySarPhone(
            mountainName = "Gunung Agung",
            safetyInformation = "Waspadai cuaca puncak Atap Bali pada 3.142 mdpl mulai pukul 07:00."
        )
        assertEquals("(0363) 21113", fallbackAgung)

        val fallbackRinjani = resolveEmergencySarPhone(
            mountainName = "Gunung Rinjani",
            safetyInformation = "Suhu dingin sekitar danau."
        )
        assertEquals("+6281907865421", fallbackRinjani)
        assertEquals("+6281907865421", toDialablePhoneNumber(fallbackRinjani))
    }
}
