package com.example.gosummit

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.MountainRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.feature.booking.ui.BookingFormScreen
import com.example.gosummit.feature.booking.ui.BookingSummaryScreen
import com.example.gosummit.feature.booking.viewmodel.BookingViewModel
import com.example.gosummit.feature.payment.ui.PaymentScreen
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Before
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookingFlowScreenTest {
    @get:Rule val compose = createComposeRule()
    private val booking = Booking(id = "ui_HBFIJNAQ", mountainName = "Gunung Rinjani", climbingDate = "2026-11-12",
        hikerName = "Fairuzeazy", hikerIdNumber = "1234567891234567", hikerPhone = "081234567890",
        hikerEmail = "fairuz@example.com", emergencyContactName = "Budi", emergencyContactPhone = "081298765432",
        totalAmount = 50000.0, paymentDeadline = System.currentTimeMillis() + 7152000L,
        originPostName = "Sembalun", originPostCode = "SMB", originGate = "POSKO 01")

    @Before fun offlineFixtures() {
        // Isolate these UI tests from live accounts and Firestore.
        FirebaseApp.getApps(ApplicationProvider.getApplicationContext()).forEach { it.delete() }
        BookingRepository.demoBookings.clear()
        BookingRepository.demoBookings.add(booking)
    }

    @After fun restoreFirebase() {
        FirebaseApp.initializeApp(ApplicationProvider.getApplicationContext())
        BookingRepository.demoBookings.clear()
    }

    @Test fun formLimitsPartyAndKeepsEmergencyFieldsAboveFooter() {
        val repo = object : MountainRepository() {
            override fun getMountainById(mountainId: String) = flowOf(Resource.Success(Mountain(id = "rinjani", name = "Gunung Rinjani", location = "Lombok, NTB", elevationMeters = 3726)))
            override fun getSchedulesForMountain(mountainId: String) = flowOf(Resource.Success(listOf(Schedule(id = "schedule", mountainId = "rinjani", startDate = "2026-11-12", price = 50000.0, capacity = 20))))
        }
        val model = BookingViewModel(mountainRepository = repo)
        compose.setContent { com.example.gosummit.ui.theme.GoSummitTheme {  BookingFormScreen("rinjani", "schedule", {}, {}, viewModel = model)  } }
        compose.onNodeWithText("Gunung Rinjani").assertIsDisplayed()
        compose.onNodeWithContentDescription("Kurangi jumlah pendaki").assertIsNotEnabled()
        repeat(4) { compose.onNodeWithContentDescription("Tambah jumlah pendaki").performClick() }
        compose.onNodeWithContentDescription("Tambah jumlah pendaki").assertIsNotEnabled()
        compose.runOnIdle { assertEquals(5, model.uiState.value.ticketQuantity) }
        repeat(4) { compose.onNodeWithContentDescription("Kurangi jumlah pendaki").performClick() }
        compose.runOnIdle {
            model.onHikerNameChanged(booking.hikerName)
            model.onHikerIdNumberChanged(booking.hikerIdNumber)
            model.onHikerPhoneChanged(booking.hikerPhone)
            model.onHikerEmailChanged(booking.hikerEmail)
        }
        screenshot("form-top")
        compose.onNodeWithContentDescription("No. HP Darurat").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Nama Kerabat").assertIsDisplayed()
        val emergency = compose.onNodeWithContentDescription("No. HP Darurat").fetchSemanticsNode().boundsInRoot
        val footer = compose.onNodeWithText("Lanjutkan →").fetchSemanticsNode().boundsInRoot
        assertTrue(emergency.bottom < footer.top)
        compose.onNodeWithText("Saya menyatakan", substring = true).performScrollTo()
        screenshot("form-emergency")
    }

    @Test fun summaryShowsManifestAndStepperOpensPayment() {
        var paymentId = ""
        compose.setContent { com.example.gosummit.ui.theme.GoSummitTheme {  BookingSummaryScreen(booking.id, {}, { paymentId = it }, {})  } }
        compose.onNodeWithText("#HBFIJNAQ").assertIsDisplayed()
        compose.onNodeWithText("1234 5678 9123 4567").assertIsDisplayed()
        screenshot("summary")
        compose.onNodeWithText("Rp 50.000,00").performScrollTo().assertIsDisplayed()
        screenshot("summary-cost")
        compose.onNodeWithText("1. Data Pendaki").performClick()
        compose.onNodeWithText("Selesai").performClick()
        compose.onNodeWithText("3. Pembayaran").performClick()
        compose.runOnIdle { assertEquals(booking.id, paymentId) }
        compose.onNodeWithText("Batalkan").assertIsDisplayed()
    }

    @Test fun paymentAccordionsAndCopyVaWork() {
        compose.setContent { com.example.gosummit.ui.theme.GoSummitTheme {  PaymentScreen(booking.id, {}, {})  } }
        compose.onNodeWithText("#HBFIJNAQ").assertIsDisplayed()
        screenshot("payment-top")
        compose.onNodeWithText("Rincian Transaksi & Jadwal").performClick()
        compose.onNodeWithText("Tiket Masuk SIMAKSI").assertExists()
        compose.onNodeWithText("Rincian Transaksi & Jadwal").performClick()
        compose.onNodeWithText("Salin").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 3000) {
            compose.onAllNodesWithText("Nomor Virtual Account disalin").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Nomor Virtual Account disalin").assertExists()
    }

    @Test fun paymentSimulationFailureCancelsOrderWithAnimation() {
        var navigatedToHistory = false
        compose.setContent { com.example.gosummit.ui.theme.GoSummitTheme { 
            PaymentScreen(
                bookingId = booking.id,
                onNavigateBack = {},
                onPaymentSuccessNavigateToTicket = {},
                onPaymentFailedNavigateToHistory = { navigatedToHistory = true }
            )
         } }
        compose.onNodeWithText("#HBFIJNAQ").assertIsDisplayed()
        compose.onNodeWithText("Simulasi Gagal").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("Berhasil (Lunas)").assertIsDisplayed()
        val demo = compose.onNodeWithText("Simulasi Gagal").fetchSemanticsNode().boundsInRoot
        val footer = compose.onNodeWithText("Konfirmasi & Selesaikan Pembayaran →").fetchSemanticsNode().boundsInRoot
        assertTrue(demo.bottom < footer.top)
        screenshot("payment")
        compose.onNodeWithText("Konfirmasi & Selesaikan Pembayaran →").performClick()
        compose.waitUntil(timeoutMillis = 6000) {
            compose.onAllNodes(hasText("Lihat Riwayat Tiket") and isEnabled())
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("SIMULASI GATEWAY • PEMBAYARAN GAGAL").assertIsDisplayed()
        compose.onNodeWithText("DIBATALKAN").assertIsDisplayed()
        compose.onNodeWithText("Pembayaran Gagal • Pesanan Dibatalkan").assertIsDisplayed()
        compose.runOnIdle {
            val stored = BookingRepository.demoBookings.single()
            assertEquals("cancelled", stored.bookingStatus)
            assertTrue(stored.cancellationReason.contains("gagal", ignoreCase = true))
        }
        screenshot("payment-failed-overlay")
        compose.onNodeWithText("Lihat Riwayat Tiket").performClick()
        compose.waitUntil(timeoutMillis = 3000) {
            compose.onAllNodesWithText("Dibatalkan").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Dibatalkan").assertIsDisplayed()
        compose.onNodeWithText("Konfirmasi & Selesaikan Pembayaran →").assertIsNotEnabled()
        compose.runOnIdle { assertTrue(navigatedToHistory) }
    }

    @Test fun expiredPaymentCannotBeConfirmed() {
        BookingRepository.demoBookings[0] = booking.copy(paymentDeadline = System.currentTimeMillis() - 1000)
        compose.setContent { com.example.gosummit.ui.theme.GoSummitTheme {  PaymentScreen(booking.id, {}, {})  } }
        compose.onNodeWithText("Konfirmasi & Selesaikan Pembayaran →").assertIsNotEnabled()
        compose.onNodeWithText("Waktu habis").assertIsDisplayed()
    }

    @Test fun summaryShowsGroupManifestWithoutLeaderDuplication() {
        BookingRepository.demoBookings[0] = booking.copy(
            id = "ui_3VESXBD3",
            mountainName = "Gunung Arjuno",
            ticketQuantity = 3,
            totalAmount = 150000.0,
            originPostName = "Via Tretes",
            originPostCode = "TRT",
            originGate = "POSKO 01",
            hikerEmail = "fairuzeazy@gmail.com",
            emergencyContactName = "riska",
            emergencyContactPhone = "0184619494",
            members = listOf(
                HikerMember(id = "m1", name = "Fairuzeazy", idNumber = "1234567891234567", isLeader = false),
                HikerMember(id = "m2", name = "Ambagus Dapa", idNumber = "9874563212345678", isLeader = false),
                HikerMember(id = "m3", name = "Maulana Rusdi", idNumber = "1234567898765432", isLeader = false)
            )
        )
        compose.setContent { com.example.gosummit.ui.theme.GoSummitTheme {  BookingSummaryScreen("ui_3VESXBD3", {}, {}, {})  } }
        compose.onNodeWithText("#3VESXBD3").assertIsDisplayed()
        compose.onNodeWithText("3 PENDAKI").assertIsDisplayed()
        compose.onNodeWithText("KETUA").assertIsDisplayed()
        compose.onAllNodesWithText("1234 5678 9123 4567").assertCountEquals(1)
        compose.onNodeWithText("ANGGOTA 2").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("ANGGOTA 3").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("ANGGOTA 1", substring = true, ignoreCase = true).assertDoesNotExist()
        screenshot("summary-group")
    }

    private fun screenshot(name: String) {
        compose.waitForIdle()
        val output = InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("screencap -p /sdcard/Download/booking-$name.png")
        android.os.ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
    }
}
