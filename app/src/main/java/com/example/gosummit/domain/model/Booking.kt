package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@Immutable
@IgnoreExtraProperties
data class Booking(
    val id: String = "",
    val userId: String = "",
    val mountainId: String = "",
    val scheduleId: String = "",
    val mountainName: String = "",
    val climbingDate: String = "",
    val hikerName: String = "",
    val hikerIdNumber: String = "",
    val hikerPhone: String = "",
    val hikerEmail: String = "",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val members: List<HikerMember> = emptyList(),
    val priceSnapshot: Double = 0.0,
    val ticketQuantity: Int = 1,
    val originPostCode: String = "",
    val originPostName: String = "",
    val originGate: String = "",
    val totalAmount: Double = 0.0,
    val bookingStatus: String = "pending_payment", // "pending_payment", "confirmed", "completed", "expired", "cancelled"
    val paymentDeadline: Long = System.currentTimeMillis() + (2 * 60 * 60 * 1000), // 2 Hours
    val cancellationReason: String = "",
    val cancelledAt: Long = 0L,
    val completedAt: Long = 0L,
    val checkInStatus: String = "not_checked_in", // "not_checked_in", "checked_in", "checked_out"
    val checkedInAt: Long = 0L,
    val checkedInBy: String = "",
    val checkedOutAt: Long = 0L,
    val checkedOutBy: String = "",
    val hasReviewed: Boolean = false,
    @get:PropertyName("isDeleted") @set:PropertyName("isDeleted")
    var isDeleted: Boolean = false,
    val deletedAt: Long = 0L,
    val deletedBy: String = "",
    val deletionReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun isPaymentExpired(nowMs: Long = System.currentTimeMillis()): Boolean =
        bookingStatus == "pending_payment" && paymentDeadline > 0L && nowMs >= paymentDeadline

    fun isPayable(nowMs: Long = System.currentTimeMillis()): Boolean =
        bookingStatus == "pending_payment" && paymentDeadline > nowMs

    fun resolveEffectiveStatus(nowMs: Long = System.currentTimeMillis()): String =
        if (isPaymentExpired(nowMs)) "expired" else bookingStatus

    val isCheckedIn: Boolean
        get() = checkInStatus.equals("checked_in", ignoreCase = true)

    val isCheckedOut: Boolean
        get() = checkInStatus.equals("checked_out", ignoreCase = true)

    /**
     * Rules for booking cancellation:
     * 1. Cannot be cancelled if already cancelled, expired, or completed.
     * 2. If pending payment, can be cancelled anytime before deadline expires.
     * 3. If confirmed, can be cancelled before climbing date has passed.
     */
    val canBeCancelled: Boolean
        get() {
            if (bookingStatus == "cancelled" || bookingStatus == "expired" || bookingStatus == "completed") {
                return false
            }
            if (bookingStatus == "pending_payment") {
                return isPayable()
            }
            if (bookingStatus == "confirmed") {
                return true
            }
            return false
        }
}
