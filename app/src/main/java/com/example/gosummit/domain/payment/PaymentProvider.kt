package com.example.gosummit.domain.payment

import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.Payment

interface PaymentProvider {
    val providerName: String
    suspend fun processPayment(booking: Booking, isSimulatedSuccess: Boolean): Resource<Payment>
}
