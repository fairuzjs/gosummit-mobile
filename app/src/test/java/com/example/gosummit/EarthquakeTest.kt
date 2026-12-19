package com.example.gosummit

import com.example.gosummit.data.repository.EarthquakeJson
import com.example.gosummit.domain.model.DepthCategory
import com.example.gosummit.domain.model.EarthquakeSeverity
import com.example.gosummit.domain.model.FeltArea
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.TsunamiStatus
import com.example.gosummit.domain.model.buildBmkgShakemapUrl
import com.example.gosummit.domain.model.classifyDepth
import com.example.gosummit.domain.model.classifyMagnitude
import com.example.gosummit.domain.model.classifyTsunamiPotential
import com.example.gosummit.domain.model.findNearestMountains
import com.example.gosummit.domain.model.formatEarthquakeShareText
import com.example.gosummit.domain.model.formatRelativeTimeIndonesian
import com.example.gosummit.domain.model.haversineDistanceKm
import com.example.gosummit.domain.model.parseBmkgCoordinates
import com.example.gosummit.domain.model.parseBmkgDepthKm
import com.example.gosummit.domain.model.parseFeltAreas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class EarthquakeTest {

    private val autoGempaFixture = """
        {
          "Infogempa": {
            "gempa": {
              "Tanggal": "16 Des 2026",
              "Jam": "07:47:27 WIB",
              "DateTime": "2026-12-16T00:47:27+00:00",
              "Coordinates": "-8.33,120.39",
              "Lintang": "8.33 LS",
              "Bujur": "120.39 BT",
              "Magnitude": "3.8",
              "Kedalaman": "9 km",
              "Wilayah": "Pusat gempa berada di laut 33 km utara Ruteng Manggarai NTT",
              "Potensi": "Gempa ini dirasakan untuk diteruskan pada masyarakat",
              "Dirasakan": "III Kab. Manggarai, II-III Ruteng",
              "Shakemap": "20261216074727.mmi.jpg"
            }
          }
        }
    """.trimIndent()

    private val gempaTerkiniFixture = """
        {
          "Infogempa": {
            "gempa": [
              {
                "Tanggal": "12 Des 2026",
                "Jam": "18:20:37 WIB",
                "DateTime": "2026-12-12T11:20:37+00:00",
                "Coordinates": "3.00,126.81",
                "Lintang": "3.00 LU",
                "Bujur": "126.81 BT",
                "Magnitude": "5.4",
                "Kedalaman": "10 km",
                "Wilayah": "111 km Tenggara MELONGUANE-SULUT",
                "Potensi": "Tidak berpotensi tsunami"
              },
              {
                "Tanggal": "11 Des 2026",
                "Jam": "09:10:00 WIB",
                "DateTime": "2026-12-11T02:10:00+00:00",
                "Coordinates": "-8.50,116.40",
                "Lintang": "8.50 LS",
                "Bujur": "116.40 BT",
                "Magnitude": "6.8",
                "Kedalaman": "15 km",
                "Wilayah": "25 km TimurLaut LOMBOK-NTB",
                "Potensi": "Berpotensi TSUNAMI untuk diteruskan pada masyarakat"
              }
            ]
          }
        }
    """.trimIndent()

    private val gempaDirasakanFixture = """
        {
          "Infogempa": {
            "gempa": [
              {
                "Tanggal": "16 Des 2026",
                "Jam": "07:47:27 WIB",
                "DateTime": "2026-12-16T00:47:27+00:00",
                "Coordinates": "-8.33,120.39",
                "Lintang": "8.33 LS",
                "Bujur": "120.39 BT",
                "Magnitude": "3.8",
                "Kedalaman": "9 km",
                "Wilayah": "Pusat gempa berada di laut 33 km utara Ruteng Manggarai NTT",
                "Dirasakan": "III Kab. Manggarai"
              }
            ]
          }
        }
    """.trimIndent()

    @Test
    fun parseLatest_mapsAllBmkgAutogempaFieldsAccurately() {
        val eq = EarthquakeJson.parseLatest(autoGempaFixture, fetchedAt = 9999L)

        assertEquals("16 Des 2026", eq.tanggal)
        assertEquals("07:47:27 WIB", eq.jam)
        assertEquals(Instant.parse("2026-12-16T00:47:27Z").toEpochMilli(), eq.occurredAtEpochMillis)
        assertEquals(-8.33, eq.latitude!!, 0.0001)
        assertEquals(120.39, eq.longitude!!, 0.0001)
        assertEquals(3.8, eq.magnitudeValue!!, 0.0001)
        assertEquals("3.8", eq.magnitudeDisplay)
        assertEquals(EarthquakeSeverity.LIGHT, eq.severity)
        assertEquals(9, eq.depthKm)
        assertEquals(DepthCategory.SHALLOW, eq.depthCategory)
        assertEquals(TsunamiStatus.FELT_INFO, eq.tsunamiStatus)
        assertEquals(
            listOf(
                FeltArea("III", "Kab. Manggarai"),
                FeltArea("II-III", "Ruteng")
            ),
            eq.feltAreas
        )
        assertEquals("https://cdn.bmkg.go.id/20261216074727.mmi.jpg", eq.shakemapUrl)
        assertEquals(9999L, eq.fetchedAt)
    }

    @Test
    fun parseList_handlesGempaTerkiniAndGempaDirasakan() {
        val m5List = EarthquakeJson.parseList(gempaTerkiniFixture, fetchedAt = 5000L)
        assertEquals(2, m5List.size)
        assertEquals(EarthquakeSeverity.STRONG, m5List[0].severity)
        assertEquals(TsunamiStatus.NO_TSUNAMI, m5List[0].tsunamiStatus)
        assertNull(m5List[0].shakemapUrl)
        assertTrue(m5List[0].feltAreas.isEmpty())

        assertEquals(EarthquakeSeverity.MAJOR, m5List[1].severity)
        assertEquals(TsunamiStatus.TSUNAMI_WARNING, m5List[1].tsunamiStatus)

        val feltList = EarthquakeJson.parseList(gempaDirasakanFixture, fetchedAt = 6000L)
        assertEquals(1, feltList.size)
        assertNull(feltList[0].potensi)
        assertEquals(TsunamiStatus.UNKNOWN, feltList[0].tsunamiStatus)
        assertEquals(listOf(FeltArea("III", "Kab. Manggarai")), feltList[0].feltAreas)
    }

    @Test(expected = IllegalArgumentException::class)
    fun parseLatest_rejectsMissingInfogempaObject() {
        EarthquakeJson.parseLatest("""{"status": 403, "message": "Forbidden"}""", 0L)
    }

    @Test
    fun tsunamiClassification_neverFalsePositivesOnNegatedText() {
        assertEquals(TsunamiStatus.NO_TSUNAMI, classifyTsunamiPotential("Tidak berpotensi tsunami"))
        assertEquals(TsunamiStatus.NO_TSUNAMI, classifyTsunamiPotential("TIDAK BERPOTENSI TSUNAMI"))
        assertEquals(TsunamiStatus.TSUNAMI_WARNING, classifyTsunamiPotential("Berpotensi TSUNAMI untuk diteruskan pada masyarakat"))
        assertEquals(TsunamiStatus.TSUNAMI_WARNING, classifyTsunamiPotential("Peringatan Dini Tsunami"))
        assertEquals(TsunamiStatus.FELT_INFO, classifyTsunamiPotential("Gempa ini dirasakan untuk diteruskan pada masyarakat"))
        assertEquals(TsunamiStatus.UNKNOWN, classifyTsunamiPotential("-"))
        assertEquals(TsunamiStatus.UNKNOWN, classifyTsunamiPotential(null))
    }

    @Test
    fun shakemapUrl_usesOfficialCdnAndRejectsUnsafePaths() {
        assertEquals("https://cdn.bmkg.go.id/20261216074727.mmi.jpg", buildBmkgShakemapUrl("20261216074727.mmi.jpg"))
        assertNull(buildBmkgShakemapUrl(""))
        assertNull(buildBmkgShakemapUrl("-"))
        assertNull(buildBmkgShakemapUrl("../secret.jpg"))
        assertNull(buildBmkgShakemapUrl("dir/20261216.mmi.jpg"))
        assertNull(buildBmkgShakemapUrl("script.html"))
    }

    @Test
    fun coordinateParsing_fallsBackToLintangBujurAndRejectsOutOfRange() {
        assertEquals(-8.33 to 120.39, parseBmkgCoordinates("-8.33,120.39"))
        assertEquals(-7.45 to 110.44, parseBmkgCoordinates("", "7.45 LS", "110.44 BT"))
        assertEquals(3.00 to -95.50, parseBmkgCoordinates(null, "3.00 LU", "95.50 BB"))
        assertNull(parseBmkgCoordinates("999.0,120.0"))
        assertNull(parseBmkgCoordinates("invalid"))
    }

    @Test
    fun magnitudeDepthAndFeltHelpers_handleBoundaryAndMissingValues() {
        assertEquals(EarthquakeSeverity.LIGHT, classifyMagnitude(3.9))
        assertEquals(EarthquakeSeverity.MODERATE, classifyMagnitude(4.0))
        assertEquals(EarthquakeSeverity.STRONG, classifyMagnitude(5.0))
        assertEquals(EarthquakeSeverity.MAJOR, classifyMagnitude(6.0))
        assertEquals(EarthquakeSeverity.UNKNOWN, classifyMagnitude(null))

        assertEquals(10, parseBmkgDepthKm("10 km"))
        assertEquals(DepthCategory.SHALLOW, classifyDepth(60))
        assertEquals(DepthCategory.INTERMEDIATE, classifyDepth(61))
        assertEquals(DepthCategory.INTERMEDIATE, classifyDepth(300))
        assertEquals(DepthCategory.DEEP, classifyDepth(301))
        assertEquals(DepthCategory.UNKNOWN, classifyDepth(null))

        assertTrue(parseFeltAreas("-").isEmpty())
        assertTrue(parseFeltAreas("").isEmpty())
        assertEquals(
            listOf(FeltArea("IV", "Lombok Utara"), FeltArea("III", "Mataram")),
            parseFeltAreas("IV Lombok Utara, III Mataram")
        )
    }

    @Test
    fun nearestMountains_calculatesHaversineUsingCatalogAndFallback() {
        val rinjani = Mountain(
            id = "rinjani",
            name = "Rinjani",
            province = "Nusa Tenggara Barat",
            elevationMeters = 3726,
            summitLatitude = -8.4113,
            summitLongitude = 116.4573
        )
        val semeruNoCoords = Mountain(
            id = "semeru",
            name = "Gunung Semeru",
            province = "Jawa Timur",
            elevationMeters = 3676
        )
        val deletedMountain = Mountain(
            id = "deleted",
            name = "Gunung Agung",
            summitLatitude = -8.3433,
            summitLongitude = 115.5071,
            isDeleted = true
        )

        // Epicenter near Lombok (-8.45, 116.46)
        val nearest = findNearestMountains(-8.45, 116.46, listOf(semeruNoCoords, rinjani, deletedMountain), limit = 3)
        assertEquals(2, nearest.size)
        assertEquals("Gunung Rinjani", nearest[0].name)
        assertEquals("rinjani", nearest[0].mountainId)
        assertTrue(nearest[0].isCatalogMountain)
        assertTrue("Rinjani should be < 15 km away, was ${nearest[0].distanceKm}", nearest[0].distanceKm < 15.0)
        // Semeru should still resolve via fallback Indonesian coordinate table even without Firestore lat/lon
        assertEquals("Gunung Semeru", nearest[1].name)
        assertEquals("semeru", nearest[1].mountainId)

        // When catalog is empty, fall back to reference Indonesian mountains
        val fallbackNearest = findNearestMountains(-8.33, 120.39, emptyList(), limit = 3)
        assertEquals(3, fallbackNearest.size)
        assertFalse(fallbackNearest.first().isCatalogMountain)
        assertNull(fallbackNearest.first().mountainId)

        // Sanity check Haversine Jakarta -> Bandung (~120 km)
        val jktBdg = haversineDistanceKm(-6.2088, 106.8456, -6.9175, 107.6191)
        assertTrue("Expected ~116 km, got $jktBdg", jktBdg in 105.0..130.0)
    }

    @Test
    fun relativeTimeAndShareText_formatCleanIndonesianOutput() {
        val now = 1_700_000_000_000L
        assertEquals("Baru saja", formatRelativeTimeIndonesian(now - 20_000L, now))
        assertEquals("15 menit lalu", formatRelativeTimeIndonesian(now - 15 * 60_000L, now))
        assertEquals("3 jam lalu", formatRelativeTimeIndonesian(now - 3 * 3_600_000L, now))
        assertEquals("2 hari lalu", formatRelativeTimeIndonesian(now - 2 * 86_400_000L, now))
        assertNull(formatRelativeTimeIndonesian(now - 10 * 86_400_000L, now))

        val eq = EarthquakeJson.parseLatest(autoGempaFixture, fetchedAt = now)
        val share = formatEarthquakeShareText(eq)
        assertNotNull(share)
        assertTrue(share.contains("M 3.8"))
        assertTrue(share.contains("BMKG"))
        assertTrue(share.contains("III Kab. Manggarai"))
    }
}
