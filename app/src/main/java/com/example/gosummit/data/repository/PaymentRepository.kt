package com.example.gosummit.data.repository

import com.example.gosummit.FirebaseManager
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.Payment
import com.example.gosummit.domain.model.Ticket
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class PaymentRepository(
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
        val demoTickets = mutableListOf<Ticket>()

        fun cancelTicketInMemory(bookingId: String) {
            synchronized(demoTickets) {
                val index = demoTickets.indexOfFirst { it.bookingId == bookingId || it.id == bookingId }
                if (index != -1) {
                    demoTickets[index] = demoTickets[index].copy(
                        ticketStatus = "cancelled",
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
        }

        fun updateOriginPostInMemory(
            ticketId: String,
            bookingId: String,
            code: String,
            name: String,
            gate: String
        ) {
            synchronized(demoTickets) {
                val index = demoTickets.indexOfFirst {
                    (ticketId.isNotBlank() && it.id == ticketId) ||
                        (bookingId.isNotBlank() && it.bookingId == bookingId)
                }
                if (index != -1) {
                    demoTickets[index] = demoTickets[index].copy(
                        originPostCode = code,
                        originPostName = name,
                        originGate = gate,
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    fun confirmPaymentAndIssueTicket(booking: Booking, payment: Payment): Flow<Resource<Ticket>> = flow {
        emit(Resource.Loading)
        AuthRepository().getAccountRestrictionError()?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }

        if (booking.isDeleted) {
            emit(Resource.Error("Data pemesanan ini telah dihapus oleh administrator."))
            return@flow
        }

        val initialNow = System.currentTimeMillis()
        if (booking.isPaymentExpired(initialNow)) {
            BookingRepository.markBookingExpiredInMemory(booking.id, initialNow)
            emit(Resource.Error("Batas waktu pembayaran telah berakhir."))
            return@flow
        }
        if (booking.bookingStatus != "pending_payment") {
            emit(Resource.Error("Pemesanan ini sudah tidak menunggu pembayaran."))
            return@flow
        }

        val firestoreDb = db
        if (firestoreDb != null) {
            try {
                val ticket = firestoreDb.runTransaction { transaction ->
                    val bookingRef = firestoreDb.collection("bookings").document(booking.id)
                    val bookingSnap = transaction.get(bookingRef)

                    val scheduleRef = firestoreDb.collection("schedules").document(booking.scheduleId)
                    val scheduleSnapshot = transaction.get(scheduleRef)

                    val txNow = System.currentTimeMillis()
                    if (bookingSnap.exists()) {
                        val currentStatus = bookingSnap.getString("bookingStatus") ?: booking.bookingStatus
                        val deadline = (bookingSnap.get("paymentDeadline") as? Number)?.toLong() ?: booking.paymentDeadline
                        if (currentStatus == "expired" || (currentStatus == "pending_payment" && deadline in 1L..txNow)) {
                            throw FirebaseFirestoreException(
                                "Batas waktu pembayaran telah berakhir.",
                                FirebaseFirestoreException.Code.ABORTED
                            )
                        }
                        if (currentStatus != "pending_payment") {
                            throw FirebaseFirestoreException(
                                "Status pemesanan sudah berubah dan tidak dapat dibayar.",
                                FirebaseFirestoreException.Code.ABORTED
                            )
                        }
                    }

                    val reserved = (scheduleSnapshot.get("reservedCount") as? Number)?.toInt() ?: booking.ticketQuantity
                    val confirmed = (scheduleSnapshot.get("confirmedCount") as? Number)?.toInt() ?: 0

                    val newReserved = (reserved - booking.ticketQuantity).coerceAtLeast(0)
                    val newConfirmed = confirmed + booking.ticketQuantity
                    transaction.update(scheduleRef, "reservedCount", newReserved, "confirmedCount", newConfirmed)

                    transaction.update(bookingRef, "bookingStatus", "confirmed", "updatedAt", txNow)

                    val activeUid = FirebaseManager.auth.currentUser?.uid ?: booking.userId
                    val payId = payment.id.ifBlank { "pay_${UUID.randomUUID().toString().take(12)}" }
                    val paymentRef = firestoreDb.collection("payments").document(payId)
                    val finalPayment = payment.copy(
                        id = payId,
                        userId = activeUid,
                        bookingId = booking.id
                    )
                    transaction.set(paymentRef, finalPayment)

                    val ticketRef = firestoreDb.collection("tickets").document()
                    val uniqueCode = "GOSUMMIT-2026-${UUID.randomUUID().toString().take(6).uppercase()}"
                    val qrHash = "GSTOKEN_${UUID.randomUUID().toString().replace("-", "")}"

                    val newTicket = Ticket(
                        id = ticketRef.id,
                        bookingId = booking.id,
                        userId = activeUid,
                        mountainId = booking.mountainId,
                        scheduleId = booking.scheduleId,
                        mountainName = booking.mountainName,
                        climbingDate = booking.climbingDate,
                        hikerName = booking.hikerName,
                        hikerIdNumber = booking.hikerIdNumber,
                        ticketQuantity = booking.ticketQuantity,
                        members = booking.members,
                        originPostCode = booking.originPostCode,
                        originPostName = booking.originPostName,
                        originGate = booking.originGate,
                        ticketCode = uniqueCode,
                        qrTokenHash = qrHash,
                        ticketStatus = "valid",
                        issuedAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis()
                    )

                    transaction.set(ticketRef, newTicket)
                    newTicket
                }.await()

                synchronized(demoTickets) {
                    demoTickets.removeAll { it.bookingId == booking.id || it.id == ticket.id }
                    demoTickets.add(0, ticket)
                }
                BookingRepository.updateBookingStatus(booking.id, "confirmed")

                emit(Resource.Success(ticket))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emit(Resource.Error(e.localizedMessage ?: "Gagal memproses pembayaran dan menerbitkan tiket.", e))
                return@flow
            }
        }

        // Demo Fallback Mode
        val localTicketId = "ticket_${System.currentTimeMillis()}"
        val uniqueCode = "GOSUMMIT-2026-${UUID.randomUUID().toString().take(6).uppercase()}"
        val qrHash = "GSTOKEN_${UUID.randomUUID().toString().replace("-", "")}"

        val localTicket = Ticket(
            id = localTicketId,
            bookingId = booking.id,
            userId = booking.userId,
            mountainId = booking.mountainId,
            scheduleId = booking.scheduleId,
            mountainName = booking.mountainName,
            climbingDate = booking.climbingDate,
            hikerName = booking.hikerName,
            hikerIdNumber = booking.hikerIdNumber,
            ticketQuantity = booking.ticketQuantity,
            members = booking.members,
            originPostCode = booking.originPostCode,
            originPostName = booking.originPostName,
            originGate = booking.originGate,
            ticketCode = uniqueCode,
            qrTokenHash = qrHash,
            ticketStatus = "valid",
            issuedAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        synchronized(demoTickets) {
            demoTickets.removeAll { it.bookingId == booking.id || it.id == localTicketId }
            demoTickets.add(0, localTicket)
        }
        BookingRepository.updateBookingStatus(booking.id, "confirmed")
        emit(Resource.Success(localTicket))
    }

    private fun findDemoTicket(targetId: String): Ticket? = synchronized(demoTickets) {
        demoTickets.firstOrNull {
            !it.isDeleted && (
                it.id == targetId ||
                    it.bookingId == targetId ||
                    it.id == "tkt_$targetId"
                )
        }
    }

    private fun currentSignedInUid(): String? = try {
        if (isFirebaseAvailable()) FirebaseManager.auth.currentUser?.uid?.takeIf { it.isNotBlank() } else null
    } catch (_: Throwable) {
        null
    }

    fun getTicketByBookingId(bookingId: String): Flow<Resource<Ticket>> = observeTicketByIdOrBookingId(bookingId)

    fun getTicketById(ticketId: String): Flow<Resource<Ticket>> = observeTicketByIdOrBookingId(ticketId)

    private fun observeTicketByIdOrBookingId(targetId: String): Flow<Resource<Ticket>> = callbackFlow {
        trySend(Resource.Loading)

        val cleanTarget = targetId.trim()
        if (cleanTarget.isBlank()) {
            trySend(Resource.Error("ID tiket tidak valid."))
            close()
            return@callbackFlow
        }

        val firestoreDb = db
        if (firestoreDb == null) {
            val demoMatch = findDemoTicket(cleanTarget)
            if (demoMatch != null) {
                trySend(Resource.Success(demoMatch))
            } else {
                trySend(Resource.Error("Tiket dengan ID '$cleanTarget' tidak ditemukan di database."))
            }
            close()
            return@callbackFlow
        }

        val currentUid = currentSignedInUid()
        if (currentUid != null) {
            // Query user's own tickets via userId to strictly satisfy Firestore Security Rules
            // (avoids PERMISSION_DENIED on nonexistent document paths or unscoped bookingId queries)
            val listener = firestoreDb.collection("tickets")
                .whereEqualTo("userId", currentUid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        val demoMatch = findDemoTicket(cleanTarget)
                        if (demoMatch != null) {
                            trySend(Resource.Success(demoMatch))
                        } else {
                            val errorMsg = when (error.code) {
                                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                                    "Akses dibatasi. Anda tidak memiliki izin untuk membaca tiket ini."
                                FirebaseFirestoreException.Code.UNAVAILABLE ->
                                    "Koneksi terputus. Gagal terhubung ke server."
                                else -> error.localizedMessage ?: "Terjadi kesalahan saat membaca tiket."
                            }
                            trySend(Resource.Error(errorMsg, error))
                        }
                        return@addSnapshotListener
                    }

                    val matched = snapshot?.documents
                        ?.mapNotNull { parseTicketDoc(it) }
                        ?.firstOrNull {
                            !it.isDeleted && (
                                it.id == cleanTarget ||
                                    it.bookingId == cleanTarget ||
                                    it.id == "tkt_$cleanTarget"
                                )
                        }

                    if (matched != null) {
                        synchronized(demoTickets) {
                            demoTickets.removeAll { it.id == matched.id }
                            demoTickets.add(0, matched)
                        }
                        trySend(Resource.Success(matched))
                        return@addSnapshotListener
                    }

                    val demoMatch = findDemoTicket(cleanTarget)
                    if (demoMatch != null) {
                        trySend(Resource.Success(demoMatch))
                        return@addSnapshotListener
                    }

                    // Fallback for Admin / Basecamp Manager inspecting another hiker's ticket
                    firestoreDb.collection("tickets")
                        .whereEqualTo("bookingId", cleanTarget)
                        .get()
                        .addOnSuccessListener { bSnap ->
                            val foundByBooking = bSnap?.documents
                                ?.mapNotNull { parseTicketDoc(it) }
                                ?.firstOrNull { !it.isDeleted }
                            if (foundByBooking != null) {
                                trySend(Resource.Success(foundByBooking))
                            } else {
                                firestoreDb.collection("tickets").document(cleanTarget).get()
                                    .addOnSuccessListener { directDoc ->
                                        val directTicket = if (directDoc != null && directDoc.exists()) {
                                            parseTicketDoc(directDoc)
                                        } else null
                                        if (directTicket != null && !directTicket.isDeleted) {
                                            trySend(Resource.Success(directTicket))
                                        } else {
                                            trySend(Resource.Error("Tiket belum diterbitkan di database."))
                                        }
                                    }
                                    .addOnFailureListener {
                                        trySend(Resource.Error("Tiket belum diterbitkan di database."))
                                    }
                            }
                        }
                        .addOnFailureListener {
                            // Try direct doc get (succeeds if cleanTarget is an actual ticket docId owned by user)
                            firestoreDb.collection("tickets").document(cleanTarget).get()
                                .addOnSuccessListener { directDoc ->
                                    val directTicket = if (directDoc != null && directDoc.exists()) {
                                        parseTicketDoc(directDoc)
                                    } else null
                                    if (directTicket != null && !directTicket.isDeleted) {
                                        trySend(Resource.Success(directTicket))
                                    } else {
                                        trySend(Resource.Error("Tiket belum diterbitkan di database."))
                                    }
                                }
                                .addOnFailureListener {
                                    trySend(Resource.Error("Tiket dengan ID '$cleanTarget' tidak ditemukan di database."))
                                }
                        }
                }

            awaitClose { listener.remove() }
            return@callbackFlow
        }

        // Unauthenticated fallback (demo/offline or direct doc read)
        val listener = firestoreDb.collection("tickets").document(cleanTarget)
            .addSnapshotListener { doc, error ->
                if (error != null) {
                    val demoMatch = findDemoTicket(cleanTarget)
                    if (demoMatch != null) {
                        trySend(Resource.Success(demoMatch))
                    } else {
                        trySend(Resource.Error(error.localizedMessage ?: "Terjadi kesalahan saat membaca tiket.", error))
                    }
                    return@addSnapshotListener
                }
                val ticket = if (doc != null && doc.exists()) parseTicketDoc(doc) else null
                if (ticket != null && !ticket.isDeleted) {
                    trySend(Resource.Success(ticket))
                } else {
                    val demoMatch = findDemoTicket(cleanTarget)
                    if (demoMatch != null) {
                        trySend(Resource.Success(demoMatch))
                    } else {
                        trySend(Resource.Error("Tiket dengan ID '$cleanTarget' tidak ditemukan di database."))
                    }
                }
            }

        awaitClose { listener.remove() }
    }

    suspend fun cancelTicketByBookingId(bookingId: String) {
        cancelTicketInMemory(bookingId)
        val firestoreDb = db
        if (firestoreDb != null) {
            try {
                val snapshot = firestoreDb.collection("tickets")
                    .whereEqualTo("bookingId", bookingId)
                    .get()
                    .await()
                for (doc in snapshot.documents) {
                    doc.reference.update(
                        mapOf(
                            "ticketStatus" to "cancelled",
                            "updatedAt" to System.currentTimeMillis()
                        )
                    ).await()
                }
            } catch (_: Exception) {}
        }
    }

    suspend fun updateTicketOriginPost(
        ticketId: String,
        bookingId: String,
        code: String,
        name: String,
        gate: String
    ) {
        updateOriginPostInMemory(ticketId, bookingId, code, name, gate)
        BookingRepository.updateOriginPostInMemory(bookingId, code, name, gate)

        val firestoreDb = db ?: return
        val now = System.currentTimeMillis()
        val payload = mapOf(
            "originPostCode" to code,
            "originPostName" to name,
            "originGate" to gate,
            "updatedAt" to now
        )

        if (ticketId.isNotBlank()) {
            try {
                firestoreDb.collection("tickets").document(ticketId).update(payload).await()
            } catch (_: Exception) {}
        }
        if (bookingId.isNotBlank()) {
            try {
                val snap = firestoreDb.collection("tickets")
                    .whereEqualTo("bookingId", bookingId)
                    .get()
                    .await()
                for (doc in snap.documents) {
                    if (doc.id != ticketId) {
                        doc.reference.update(payload).await()
                    }
                }
            } catch (_: Exception) {}

            try {
                firestoreDb.collection("bookings").document(bookingId).update(payload).await()
            } catch (_: Exception) {}
        }
    }

    private fun parseTicketDoc(doc: DocumentSnapshot): Ticket? {
        val data = doc.data
        val isDeletedFlag = (data?.get("isDeleted") as? Boolean)
            ?: (data?.get("deleted") as? Boolean)
            ?: false
        try {
            val obj = doc.toObject(Ticket::class.java)
            if (obj != null) {
                return obj.copy(
                    id = doc.id,
                    isDeleted = obj.isDeleted || isDeletedFlag
                )
            }
        } catch (_: Exception) {}

        try {
            if (data == null) return null
            val rawMembers = (data["members"] as? List<*>)?.mapNotNull { item ->
                if (item is Map<*, *>) {
                    HikerMember(
                        id = item["id"]?.toString() ?: "",
                        name = item["name"]?.toString() ?: "",
                        idNumber = item["idNumber"]?.toString() ?: "",
                        phone = item["phone"]?.toString() ?: "",
                        email = item["email"]?.toString() ?: "",
                        isLeader = item["isLeader"] as? Boolean ?: false
                    )
                } else null
            } ?: emptyList()

            return Ticket(
                id = doc.id,
                bookingId = data["bookingId"]?.toString() ?: "",
                userId = data["userId"]?.toString() ?: "",
                mountainId = data["mountainId"]?.toString() ?: "",
                scheduleId = data["scheduleId"]?.toString() ?: "",
                mountainName = data["mountainName"]?.toString() ?: "",
                climbingDate = data["climbingDate"]?.toString() ?: "",
                hikerName = data["hikerName"]?.toString() ?: "",
                hikerIdNumber = data["hikerIdNumber"]?.toString() ?: "",
                ticketQuantity = (data["ticketQuantity"] as? Number)?.toInt() ?: 1,
                members = rawMembers,
                originPostCode = data["originPostCode"]?.toString() ?: "",
                originPostName = data["originPostName"]?.toString() ?: "",
                originGate = data["originGate"]?.toString() ?: "",
                ticketCode = data["ticketCode"]?.toString() ?: "",
                qrTokenHash = data["qrTokenHash"]?.toString() ?: "",
                ticketStatus = data["ticketStatus"]?.toString() ?: "valid",
                checkedInAt = (data["checkedInAt"] as? Number)?.toLong() ?: 0L,
                checkedInBy = data["checkedInBy"]?.toString() ?: "",
                checkedInByName = data["checkedInByName"]?.toString() ?: "",
                verifiedPaxCount = (data["verifiedPaxCount"] as? Number)?.toInt() ?: 0,
                checkedOutAt = (data["checkedOutAt"] as? Number)?.toLong() ?: 0L,
                checkedOutBy = data["checkedOutBy"]?.toString() ?: "",
                checkedOutByName = data["checkedOutByName"]?.toString() ?: "",
                isDeleted = isDeletedFlag,
                deletedAt = (data["deletedAt"] as? Number)?.toLong() ?: 0L,
                deletedBy = data["deletedBy"]?.toString() ?: "",
                deletionReason = data["deletionReason"]?.toString() ?: "",
                issuedAt = (data["issuedAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
            )
        } catch (_: Exception) {
            return null
        }
    }
}
