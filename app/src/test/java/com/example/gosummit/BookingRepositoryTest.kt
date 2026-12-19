package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Payment
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.feature.booking.viewmodel.BookingSummaryViewModel
import com.example.gosummit.feature.tickets.viewmodel.TicketsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookingRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.clear()
        }
        synchronized(PaymentRepository.demoTickets) {
            PaymentRepository.demoTickets.clear()
        }
    }

    @After
    fun tearDown() {
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.clear()
        }
        synchronized(PaymentRepository.demoTickets) {
            PaymentRepository.demoTickets.clear()
        }
        Dispatchers.resetMain()
    }

    @Test
    fun bookingRepository_createAndGetByIdOnNewInstance_returnsBooking() = runTest {
        val repoInstance1 = BookingRepository()
        val repoInstance2 = BookingRepository()

        val newBooking = Booking(
            id = "",
            userId = "user_test_123",
            mountainId = "semeru",
            scheduleId = "semeru_sched_1",
            mountainName = "Gunung Semeru",
            climbingDate = "15 Mei 2026 - 17 Mei 2026",
            hikerName = "Danendra Fairuz",
            hikerIdNumber = "3301123456789012",
            hikerPhone = "081234567890",
            hikerEmail = "danendra@gosummit.id",
            emergencyContactName = "Riki",
            emergencyContactPhone = "081299998888",
            priceSnapshot = 250000.0,
            ticketQuantity = 1,
            totalAmount = 250000.0
        )

        var createdBookingId = ""
        repoInstance1.createBookingTransaction(newBooking).first { res ->
            if (res is Resource.Success) {
                createdBookingId = res.data
                true
            } else false
        }

        assertTrue(createdBookingId.isNotEmpty())

        val res = repoInstance2.getBookingById(createdBookingId).first { it !is Resource.Loading }

        assertTrue(res is Resource.Success)
        val retrievedBooking = (res as Resource.Success).data
        assertEquals(createdBookingId, retrievedBooking.id)
        assertEquals("Danendra Fairuz", retrievedBooking.hikerName)
        assertEquals("3301123456789012", retrievedBooking.hikerIdNumber)
    }

    @Test
    fun bookingRepository_getNonExistentBookingId_returnsExplicitErrorMsg() = runTest {
        val repository = BookingRepository()

        val res = repository.getBookingById("non_existent_booking_id_999").first { it !is Resource.Loading }

        assertTrue(res is Resource.Error)
        val errorMsg = (res as Resource.Error).message
        assertTrue(errorMsg.contains("tidak ditemukan") || errorMsg.contains("dibatalkan") || errorMsg.contains("Akses dibatasi"))
    }

    @Test
    fun bookingRepository_cancelBooking_pendingPayment_updatesStatusToCancelled() = runTest {
        val repo = BookingRepository()
        val booking = Booking(
            id = "booking_cancel_test_${System.currentTimeMillis()}",
            userId = "user_cancel_1",
            mountainId = "rinjani",
            scheduleId = "rinjani_sched_1",
            mountainName = "Gunung Rinjani",
            climbingDate = "20 Juni 2026",
            hikerName = "Budi Santoso",
            hikerIdNumber = "3301987654320001",
            ticketQuantity = 2,
            totalAmount = 500000.0,
            bookingStatus = "pending_payment"
        )

        // 1. Create booking
        repo.createBookingTransaction(booking).first { it is Resource.Success }

        val createdRes = repo.getBookingById(booking.id).first { it !is Resource.Loading }
        assertTrue(createdRes is Resource.Success)
        val initialBooking = (createdRes as Resource.Success).data
        assertTrue("Booking pending should be eligible for cancellation", initialBooking.canBeCancelled)

        // 2. Perform cancellation
        val cancelRes = repo.cancelBooking(initialBooking, "Batal karena urusan keluarga").first { it !is Resource.Loading }
        assertTrue("Cancel booking result should be Resource.Success", cancelRes is Resource.Success)

        // 3. Verify updated booking in repository
        val updatedRes = repo.getBookingById(booking.id).first { it !is Resource.Loading }
        assertTrue(updatedRes is Resource.Success)
        val cancelledBooking = (updatedRes as Resource.Success).data
        assertEquals("cancelled", cancelledBooking.bookingStatus)
        assertEquals("Batal karena urusan keluarga", cancelledBooking.cancellationReason)
        assertTrue(cancelledBooking.cancelledAt > 0L)
        assertFalse("Cancelled booking cannot be cancelled again", cancelledBooking.canBeCancelled)

        // 4. Double cancellation should be rejected by rule validation
        val secondCancelRes = repo.cancelBooking(cancelledBooking, "Mencoba batal lagi").first { it !is Resource.Loading }
        assertTrue("Second cancellation must return Resource.Error", secondCancelRes is Resource.Error)
        val errorMsg = (secondCancelRes as Resource.Error).message
        assertTrue(errorMsg.contains("tidak dapat dibatalkan") || errorMsg.contains("sudah dibatalkan"))
    }

    @Test
    fun bookingRepository_cancelBooking_confirmedWithTicket_invalidatesBoth() = runTest {
        val repo = BookingRepository()
        val booking = Booking(
            id = "booking_confirmed_cancel_${System.currentTimeMillis()}",
            userId = "user_cancel_2",
            mountainId = "prau",
            scheduleId = "prau_sched_1",
            mountainName = "Gunung Prau",
            ticketQuantity = 1,
            totalAmount = 150000.0,
            bookingStatus = "confirmed"
        )

        // Setup confirmed booking in repository
        repo.createBookingTransaction(booking).first { it is Resource.Success }
        BookingRepository.updateBookingStatus(booking.id, "confirmed")

        // Setup ticket in PaymentRepository
        val ticket = Ticket(
            id = "ticket_${booking.id}",
            bookingId = booking.id,
            userId = booking.userId,
            ticketCode = "GOSUMMIT-2026-TEST",
            qrTokenHash = "qr_hash_test_123",
            ticketStatus = "valid"
        )
        synchronized(PaymentRepository.demoTickets) {
            PaymentRepository.demoTickets.add(0, ticket)
        }

        val confirmedBookingRes = repo.getBookingById(booking.id).first { it !is Resource.Loading }
        val confirmedBooking = (confirmedBookingRes as Resource.Success).data
        assertTrue(confirmedBooking.canBeCancelled)

        // Cancel the booking
        val cancelRes = repo.cancelBooking(confirmedBooking, "Jadwal bentrok").first { it !is Resource.Loading }
        assertTrue(cancelRes is Resource.Success)

        // Verify booking status is cancelled
        val cancelledBookingRes = repo.getBookingById(booking.id).first { it !is Resource.Loading }
        val cancelledBooking = (cancelledBookingRes as Resource.Success).data
        assertEquals("cancelled", cancelledBooking.bookingStatus)

        // Verify ticket status is cancelled
        val ticketMatch = PaymentRepository.demoTickets.find { it.bookingId == booking.id }
        assertEquals("cancelled", ticketMatch?.ticketStatus)
    }

    @Test
    fun booking_effectiveStatusAndPayableRules_reflectDeadlineAccurately() {
        val now = 1_700_000_000_000L
        val activePending = Booking(bookingStatus = "pending_payment", paymentDeadline = now + 60_000L)
        val exactDeadlinePending = Booking(bookingStatus = "pending_payment", paymentDeadline = now)
        val overduePending = Booking(bookingStatus = "pending_payment", paymentDeadline = now - 1_000L)
        val zeroDeadlinePending = Booking(bookingStatus = "pending_payment", paymentDeadline = 0L)
        val confirmedPastDeadline = Booking(bookingStatus = "confirmed", paymentDeadline = now - 5_000L)

        assertFalse(activePending.isPaymentExpired(now))
        assertTrue(activePending.isPayable(now))
        assertEquals("pending_payment", activePending.resolveEffectiveStatus(now))

        assertTrue(exactDeadlinePending.isPaymentExpired(now))
        assertFalse(exactDeadlinePending.isPayable(now))
        assertEquals("expired", exactDeadlinePending.resolveEffectiveStatus(now))

        assertTrue(overduePending.isPaymentExpired(now))
        assertFalse(overduePending.isPayable(now))
        assertEquals("expired", overduePending.resolveEffectiveStatus(now))

        val realPastDeadline = Booking(
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() - 10_000L
        )
        assertFalse(realPastDeadline.canBeCancelled)

        assertFalse(zeroDeadlinePending.isPaymentExpired(now))
        assertFalse(zeroDeadlinePending.isPayable(now))
        assertEquals("pending_payment", zeroDeadlinePending.resolveEffectiveStatus(now))

        assertFalse(confirmedPastDeadline.isPaymentExpired(now))
        assertFalse(confirmedPastDeadline.isPayable(now))
        assertEquals("confirmed", confirmedPastDeadline.resolveEffectiveStatus(now))
    }

    @Test
    fun bookingRepository_expireBookingIfOverdue_isIdempotentInMemory() = runTest {
        val repo = BookingRepository()
        val now = System.currentTimeMillis()
        val overdueBooking = Booking(
            id = "booking_overdue_1",
            userId = "user_exp_1",
            mountainName = "Gunung Agung",
            bookingStatus = "pending_payment",
            paymentDeadline = now - 60_000L
        )
        val activeBooking = Booking(
            id = "booking_active_1",
            userId = "user_exp_1",
            mountainName = "Gunung Rinjani",
            bookingStatus = "pending_payment",
            paymentDeadline = now + 3_600_000L
        )
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.add(overdueBooking)
            BookingRepository.demoBookings.add(activeBooking)
        }

        assertTrue(repo.expireBookingIfOverdue(overdueBooking, now))
        assertFalse("Second call must be a no-op", repo.expireBookingIfOverdue(overdueBooking, now))
        assertFalse("Active pending booking must not expire", repo.expireBookingIfOverdue(activeBooking, now))

        val storedOverdue = BookingRepository.demoBookings.first { it.id == "booking_overdue_1" }
        val storedActive = BookingRepository.demoBookings.first { it.id == "booking_active_1" }
        assertEquals("expired", storedOverdue.bookingStatus)
        assertEquals("pending_payment", storedActive.bookingStatus)
    }

    @Test
    fun paymentRepository_rejectsOverdueBookingAndMarksExpired() = runTest {
        val paymentRepo = PaymentRepository()
        val pastBooking = Booking(
            id = "booking_pay_overdue",
            userId = "user_exp_2",
            mountainName = "Gunung Agung",
            totalAmount = 40_000.0,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() - 5_000L
        )
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.add(pastBooking)
        }

        val payment = Payment(
            bookingId = pastBooking.id,
            userId = pastBooking.userId,
            amount = pastBooking.totalAmount,
            paymentStatus = "paid"
        )
        val result = paymentRepo.confirmPaymentAndIssueTicket(pastBooking, payment)
            .first { it !is Resource.Loading }

        assertTrue(result is Resource.Error)
        assertTrue((result as Resource.Error).message.contains("berakhir", ignoreCase = true))
        val stored = BookingRepository.demoBookings.first { it.id == pastBooking.id }
        assertEquals("expired", stored.bookingStatus)
    }

    @Test
    fun ticketsAndSummaryViewModels_syncOverduePendingBookingToExpired() = runTest {
        val now = System.currentTimeMillis()
        val overdueForTickets = Booking(
            id = "B3B1TA0V",
            userId = "",
            mountainName = "Gunung Agung",
            bookingStatus = "pending_payment",
            paymentDeadline = now - 10_800_000L
        )
        val overdueForSummary = Booking(
            id = "SUMM_EXP_1",
            userId = "",
            mountainName = "Gunung Rinjani",
            bookingStatus = "pending_payment",
            paymentDeadline = now - 60_000L
        )
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.add(overdueForTickets)
        }

        val ticketsVm = TicketsViewModel(bookingRepository = BookingRepository())
        val ticketsRes = ticketsVm.uiState.value.bookingsResult as? Resource.Success
        assertEquals("expired", ticketsRes?.data?.firstOrNull()?.bookingStatus)

        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.add(overdueForSummary)
        }
        val summaryVm = BookingSummaryViewModel(bookingRepository = BookingRepository())
        summaryVm.loadBooking(overdueForSummary.id)
        val summaryRes = summaryVm.uiState.value.bookingResult as? Resource.Success
        assertEquals("expired", summaryRes?.data?.bookingStatus)
    }
}
