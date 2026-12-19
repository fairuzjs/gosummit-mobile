package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties

@Immutable
@IgnoreExtraProperties
data class Payment(
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val provider: String = "mock_payment", // "mock_payment", "midtrans", "xendit"
    val providerOrderId: String = "",
    val amount: Double = 0.0,
    val paymentMethod: String = "Transfer Bank (Demo)",
    val paymentStatus: String = "paid", // "paid", "pending", "failed"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
