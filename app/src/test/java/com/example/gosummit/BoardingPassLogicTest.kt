package com.example.gosummit

import com.example.gosummit.core.common.QRCodeGenerator
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.OriginPostCatalog
import com.example.gosummit.domain.model.OriginPostPreset
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.feature.booking.viewmodel.BookingViewModel
import com.example.gosummit.feature.tickets.viewmodel.TicketDetailViewModel
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BoardingPassLogicTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        PaymentRepository.demoTickets.clear()
    }

    @After
    fun tearDown() {
        PaymentRepository.demoTickets.clear()
        Dispatchers.resetMain()
    }

    @Test
    fun qrCodeGenerator_roundTripDecode_matchesExactQrToken() {
        val tokens = listOf(
            "GSTOKEN_9b1deb4d3b7d4bad9bdd2b0d7b3dcb6d",
            "GOSUMMIT-2026-CFE5D4",
            "ticket_demo_rinjani_001"
        )

        val reader = QRCodeReader()
        val decodeHints = mapOf(DecodeHintType.TRY_HARDER to true)

        for (payload in tokens) {
            val matrix = QRCodeGenerator.encodeQrBitMatrix(payload, sizePx = 512)
            assertNotNull("Expected non-null BitMatrix for $payload", matrix)
            val width = matrix!!.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix.get(x, y)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
                }
            }

            val luminanceSource = RGBLuminanceSource(width, height, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(luminanceSource))
            val result = reader.decode(binaryBitmap, decodeHints)
            assertEquals("QR round-trip decode mismatch", payload, result.text)
            reader.reset()
        }
    }

    @Test
    fun qrCodeGenerator_withEmptyContent_returnsNull() {
        assertNull(QRCodeGenerator.encodeQrBitMatrix(""))
        assertNull(QRCodeGenerator.encodeQrBitMatrix("   "))
    }

    @Test
    fun originPostCatalog_resolveDestinationRoute_formatsKnownAndCustomMountains() {
        val rinjani = OriginPostCatalog.resolveDestinationRoute("Gunung Rinjani", 0)
        assertEquals("RNJ", rinjani.code)
        assertEquals("G. Rinjani", rinjani.shortName)
        assertEquals("3.726M", rinjani.elevationBadge)

        val agung = OriginPostCatalog.resolveDestinationRoute("Gunung Agung", 3142)
        assertEquals("AGN", agung.code)
        assertEquals("G. Agung", agung.shortName)
        assertEquals("3.142M", agung.elevationBadge)

        val tambora = OriginPostCatalog.resolveDestinationRoute("Gunung Tambora", 2851)
        assertEquals("TMB", tambora.code)
        assertEquals("G. Tambora", tambora.shortName)
        assertEquals("2.851M", tambora.elevationBadge)
    }

    @Test
    fun originPostCatalog_suggestThreeLetterCode_andResolveOriginPost() {
        assertEquals("SBL", OriginPostCatalog.suggestThreeLetterCode("Via Sembalun"))
        assertEquals("SNR", OriginPostCatalog.suggestThreeLetterCode("Via Senaru"))
        assertEquals("TRN", OriginPostCatalog.suggestThreeLetterCode("Via Torean"))
        assertEquals("BSK", OriginPostCatalog.suggestThreeLetterCode("Via Besakih"))
        assertEquals("PTK", OriginPostCatalog.suggestThreeLetterCode("Jalur Patak Banteng"))

        val defaultRinjani = OriginPostCatalog.resolveOriginPost(
            mountainName = "Gunung Rinjani",
            storedCode = "",
            storedName = "",
            storedGate = ""
        )
        assertEquals("SBL", defaultRinjani.code)
        assertEquals("Via Sembalun", defaultRinjani.name)
        assertEquals("POSKO 01", defaultRinjani.gate)

        val customOrigin = OriginPostCatalog.resolveOriginPost(
            mountainName = "Gunung Rinjani",
            storedCode = "torn",
            storedName = "Posko Torean Custom",
            storedGate = "gate 3"
        )
        assertEquals("TOR", customOrigin.code)
        assertEquals("Posko Torean Custom", customOrigin.name)
        assertEquals("GATE 3", customOrigin.gate)
    }

    @Test
    fun originPostCatalog_formatNikTelemetryDateAndPax() {
        assertEquals("1234 5678 9123 4567", OriginPostCatalog.formatNikGrouped("1234567891234567"))
        assertEquals("9874 5632 1234 5678", OriginPostCatalog.formatNikGrouped("9874-5632-1234-5678"))
        assertEquals("04 NOV 26", OriginPostCatalog.formatTelemetryDate("2026-11-04"))
        assertEquals("14 NOV 26", OriginPostCatalog.formatTelemetryDate("14 Nov 2026"))
        assertEquals("03 ORG", OriginPostCatalog.formatPaxLabel(3))
        assertEquals("01 ORG", OriginPostCatalog.formatPaxLabel(0))
    }

    @Test
    fun originPostCatalog_buildManifestPassengers_formatsGroupAndLegacyFallback() {
        val groupTicket = Ticket(
            id = "tkt_001",
            hikerName = "Fairuzeazy",
            hikerIdNumber = "1234567891234567",
            ticketQuantity = 3,
            members = listOf(
                HikerMember(id = "m1", name = "Fairuzeazy", idNumber = "1234567891234567", isLeader = true),
                HikerMember(id = "m2", name = "Ambagus Dapa", idNumber = "9874563212345678", isLeader = false),
                HikerMember(id = "m3", name = "Maulana Rusdi", idNumber = "1234567898765432", isLeader = false)
            )
        )

        val manifest = OriginPostCatalog.buildManifestPassengers(groupTicket)
        assertEquals(3, manifest.size)
        assertEquals("01.", manifest[0].indexNumber)
        assertEquals("Fairuzeazy", manifest[0].name)
        assertEquals("1234 5678 9123 4567", manifest[0].formattedNik)
        assertTrue(manifest[0].isLeader)
        assertEquals("PAX 1A", manifest[0].seatTag)

        assertEquals("02.", manifest[1].indexNumber)
        assertEquals("Ambagus Dapa", manifest[1].name)
        assertFalse(manifest[1].isLeader)
        assertEquals("PAX 2A", manifest[1].seatTag)

        assertEquals("03.", manifest[2].indexNumber)
        assertEquals("Maulana Rusdi", manifest[2].name)
        assertFalse(manifest[2].isLeader)
        assertEquals("PAX 3A", manifest[2].seatTag)

        val legacySolo = Ticket(
            id = "tkt_legacy",
            hikerName = "Danendra",
            hikerIdNumber = "3273010101010001",
            members = emptyList()
        )
        val soloManifest = OriginPostCatalog.buildManifestPassengers(legacySolo)
        assertEquals(1, soloManifest.size)
        assertEquals("Danendra", soloManifest[0].name)
        assertEquals("3273 0101 0101 0001", soloManifest[0].formattedNik)
        assertTrue(soloManifest[0].isLeader)
    }

    @Test
    fun bookingViewModel_originPostSelectionAndCustomInput_updatesStateCleanly() {
        val vm = BookingViewModel()

        val preset = OriginPostPreset("SNR", "Via Senaru", "POSKO 02")
        vm.selectOriginPostPreset(preset)
        assertEquals("SNR", vm.uiState.value.originPostCode)
        assertEquals("Via Senaru", vm.uiState.value.originPostName)
        assertEquals("POSKO 02", vm.uiState.value.originGate)
        assertFalse(vm.uiState.value.isCustomOriginPost)

        vm.enableCustomOriginPost()
        vm.onCustomOriginPostNameChanged("Via Torean")
        assertTrue(vm.uiState.value.isCustomOriginPost)
        assertEquals("Via Torean", vm.uiState.value.originPostName)
        assertEquals("TRN", vm.uiState.value.originPostCode)

        vm.onCustomOriginPostCodeChanged("t89r2")
        assertEquals("TR", vm.uiState.value.originPostCode)

        vm.onCustomOriginGateChanged("posko 04")
        assertEquals("POSKO 04", vm.uiState.value.originGate)
    }

    @Test
    fun ticketDetailViewModel_updateOriginPost_persistsToMemoryAndUiState() {
        val seededTicket = Ticket(
            id = "ticket_demo_01",
            bookingId = "booking_demo_01",
            mountainName = "Gunung Rinjani",
            climbingDate = "2026-11-04",
            hikerName = "Fairuzeazy",
            hikerIdNumber = "1234567891234567",
            ticketQuantity = 3,
            ticketCode = "GOSUMMIT-2026-CFE5D4",
            qrTokenHash = "GSTOKEN_CFE5D41234567890",
            ticketStatus = "valid"
        )
        PaymentRepository.demoTickets.add(seededTicket)

        val vm = TicketDetailViewModel()
        vm.loadTicket("ticket_demo_01")

        val loaded = vm.uiState.value.ticketResult
        assertTrue(loaded is Resource.Success)

        var completedCode = ""
        vm.updateOriginPost("TRN", "Via Torean", "POSKO 03") { resolved ->
            completedCode = resolved.code
        }

        assertEquals("TRN", completedCode)
        val afterUpdate = (vm.uiState.value.ticketResult as Resource.Success).data
        assertEquals("TRN", afterUpdate.originPostCode)
        assertEquals("Via Torean", afterUpdate.originPostName)
        assertEquals("POSKO 03", afterUpdate.originGate)

        val storedInRepo = PaymentRepository.demoTickets.first { it.id == "ticket_demo_01" }
        assertEquals("TRN", storedInRepo.originPostCode)
        assertEquals("Via Torean", storedInRepo.originPostName)
        assertEquals("POSKO 03", storedInRepo.originGate)
    }
}

