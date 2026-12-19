package com.example.gosummit

import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.payment.MockPaymentProvider
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Payment
import com.example.gosummit.domain.payment.PaymentProvider
import com.example.gosummit.feature.payment.viewmodel.PaymentViewModel
import com.example.gosummit.feature.tickets.viewmodel.TicketDetailViewModel
import com.example.gosummit.feature.tickets.viewmodel.TicketsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentRepositoryTest {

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
    fun mockPaymentProvider_simulatedSuccess_returnsPaidPayment() = runTest {
        val provider = MockPaymentProvider()
        val booking = Booking(
            id = "booking_123",
            mountainName = "Gunung Merbabu",
            totalAmount = 250000.0
        )

        val result = provider.processPayment(booking, isSimulatedSuccess = true)

        assertTrue(result is Resource.Success)
        val payment = (result as Resource.Success).data
        assertEquals("paid", payment.paymentStatus)
        assertEquals(250000.0, payment.amount, 0.01)
        assertEquals("mock_payment", payment.provider)
    }

    @Test
    fun mockPaymentProvider_simulatedFailure_returnsErrorState() = runTest {
        val provider = MockPaymentProvider()
        val booking = Booking(
            id = "booking_123",
            mountainName = "Gunung Merbabu",
            totalAmount = 250000.0
        )

        val result = provider.processPayment(booking, isSimulatedSuccess = false)

        assertTrue(result is Resource.Error)
        val errorMsg = (result as Resource.Error).message
        assertTrue(errorMsg.contains("gagal") || errorMsg.contains("dibatalkan"))
    }

    @Test
    fun confirmPaymentAndIssueTicket_updatesBookingStatusToConfirmed_andGeneratesQR() = runTest {
        val bookingRepo = BookingRepository()
        val paymentRepo = PaymentRepository()
        val provider = MockPaymentProvider()

        val booking = Booking(
            id = "booking_test_${System.currentTimeMillis()}",
            userId = "user_test_1",
            mountainName = "Gunung Merbabu",
            totalAmount = 250000.0,
            bookingStatus = "pending_payment"
        )

        // 1. Create booking in repository
        bookingRepo.createBookingTransaction(booking).toList()

        // Verify initial state is pending_payment
        val initialBookingRes = bookingRepo.getBookingById(booking.id).first { it !is Resource.Loading }
        assertTrue(initialBookingRes is Resource.Success)
        assertEquals("pending_payment", (initialBookingRes as Resource.Success).data.bookingStatus)

        // 2. Process payment simulation
        val paymentRes = provider.processPayment(booking, isSimulatedSuccess = true)
        assertTrue(paymentRes is Resource.Success)
        val payment = (paymentRes as Resource.Success).data

        // 3. Confirm payment and issue ticket
        val ticketFlow = paymentRepo.confirmPaymentAndIssueTicket(booking, payment)
        val ticketRes = ticketFlow.first { it !is Resource.Loading }
        assertTrue(ticketRes is Resource.Success)
        val ticket = (ticketRes as Resource.Success).data

        // Verify ticket properties (QR hash and valid status)
        assertEquals("valid", ticket.ticketStatus)
        assertTrue(ticket.ticketCode.startsWith("GOSUMMIT-"))
        assertTrue(ticket.qrTokenHash.isNotEmpty())
        assertEquals(booking.id, ticket.bookingId)

        // 4. Verify that booking status on BookingRepository is now "confirmed"!
        val updatedBookingRes = bookingRepo.getBookingById(booking.id).first { it !is Resource.Loading }
        assertTrue(updatedBookingRes is Resource.Success)
        assertEquals("confirmed", (updatedBookingRes as Resource.Success).data.bookingStatus)

        // 5. Verify that getUserBookings also returns "confirmed" for this booking
        val userBookingsRes = bookingRepo.getUserBookings(booking.userId).first { it !is Resource.Loading }
        assertTrue(userBookingsRes is Resource.Success)
        val userBookings = (userBookingsRes as Resource.Success).data
        val foundBooking = userBookings.find { it.id == booking.id }
        assertNotNull(foundBooking)
        assertEquals("confirmed", foundBooking?.bookingStatus)

        // 6. Verify ticket can be retrieved by booking ID
        val ticketByBookingRes = paymentRepo.getTicketByBookingId(booking.id).first { it !is Resource.Loading }
        assertTrue(ticketByBookingRes is Resource.Success)
        assertEquals(ticket.id, (ticketByBookingRes as Resource.Success).data.id)

        // 7. Verify ticket can be retrieved by ticket ID (or booking ID fallback)
        val ticketByIdRes = paymentRepo.getTicketById(ticket.id).first { it !is Resource.Loading }
        assertTrue(ticketByIdRes is Resource.Success)
        assertEquals(ticket.ticketCode, (ticketByIdRes as Resource.Success).data.ticketCode)
    }

    @Test
    fun paymentViewModel_simulatedFailure_immediatelyCancelsBookingAndTriggersFailedOverlay() = runTest {
        val bookingRepo = BookingRepository()
        val booking = Booking(
            id = "booking_sim_fail_1",
            userId = "",
            mountainId = "rinjani",
            scheduleId = "rinjani_sched_1",
            mountainName = "Gunung Rinjani",
            climbingDate = "2026-11-12",
            hikerName = "Fairuzeazy",
            ticketQuantity = 2,
            totalAmount = 100000.0,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() + 3_600_000L
        )
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.add(booking)
        }

        // Pre-mount TicketsViewModel beforehand (just like HorizontalPager tab persistence)
        val ticketsViewModel = TicketsViewModel(bookingRepository = bookingRepo)
        assertEquals(
            "pending_payment",
            (ticketsViewModel.uiState.value.bookingsResult as Resource.Success).data.single().bookingStatus
        )

        val failureMessage = "Pembayaran gagal atau dibatalkan oleh pengguna (Simulasi)."
        val fakeProvider = object : PaymentProvider {
            override val providerName: String = "fake"
            override suspend fun processPayment(booking: Booking, isSimulatedSuccess: Boolean): Resource<Payment> =
                Resource.Error(failureMessage)
        }
        val paymentViewModel = PaymentViewModel(
            bookingRepository = bookingRepo,
            paymentRepository = PaymentRepository(),
            paymentProvider = fakeProvider
        )
        paymentViewModel.loadBooking(booking.id)
        paymentViewModel.executeSimulatedPayment(isSimulatedSuccess = false)

        val state = paymentViewModel.uiState.value
        assertEquals("cancelled", state.booking?.bookingStatus)
        assertEquals(failureMessage, state.booking?.cancellationReason)
        assertTrue((state.booking?.cancelledAt ?: 0L) > 0L)
        assertTrue(state.bookingResult is Resource.Success)
        assertEquals("cancelled", (state.bookingResult as Resource.Success).data.bookingStatus)
        assertTrue(state.paymentResult is Resource.Idle)
        assertNotNull(state.failedPaymentBooking)
        assertEquals("cancelled", state.failedPaymentBooking?.bookingStatus)
        assertEquals(failureMessage, state.failedPaymentReason)

        val storedBooking = BookingRepository.demoBookings.single { it.id == booking.id }
        assertEquals("cancelled", storedBooking.bookingStatus)
        assertEquals(failureMessage, storedBooking.cancellationReason)
        assertTrue(storedBooking.cancelledAt > 0L)

        // Switching back to Tickets tab in offline mode must surface the cancelled booking immediately
        ticketsViewModel.refreshIfInMemoryMode()
        val refreshedList = (ticketsViewModel.uiState.value.bookingsResult as Resource.Success).data
        assertEquals("cancelled", refreshedList.single().bookingStatus)
        assertEquals(failureMessage, refreshedList.single().cancellationReason)

        paymentViewModel.clearFailedPaymentEvent()
        val afterClear = paymentViewModel.uiState.value
        assertNull(afterClear.failedPaymentBooking)
        assertNull(afterClear.failedPaymentReason)
        assertEquals("cancelled", afterClear.booking?.bookingStatus)
    }

    @Test
    fun paymentViewModel_simulatedSuccess_doesNotTriggerFailedOverlay() = runTest {
        val bookingRepo = BookingRepository()
        val booking = Booking(
            id = "booking_sim_ok_1",
            userId = "user_ok",
            mountainName = "Gunung Merbabu",
            totalAmount = 250000.0,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() + 3_600_000L
        )
        synchronized(BookingRepository.demoBookings) {
            BookingRepository.demoBookings.add(booking)
        }

        val fakeProvider = object : PaymentProvider {
            override val providerName: String = "fake"
            override suspend fun processPayment(booking: Booking, isSimulatedSuccess: Boolean): Resource<Payment> =
                Resource.Success(
                    Payment(
                        id = "pay_ok_1",
                        bookingId = booking.id,
                        userId = booking.userId,
                        provider = providerName,
                        amount = booking.totalAmount,
                        paymentStatus = "paid"
                    )
                )
        }
        val paymentViewModel = PaymentViewModel(
            bookingRepository = bookingRepo,
            paymentRepository = PaymentRepository(),
            paymentProvider = fakeProvider
        )
        paymentViewModel.loadBooking(booking.id)
        paymentViewModel.executeSimulatedPayment(isSimulatedSuccess = true)

        val state = paymentViewModel.uiState.value
        assertTrue(state.paymentResult is Resource.Success)
        assertNull(state.failedPaymentBooking)
        assertNull(state.failedPaymentReason)
        assertEquals("confirmed", BookingRepository.demoBookings.single { it.id == booking.id }.bookingStatus)
    }

    @Test
    fun ticketDetailViewModel_loadsTicketByBookingIdOrTicketId_andHandlesMissingTicketCleanly() = runTest {
        val paymentRepo = PaymentRepository()
        val ticket = com.example.gosummit.domain.model.Ticket(
            id = "tkt_bkg_lookup_1",
            bookingId = "bkg_lookup_1",
            userId = "user_lookup_1",
            mountainId = "sumbing",
            mountainName = "Gunung Sumbing",
            climbingDate = "20 Desember 2027",
            hikerName = "Andi Pendaki",
            ticketCode = "GOSUMMIT-2026-LK0001",
            qrTokenHash = "QR-LOOKUP-001",
            ticketStatus = "valid"
        )
        synchronized(PaymentRepository.demoTickets) {
            PaymentRepository.demoTickets.add(ticket)
        }

        val vm = TicketDetailViewModel(paymentRepository = paymentRepo)

        // Load by bookingId (exact flow from TicketsScreen -> TicketDetailScreen)
        vm.loadTicket("bkg_lookup_1")
        assertTrue(vm.uiState.value.ticketResult is Resource.Success)
        assertEquals(ticket.id, (vm.uiState.value.ticketResult as Resource.Success).data.id)

        // Load by ticketId
        vm.loadTicket("tkt_bkg_lookup_1")
        assertTrue(vm.uiState.value.ticketResult is Resource.Success)
        assertEquals(ticket.ticketCode, (vm.uiState.value.ticketResult as Resource.Success).data.ticketCode)

        // Transitioning to a missing ticket emits Resource.Error cleanly without crashing
        vm.loadTicket("non_existent_ticket")
        assertTrue(vm.uiState.value.ticketResult is Resource.Error)
    }
}
