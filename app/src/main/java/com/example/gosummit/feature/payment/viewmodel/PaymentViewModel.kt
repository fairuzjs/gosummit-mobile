package com.example.gosummit.feature.payment.viewmodel

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gosummit.core.common.Resource
import com.example.gosummit.data.payment.MockPaymentProvider
import com.example.gosummit.data.repository.BookingRepository
import com.example.gosummit.data.repository.PaymentRepository
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.domain.payment.PaymentProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Immutable
data class PaymentUiState(
    val booking: Booking? = null,
    val bookingResult: Resource<Booking> = Resource.Loading,
    val paymentResult: Resource<Ticket> = Resource.Idle,
    val failedPaymentBooking: Booking? = null,
    val failedPaymentReason: String? = null
)

class PaymentViewModel(
    private val bookingRepository: BookingRepository? = null,
    private val paymentRepository: PaymentRepository? = null,
    private val paymentProvider: PaymentProvider? = null
) : ViewModel() {

    private val bookingRepo by lazy { bookingRepository ?: BookingRepository() }
    private val paymentRepo by lazy { paymentRepository ?: PaymentRepository() }
    private val provider by lazy { paymentProvider ?: MockPaymentProvider() }

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    private var bookingJob: Job? = null
    private val expirationSyncAttemptedIds = mutableSetOf<String>()

    fun loadBooking(bookingId: String) {
        bookingJob?.cancel()
        synchronized(expirationSyncAttemptedIds) { expirationSyncAttemptedIds.remove(bookingId) }
        _uiState.value = _uiState.value.copy(
            failedPaymentBooking = null,
            failedPaymentReason = null
        )
        bookingJob = viewModelScope.launch {
            bookingRepo.getBookingById(bookingId).collect { res ->
                if (res is Resource.Success) {
                    _uiState.value = _uiState.value.copy(
                        booking = res.data,
                        bookingResult = res
                    )
                    syncExpiredIfNeeded(res.data)
                } else {
                    _uiState.value = _uiState.value.copy(bookingResult = res)
                }
            }
        }
    }

    fun syncExpiredIfNeeded(
        booking: Booking,
        nowMs: Long = System.currentTimeMillis()
    ) {
        if (booking.id.isBlank() || !booking.isPaymentExpired(nowMs)) return
        val shouldAttempt = synchronized(expirationSyncAttemptedIds) {
            expirationSyncAttemptedIds.add(booking.id)
        }
        if (!shouldAttempt) return

        viewModelScope.launch {
            if (bookingRepo.expireBookingIfOverdue(booking, nowMs)) {
                val current = _uiState.value.booking
                if (current != null && current.id == booking.id && current.isPaymentExpired(nowMs)) {
                    val expired = current.copy(bookingStatus = "expired", updatedAt = nowMs)
                    _uiState.value = _uiState.value.copy(
                        booking = expired,
                        bookingResult = Resource.Success(expired)
                    )
                }
            }
        }
    }

    fun executeSimulatedPayment(isSimulatedSuccess: Boolean) {
        if (_uiState.value.paymentResult is Resource.Loading ||
            _uiState.value.failedPaymentBooking != null
        ) {
            return
        }
        val booking = _uiState.value.booking ?: return
        val nowMs = System.currentTimeMillis()
        if (booking.isPaymentExpired(nowMs)) {
            syncExpiredIfNeeded(booking, nowMs)
            _uiState.value = _uiState.value.copy(
                paymentResult = Resource.Error("Batas waktu pembayaran telah berakhir.")
            )
            return
        }
        if (booking.bookingStatus != "pending_payment") {
            _uiState.value = _uiState.value.copy(
                paymentResult = Resource.Error("Pemesanan ini sudah tidak menunggu pembayaran.")
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            paymentResult = Resource.Loading,
            failedPaymentBooking = null,
            failedPaymentReason = null
        )

        viewModelScope.launch {
            val paymentRes = provider.processPayment(booking, isSimulatedSuccess)
            if (paymentRes is Resource.Success) {
                val payment = paymentRes.data
                paymentRepo.confirmPaymentAndIssueTicket(booking, payment).collect { ticketRes ->
                    _uiState.value = _uiState.value.copy(paymentResult = ticketRes)
                }
            } else if (paymentRes is Resource.Error) {
                val failureReason = paymentRes.message.ifBlank {
                    "Pembayaran gagal atau dibatalkan oleh pengguna (Simulasi)."
                }
                val failNow = System.currentTimeMillis()
                if (booking.isPaymentExpired(failNow)) {
                    syncExpiredIfNeeded(booking, failNow)
                    _uiState.value = _uiState.value.copy(
                        paymentResult = Resource.Error("Batas waktu pembayaran telah berakhir.")
                    )
                    return@launch
                }

                val targetBooking = _uiState.value.booking ?: booking
                var cancelled = false
                var cancelError: String? = null
                bookingRepo.cancelBooking(targetBooking, reason = failureReason).collect { cancelRes ->
                    when (cancelRes) {
                        is Resource.Success -> cancelled = true
                        is Resource.Error -> cancelError = cancelRes.message
                        else -> Unit
                    }
                }

                if (cancelled) {
                    val cancelledAt = System.currentTimeMillis()
                    val cancelledBooking = targetBooking.copy(
                        bookingStatus = "cancelled",
                        cancellationReason = failureReason,
                        cancelledAt = cancelledAt,
                        updatedAt = cancelledAt
                    )
                    _uiState.value = _uiState.value.copy(
                        booking = cancelledBooking,
                        bookingResult = Resource.Success(cancelledBooking),
                        paymentResult = Resource.Idle,
                        failedPaymentBooking = cancelledBooking,
                        failedPaymentReason = failureReason
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        paymentResult = Resource.Error(cancelError ?: failureReason)
                    )
                }
            }
        }
    }

    fun clearFailedPaymentEvent() {
        _uiState.value = _uiState.value.copy(
            failedPaymentBooking = null,
            failedPaymentReason = null
        )
    }

    fun resetPaymentResult() {
        _uiState.value = _uiState.value.copy(paymentResult = Resource.Idle)
    }
}
