package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@Immutable
@IgnoreExtraProperties
data class Ticket(
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val mountainId: String = "",
    val scheduleId: String = "",
    val mountainName: String = "",
    val climbingDate: String = "",
    val hikerName: String = "",
    val hikerIdNumber: String = "",
    val ticketQuantity: Int = 1,
    val members: List<HikerMember> = emptyList(),
    val originPostCode: String = "",
    val originPostName: String = "",
    val originGate: String = "",
    val ticketCode: String = "", // e.g. "GOSUMMIT-2026-X8A92F"
    val qrTokenHash: String = "", // Secure random token string for QR Code
    val ticketStatus: String = "valid", // "valid", "used", "completed", "cancelled"
    val checkedInAt: Long = 0L,
    val checkedInBy: String = "",
    val checkedInByName: String = "",
    val verifiedPaxCount: Int = 0,
    val checkedOutAt: Long = 0L,
    val checkedOutBy: String = "",
    val checkedOutByName: String = "",
    @get:PropertyName("isDeleted") @set:PropertyName("isDeleted")
    var isDeleted: Boolean = false,
    val deletedAt: Long = 0L,
    val deletedBy: String = "",
    val deletionReason: String = "",
    val issuedAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isValidForCheckIn: Boolean
        get() = !isDeleted && (ticketStatus.equals("valid", ignoreCase = true) || ticketStatus.isBlank())

    val isCheckedIn: Boolean
        get() = !isDeleted && ticketStatus.equals("used", ignoreCase = true)

    val isCompleted: Boolean
        get() = !isDeleted && ticketStatus.equals("completed", ignoreCase = true)

    val isCancelled: Boolean
        get() = isDeleted || ticketStatus.equals("cancelled", ignoreCase = true)
}
