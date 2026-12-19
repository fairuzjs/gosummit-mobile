package com.example.gosummit.data.repository

import com.example.gosummit.FirebaseManager
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

class BookingRepository(
    private val firestore: FirebaseFirestore? = null
) {
    private val db: FirebaseFirestore?
        get() = try {
            firestore ?: if (isFirebaseAvailable()) FirebaseManager.db else null
        } catch (_: Throwable) {
            null
        }

    private fun isFirebaseAvailable(): Boolean {
        return try {
            com.google.firebase.FirebaseApp.getInstance()
            true
        } catch (_: Throwable) {
            false
        }
    }

    companion object {
        // Shared in-memory fallback list across all repository instances
        val demoBookings = mutableListOf<Booking>()

        fun updateBookingStatus(bookingId: String, status: String) {
            synchronized(demoBookings) {
                val index = demoBookings.indexOfFirst { it.id == bookingId }
                if (index != -1) {
                    demoBookings[index] = demoBookings[index].copy(
                        bookingStatus = status,
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
        }

        fun updateBookingCancelled(bookingId: String, reason: String) {
            synchronized(demoBookings) {
                val index = demoBookings.indexOfFirst { it.id == bookingId }
                if (index != -1) {
                    demoBookings[index] = demoBookings[index].copy(
                        bookingStatus = "cancelled",
                        cancellationReason = reason,
                        cancelledAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
        }

        fun markBookingExpiredInMemory(
            bookingId: String,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean {
            synchronized(demoBookings) {
                val index = demoBookings.indexOfFirst { it.id == bookingId }
                if (index != -1 && demoBookings[index].isPaymentExpired(nowMs)) {
                    demoBookings[index] = demoBookings[index].copy(
                        bookingStatus = "expired",
                        updatedAt = nowMs
                    )
                    return true
                }
                return false
            }
        }

        internal suspend fun expireBookingInFirestore(
            firestoreDb: FirebaseFirestore,
            booking: Booking,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean {
            return try {
                val expiredNow = firestoreDb.runTransaction { transaction ->
                    val bookingRef = firestoreDb.collection("bookings").document(booking.id)
                    val bookingSnap = transaction.get(bookingRef)
                    if (!bookingSnap.exists()) return@runTransaction false

                    val currentStatus = bookingSnap.getString("bookingStatus") ?: return@runTransaction false
                    val deadline = (bookingSnap.get("paymentDeadline") as? Number)?.toLong() ?: 0L
                    if (currentStatus != "pending_payment" || deadline <= 0L || nowMs < deadline) {
                        return@runTransaction false
                    }

                    val quantity = (bookingSnap.get("ticketQuantity") as? Number)?.toInt() ?: booking.ticketQuantity
                    val schedId = bookingSnap.getString("scheduleId") ?: booking.scheduleId

                    if (schedId.isNotBlank() && quantity > 0) {
                        val scheduleRef = firestoreDb.collection("schedules").document(schedId)
                        val scheduleSnap = transaction.get(scheduleRef)
                        if (scheduleSnap.exists()) {
                            val reserved = (scheduleSnap.get("reservedCount") as? Number)?.toInt() ?: 0
                            val confirmed = (scheduleSnap.get("confirmedCount") as? Number)?.toInt() ?: 0
                            val capacity = (scheduleSnap.get("capacity") as? Number)?.toInt() ?: 0

                            val newReserved = (reserved - quantity).coerceAtLeast(0)
                            val remainingQuota = (capacity - newReserved - confirmed).coerceAtLeast(0)
                            val schedStatus = scheduleSnap.getString("status") ?: "open"

                            val scheduleUpdates = mutableMapOf<String, Any>(
                                "reservedCount" to newReserved,
                                "updatedAt" to nowMs
                            )
                            if (schedStatus == "full" && remainingQuota > 0) {
                                scheduleUpdates["status"] = "open"
                            }
                            transaction.update(scheduleRef, scheduleUpdates)
                        }
                    }

                    transaction.update(
                        bookingRef,
                        mapOf(
                            "bookingStatus" to "expired",
                            "updatedAt" to nowMs
                        )
                    )
                    true
                }.await()

                if (expiredNow) {
                    markBookingExpiredInMemory(booking.id, nowMs)
                }
                expiredNow
            } catch (_: Exception) {
                false
            }
        }

        fun updateOriginPostInMemory(
            bookingId: String,
            code: String,
            name: String,
            gate: String
        ) {
            synchronized(demoBookings) {
                val index = demoBookings.indexOfFirst { it.id == bookingId }
                if (index != -1) {
                    demoBookings[index] = demoBookings[index].copy(
                        originPostCode = code,
                        originPostName = name,
                        originGate = gate,
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    fun createBookingTransaction(booking: Booking): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        AuthRepository().getAccountRestrictionError()?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }
        val firestoreDb = db
        if (firestoreDb != null) {
            try {
                val bookingId = firestoreDb.runTransaction { transaction ->
                    val scheduleRef = firestoreDb.collection("schedules").document(booking.scheduleId)
                    val scheduleSnapshot = transaction.get(scheduleRef)

                    if (!scheduleSnapshot.exists() || scheduleSnapshot.getBoolean("isDeleted") == true) {
                        throw FirebaseFirestoreException(
                            "Jadwal pendakian tidak ditemukan di database.",
                            FirebaseFirestoreException.Code.NOT_FOUND
                        )
                    }

                    val capacity = (scheduleSnapshot.get("capacity") as? Number)?.toInt() ?: 0
                    val reserved = (scheduleSnapshot.get("reservedCount") as? Number)?.toInt() ?: 0
                    val confirmed = (scheduleSnapshot.get("confirmedCount") as? Number)?.toInt() ?: 0
                    val serverPrice = (scheduleSnapshot.get("price") as? Number)?.toDouble() ?: booking.priceSnapshot

                    val availableQuota = (capacity - reserved - confirmed).coerceAtLeast(0)

                    if (availableQuota < booking.ticketQuantity) {
                        throw FirebaseFirestoreException(
                            "Kuota jadwal pendakian tidak mencukupi untuk pemesanan ini.",
                            FirebaseFirestoreException.Code.ABORTED
                        )
                    }

                    val newBookingRef = firestoreDb.collection("bookings").document()
                    val calculatedTotal = serverPrice * booking.ticketQuantity
                    val activeUid = FirebaseManager.auth.currentUser?.uid ?: booking.userId.ifBlank { "guest_user" }

                    val finalBooking = booking.copy(
                        id = newBookingRef.id,
                        userId = activeUid,
                        priceSnapshot = serverPrice,
                        totalAmount = calculatedTotal,
                        bookingStatus = "pending_payment",
                        paymentDeadline = System.currentTimeMillis() + (2 * 60 * 60 * 1000)
                    )

                    // Atomic quota hold and booking document creation
                    transaction.update(scheduleRef, "reservedCount", reserved + booking.ticketQuantity)
                    transaction.set(newBookingRef, finalBooking)

                    newBookingRef.id
                }.await()

                emit(Resource.Success(bookingId))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emit(Resource.Error(e.localizedMessage ?: "Gagal membuat pemesanan booking.", e))
                return@flow
            }
        }

        // Demo / Fallback Mode for local storage & testing
        val localBookingId = if (booking.id.isNotEmpty()) booking.id else "booking_${System.currentTimeMillis()}"
        val finalLocalBooking = booking.copy(
            id = localBookingId,
            totalAmount = booking.priceSnapshot * booking.ticketQuantity,
            bookingStatus = "pending_payment",
            paymentDeadline = System.currentTimeMillis() + (2 * 60 * 60 * 1000)
        )
        demoBookings.removeAll { it.id == localBookingId }
        demoBookings.add(0, finalLocalBooking)
        emit(Resource.Success(localBookingId))
    }

    fun cancelBooking(booking: Booking, reason: String = "Dibatalkan oleh pengguna"): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        AuthRepository().getAccountRestrictionError()?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }

        if (booking.isDeleted || !booking.canBeCancelled) {
            emit(Resource.Error("Pemesanan ini tidak dapat dibatalkan sesuai aturan yang berlaku."))
            return@flow
        }

        val firestoreDb = db
        if (firestoreDb != null) {
            try {
                firestoreDb.runTransaction { transaction ->
                    val bookingRef = firestoreDb.collection("bookings").document(booking.id)
                    val bookingSnap = transaction.get(bookingRef)

                    if (!bookingSnap.exists()) {
                        throw FirebaseFirestoreException(
                            "Pemesanan tidak ditemukan di database.",
                            FirebaseFirestoreException.Code.NOT_FOUND
                        )
                    }

                    val currentStatus = bookingSnap.getString("bookingStatus") ?: booking.bookingStatus
                    if (currentStatus == "cancelled") {
                        throw FirebaseFirestoreException(
                            "Pemesanan ini sudah dibatalkan sebelumnya.",
                            FirebaseFirestoreException.Code.ABORTED
                        )
                    }
                    if (currentStatus == "expired") {
                        throw FirebaseFirestoreException(
                            "Pemesanan ini sudah kedaluwarsa dan tidak dapat dibatalkan.",
                            FirebaseFirestoreException.Code.ABORTED
                        )
                    }

                    val now = System.currentTimeMillis()
                    if (currentStatus == "pending_payment") {
                        val deadline = (bookingSnap.get("paymentDeadline") as? Number)?.toLong() ?: booking.paymentDeadline
                        if (deadline in 1L..now) {
                            throw FirebaseFirestoreException(
                                "Batas waktu pembayaran telah berakhir.",
                                FirebaseFirestoreException.Code.ABORTED
                            )
                        }
                    }

                    val quantity = (bookingSnap.get("ticketQuantity") as? Number)?.toInt() ?: booking.ticketQuantity
                    val schedId = bookingSnap.getString("scheduleId") ?: booking.scheduleId

                    // Atomic Quota Rollback
                    if (!schedId.isNullOrEmpty()) {
                        val scheduleRef = firestoreDb.collection("schedules").document(schedId)
                        val scheduleSnap = transaction.get(scheduleRef)

                        if (scheduleSnap.exists()) {
                            val reserved = (scheduleSnap.get("reservedCount") as? Number)?.toInt() ?: 0
                            val confirmed = (scheduleSnap.get("confirmedCount") as? Number)?.toInt() ?: 0
                            val capacity = (scheduleSnap.get("capacity") as? Number)?.toInt() ?: 0

                            val updates = mutableMapOf<String, Any>(
                                "updatedAt" to now
                            )

                            var newReserved = reserved
                            var newConfirmed = confirmed

                            if (currentStatus == "pending_payment") {
                                newReserved = (reserved - quantity).coerceAtLeast(0)
                                updates["reservedCount"] = newReserved
                            } else if (currentStatus == "confirmed") {
                                newConfirmed = (confirmed - quantity).coerceAtLeast(0)
                                updates["confirmedCount"] = newConfirmed
                            }

                            val remainingQuota = (capacity - newReserved - newConfirmed).coerceAtLeast(0)
                            val schedStatus = scheduleSnap.getString("status") ?: "open"
                            if (schedStatus == "full" && remainingQuota > 0) {
                                updates["status"] = "open"
                            }

                            transaction.update(scheduleRef, updates)
                        }
                    }

                    // Update Booking
                    transaction.update(
                        bookingRef,
                        mapOf(
                            "bookingStatus" to "cancelled",
                            "cancellationReason" to reason,
                            "cancelledAt" to now,
                            "updatedAt" to now
                        )
                    )
                }.await()

                // Cancel ticket if exists
                try {
                    val ticketsSnap = firestoreDb.collection("tickets")
                        .whereEqualTo("bookingId", booking.id)
                        .get()
                        .await()
                    for (doc in ticketsSnap.documents) {
                        doc.reference.update(
                            mapOf(
                                "ticketStatus" to "cancelled",
                                "updatedAt" to System.currentTimeMillis()
                            )
                        ).await()
                    }
                } catch (_: Exception) {}

                PaymentRepository.cancelTicketInMemory(booking.id)
                updateBookingCancelled(booking.id, reason)
                emit(Resource.Success(Unit))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emit(Resource.Error(e.localizedMessage ?: "Gagal membatalkan pemesanan.", e))
                return@flow
            }
        }

        // Demo fallback
        updateBookingCancelled(booking.id, reason)
        PaymentRepository.cancelTicketInMemory(booking.id)
        emit(Resource.Success(Unit))
    }

    fun getUserBookings(userId: String): Flow<Resource<List<Booking>>> = callbackFlow {
        trySend(Resource.Loading)
        val firestoreDb = db
        if (firestoreDb == null) {
            val userDemoList = demoBookings.filter { !it.isDeleted && (it.userId == userId || userId.isEmpty()) }
            trySend(Resource.Success(userDemoList))
            close()
            return@callbackFlow
        }

        val listener = firestoreDb.collection("bookings")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat riwayat pemesanan: ${error.localizedMessage}"))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { parseBookingDoc(it) }
                    ?.filter { !it.isDeleted } ?: emptyList()
                trySend(Resource.Success(list.sortedByDescending { it.createdAt }))
            }

        awaitClose { listener.remove() }
    }

    fun getBookingById(bookingId: String): Flow<Resource<Booking>> = callbackFlow {
        trySend(Resource.Loading)

        val firestoreDb = db
        if (firestoreDb == null) {
            val localMatch = demoBookings.find { it.id == bookingId }
            if (localMatch != null && !localMatch.isDeleted) {
                trySend(Resource.Success(localMatch))
            } else {
                trySend(Resource.Error("Data pemesanan dengan ID '$bookingId' tidak ditemukan di database."))
            }
            close()
            return@callbackFlow
        }

        val listener = firestoreDb.collection("bookings").document(bookingId)
            .addSnapshotListener { doc, error ->
                if (error != null) {
                    val fallback = demoBookings.find { it.id == bookingId }
                    if (fallback != null) {
                        trySend(Resource.Success(fallback))
                    } else {
                        val errorMsg = when (error.code) {
                            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                                "Akses dibatasi. Anda tidak memiliki izin untuk membaca data pemesanan ini."
                            FirebaseFirestoreException.Code.UNAVAILABLE ->
                                "Koneksi terputus. Gagal terhubung ke server Firestore."
                            else -> error.localizedMessage ?: "Terjadi kesalahan saat memuat pemesanan."
                        }
                        trySend(Resource.Error(errorMsg, error))
                    }
                    return@addSnapshotListener
                }

                if (doc == null || !doc.exists()) {
                    val fallback = demoBookings.find { it.id == bookingId }
                    if (fallback != null) {
                        trySend(Resource.Success(fallback))
                    } else {
                        trySend(Resource.Error("Data pemesanan dengan ID '$bookingId' tidak ditemukan di database."))
                    }
                    return@addSnapshotListener
                }

                val booking = parseBookingDoc(doc)
                if (booking != null && !booking.isDeleted) {
                    trySend(Resource.Success(booking))
                } else if (booking?.isDeleted == true) {
                    trySend(Resource.Error("Data pemesanan ini telah dihapus oleh administrator."))
                } else {
                    trySend(Resource.Error("Format data pemesanan di database tidak valid."))
                }
            }

        awaitClose { listener.remove() }
    }

    private fun parseBookingDoc(doc: DocumentSnapshot): Booking? {
        val data = doc.data
        val isDeletedFlag = (data?.get("isDeleted") as? Boolean)
            ?: (data?.get("deleted") as? Boolean)
            ?: false
        try {
            val obj = doc.toObject(Booking::class.java)
            if (obj != null) {
                return obj.copy(
                    id = doc.id,
                    isDeleted = obj.isDeleted || isDeletedFlag
                )
            }
        } catch (_: Exception) {}

        try {
            if (data == null) return null
            val mountainName = data["mountainName"]?.toString() ?: ""
            val climbingDate = data["climbingDate"]?.toString() ?: ""
            val hikerName = data["hikerName"]?.toString() ?: ""
            val rawMembers = (data["members"] as? List<*>)?.mapNotNull { item ->
                if (item is Map<*, *>) {
                    HikerMember(
                        id = item["id"]?.toString() ?: "",
                        name = item["name"]?.toString() ?: "",
                        idNumber = item["idNumber"]?.toString() ?: "",
                        phone = item["phone"]?.toString() ?: "",
                        email = item["email"]?.toString() ?: "",
                        isLeader = (item["isLeader"] as? Boolean) ?: (item["leader"] as? Boolean) ?: false
                    )
                } else null
            } ?: emptyList()

            return Booking(
                id = doc.id,
                userId = data["userId"]?.toString() ?: "",
                mountainId = data["mountainId"]?.toString() ?: "",
                scheduleId = data["scheduleId"]?.toString() ?: "",
                mountainName = mountainName,
                climbingDate = climbingDate,
                hikerName = hikerName,
                hikerIdNumber = data["hikerIdNumber"]?.toString() ?: "",
                hikerPhone = data["hikerPhone"]?.toString() ?: "",
                hikerEmail = data["hikerEmail"]?.toString() ?: "",
                members = rawMembers,
                emergencyContactName = data["emergencyContactName"]?.toString() ?: "",
                emergencyContactPhone = data["emergencyContactPhone"]?.toString() ?: "",
                priceSnapshot = (data["priceSnapshot"] as? Number)?.toDouble() ?: 0.0,
                ticketQuantity = (data["ticketQuantity"] as? Number)?.toInt() ?: 1,
                originPostCode = data["originPostCode"]?.toString() ?: "",
                originPostName = data["originPostName"]?.toString() ?: "",
                originGate = data["originGate"]?.toString() ?: "",
                totalAmount = (data["totalAmount"] as? Number)?.toDouble() ?: 0.0,
                bookingStatus = data["bookingStatus"]?.toString() ?: "pending_payment",
                paymentDeadline = (data["paymentDeadline"] as? Number)?.toLong() ?: (System.currentTimeMillis() + 7200000),
                cancellationReason = data["cancellationReason"]?.toString() ?: "",
                cancelledAt = (data["cancelledAt"] as? Number)?.toLong() ?: 0L,
                completedAt = (data["completedAt"] as? Number)?.toLong() ?: 0L,
                checkInStatus = data["checkInStatus"]?.toString() ?: "not_checked_in",
                checkedInAt = (data["checkedInAt"] as? Number)?.toLong() ?: 0L,
                checkedInBy = data["checkedInBy"]?.toString() ?: "",
                checkedOutAt = (data["checkedOutAt"] as? Number)?.toLong() ?: 0L,
                checkedOutBy = data["checkedOutBy"]?.toString() ?: "",
                hasReviewed = data["hasReviewed"] as? Boolean ?: false,
                isDeleted = isDeletedFlag,
                deletedAt = (data["deletedAt"] as? Number)?.toLong() ?: 0L,
                deletedBy = data["deletedBy"]?.toString() ?: "",
                deletionReason = data["deletionReason"]?.toString() ?: "",
                createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
            )
        } catch (_: Exception) {
            return null
        }
    }

    suspend fun expireBookingIfOverdue(
        booking: Booking,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (booking.id.isBlank() || !booking.isPaymentExpired(nowMs)) return false
        val firestoreDb = db
        return if (firestoreDb != null) {
            expireBookingInFirestore(firestoreDb, booking, nowMs)
        } else {
            markBookingExpiredInMemory(booking.id, nowMs)
        }
    }

    suspend fun updateStatus(bookingId: String, status: String) {
        updateBookingStatus(bookingId, status)
        try {
            db?.collection("bookings")?.document(bookingId)
                ?.update("bookingStatus", status, "updatedAt", System.currentTimeMillis())
                ?.await()
        } catch (_: Exception) {}
    }

    fun getDemoBookingsSnapshotIfOffline(userId: String): List<Booking>? {
        if (db != null) return null
        return synchronized(demoBookings) {
            demoBookings.filter { !it.isDeleted && (it.userId == userId || userId.isEmpty()) }
                .sortedByDescending { it.createdAt }
        }
    }

    suspend fun updateOriginPost(
        bookingId: String,
        code: String,
        name: String,
        gate: String
    ) {
        if (bookingId.isBlank()) return
        updateOriginPostInMemory(bookingId, code, name, gate)
        try {
            db?.collection("bookings")?.document(bookingId)
                ?.update(
                    mapOf(
                        "originPostCode" to code,
                        "originPostName" to name,
                        "originGate" to gate,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                ?.await()
        } catch (_: Exception) {}
    }
}
