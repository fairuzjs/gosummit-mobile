package com.example.gosummit.data.payment

import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Payment
import com.example.gosummit.domain.payment.PaymentProvider
import kotlinx.coroutines.delay
import java.util.UUID

class MockPaymentProvider : PaymentProvider {
    override val providerName: String = "mock_payment"

    override suspend fun processPayment(booking: Booking, isSimulatedSuccess: Boolean): Resource<Payment> {
        delay(1200) // Simulate network delay
        if (isSimulatedSuccess) {
            val payment = Payment(
                id = "pay_${UUID.randomUUID().toString().take(12)}",
                bookingId = booking.id,
                userId = booking.userId,
                provider = providerName,
                providerOrderId = "MOCK-ORDER-${System.currentTimeMillis()}",
                amount = booking.totalAmount,
                paymentMethod = "Transfer Bank (Demo)",
                paymentStatus = "paid",
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            return Resource.Success(payment)
        } else {
            return Resource.Error("Pembayaran gagal atau dibatalkan oleh pengguna (Simulasi).")
        }
    }
}
