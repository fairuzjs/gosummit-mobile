package com.example.gosummit.data.repository

import com.example.gosummit.FirebaseManager
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.AdminAuditLog
import com.example.gosummit.domain.model.AdminBookingStats
import com.example.gosummit.domain.model.Booking
import com.example.gosummit.domain.model.BookingDeleteImpact
import com.example.gosummit.domain.model.DashboardStats
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.MountainDeleteImpact
import com.example.gosummit.domain.model.OperationalScope
import com.example.gosummit.domain.model.Schedule
import com.example.gosummit.domain.model.ScheduleDeleteImpact
import com.example.gosummit.domain.model.Ticket
import com.example.gosummit.domain.model.TicketVerificationLookup
import com.example.gosummit.domain.model.UserDeleteImpact
import com.example.gosummit.domain.model.UserProfile
import com.example.gosummit.domain.model.adminToday
import com.example.gosummit.domain.model.parseAdminScheduleDate
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.UUID

open class AdminRepository(
    private val firestore: FirebaseFirestore? = null,
    private val storage: FirebaseStorage? = null,
    private val firebaseAuth: FirebaseAuth? = null,
    private val authRepository: AuthRepository? = null,
    private val forceOfflineMode: Boolean = false
) {
    private data class AdminActor(
        val uid: String,
        val email: String,
        val fullName: String,
        val role: String = "admin",
        val managedMountainIds: Set<String> = emptySet()
    ) {
        val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
        val scope: OperationalScope
            get() = if (isAdmin) OperationalScope.GlobalAdmin else OperationalScope.Basecamp(managedMountainIds)
    }

    private val authRepo: AuthRepository
        get() = authRepository ?: AuthRepository(
            firebaseAuth = firebaseAuth,
            firestore = if (forceOfflineMode) null else firestore,
            firebaseStorage = storage
        )

    private val auth: FirebaseAuth?
        get() = if (forceOfflineMode) null else try {
            firebaseAuth ?: if (isFirebaseAvailable()) FirebaseManager.auth else null
        } catch (_: Throwable) {
            null
        }

    private val db: FirebaseFirestore?
        get() = if (forceOfflineMode) null else try {
            firestore ?: if (isFirebaseAvailable()) FirebaseManager.db else null
        } catch (_: Throwable) {
            null
        }

    private fun isFirebaseAvailable(): Boolean {
        if (forceOfflineMode) return false
        return try {
            com.google.firebase.FirebaseApp.getInstance()
            true
        } catch (_: Throwable) {
            false
        }
    }

    companion object {
        val demoMountains = mutableListOf<Mountain>()
        val demoSchedules = mutableListOf<Schedule>()
        val demoAuditLogs = mutableListOf<AdminAuditLog>()

        internal val mountainsRevision = MutableStateFlow(0L)
        internal val schedulesRevision = MutableStateFlow(0L)
        internal val bookingsRevision = MutableStateFlow(0L)
        internal val auditRevision = MutableStateFlow(0L)

        fun bumpMountainsRevision() {
            mountainsRevision.value = mountainsRevision.value + 1L
        }

        fun bumpSchedulesRevision() {
            schedulesRevision.value = schedulesRevision.value + 1L
        }

        fun bumpBookingsRevision() {
            bookingsRevision.value = bookingsRevision.value + 1L
        }

        fun bumpAuditRevision() {
            auditRevision.value = auditRevision.value + 1L
        }

        fun clearInMemoryStores() {
            synchronized(demoMountains) { demoMountains.clear() }
            synchronized(demoSchedules) { demoSchedules.clear() }
            synchronized(demoAuditLogs) { demoAuditLogs.clear() }
            bumpMountainsRevision()
            bumpSchedulesRevision()
            bumpBookingsRevision()
            bumpAuditRevision()
        }
    }

    private suspend fun requireActiveAdmin(): AdminActor {
        val authInstance = auth
        val dbInstance = db
        if (authInstance != null && dbInstance != null) {
            val user = authInstance.currentUser
                ?: throw SecurityException("Sesi login tidak ditemukan. Silakan masuk sebagai admin aktif.")
            val tokenResult = try {
                user.getIdToken(true).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
            val hasAdminClaim = tokenResult?.claims?.get("admin") == true ||
                tokenResult?.claims?.get("role")?.toString()?.equals("admin", ignoreCase = true) == true

            val profile = try {
                val doc = dbInstance.collection("users").document(user.uid).get().await()
                if (doc.exists()) AuthRepository.parseUserProfileSnapshot(doc) else null
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                synchronized(AuthRepository.demoProfiles) { AuthRepository.demoProfiles[user.uid] }
            }

            if (profile != null && !profile.isAccountActive) {
                throw SecurityException("Akses ditolak: Akun admin Anda sedang dibatasi atau dinonaktifkan.")
            }
            val isAuthorized = hasAdminClaim || (profile?.isAdmin == true && profile.isAccountActive)
            if (!isAuthorized) {
                throw SecurityException("Akses ditolak: Hanya administrator aktif yang berhak melakukan tindakan ini.")
            }

            return AdminActor(
                uid = user.uid,
                email = profile?.email?.ifBlank { user.email ?: "" } ?: (user.email ?: ""),
                fullName = profile?.fullName?.ifBlank { user.displayName ?: "Administrator" }
                    ?: (user.displayName ?: "Administrator")
            )
        }

        val actorUid = authRepo.currentUid
            ?: throw SecurityException("Sesi login tidak ditemukan. Silakan masuk sebagai admin aktif.")
        val actorProfile = synchronized(AuthRepository.demoProfiles) { AuthRepository.demoProfiles[actorUid] }
            ?: throw SecurityException("Akses ditolak: Profil administrator tidak ditemukan.")
        if (!actorProfile.isAccountActive) {
            throw SecurityException("Akses ditolak: Akun admin Anda sedang dibanned atau telah dihapus.")
        }
        if (!actorProfile.isAdmin) {
            throw SecurityException("Akses ditolak: Hanya administrator aktif yang memiliki otorisasi.")
        }
        return AdminActor(
            uid = actorProfile.uid,
            email = actorProfile.email,
            fullName = actorProfile.fullName.ifBlank { "Administrator" },
            role = "admin"
        )
    }

    private suspend fun requireOperationalStaff(targetMountainId: String? = null): AdminActor {
        val authInstance = auth
        val dbInstance = db
        val actor = if (authInstance != null && dbInstance != null) {
            val user = authInstance.currentUser
                ?: throw SecurityException("Sesi login tidak ditemukan. Silakan masuk terlebih dahulu.")
            val tokenResult = try {
                user.getIdToken(true).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                null
            }
            val hasAdminClaim = tokenResult?.claims?.get("admin") == true ||
                tokenResult?.claims?.get("role")?.toString()?.equals("admin", ignoreCase = true) == true
            val hasBasecampClaim = tokenResult?.claims?.get("role")?.toString()
                ?.equals("basecamp_manager", ignoreCase = true) == true

            val profile = try {
                val doc = dbInstance.collection("users").document(user.uid).get().await()
                if (doc.exists()) AuthRepository.parseUserProfileSnapshot(doc) else null
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                synchronized(AuthRepository.demoProfiles) { AuthRepository.demoProfiles[user.uid] }
            }

            if (profile != null && !profile.isAccountActive) {
                throw SecurityException("Akses ditolak: Akun Anda sedang dibatasi atau dinonaktifkan.")
            }

            val isAdminActor = hasAdminClaim || (profile?.isAdmin == true && profile.isAccountActive)
            val isBasecampActor = !isAdminActor && (hasBasecampClaim || (profile?.isBasecampManager == true && profile.isAccountActive))

            if (!isAdminActor && !isBasecampActor) {
                throw SecurityException("Akses ditolak: Hanya administrator atau pengelola basecamp aktif yang berhak melakukan tindakan ini.")
            }

            AdminActor(
                uid = user.uid,
                email = profile?.email?.ifBlank { user.email ?: "" } ?: (user.email ?: ""),
                fullName = profile?.fullName?.ifBlank {
                    user.displayName ?: if (isAdminActor) "Administrator" else "Pengelola Basecamp"
                } ?: (user.displayName ?: if (isAdminActor) "Administrator" else "Pengelola Basecamp"),
                role = if (isAdminActor) "admin" else "basecamp_manager",
                managedMountainIds = if (isAdminActor) emptySet() else profile?.managedMountainIds?.toSet().orEmpty()
            )
        } else {
            val actorUid = authRepo.currentUid
                ?: throw SecurityException("Sesi login tidak ditemukan. Silakan masuk terlebih dahulu.")
            val actorProfile = synchronized(AuthRepository.demoProfiles) { AuthRepository.demoProfiles[actorUid] }
                ?: throw SecurityException("Akses ditolak: Profil operator tidak ditemukan.")
            if (!actorProfile.isAccountActive) {
                throw SecurityException("Akses ditolak: Akun Anda sedang dibanned atau telah dihapus.")
            }
            if (!actorProfile.isAdmin && !actorProfile.isBasecampManager) {
                throw SecurityException("Akses ditolak: Hanya administrator atau pengelola basecamp aktif yang memiliki otorisasi.")
            }
            AdminActor(
                uid = actorProfile.uid,
                email = actorProfile.email,
                fullName = actorProfile.fullName.ifBlank {
                    if (actorProfile.isAdmin) "Administrator" else "Pengelola Basecamp"
                },
                role = if (actorProfile.isAdmin) "admin" else "basecamp_manager",
                managedMountainIds = if (actorProfile.isAdmin) emptySet() else actorProfile.managedMountainIds.toSet()
            )
        }

        if (!actor.isAdmin) {
            if (actor.managedMountainIds.isEmpty()) {
                throw SecurityException("Akun Pengelola Basecamp belum ditugaskan ke gunung mana pun. Hubungi Admin Pusat.")
            }
            if (!targetMountainId.isNullOrBlank() && targetMountainId !in actor.managedMountainIds) {
                throw SecurityException("Akses ditolak: Gunung ini berada di luar wilayah kelola basecamp Anda.")
            }
        }
        return actor
    }

    suspend fun getCurrentOperationalScope(): OperationalScope? {
        return try {
            requireOperationalStaff().scope
        } catch (_: SecurityException) {
            null
        }
    }

    private suspend fun recordAuditLog(
        actor: AdminActor,
        action: String,
        targetType: String,
        targetId: String,
        targetLabel: String,
        reason: String,
        mountainId: String = "",
        metadata: Map<String, String> = emptyMap()
    ) {
        val logId = "audit_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"
        val logEntry = AdminAuditLog(
            id = logId,
            actorUid = actor.uid,
            actorEmail = actor.email,
            actorName = actor.fullName,
            actorRole = actor.role,
            mountainId = mountainId,
            action = action,
            targetType = targetType,
            targetId = targetId,
            targetLabel = targetLabel,
            reason = reason.trim(),
            metadata = metadata,
            createdAt = System.currentTimeMillis()
        )
        synchronized(demoAuditLogs) {
            demoAuditLogs.add(0, logEntry)
        }
        bumpAuditRevision()

        val firestoreDb = db
        if (firestoreDb != null) {
            try {
                firestoreDb.collection("admin_audit_logs").document(logId).set(logEntry).await()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
            }
        }
    }

    /**
     * Real-time Dashboard Statistics including Bookings
     */
    fun getDashboardStats(): Flow<Resource<DashboardStats>> = callbackFlow {
        trySend(Resource.Loading)

        val firestoreDb = db
        if (firestoreDb == null) {
            combine(mountainsRevision, schedulesRevision, bookingsRevision) { _, _, _ ->
                Triple(
                    synchronized(demoMountains) { demoMountains.filter { !it.isDeleted } },
                    synchronized(demoSchedules) { demoSchedules.filter { !it.isDeleted } },
                    synchronized(BookingRepository.demoBookings) { BookingRepository.demoBookings.filter { !it.isDeleted } }
                )
            }.collect { (mountainsList, schedulesList, bookingsList) ->
                trySend(Resource.Success(buildDashboardStats(mountainsList, schedulesList, bookingsList)))
            }
            return@callbackFlow
        }

        try {
            auth?.currentUser?.getIdToken(true)?.await()
        } catch (_: Exception) {}

        var mountainsList: List<Mountain> = emptyList()
        var schedulesList: List<Schedule> = emptyList()
        var bookingsList: List<Booking> = emptyList()

        val computeAndEmit = {
            trySend(Resource.Success(buildDashboardStats(mountainsList, schedulesList, bookingsList)))
        }

        val mListener = firestoreDb.collection("mountains").addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null) {
                mountainsList = snapshot.documents.mapNotNull { parseMountainDoc(it) }.filter { !it.isDeleted }
                computeAndEmit()
            }
        }

        val sListener = firestoreDb.collection("schedules").addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null) {
                schedulesList = snapshot.documents.mapNotNull { parseScheduleDoc(it) }.filter { !it.isDeleted }
                computeAndEmit()
            }
        }

        val bListener = firestoreDb.collection("bookings").addSnapshotListener { snapshot, error ->
            if (error == null && snapshot != null) {
                bookingsList = snapshot.documents.mapNotNull { parseBookingDoc(it) }.filter { !it.isDeleted }
                computeAndEmit()
            }
        }

        awaitClose {
            mListener.remove()
            sListener.remove()
            bListener.remove()
        }
    }

    private fun buildDashboardStats(
        mountainsList: List<Mountain>,
        schedulesList: List<Schedule>,
        bookingsList: List<Booking>
    ): DashboardStats {
        val now = System.currentTimeMillis()
        val bStats = AdminBookingStats(
            totalBookings = bookingsList.size,
            pendingCount = bookingsList.count { it.resolveEffectiveStatus(now) == "pending_payment" },
            confirmedCount = bookingsList.count { it.resolveEffectiveStatus(now) == "confirmed" },
            cancelledCount = bookingsList.count { it.resolveEffectiveStatus(now) == "cancelled" },
            expiredCount = bookingsList.count { it.resolveEffectiveStatus(now) == "expired" },
            totalRevenue = bookingsList.filter { it.resolveEffectiveStatus(now) == "confirmed" }.sumOf { it.totalAmount }
        )
        return DashboardStats(
            totalMountains = mountainsList.size,
            activeMountains = mountainsList.count { it.status == "active" },
            inactiveMountains = mountainsList.count { it.status == "inactive" },
            totalSchedules = schedulesList.size,
            openSchedules = schedulesList.count { it.status == "open" },
            fullSchedules = schedulesList.count { it.status == "full" },
            closedSchedules = schedulesList.count { it.status == "closed" },
            totalCapacity = schedulesList.sumOf { it.capacity },
            totalBooked = schedulesList.sumOf { it.reservedCount + it.confirmedCount },
            totalAvailableQuota = schedulesList.sumOf { it.availableQuota },
            bookingStats = bStats
        )
    }

    // ==========================================
    // MOUNTAIN OPERATIONS
    // ==========================================

    fun getAllMountains(): Flow<Resource<List<Mountain>>> = callbackFlow {
        trySend(Resource.Loading)
        val firestoreDb = db
        if (firestoreDb == null) {
            mountainsRevision.collect {
                val list = synchronized(demoMountains) {
                    demoMountains.filter { !it.isDeleted }.sortedByDescending { it.createdAt }
                }
                trySend(Resource.Success(list))
            }
            return@callbackFlow
        }

        val listener = firestoreDb.collection("mountains").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error("Gagal memuat daftar gunung: ${error.localizedMessage}"))
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { parseMountainDoc(it) }
                ?.filter { !it.isDeleted } ?: emptyList()
            trySend(Resource.Success(list.sortedByDescending { it.createdAt }))
        }
        awaitClose { listener.remove() }
    }

    fun getMountainById(mountainId: String): Flow<Resource<Mountain>> = flow {
        emit(Resource.Loading)
        val firestoreDb = db
        if (firestoreDb == null) {
            val found = synchronized(demoMountains) { demoMountains.find { it.id == mountainId && !it.isDeleted } }
            if (found != null) emit(Resource.Success(found))
            else emit(Resource.Error("Gunung tidak ditemukan."))
            return@flow
        }

        try {
            val doc = firestoreDb.collection("mountains").document(mountainId).get().await()
            if (doc.exists()) {
                val mountain = parseMountainDoc(doc)
                if (mountain != null && !mountain.isDeleted) {
                    emit(Resource.Success(mountain))
                } else if (mountain?.isDeleted == true) {
                    emit(Resource.Error("Data gunung ini telah dihapus."))
                } else {
                    emit(Resource.Error("Format data gunung tidak valid."))
                }
            } else {
                emit(Resource.Error("Gunung tidak ditemukan."))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal memuat detail gunung.", e))
        }
    }

    fun saveMountain(mountain: Mountain): Flow<Resource<Mountain>> = flow {
        emit(Resource.Loading)
        try {
            requireActiveAdmin()
            val now = System.currentTimeMillis()
            val docId = if (mountain.id.isNotBlank()) {
                mountain.id
            } else {
                val slug = mountain.slug.ifBlank {
                    mountain.name.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
                }
                slug.ifBlank { "mountain_${UUID.randomUUID().toString().take(8)}" }
            }

            val savedMountain = mountain.copy(
                id = docId,
                slug = mountain.slug.ifBlank {
                    mountain.name.lowercase().replace("[^a-z0-9]+".toRegex(), "-").trim('-')
                },
                isDeleted = false,
                deletedAt = 0L,
                deletedBy = "",
                deletionReason = "",
                createdAt = if (mountain.createdAt > 0) mountain.createdAt else now,
                updatedAt = now
            )

            synchronized(demoMountains) {
                demoMountains.removeAll { it.id == docId }
                demoMountains.add(0, savedMountain)
            }
            bumpMountainsRevision()

            db?.collection("mountains")?.document(docId)?.set(savedMountain)?.await()
            emit(Resource.Success(savedMountain))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menyimpan data gunung.", e))
        }
    }

    suspend fun inspectMountainDeletion(mountainId: String): Resource<MountainDeleteImpact> {
        return try {
            requireActiveAdmin()
            val firestoreDb = db
            val mountainName: String
            val totalSchedulesCount: Int
            val bookings: List<Booking>

            if (firestoreDb != null) {
                val mDoc = firestoreDb.collection("mountains").document(mountainId).get().await()
                mountainName = mDoc.getString("name") ?: mountainId
                val sSnap = firestoreDb.collection("schedules")
                    .whereEqualTo("mountainId", mountainId)
                    .get()
                    .await()
                totalSchedulesCount = sSnap.documents.mapNotNull { parseScheduleDoc(it) }.count { !it.isDeleted }
                val bSnap = firestoreDb.collection("bookings")
                    .whereEqualTo("mountainId", mountainId)
                    .get()
                    .await()
                bookings = bSnap.documents.mapNotNull { parseBookingDoc(it) }.filter { !it.isDeleted }
            } else {
                val m = synchronized(demoMountains) { demoMountains.find { it.id == mountainId } }
                mountainName = m?.name ?: mountainId
                totalSchedulesCount = synchronized(demoSchedules) {
                    demoSchedules.count { !it.isDeleted && it.mountainId == mountainId }
                }
                bookings = synchronized(BookingRepository.demoBookings) {
                    BookingRepository.demoBookings.filter { !it.isDeleted && it.mountainId == mountainId }
                }
            }

            val activeCount = bookings.count {
                it.bookingStatus == "pending_payment" || it.bookingStatus == "confirmed"
            }
            val historicalCount = bookings.size - activeCount

            Resource.Success(
                MountainDeleteImpact(
                    mountainId = mountainId,
                    mountainName = mountainName,
                    totalSchedulesCount = totalSchedulesCount,
                    activeBookingsCount = activeCount,
                    historicalBookingsCount = historicalCount
                )
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.Error(e.localizedMessage ?: "Gagal memeriksa dampak penghapusan gunung.", e)
        }
    }

    fun deleteMountain(
        mountainId: String,
        reason: String = "Dihapus oleh administrator"
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            val impactRes = inspectMountainDeletion(mountainId)
            if (impactRes is Resource.Error) {
                emit(Resource.Error(impactRes.message, impactRes.cause))
                return@flow
            }
            val impact = (impactRes as Resource.Success).data
            if (impact.isBlocked) {
                emit(
                    Resource.Error(
                        "Gunung \"${impact.mountainName}\" tidak dapat dihapus karena masih memiliki ${impact.activeBookingsCount} booking aktif. Batalkan atau selesaikan booking terkait terlebih dahulu."
                    )
                )
                return@flow
            }

            val now = System.currentTimeMillis()
            val cleanReason = reason.ifBlank { "Dihapus oleh administrator" }
            val firestoreDb = db
            if (firestoreDb != null) {
                val batch = firestoreDb.batch()
                val mountainRef = firestoreDb.collection("mountains").document(mountainId)
                batch.update(
                    mountainRef,
                    mapOf(
                        "status" to "inactive",
                        "isDeleted" to true,
                        "deletedAt" to now,
                        "deletedBy" to actor.uid,
                        "deletionReason" to cleanReason,
                        "updatedAt" to now
                    )
                )

                val schedulesSnap = firestoreDb.collection("schedules")
                    .whereEqualTo("mountainId", mountainId)
                    .get()
                    .await()
                for (doc in schedulesSnap.documents) {
                    val sched = parseScheduleDoc(doc)
                    if (sched != null && !sched.isDeleted) {
                        batch.update(
                            doc.reference,
                            mapOf(
                                "status" to "closed",
                                "isDeleted" to true,
                                "deletedAt" to now,
                                "deletedBy" to actor.uid,
                                "deletionReason" to cleanReason,
                                "updatedAt" to now
                            )
                        )
                    }
                }
                batch.commit().await()
            }

            synchronized(demoMountains) {
                val idx = demoMountains.indexOfFirst { it.id == mountainId }
                if (idx != -1) {
                    demoMountains[idx] = demoMountains[idx].copy(
                        status = "inactive",
                        isDeleted = true,
                        deletedAt = now,
                        deletedBy = actor.uid,
                        deletionReason = cleanReason,
                        updatedAt = now
                    )
                }
            }
            synchronized(demoSchedules) {
                demoSchedules.forEachIndexed { idx, s ->
                    if (s.mountainId == mountainId && !s.isDeleted) {
                        demoSchedules[idx] = s.copy(
                            status = "closed",
                            isDeleted = true,
                            deletedAt = now,
                            deletedBy = actor.uid,
                            deletionReason = cleanReason,
                            updatedAt = now
                        )
                    }
                }
            }
            bumpMountainsRevision()
            bumpSchedulesRevision()

            recordAuditLog(
                actor = actor,
                action = "DELETE_MOUNTAIN",
                targetType = "mountain",
                targetId = mountainId,
                targetLabel = impact.mountainName,
                reason = cleanReason,
                metadata = mapOf(
                    "closedSchedulesCount" to impact.totalSchedulesCount.toString(),
                    "preservedHistoryBookings" to impact.historicalBookingsCount.toString()
                )
            )

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menghapus data gunung.", e))
        }
    }

    fun deleteMountainsSelective(
        mountains: List<Mountain>,
        reason: String = "Penghapusan selektif oleh administrator"
    ): Flow<Resource<Int>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            if (mountains.isEmpty()) {
                emit(Resource.Error("Pilih minimal satu data gunung untuk dihapus."))
                return@flow
            }
            val cleanReason = reason.ifBlank { "Penghapusan selektif oleh administrator" }

            // Inspect all selected mountains first so partial failures do not leave surprises
            for (m in mountains) {
                val impactRes = inspectMountainDeletion(m.id)
                if (impactRes is Resource.Error) {
                    emit(Resource.Error(impactRes.message, impactRes.cause))
                    return@flow
                }
                val impact = (impactRes as Resource.Success).data
                if (impact.isBlocked) {
                    emit(
                        Resource.Error(
                            "Gunung \"${impact.mountainName}\" masih memiliki ${impact.activeBookingsCount} booking aktif dan tidak dapat dihapus."
                        )
                    )
                    return@flow
                }
            }

            var deletedCount = 0
            for (m in mountains) {
                var singleError: String? = null
                deleteMountain(m.id, cleanReason).collect { res ->
                    when (res) {
                        is Resource.Success -> deletedCount++
                        is Resource.Error -> singleError = res.message
                        else -> Unit
                    }
                }
                singleError?.let { err ->
                    emit(Resource.Error(err))
                    return@flow
                }
            }
            if (deletedCount > 1) {
                recordAuditLog(
                    actor = actor,
                    action = "DELETE_MOUNTAINS_SELECTIVE",
                    targetType = "mountain",
                    targetId = mountains.joinToString(",") { it.id },
                    targetLabel = "${mountains.size} gunung dipilih",
                    reason = cleanReason,
                    metadata = mapOf("count" to deletedCount.toString())
                )
            }
            emit(Resource.Success(deletedCount))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menghapus gunung terpilih.", e))
        }
    }

    fun uploadMountainImage(bytes: ByteArray): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        try {
            requireActiveAdmin()
            val result = com.example.gosummit.data.remote.CloudinaryUploader.uploadImage(bytes)
            result.onSuccess { secureUrl ->
                emit(Resource.Success(secureUrl))
            }.onFailure { e ->
                emit(Resource.Error(e.localizedMessage ?: "Gagal mengunggah foto ke Cloudinary.", e))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Akses ditolak saat mengunggah gambar.", e))
        }
    }

    // ==========================================
    // SCHEDULE & QUOTA OPERATIONS
    // ==========================================

    fun getAllSchedules(): Flow<Resource<List<Schedule>>> = callbackFlow {
        trySend(Resource.Loading)
        val firestoreDb = db
        if (firestoreDb == null) {
            schedulesRevision.collect {
                val list = synchronized(demoSchedules) {
                    demoSchedules.filter { !it.isDeleted }.sortedByDescending { it.createdAt }
                }
                trySend(Resource.Success(list))
            }
            return@callbackFlow
        }

        val listener = firestoreDb.collection("schedules").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error("Gagal memuat daftar jadwal: ${error.localizedMessage}"))
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { parseScheduleDoc(it) }
                ?.filter { !it.isDeleted } ?: emptyList()
            trySend(Resource.Success(list.sortedByDescending { it.createdAt }))
        }
        awaitClose { listener.remove() }
    }

    fun getScheduleById(scheduleId: String): Flow<Resource<Schedule>> = flow {
        emit(Resource.Loading)
        val firestoreDb = db
        if (firestoreDb == null) {
            val found = synchronized(demoSchedules) { demoSchedules.find { it.id == scheduleId && !it.isDeleted } }
            if (found != null) emit(Resource.Success(found))
            else emit(Resource.Error("Jadwal tidak ditemukan."))
            return@flow
        }

        try {
            val doc = firestoreDb.collection("schedules").document(scheduleId).get().await()
            if (doc.exists()) {
                val schedule = parseScheduleDoc(doc)
                if (schedule != null && !schedule.isDeleted) {
                    emit(Resource.Success(schedule))
                } else if (schedule?.isDeleted == true) {
                    emit(Resource.Error("Jadwal ini telah dihapus."))
                } else {
                    emit(Resource.Error("Format data jadwal tidak valid."))
                }
            } else {
                emit(Resource.Error("Jadwal tidak ditemukan."))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal memuat jadwal.", e))
        }
    }

    fun saveSchedule(schedule: Schedule): Flow<Resource<Schedule>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireOperationalStaff(schedule.mountainId)
            val now = System.currentTimeMillis()
            val isEdit = schedule.id.isNotBlank()
            val docId = if (isEdit) {
                schedule.id
            } else {
                "sched_${UUID.randomUUID().toString().take(8)}"
            }

            val savedSchedule = schedule.copy(
                id = docId,
                isDeleted = false,
                deletedAt = 0L,
                deletedBy = "",
                deletionReason = "",
                createdAt = if (schedule.createdAt > 0) schedule.createdAt else now,
                updatedAt = now
            )

            synchronized(demoSchedules) {
                demoSchedules.removeAll { it.id == docId }
                demoSchedules.add(0, savedSchedule)
            }
            bumpSchedulesRevision()

            db?.collection("schedules")?.document(docId)?.set(savedSchedule)?.await()
            recordAuditLog(
                actor = actor,
                action = if (isEdit) "UPDATE_SCHEDULE" else "CREATE_SCHEDULE",
                targetType = "schedule",
                targetId = docId,
                targetLabel = "${savedSchedule.mountainId} (${savedSchedule.startDate})",
                reason = "Jadwal, kuota (${savedSchedule.capacity}), harga (${savedSchedule.price.toLong()}) diperbarui",
                mountainId = savedSchedule.mountainId,
                metadata = mapOf(
                    "price" to savedSchedule.price.toLong().toString(),
                    "capacity" to savedSchedule.capacity.toString(),
                    "status" to savedSchedule.status
                )
            )
            emit(Resource.Success(savedSchedule))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menyimpan jadwal pendakian.", e))
        }
    }

    fun saveBatchSchedules(schedules: List<Schedule>): Flow<Resource<Int>> = flow {
        emit(Resource.Loading)
        try {
            if (schedules.isEmpty()) {
                requireOperationalStaff()
                emit(Resource.Success(0))
                return@flow
            }
            val mountainIds = schedules.map { it.mountainId }.distinct()
            var actor: AdminActor? = null
            for (mId in mountainIds) {
                actor = requireOperationalStaff(mId)
            }
            val resolvedActor = actor ?: requireOperationalStaff()
            val now = System.currentTimeMillis()
            val toSaveList = schedules.map { s ->
                val docId = if (s.id.isNotBlank()) s.id else "sched_${UUID.randomUUID().toString().take(8)}"
                s.copy(
                    id = docId,
                    isDeleted = false,
                    deletedAt = 0L,
                    deletedBy = "",
                    deletionReason = "",
                    createdAt = if (s.createdAt > 0) s.createdAt else now,
                    updatedAt = now
                )
            }

            val firestoreDb = db
            if (firestoreDb != null) {
                val batch = firestoreDb.batch()
                toSaveList.forEach { scheduleToSave ->
                    val docRef = firestoreDb.collection("schedules").document(scheduleToSave.id)
                    batch.set(docRef, scheduleToSave)
                }
                batch.commit().await()
            }

            synchronized(demoSchedules) {
                toSaveList.forEach { saved ->
                    demoSchedules.removeAll { it.id == saved.id }
                    demoSchedules.add(0, saved)
                }
            }
            bumpSchedulesRevision()
            recordAuditLog(
                actor = resolvedActor,
                action = "CREATE_BATCH_SCHEDULES",
                targetType = "schedule",
                targetId = toSaveList.joinToString(",") { it.id },
                targetLabel = "${mountainIds.joinToString(", ")} (${toSaveList.size} jadwal)",
                reason = "Pembuatan jadwal batch sebanyak ${toSaveList.size} tanggal",
                mountainId = mountainIds.firstOrNull().orEmpty(),
                metadata = mapOf("count" to toSaveList.size.toString())
            )
            emit(Resource.Success(toSaveList.size))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menyimpan jadwal secara batch.", e))
        }
    }

    suspend fun inspectSchedulesDeletion(schedules: List<Schedule>): Resource<ScheduleDeleteImpact> {
        return try {
            requireActiveAdmin()
            if (schedules.isEmpty()) {
                return Resource.Success(ScheduleDeleteImpact())
            }
            val scheduleIds = schedules.map { it.id }.distinct()
            val blockedIds = mutableListOf<String>()
            var totalOccupiedQuota = 0
            var activeBookingsCount = 0
            var historicalBookingsCount = 0

            val firestoreDb = db
            for (schedId in scheduleIds) {
                val liveSched: Schedule?
                val linkedBookings: List<Booking>
                if (firestoreDb != null) {
                    val sDoc = firestoreDb.collection("schedules").document(schedId).get().await()
                    liveSched = if (sDoc.exists()) parseScheduleDoc(sDoc) else schedules.find { it.id == schedId }
                    val bSnap = firestoreDb.collection("bookings")
                        .whereEqualTo("scheduleId", schedId)
                        .get()
                        .await()
                    linkedBookings = bSnap.documents.mapNotNull { parseBookingDoc(it) }.filter { !it.isDeleted }
                } else {
                    liveSched = synchronized(demoSchedules) { demoSchedules.find { it.id == schedId } }
                        ?: schedules.find { it.id == schedId }
                    linkedBookings = synchronized(BookingRepository.demoBookings) {
                        BookingRepository.demoBookings.filter { !it.isDeleted && it.scheduleId == schedId }
                    }
                }

                val occupied = ((liveSched?.reservedCount ?: 0) + (liveSched?.confirmedCount ?: 0)).coerceAtLeast(0)
                val active = linkedBookings.count {
                    it.bookingStatus == "pending_payment" || it.bookingStatus == "confirmed"
                }
                val historical = linkedBookings.size - active
                totalOccupiedQuota += occupied
                activeBookingsCount += active
                historicalBookingsCount += historical
                if (occupied > 0 || active > 0) {
                    blockedIds.add(schedId)
                }
            }

            Resource.Success(
                ScheduleDeleteImpact(
                    scheduleIds = scheduleIds,
                    blockedScheduleIds = blockedIds,
                    totalReservedAndConfirmedQuota = totalOccupiedQuota,
                    activeBookingsCount = activeBookingsCount,
                    historicalBookingsCount = historicalBookingsCount
                )
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.Error(e.localizedMessage ?: "Gagal memeriksa dampak penghapusan kuota jadwal.", e)
        }
    }

    fun deleteSchedule(
        scheduleId: String,
        reason: String = "Dihapus oleh administrator"
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val target = synchronized(demoSchedules) { demoSchedules.find { it.id == scheduleId } }
                ?: Schedule(id = scheduleId)
            var resultErr: String? = null
            deleteSchedulesSelective(listOf(target), reason).collect { res ->
                if (res is Resource.Error) resultErr = res.message
            }
            resultErr?.let { err ->
                emit(Resource.Error(err))
                return@flow
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menghapus jadwal.", e))
        }
    }

    fun deleteSchedulesSelective(
        schedules: List<Schedule>,
        reason: String = "Penghapusan kuota selektif oleh administrator"
    ): Flow<Resource<Int>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            if (schedules.isEmpty()) {
                emit(Resource.Error("Pilih minimal satu jadwal/kuota gunung untuk dihapus."))
                return@flow
            }
            val impactRes = inspectSchedulesDeletion(schedules)
            if (impactRes is Resource.Error) {
                emit(Resource.Error(impactRes.message, impactRes.cause))
                return@flow
            }
            val impact = (impactRes as Resource.Success).data
            if (impact.isBlocked) {
                emit(
                    Resource.Error(
                        "Jadwal/kuota tidak dapat dihapus karena masih memiliki ${impact.totalReservedAndConfirmedQuota} kuota terisi atau ${impact.activeBookingsCount} booking aktif. Tutup jadwal atau selesaikan booking terlebih dahulu."
                    )
                )
                return@flow
            }

            val now = System.currentTimeMillis()
            val cleanReason = reason.ifBlank { "Penghapusan kuota selektif oleh administrator" }
            val uniqueIds = schedules.map { it.id }.distinct()

            val firestoreDb = db
            if (firestoreDb != null) {
                val batch = firestoreDb.batch()
                uniqueIds.forEach { schedId ->
                    val ref = firestoreDb.collection("schedules").document(schedId)
                    batch.update(
                        ref,
                        mapOf(
                            "status" to "closed",
                            "isDeleted" to true,
                            "deletedAt" to now,
                            "deletedBy" to actor.uid,
                            "deletionReason" to cleanReason,
                            "updatedAt" to now
                        )
                    )
                }
                batch.commit().await()
            }

            synchronized(demoSchedules) {
                uniqueIds.forEach { schedId ->
                    val idx = demoSchedules.indexOfFirst { it.id == schedId }
                    if (idx != -1) {
                        demoSchedules[idx] = demoSchedules[idx].copy(
                            status = "closed",
                            isDeleted = true,
                            deletedAt = now,
                            deletedBy = actor.uid,
                            deletionReason = cleanReason,
                            updatedAt = now
                        )
                    }
                }
            }
            bumpSchedulesRevision()

            recordAuditLog(
                actor = actor,
                action = if (uniqueIds.size == 1) "DELETE_SCHEDULE" else "DELETE_SCHEDULES_SELECTIVE",
                targetType = "schedule",
                targetId = uniqueIds.joinToString(","),
                targetLabel = schedules.joinToString(", ") { "${it.mountainId} (${it.startDate})" },
                reason = cleanReason,
                metadata = mapOf("count" to uniqueIds.size.toString())
            )

            emit(Resource.Success(uniqueIds.size))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menghapus jadwal terpilih.", e))
        }
    }

    // ==========================================
    // BOOKING OPERATIONS FOR ADMIN
    // ==========================================

    fun getAllBookingsAdmin(): Flow<Resource<List<Booking>>> = callbackFlow {
        trySend(Resource.Loading)
        val actor = try {
            requireOperationalStaff()
        } catch (e: SecurityException) {
            trySend(Resource.Error(e.message ?: "Akses ditolak.", e))
            close()
            return@callbackFlow
        }
        val firestoreDb = db
        if (firestoreDb == null) {
            bookingsRevision.collect {
                val list = synchronized(BookingRepository.demoBookings) {
                    BookingRepository.demoBookings
                        .filter { !it.isDeleted && actor.scope.allowsMountain(it.mountainId) }
                        .sortedByDescending { it.createdAt }
                }
                trySend(Resource.Success(list))
            }
            return@callbackFlow
        }

        try {
            auth?.currentUser?.getIdToken(true)?.await()
        } catch (_: Exception) {}

        if (actor.isAdmin) {
            val listener = firestoreDb.collection("bookings").addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat daftar pemesanan: ${error.localizedMessage}"))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { parseBookingDoc(it) }
                    ?.filter { !it.isDeleted } ?: emptyList()
                trySend(Resource.Success(list.sortedByDescending { it.createdAt }))
            }
            awaitClose { listener.remove() }
        } else {
            val chunks = actor.managedMountainIds.toList().chunked(10)
            val chunkResults = mutableMapOf<Int, List<Booking>>()
            val listeners = mutableListOf<ListenerRegistration>()
            chunks.forEachIndexed { idx, chunk ->
                val query = if (chunk.size == 1) {
                    firestoreDb.collection("bookings").whereEqualTo("mountainId", chunk.first())
                } else {
                    firestoreDb.collection("bookings").whereIn("mountainId", chunk)
                }
                val reg = query.addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(Resource.Error("Gagal memuat daftar pemesanan basecamp: ${error.localizedMessage}"))
                        return@addSnapshotListener
                    }
                    val items = snapshot?.documents?.mapNotNull { parseBookingDoc(it) }
                        ?.filter { !it.isDeleted && actor.scope.allowsMountain(it.mountainId) }
                        ?: emptyList()
                    synchronized(chunkResults) {
                        chunkResults[idx] = items
                        val merged = chunkResults.values.flatten()
                            .distinctBy { it.id }
                            .sortedByDescending { it.createdAt }
                        trySend(Resource.Success(merged))
                    }
                }
                listeners.add(reg)
            }
            awaitClose { listeners.forEach { it.remove() } }
        }
    }

    fun getBookingByIdAdmin(bookingId: String): Flow<Resource<Booking>> = flow {
        emit(Resource.Loading)
        val actor = try {
            requireOperationalStaff()
        } catch (e: SecurityException) {
            emit(Resource.Error(e.message ?: "Akses ditolak.", e))
            return@flow
        }
        val firestoreDb = db
        if (firestoreDb == null) {
            val found = synchronized(BookingRepository.demoBookings) {
                BookingRepository.demoBookings.find { it.id == bookingId && !it.isDeleted }
            }
            if (found != null) {
                if (!actor.scope.allowsMountain(found.mountainId)) {
                    emit(Resource.Error("Akses ditolak: Pemesanan ini berada di luar wilayah kelola basecamp Anda."))
                } else {
                    emit(Resource.Success(found))
                }
            } else {
                emit(Resource.Error("Data pemesanan tidak ditemukan."))
            }
            return@flow
        }

        try {
            val doc = firestoreDb.collection("bookings").document(bookingId).get().await()
            if (doc.exists()) {
                val booking = parseBookingDoc(doc)
                if (booking != null && !booking.isDeleted) {
                    if (!actor.scope.allowsMountain(booking.mountainId)) {
                        emit(Resource.Error("Akses ditolak: Pemesanan ini berada di luar wilayah kelola basecamp Anda."))
                    } else {
                        emit(Resource.Success(booking))
                    }
                } else if (booking?.isDeleted == true) {
                    emit(Resource.Error("Data pemesanan ini telah dihapus."))
                } else {
                    emit(Resource.Error("Format data pemesanan tidak valid."))
                }
            } else {
                emit(Resource.Error("Data pemesanan tidak ditemukan."))
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal memuat detail pemesanan.", e))
        }
    }

    fun inspectBookingsDeletion(
        bookings: List<Booking>,
        nowMs: Long = System.currentTimeMillis()
    ): BookingDeleteImpact {
        if (bookings.isEmpty()) return BookingDeleteImpact()
        val distinctBookings = bookings.distinctBy { it.id }
        var pending = 0
        var confirmed = 0
        var completed = 0
        var cancelledOrExpired = 0
        var quotaToRelease = 0

        distinctBookings.forEach { booking ->
            when (booking.bookingStatus) {
                "pending_payment" -> {
                    if (booking.isPaymentExpired(nowMs)) {
                        cancelledOrExpired++
                    } else {
                        pending++
                    }
                    // Pending booking not yet marked expired still holds reservedCount in schedule
                    quotaToRelease += booking.ticketQuantity
                }
                "confirmed" -> {
                    confirmed++
                    quotaToRelease += booking.ticketQuantity
                }
                "completed" -> completed++
                else -> cancelledOrExpired++
            }
        }
        return BookingDeleteImpact(
            bookingIds = distinctBookings.map { it.id },
            pendingCount = pending,
            confirmedCount = confirmed,
            completedCount = completed,
            cancelledOrExpiredCount = cancelledOrExpired,
            totalQuotaToRelease = quotaToRelease,
            linkedTicketsCount = confirmed + completed
        )
    }

    fun deleteBookingsSelective(
        bookings: List<Booking>,
        reason: String = "Dihapus oleh administrator"
    ): Flow<Resource<Int>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            val selected = bookings.distinctBy { it.id }
            if (selected.isEmpty()) {
                emit(Resource.Error("Pilih minimal satu data booking untuk dihapus."))
                return@flow
            }
            val now = System.currentTimeMillis()
            val cleanReason = reason.ifBlank { "Dihapus oleh administrator" }
            val firestoreDb = db

            if (firestoreDb != null) {
                for (booking in selected) {
                    firestoreDb.runTransaction { transaction ->
                        val bookingRef = firestoreDb.collection("bookings").document(booking.id)
                        val bookingSnap = transaction.get(bookingRef)
                        if (!bookingSnap.exists()) return@runTransaction

                        val alreadyDeleted = bookingSnap.getBoolean("isDeleted") ?: bookingSnap.getBoolean("deleted") ?: false
                        if (alreadyDeleted) return@runTransaction

                        val dbStatus = bookingSnap.getString("bookingStatus") ?: booking.bookingStatus
                        val quantity = (bookingSnap.get("ticketQuantity") as? Number)?.toInt() ?: booking.ticketQuantity
                        val schedId = bookingSnap.getString("scheduleId") ?: booking.scheduleId

                        val tktRef = firestoreDb.collection("tickets").document("tkt_${booking.id}")
                        val tktSnap = transaction.get(tktRef)
                        val schedRef = if (schedId.isNotBlank()) firestoreDb.collection("schedules").document(schedId) else null
                        val schedSnap = if (schedRef != null) transaction.get(schedRef) else null

                        // Release quota only when the DB status is still holding active quota
                        if (schedRef != null && schedSnap != null && schedSnap.exists() && quantity > 0 &&
                            (dbStatus == "pending_payment" || dbStatus == "confirmed")
                        ) {
                            val reserved = (schedSnap.get("reservedCount") as? Number)?.toInt() ?: 0
                            val confirmed = (schedSnap.get("confirmedCount") as? Number)?.toInt() ?: 0
                            val capacity = (schedSnap.get("capacity") as? Number)?.toInt() ?: 0
                            val newReserved = if (dbStatus == "pending_payment") (reserved - quantity).coerceAtLeast(0) else reserved
                            val newConfirmed = if (dbStatus == "confirmed") (confirmed - quantity).coerceAtLeast(0) else confirmed
                            val remainingQuota = (capacity - newReserved - newConfirmed).coerceAtLeast(0)
                            val schedStatus = schedSnap.getString("status") ?: "open"
                            val schedUpdates = mutableMapOf<String, Any>(
                                "reservedCount" to newReserved,
                                "confirmedCount" to newConfirmed,
                                "updatedAt" to now
                            )
                            if (schedStatus == "full" && remainingQuota > 0) {
                                schedUpdates["status"] = "open"
                            }
                            transaction.update(schedRef, schedUpdates)
                        }

                        val bookingUpdates = mutableMapOf<String, Any>(
                            "isDeleted" to true,
                            "deletedAt" to now,
                            "deletedBy" to actor.uid,
                            "deletionReason" to cleanReason,
                            "updatedAt" to now
                        )
                        if (dbStatus == "pending_payment" || dbStatus == "confirmed") {
                            bookingUpdates["bookingStatus"] = "cancelled"
                            bookingUpdates["cancellationReason"] = "Dihapus oleh admin: $cleanReason"
                            bookingUpdates["cancelledAt"] = now
                        }
                        transaction.update(bookingRef, bookingUpdates)

                        if (tktSnap.exists()) {
                            transaction.update(
                                tktRef,
                                mapOf(
                                    "ticketStatus" to "cancelled",
                                    "isDeleted" to true,
                                    "deletedAt" to now,
                                    "deletedBy" to actor.uid,
                                    "deletionReason" to cleanReason,
                                    "updatedAt" to now
                                )
                            )
                        }
                    }.await()

                    // Soft-delete any tickets created with auto-generated IDs
                    try {
                        val linkedTickets = firestoreDb.collection("tickets")
                            .whereEqualTo("bookingId", booking.id)
                            .get()
                            .await()
                        for (doc in linkedTickets.documents) {
                            doc.reference.update(
                                mapOf(
                                    "ticketStatus" to "cancelled",
                                    "isDeleted" to true,
                                    "deletedAt" to now,
                                    "deletedBy" to actor.uid,
                                    "deletionReason" to cleanReason,
                                    "updatedAt" to now
                                )
                            ).await()
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                    }
                }
            }

            // Mirror cleanly to in-memory stores for instant reactive updates & offline mode
            selected.forEach { item ->
                synchronized(BookingRepository.demoBookings) {
                    val bIdx = BookingRepository.demoBookings.indexOfFirst { it.id == item.id }
                    val source = if (bIdx != -1) BookingRepository.demoBookings[bIdx] else item
                    val dbStatus = source.bookingStatus
                    if (!source.isDeleted) {
                        if (source.scheduleId.isNotBlank() && source.ticketQuantity > 0 &&
                            (dbStatus == "pending_payment" || dbStatus == "confirmed")
                        ) {
                            synchronized(demoSchedules) {
                                val sIdx = demoSchedules.indexOfFirst { it.id == source.scheduleId }
                                if (sIdx != -1) {
                                    val sched = demoSchedules[sIdx]
                                    val newRes = if (dbStatus == "pending_payment") {
                                        (sched.reservedCount - source.ticketQuantity).coerceAtLeast(0)
                                    } else sched.reservedCount
                                    val newConf = if (dbStatus == "confirmed") {
                                        (sched.confirmedCount - source.ticketQuantity).coerceAtLeast(0)
                                    } else sched.confirmedCount
                                    val rem = (sched.capacity - newRes - newConf).coerceAtLeast(0)
                                    val newStatus = if (sched.status == "full" && rem > 0) "open" else sched.status
                                    demoSchedules[sIdx] = sched.copy(
                                        reservedCount = newRes,
                                        confirmedCount = newConf,
                                        status = newStatus,
                                        updatedAt = now
                                    )
                                }
                            }
                        }

                        if (bIdx != -1) {
                            val nextStatus = if (dbStatus == "pending_payment" || dbStatus == "confirmed") "cancelled" else dbStatus
                            BookingRepository.demoBookings[bIdx] = source.copy(
                                bookingStatus = nextStatus,
                                cancellationReason = if (nextStatus == "cancelled" && source.cancellationReason.isBlank()) {
                                    "Dihapus oleh admin: $cleanReason"
                                } else source.cancellationReason,
                                cancelledAt = if (nextStatus == "cancelled" && source.cancelledAt == 0L) now else source.cancelledAt,
                                isDeleted = true,
                                deletedAt = now,
                                deletedBy = actor.uid,
                                deletionReason = cleanReason,
                                updatedAt = now
                            )
                        }
                    }
                }

                synchronized(PaymentRepository.demoTickets) {
                    PaymentRepository.demoTickets.forEachIndexed { idx, tkt ->
                        if (tkt.bookingId == item.id || tkt.id == "tkt_${item.id}") {
                            PaymentRepository.demoTickets[idx] = tkt.copy(
                                ticketStatus = "cancelled",
                                isDeleted = true,
                                deletedAt = now,
                                deletedBy = actor.uid,
                                deletionReason = cleanReason,
                                updatedAt = now
                            )
                        }
                    }
                }
            }

            bumpBookingsRevision()
            bumpSchedulesRevision()

            recordAuditLog(
                actor = actor,
                action = if (selected.size == 1) "DELETE_BOOKING" else "DELETE_BOOKINGS_SELECTIVE",
                targetType = "booking",
                targetId = selected.joinToString(",") { it.id },
                targetLabel = if (selected.size == 1) {
                    "#${selected.first().id} - ${selected.first().hikerName}"
                } else {
                    "${selected.size} booking dipilih"
                },
                reason = cleanReason,
                metadata = mapOf("count" to selected.size.toString())
            )

            emit(Resource.Success(selected.size))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menghapus data booking.", e))
        }
    }

    /**
     * Manual Payment Confirmation by Admin or authorized Basecamp Manager (tandai lunas & update kuota status)
     */
    fun confirmBookingByAdmin(booking: Booking): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireOperationalStaff(booking.mountainId)
            val now = System.currentTimeMillis()
            val uniqueCode = "GOSUMMIT-2026-${booking.id.take(6).uppercase()}"
            val qrHash = "QR-${UUID.randomUUID().toString().uppercase()}"
            val ticketId = "tkt_${booking.id}"
            val firestoreDb = db
            if (firestoreDb != null) {
                firestoreDb.runTransaction { transaction ->
                    val bookingRef = firestoreDb.collection("bookings").document(booking.id)
                    val bookingSnap = transaction.get(bookingRef)

                    if (!bookingSnap.exists()) {
                        throw Exception("Data pemesanan tidak ditemukan.")
                    }
                    if (bookingSnap.getBoolean("isDeleted") == true) {
                        throw Exception("Data pemesanan ini telah dihapus.")
                    }

                    val currentStatus = bookingSnap.getString("bookingStatus") ?: booking.bookingStatus
                    if (currentStatus == "confirmed") {
                        throw Exception("Pemesanan ini sudah terkonfirmasi sebelumnya.")
                    }
                    if (currentStatus == "cancelled") {
                        throw Exception("Pemesanan yang sudah dibatalkan tidak dapat dikonfirmasi.")
                    }
                    val deadline = (bookingSnap.get("paymentDeadline") as? Number)?.toLong() ?: booking.paymentDeadline
                    if (currentStatus == "expired" || (currentStatus == "pending_payment" && deadline in 1L..now)) {
                        throw Exception("Batas waktu pembayaran pemesanan ini telah berakhir (kedaluwarsa).")
                    }

                    if (booking.scheduleId.isNotBlank()) {
                        val scheduleRef = firestoreDb.collection("schedules").document(booking.scheduleId)
                        val scheduleSnap = transaction.get(scheduleRef)
                        if (scheduleSnap.exists()) {
                            val reserved = (scheduleSnap.get("reservedCount") as? Number)?.toInt() ?: 0
                            val confirmed = (scheduleSnap.get("confirmedCount") as? Number)?.toInt() ?: 0
                            val newReserved = (reserved - booking.ticketQuantity).coerceAtLeast(0)
                            val newConfirmed = confirmed + booking.ticketQuantity

                            transaction.update(
                                scheduleRef,
                                mapOf(
                                    "reservedCount" to newReserved,
                                    "confirmedCount" to newConfirmed,
                                    "updatedAt" to now
                                )
                            )
                        }
                    }

                    transaction.update(
                        bookingRef,
                        mapOf(
                            "bookingStatus" to "confirmed",
                            "updatedAt" to now
                        )
                    )

                    val ticketRef = firestoreDb.collection("tickets").document(ticketId)
                    val ticketData = mapOf(
                        "id" to ticketId,
                        "bookingId" to booking.id,
                        "userId" to booking.userId,
                        "mountainId" to booking.mountainId,
                        "scheduleId" to booking.scheduleId,
                        "mountainName" to booking.mountainName,
                        "climbingDate" to booking.climbingDate,
                        "hikerName" to booking.hikerName,
                        "hikerIdNumber" to booking.hikerIdNumber,
                        "ticketQuantity" to booking.ticketQuantity,
                        "members" to booking.members,
                        "originPostCode" to booking.originPostCode,
                        "originPostName" to booking.originPostName,
                        "originGate" to booking.originGate,
                        "ticketCode" to uniqueCode,
                        "qrTokenHash" to qrHash,
                        "totalAmount" to booking.totalAmount,
                        "ticketStatus" to "valid",
                        "isDeleted" to false,
                        "issuedAt" to now,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                    transaction.set(ticketRef, ticketData)
                }.await()
            }

            synchronized(PaymentRepository.demoTickets) {
                if (PaymentRepository.demoTickets.none { it.id == ticketId || it.bookingId == booking.id }) {
                    PaymentRepository.demoTickets.add(
                        0,
                        Ticket(
                            id = ticketId,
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
                            issuedAt = now,
                            updatedAt = now
                        )
                    )
                }
            }

            BookingRepository.updateBookingStatus(booking.id, "confirmed")
            bumpBookingsRevision()
            bumpSchedulesRevision()
            recordAuditLog(
                actor = actor,
                action = "CONFIRM_BOOKING",
                targetType = "booking",
                targetId = booking.id,
                targetLabel = "#${booking.id} - ${booking.hikerName}",
                reason = if (actor.isAdmin) "Pembayaran dikonfirmasi lunas oleh admin" else "Pembayaran dikonfirmasi lunas oleh pengelola basecamp",
                mountainId = booking.mountainId
            )
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal mengonfirmasi pembayaran.", e))
        }
    }

    /**
     * Booking Cancellation by Admin or Basecamp Manager with atomic quota rollback
     */
    fun cancelBookingByAdmin(booking: Booking, reason: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireOperationalStaff(booking.mountainId)
            val now = System.currentTimeMillis()
            val cleanReason = reason.ifBlank {
                if (actor.isAdmin) "Dibatalkan oleh Administrator" else "Dibatalkan oleh Pengelola Basecamp"
            }
            val firestoreDb = db
            if (firestoreDb != null) {
                firestoreDb.runTransaction { transaction ->
                    val bookingRef = firestoreDb.collection("bookings").document(booking.id)
                    val bookingSnap = transaction.get(bookingRef)

                    if (!bookingSnap.exists()) {
                        throw Exception("Data pemesanan tidak ditemukan.")
                    }
                    if (bookingSnap.getBoolean("isDeleted") == true) {
                        throw Exception("Data pemesanan ini telah dihapus.")
                    }

                    val currentStatus = bookingSnap.getString("bookingStatus") ?: booking.bookingStatus
                    if (currentStatus == "cancelled") {
                        throw Exception("Pemesanan ini sudah dibatalkan sebelumnya.")
                    }
                    if (currentStatus == "expired") {
                        throw Exception("Pemesanan ini sudah kedaluwarsa dan tidak perlu dibatalkan.")
                    }
                    val deadline = (bookingSnap.get("paymentDeadline") as? Number)?.toLong() ?: booking.paymentDeadline
                    if (currentStatus == "pending_payment" && deadline in 1L..now) {
                        throw Exception("Batas waktu pembayaran pemesanan ini telah berakhir (kedaluwarsa).")
                    }

                    val ticketRef = firestoreDb.collection("tickets").document("tkt_${booking.id}")
                    val ticketSnap = transaction.get(ticketRef)

                    val schedRef = if (booking.scheduleId.isNotBlank()) {
                        firestoreDb.collection("schedules").document(booking.scheduleId)
                    } else null
                    val scheduleSnap = if (schedRef != null) transaction.get(schedRef) else null

                    if (schedRef != null && scheduleSnap != null && scheduleSnap.exists()) {
                        val reserved = (scheduleSnap.get("reservedCount") as? Number)?.toInt() ?: 0
                        val confirmed = (scheduleSnap.get("confirmedCount") as? Number)?.toInt() ?: 0
                        val capacity = (scheduleSnap.get("capacity") as? Number)?.toInt() ?: 0

                        val newReserved = if (currentStatus == "pending_payment") {
                            (reserved - booking.ticketQuantity).coerceAtLeast(0)
                        } else reserved

                        val newConfirmed = if (currentStatus == "confirmed") {
                            (confirmed - booking.ticketQuantity).coerceAtLeast(0)
                        } else confirmed

                        val remainingQuota = (capacity - newReserved - newConfirmed).coerceAtLeast(0)
                        val schedStatus = scheduleSnap.getString("status") ?: "open"
                        val newSchedStatus = if (schedStatus == "full" && remainingQuota > 0) "open" else schedStatus

                        transaction.update(
                            schedRef,
                            mapOf(
                                "reservedCount" to newReserved,
                                "confirmedCount" to newConfirmed,
                                "status" to newSchedStatus,
                                "updatedAt" to now
                            )
                        )
                    }

                    transaction.update(
                        bookingRef,
                        mapOf(
                            "bookingStatus" to "cancelled",
                            "cancellationReason" to cleanReason,
                            "cancelledAt" to now,
                            "updatedAt" to now
                        )
                    )

                    if (ticketSnap.exists()) {
                        transaction.update(ticketRef, mapOf("ticketStatus" to "cancelled", "updatedAt" to now))
                    }
                }.await()

                // Also cancel any ticket generated with random document ID via PaymentRepository
                try {
                    val linkedTickets = firestoreDb.collection("tickets")
                        .whereEqualTo("bookingId", booking.id)
                        .get()
                        .await()
                    for (doc in linkedTickets.documents) {
                        doc.reference.update(mapOf("ticketStatus" to "cancelled", "updatedAt" to now)).await()
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                }
            } else {
                // Offline quota rollback
                synchronized(demoSchedules) {
                    val sIdx = demoSchedules.indexOfFirst { it.id == booking.scheduleId }
                    if (sIdx != -1) {
                        val sched = demoSchedules[sIdx]
                        val newRes = if (booking.bookingStatus == "pending_payment") {
                            (sched.reservedCount - booking.ticketQuantity).coerceAtLeast(0)
                        } else sched.reservedCount
                        val newConf = if (booking.bookingStatus == "confirmed") {
                            (sched.confirmedCount - booking.ticketQuantity).coerceAtLeast(0)
                        } else sched.confirmedCount
                        val rem = (sched.capacity - newRes - newConf).coerceAtLeast(0)
                        val newStatus = if (sched.status == "full" && rem > 0) "open" else sched.status
                        demoSchedules[sIdx] = sched.copy(
                            reservedCount = newRes,
                            confirmedCount = newConf,
                            status = newStatus,
                            updatedAt = now
                        )
                    }
                }
            }

            BookingRepository.updateBookingCancelled(booking.id, cleanReason)
            PaymentRepository.cancelTicketInMemory(booking.id)
            bumpBookingsRevision()
            bumpSchedulesRevision()
            recordAuditLog(
                actor = actor,
                action = "CANCEL_BOOKING",
                targetType = "booking",
                targetId = booking.id,
                targetLabel = "#${booking.id} - ${booking.hikerName}",
                reason = cleanReason,
                mountainId = booking.mountainId
            )
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal membatalkan pemesanan.", e))
        }
    }

    suspend fun expireBookingIfOverdue(
        booking: Booking,
        nowMs: Long = System.currentTimeMillis()
    ): Boolean {
        if (booking.id.isBlank() || booking.isDeleted || !booking.isPaymentExpired(nowMs)) return false
        val firestoreDb = db
        return if (firestoreDb != null) {
            try {
                BookingRepository.expireBookingInFirestore(firestoreDb, booking, nowMs)
            } catch (_: Throwable) {
                false
            }
        } else {
            BookingRepository.markBookingExpiredInMemory(booking.id, nowMs).also {
                if (it) bumpBookingsRevision()
            }
        }
    }

    fun completeBookingByAdmin(booking: Booking): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireOperationalStaff(booking.mountainId)
            val now = System.currentTimeMillis()
            val firestoreDb = db
            if (firestoreDb != null) {
                firestoreDb.collection("bookings").document(booking.id).update(
                    mapOf(
                        "bookingStatus" to "completed",
                        "checkInStatus" to "checked_out",
                        "checkedOutAt" to now,
                        "checkedOutBy" to actor.uid,
                        "completedAt" to now,
                        "updatedAt" to now
                    )
                ).await()

                try {
                    val linkedTickets = firestoreDb.collection("tickets")
                        .whereEqualTo("bookingId", booking.id)
                        .get()
                        .await()
                    val ticketUpdates = mapOf(
                        "ticketStatus" to "completed",
                        "checkedOutAt" to now,
                        "checkedOutBy" to actor.uid,
                        "checkedOutByName" to actor.fullName,
                        "updatedAt" to now
                    )
                    for (doc in linkedTickets.documents) {
                        doc.reference.update(ticketUpdates).await()
                    }
                    val legacyTicketRef = firestoreDb.collection("tickets").document("tkt_${booking.id}")
                    if (legacyTicketRef.get().await().exists()) {
                        legacyTicketRef.update(ticketUpdates).await()
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                }
            }

            synchronized(BookingRepository.demoBookings) {
                val idx = BookingRepository.demoBookings.indexOfFirst { it.id == booking.id }
                if (idx != -1) {
                    BookingRepository.demoBookings[idx] = BookingRepository.demoBookings[idx].copy(
                        bookingStatus = "completed",
                        checkInStatus = "checked_out",
                        checkedOutAt = now,
                        checkedOutBy = actor.uid,
                        completedAt = now,
                        updatedAt = now
                    )
                }
            }
            synchronized(PaymentRepository.demoTickets) {
                PaymentRepository.demoTickets.forEachIndexed { idx, tkt ->
                    if (tkt.bookingId == booking.id || tkt.id == "tkt_${booking.id}") {
                        PaymentRepository.demoTickets[idx] = tkt.copy(
                            ticketStatus = "completed",
                            checkedOutAt = now,
                            checkedOutBy = actor.uid,
                            checkedOutByName = actor.fullName,
                            updatedAt = now
                        )
                    }
                }
            }
            bumpBookingsRevision()
            recordAuditLog(
                actor = actor,
                action = "COMPLETE_BOOKING",
                targetType = "booking",
                targetId = booking.id,
                targetLabel = "#${booking.id} - ${booking.hikerName}",
                reason = if (actor.isAdmin) "Pendakian ditandai selesai oleh admin" else "Pendakian ditandai selesai oleh pengelola basecamp",
                mountainId = booking.mountainId
            )
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menandai pendakian selesai.", e))
        }
    }

    // ==========================================
    // USER ACCOUNT MANAGEMENT & MONITORING
    // ==========================================

    fun getAllUsersAdmin(): Flow<Resource<List<UserProfile>>> = callbackFlow {
        trySend(Resource.Loading)
        try {
            requireActiveAdmin()
        } catch (e: SecurityException) {
            trySend(Resource.Error(e.message ?: "Akses ditolak.", e))
            close()
            return@callbackFlow
        }
        val firestoreDb = db
        if (firestoreDb == null) {
            AuthRepository.demoProfileRevision.collect {
                val users = synchronized(AuthRepository.demoProfiles) {
                    AuthRepository.demoProfiles.values
                        .sortedWith(
                            compareBy<UserProfile> { it.isAccountDeleted }
                                .thenByDescending { it.isAccountBanned }
                                .thenByDescending { it.createdAt }
                        )
                }
                trySend(Resource.Success(users))
            }
            return@callbackFlow
        }

        try {
            auth?.currentUser?.getIdToken(true)?.await()
        } catch (_: Exception) {}

        val listener = firestoreDb.collection("users").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error("Gagal memuat daftar pengguna: ${error.localizedMessage}"))
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { AuthRepository.parseUserProfileSnapshot(it) }
                ?: emptyList()
            synchronized(AuthRepository.demoProfiles) {
                list.forEach { AuthRepository.demoProfiles[it.uid] = it }
            }
            val sorted = list.sortedWith(
                compareBy<UserProfile> { it.isAccountDeleted }
                    .thenByDescending { it.isAccountBanned }
                    .thenByDescending { it.createdAt }
            )
            trySend(Resource.Success(sorted))
        }
        awaitClose { listener.remove() }
    }

    fun getUserByIdAdmin(userId: String): Flow<Resource<UserProfile>> = callbackFlow {
        trySend(Resource.Loading)
        try {
            requireActiveAdmin()
        } catch (e: SecurityException) {
            trySend(Resource.Error(e.message ?: "Akses ditolak.", e))
            close()
            return@callbackFlow
        }
        val firestoreDb = db
        if (firestoreDb == null) {
            AuthRepository.demoProfileRevision.collect {
                val found = synchronized(AuthRepository.demoProfiles) { AuthRepository.demoProfiles[userId] }
                if (found != null) trySend(Resource.Success(found))
                else trySend(Resource.Error("Akun pengguna tidak ditemukan."))
            }
            return@callbackFlow
        }

        val listener = firestoreDb.collection("users").document(userId)
            .addSnapshotListener { doc, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat detail akun: ${error.localizedMessage}"))
                    return@addSnapshotListener
                }
                if (doc != null && doc.exists()) {
                    val user = AuthRepository.parseUserProfileSnapshot(doc)
                    if (user != null) {
                        synchronized(AuthRepository.demoProfiles) { AuthRepository.demoProfiles[user.uid] = user }
                        trySend(Resource.Success(user))
                    } else {
                        trySend(Resource.Error("Format data akun pengguna tidak valid."))
                    }
                } else {
                    trySend(Resource.Error("Akun pengguna tidak ditemukan."))
                }
            }
        awaitClose { listener.remove() }
    }

    fun getBookingsForUserAdmin(userId: String): Flow<Resource<List<Booking>>> = callbackFlow {
        trySend(Resource.Loading)
        try {
            requireActiveAdmin()
        } catch (e: SecurityException) {
            trySend(Resource.Error(e.message ?: "Akses ditolak.", e))
            close()
            return@callbackFlow
        }
        val firestoreDb = db
        if (firestoreDb == null) {
            bookingsRevision.collect {
                val list = synchronized(BookingRepository.demoBookings) {
                    BookingRepository.demoBookings
                        .filter { !it.isDeleted && it.userId == userId }
                        .sortedByDescending { it.createdAt }
                }
                trySend(Resource.Success(list))
            }
            return@callbackFlow
        }

        val listener = firestoreDb.collection("bookings")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat riwayat booking pengguna: ${error.localizedMessage}"))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { parseBookingDoc(it) }
                    ?.filter { !it.isDeleted }
                    ?.sortedByDescending { it.createdAt }
                    ?: emptyList()
                trySend(Resource.Success(list))
            }
        awaitClose { listener.remove() }
    }

    fun banUser(targetUser: UserProfile, reason: String): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            if (targetUser.uid == actor.uid) {
                emit(Resource.Error("Anda tidak dapat membanned akun Anda sendiri."))
                return@flow
            }
            if (targetUser.isAccountDeleted) {
                emit(Resource.Error("Akun ini telah dihapus dan tidak dapat dibanned."))
                return@flow
            }
            val cleanReason = reason.trim().ifBlank { "Melanggar ketentuan penggunaan GoSummit" }
            val now = System.currentTimeMillis()

            val firestoreDb = db
            if (firestoreDb != null) {
                firestoreDb.collection("users").document(targetUser.uid).update(
                    mapOf(
                        "accountStatus" to "banned",
                        "isBanned" to true,
                        "banReason" to cleanReason,
                        "bannedAt" to now,
                        "bannedBy" to actor.uid,
                        "updatedAt" to now
                    )
                ).await()
            }

            val updated = targetUser.copy(
                accountStatus = "banned",
                isBanned = true,
                banReason = cleanReason,
                bannedAt = now,
                bannedBy = actor.uid,
                updatedAt = now
            )
            AuthRepository.notifyDemoProfileChanged(updated)
            recordAuditLog(
                actor = actor,
                action = "BAN_USER",
                targetType = "user",
                targetId = targetUser.uid,
                targetLabel = "${targetUser.fullName.ifBlank { "Pendaki" }} (${targetUser.email})",
                reason = cleanReason
            )
            emit(Resource.Success(updated))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal membanned akun pengguna.", e))
        }
    }

    fun unbanUser(
        targetUser: UserProfile,
        reason: String = "Ban dicabut oleh administrator"
    ): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            if (targetUser.isAccountDeleted) {
                emit(Resource.Error("Akun yang sudah dihapus tidak dapat diaktifkan kembali."))
                return@flow
            }
            val now = System.currentTimeMillis()
            val cleanReason = reason.trim().ifBlank { "Ban dicabut oleh administrator" }

            val firestoreDb = db
            if (firestoreDb != null) {
                firestoreDb.collection("users").document(targetUser.uid).update(
                    mapOf(
                        "accountStatus" to "active",
                        "isBanned" to false,
                        "banReason" to "",
                        "bannedAt" to 0L,
                        "bannedBy" to "",
                        "updatedAt" to now
                    )
                ).await()
            }

            val updated = targetUser.copy(
                accountStatus = "active",
                isBanned = false,
                banReason = "",
                bannedAt = 0L,
                bannedBy = "",
                updatedAt = now
            )
            AuthRepository.notifyDemoProfileChanged(updated)
            recordAuditLog(
                actor = actor,
                action = "UNBAN_USER",
                targetType = "user",
                targetId = targetUser.uid,
                targetLabel = "${targetUser.fullName.ifBlank { "Pendaki" }} (${targetUser.email})",
                reason = cleanReason
            )
            emit(Resource.Success(updated))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal mencabut ban akun pengguna.", e))
        }
    }

    /**
     * Assign or revoke basecamp_manager role and managed mountain scope (Admin-only).
     */
    fun assignUserRoleAndBasecamp(
        targetUser: UserProfile,
        newRole: String,
        managedMountainIds: List<String>,
        reason: String = ""
    ): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            if (targetUser.uid == actor.uid) {
                emit(Resource.Error("Anda tidak dapat mengubah peran akun Anda sendiri."))
                return@flow
            }
            if (targetUser.isAccountDeleted || targetUser.isAccountBanned) {
                emit(Resource.Error("Akun yang dibanned atau dihapus tidak dapat diubah perannya."))
                return@flow
            }
            val normalizedRole = newRole.trim().lowercase()
            if (normalizedRole != "user" && normalizedRole != "basecamp_manager") {
                emit(Resource.Error("Peran target tidak valid. Pilih Pendaki atau Pengelola Basecamp."))
                return@flow
            }
            if (targetUser.isAdmin) {
                emit(Resource.Error("Peran akun administrator pusat tidak dapat diubah dari panel ini."))
                return@flow
            }

            val cleanMountainIds = if (normalizedRole == "basecamp_manager") {
                managedMountainIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
            } else {
                emptyList()
            }
            if (normalizedRole == "basecamp_manager" && cleanMountainIds.isEmpty()) {
                emit(Resource.Error("Pilih minimal satu gunung untuk ditugaskan ke Pengelola Basecamp."))
                return@flow
            }

            val now = System.currentTimeMillis()
            val cleanReason = reason.trim().ifBlank {
                if (normalizedRole == "basecamp_manager") {
                    "Ditugaskan sebagai Pengelola Basecamp (${cleanMountainIds.joinToString(", ")})"
                } else {
                    "Akses Pengelola Basecamp dicabut dan dikembalikan ke Pendaki"
                }
            }

            val firestoreDb = db
            if (firestoreDb != null) {
                firestoreDb.collection("users").document(targetUser.uid).update(
                    mapOf(
                        "role" to normalizedRole,
                        "managedMountainIds" to cleanMountainIds,
                        "updatedAt" to now
                    )
                ).await()
            }

            val updated = targetUser.copy(
                role = normalizedRole,
                managedMountainIds = cleanMountainIds,
                updatedAt = now
            )
            AuthRepository.notifyDemoProfileChanged(updated)
            recordAuditLog(
                actor = actor,
                action = if (normalizedRole == "basecamp_manager") "ASSIGN_BASECAMP_ROLE" else "REVOKE_BASECAMP_ROLE",
                targetType = "user",
                targetId = targetUser.uid,
                targetLabel = "${targetUser.fullName.ifBlank { "Pendaki" }} (${targetUser.email})",
                reason = cleanReason,
                mountainId = cleanMountainIds.firstOrNull().orEmpty(),
                metadata = mapOf(
                    "role" to normalizedRole,
                    "managedMountainIds" to cleanMountainIds.joinToString(",")
                )
            )
            emit(Resource.Success(updated))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal memperbarui peran pengguna.", e))
        }
    }

    // ==========================================
    // QR TICKET VERIFICATION (CHECK-IN & CHECK-OUT)
    // ==========================================

    fun lookupTicketByQrPayload(rawPayload: String): Flow<Resource<TicketVerificationLookup>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireOperationalStaff()
            val payload = rawPayload.trim()
            if (payload.isBlank()) {
                emit(Resource.Error("Kode QR atau kode tiket tidak boleh kosong."))
                return@flow
            }

            val firestoreDb = db
            var matchedTicket: Ticket? = null
            var matchedBooking: Booking? = null

            if (firestoreDb != null) {
                if (actor.isAdmin) {
                    val byHash = firestoreDb.collection("tickets")
                        .whereEqualTo("qrTokenHash", payload)
                        .get()
                        .await()
                        .documents.firstOrNull()?.let { parseTicketDoc(it) }
                    matchedTicket = byHash
                        ?: firestoreDb.collection("tickets")
                            .whereEqualTo("ticketCode", payload.uppercase())
                            .get()
                            .await()
                            .documents.firstOrNull()?.let { parseTicketDoc(it) }
                        ?: firestoreDb.collection("tickets")
                            .document(payload)
                            .get()
                            .await()
                            .takeIf { it.exists() }?.let { parseTicketDoc(it) }
                } else {
                    val chunks = actor.managedMountainIds.toList().chunked(10)
                    for (chunk in chunks) {
                        val hashQuery = if (chunk.size == 1) {
                            firestoreDb.collection("tickets")
                                .whereEqualTo("mountainId", chunk.first())
                                .whereEqualTo("qrTokenHash", payload)
                        } else {
                            firestoreDb.collection("tickets")
                                .whereIn("mountainId", chunk)
                                .whereEqualTo("qrTokenHash", payload)
                        }
                        matchedTicket = hashQuery.get().await().documents.firstOrNull()?.let { parseTicketDoc(it) }
                        if (matchedTicket != null) break

                        val codeQuery = if (chunk.size == 1) {
                            firestoreDb.collection("tickets")
                                .whereEqualTo("mountainId", chunk.first())
                                .whereEqualTo("ticketCode", payload.uppercase())
                        } else {
                            firestoreDb.collection("tickets")
                                .whereIn("mountainId", chunk)
                                .whereEqualTo("ticketCode", payload.uppercase())
                        }
                        matchedTicket = codeQuery.get().await().documents.firstOrNull()?.let { parseTicketDoc(it) }
                        if (matchedTicket != null) break
                    }
                    if (matchedTicket == null && !payload.contains("/")) {
                        val directDoc = runCatching {
                            firestoreDb.collection("tickets").document(payload).get().await()
                        }.getOrNull()
                        if (directDoc != null && directDoc.exists()) {
                            val parsed = parseTicketDoc(directDoc)
                            if (parsed != null && actor.scope.allowsMountain(parsed.mountainId)) {
                                matchedTicket = parsed
                            }
                        }
                    }
                }

                val tkt = matchedTicket
                if (tkt != null && tkt.bookingId.isNotBlank()) {
                    val bDoc = runCatching {
                        firestoreDb.collection("bookings").document(tkt.bookingId).get().await()
                    }.getOrNull()
                    if (bDoc != null && bDoc.exists()) {
                        matchedBooking = parseBookingDoc(bDoc)
                    }
                }
            } else {
                matchedTicket = synchronized(PaymentRepository.demoTickets) {
                    PaymentRepository.demoTickets.firstOrNull {
                        !it.isDeleted && (
                            it.qrTokenHash.equals(payload, ignoreCase = true) ||
                                it.ticketCode.equals(payload, ignoreCase = true) ||
                                it.id.equals(payload, ignoreCase = true)
                            )
                    }
                }
                val tkt = matchedTicket
                if (tkt != null && tkt.bookingId.isNotBlank()) {
                    matchedBooking = synchronized(BookingRepository.demoBookings) {
                        BookingRepository.demoBookings.firstOrNull { !it.isDeleted && it.id == tkt.bookingId }
                    }
                }
            }

            val foundTicket = matchedTicket
            if (foundTicket == null || foundTicket.isDeleted) {
                val msg = if (actor.isAdmin) {
                    "Tiket tidak ditemukan. Pastikan QR Code atau kode SIMAKSI benar."
                } else {
                    "Tiket tidak ditemukan di wilayah gunung yang Anda kelola, atau kode QR tidak valid."
                }
                emit(Resource.Error(msg))
                return@flow
            }

            val isAllowed = actor.scope.allowsMountain(foundTicket.mountainId)
            val today = adminToday()
            val parsedDate = parseAdminScheduleDate(foundTicket.climbingDate)
            val dateWarning = when {
                parsedDate == null -> null
                parsedDate.isBefore(today) -> "Tanggal pendakian tiket (${foundTicket.climbingDate}) sudah lewat dari hari ini."
                parsedDate.isAfter(today) -> "Tanggal pendakian tiket (${foundTicket.climbingDate}) belum tiba (bukan hari ini)."
                else -> null
            }

            emit(
                Resource.Success(
                    TicketVerificationLookup(
                        ticket = foundTicket,
                        booking = matchedBooking,
                        isAllowedInScope = isAllowed,
                        isDateMismatchWarning = dateWarning != null,
                        dateWarningMessage = dateWarning
                    )
                )
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal memverifikasi kode QR tiket.", e))
        }
    }

    fun checkInTicket(
        ticket: Ticket,
        verifiedPaxCount: Int = ticket.ticketQuantity
    ): Flow<Resource<Ticket>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireOperationalStaff(ticket.mountainId)
            val now = System.currentTimeMillis()
            val safePax = verifiedPaxCount.coerceIn(1, ticket.ticketQuantity.coerceAtLeast(1))
            val firestoreDb = db

            if (firestoreDb != null) {
                firestoreDb.runTransaction { transaction ->
                    val ticketRef = firestoreDb.collection("tickets").document(ticket.id)
                    val ticketSnap = transaction.get(ticketRef)
                    if (!ticketSnap.exists()) throw Exception("Dokumen tiket tidak ditemukan.")
                    if (ticketSnap.getBoolean("isDeleted") == true) throw Exception("Tiket ini telah dihapus.")

                    val dbMountainId = ticketSnap.getString("mountainId") ?: ticket.mountainId
                    if (!actor.scope.allowsMountain(dbMountainId)) {
                        throw SecurityException("Akses ditolak: Tiket ini berada di luar wilayah kelola basecamp Anda.")
                    }

                    val currentStatus = ticketSnap.getString("ticketStatus").orEmpty().ifBlank { "valid" }
                    when (currentStatus.lowercase()) {
                        "used" -> throw Exception("Tiket ini sudah digunakan untuk check-in sebelumnya.")
                        "completed" -> throw Exception("Pendakian untuk tiket ini sudah selesai (check-out).")
                        "cancelled" -> throw Exception("Tiket ini telah dibatalkan dan tidak dapat digunakan.")
                        "valid" -> Unit
                        else -> throw Exception("Status tiket ($currentStatus) tidak valid untuk check-in.")
                    }

                    val bookingId = ticketSnap.getString("bookingId").orEmpty().ifBlank { ticket.bookingId }
                    val bookingRef = if (bookingId.isNotBlank()) {
                        firestoreDb.collection("bookings").document(bookingId)
                    } else null
                    val bookingSnap = if (bookingRef != null) transaction.get(bookingRef) else null
                    if (bookingSnap != null && bookingSnap.exists()) {
                        val bStatus = bookingSnap.getString("bookingStatus").orEmpty()
                        if (bStatus == "cancelled" || bStatus == "expired") {
                            throw Exception("Booking terkait tiket ini sudah $bStatus.")
                        }
                    }

                    transaction.update(
                        ticketRef,
                        mapOf(
                            "ticketStatus" to "used",
                            "checkedInAt" to now,
                            "checkedInBy" to actor.uid,
                            "checkedInByName" to actor.fullName,
                            "verifiedPaxCount" to safePax,
                            "updatedAt" to now
                        )
                    )

                    if (bookingRef != null && bookingSnap != null && bookingSnap.exists()) {
                        transaction.update(
                            bookingRef,
                            mapOf(
                                "checkInStatus" to "checked_in",
                                "checkedInAt" to now,
                                "checkedInBy" to actor.uid,
                                "updatedAt" to now
                            )
                        )
                    }
                }.await()
            } else {
                synchronized(PaymentRepository.demoTickets) {
                    val idx = PaymentRepository.demoTickets.indexOfFirst { it.id == ticket.id }
                    val live = if (idx != -1) PaymentRepository.demoTickets[idx] else ticket
                    if (live.isDeleted) throw Exception("Tiket ini telah dihapus.")
                    if (!actor.scope.allowsMountain(live.mountainId)) {
                        throw SecurityException("Akses ditolak: Tiket ini berada di luar wilayah kelola basecamp Anda.")
                    }
                    when (live.ticketStatus.lowercase().ifBlank { "valid" }) {
                        "used" -> throw Exception("Tiket ini sudah digunakan untuk check-in sebelumnya.")
                        "completed" -> throw Exception("Pendakian untuk tiket ini sudah selesai (check-out).")
                        "cancelled" -> throw Exception("Tiket ini telah dibatalkan dan tidak dapat digunakan.")
                        "valid" -> Unit
                        else -> throw Exception("Status tiket tidak valid untuk check-in.")
                    }
                }
            }

            val updatedTicket = ticket.copy(
                ticketStatus = "used",
                checkedInAt = now,
                checkedInBy = actor.uid,
                checkedInByName = actor.fullName,
                verifiedPaxCount = safePax,
                updatedAt = now
            )
            synchronized(PaymentRepository.demoTickets) {
                val idx = PaymentRepository.demoTickets.indexOfFirst { it.id == ticket.id }
                if (idx != -1) PaymentRepository.demoTickets[idx] = updatedTicket
            }
            synchronized(BookingRepository.demoBookings) {
                val bIdx = BookingRepository.demoBookings.indexOfFirst { it.id == ticket.bookingId }
                if (bIdx != -1) {
                    BookingRepository.demoBookings[bIdx] = BookingRepository.demoBookings[bIdx].copy(
                        checkInStatus = "checked_in",
                        checkedInAt = now,
                        checkedInBy = actor.uid,
                        updatedAt = now
                    )
                }
            }
            bumpBookingsRevision()
            recordAuditLog(
                actor = actor,
                action = "CHECKIN_TICKET",
                targetType = "ticket",
                targetId = ticket.id,
                targetLabel = "${ticket.ticketCode.ifBlank { ticket.id }} - ${ticket.hikerName}",
                reason = "Verifikasi QR check-in pendakian ($safePax/${ticket.ticketQuantity} pendaki)",
                mountainId = ticket.mountainId,
                metadata = mapOf(
                    "bookingId" to ticket.bookingId,
                    "verifiedPaxCount" to safePax.toString()
                )
            )
            emit(Resource.Success(updatedTicket))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal memproses check-in tiket.", e))
        }
    }

    fun checkOutTicket(ticket: Ticket): Flow<Resource<Ticket>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireOperationalStaff(ticket.mountainId)
            val now = System.currentTimeMillis()
            val firestoreDb = db

            if (firestoreDb != null) {
                firestoreDb.runTransaction { transaction ->
                    val ticketRef = firestoreDb.collection("tickets").document(ticket.id)
                    val ticketSnap = transaction.get(ticketRef)
                    if (!ticketSnap.exists()) throw Exception("Dokumen tiket tidak ditemukan.")
                    if (ticketSnap.getBoolean("isDeleted") == true) throw Exception("Tiket ini telah dihapus.")

                    val dbMountainId = ticketSnap.getString("mountainId") ?: ticket.mountainId
                    if (!actor.scope.allowsMountain(dbMountainId)) {
                        throw SecurityException("Akses ditolak: Tiket ini berada di luar wilayah kelola basecamp Anda.")
                    }

                    val currentStatus = ticketSnap.getString("ticketStatus").orEmpty().ifBlank { "valid" }
                    when (currentStatus.lowercase()) {
                        "valid" -> throw Exception("Pendaki belum melakukan check-in saat naik.")
                        "completed" -> throw Exception("Tiket ini sudah selesai (check-out) sebelumnya.")
                        "cancelled" -> throw Exception("Tiket ini telah dibatalkan.")
                        "used" -> Unit
                        else -> throw Exception("Status tiket ($currentStatus) tidak valid untuk check-out.")
                    }

                    val bookingId = ticketSnap.getString("bookingId").orEmpty().ifBlank { ticket.bookingId }
                    val bookingRef = if (bookingId.isNotBlank()) {
                        firestoreDb.collection("bookings").document(bookingId)
                    } else null
                    val bookingSnap = if (bookingRef != null) transaction.get(bookingRef) else null

                    transaction.update(
                        ticketRef,
                        mapOf(
                            "ticketStatus" to "completed",
                            "checkedOutAt" to now,
                            "checkedOutBy" to actor.uid,
                            "checkedOutByName" to actor.fullName,
                            "updatedAt" to now
                        )
                    )

                    if (bookingRef != null && bookingSnap != null && bookingSnap.exists()) {
                        transaction.update(
                            bookingRef,
                            mapOf(
                                "bookingStatus" to "completed",
                                "checkInStatus" to "checked_out",
                                "checkedOutAt" to now,
                                "checkedOutBy" to actor.uid,
                                "completedAt" to now,
                                "updatedAt" to now
                            )
                        )
                    }
                }.await()
            } else {
                synchronized(PaymentRepository.demoTickets) {
                    val idx = PaymentRepository.demoTickets.indexOfFirst { it.id == ticket.id }
                    val live = if (idx != -1) PaymentRepository.demoTickets[idx] else ticket
                    if (live.isDeleted) throw Exception("Tiket ini telah dihapus.")
                    if (!actor.scope.allowsMountain(live.mountainId)) {
                        throw SecurityException("Akses ditolak: Tiket ini berada di luar wilayah kelola basecamp Anda.")
                    }
                    when (live.ticketStatus.lowercase().ifBlank { "valid" }) {
                        "valid" -> throw Exception("Pendaki belum melakukan check-in saat naik.")
                        "completed" -> throw Exception("Tiket ini sudah selesai (check-out) sebelumnya.")
                        "cancelled" -> throw Exception("Tiket ini telah dibatalkan.")
                        "used" -> Unit
                        else -> throw Exception("Status tiket tidak valid untuk check-out.")
                    }
                }
            }

            val updatedTicket = ticket.copy(
                ticketStatus = "completed",
                checkedOutAt = now,
                checkedOutBy = actor.uid,
                checkedOutByName = actor.fullName,
                updatedAt = now
            )
            synchronized(PaymentRepository.demoTickets) {
                val idx = PaymentRepository.demoTickets.indexOfFirst { it.id == ticket.id }
                if (idx != -1) PaymentRepository.demoTickets[idx] = updatedTicket
            }
            synchronized(BookingRepository.demoBookings) {
                val bIdx = BookingRepository.demoBookings.indexOfFirst { it.id == ticket.bookingId }
                if (bIdx != -1) {
                    BookingRepository.demoBookings[bIdx] = BookingRepository.demoBookings[bIdx].copy(
                        bookingStatus = "completed",
                        checkInStatus = "checked_out",
                        checkedOutAt = now,
                        checkedOutBy = actor.uid,
                        completedAt = now,
                        updatedAt = now
                    )
                }
            }
            bumpBookingsRevision()
            recordAuditLog(
                actor = actor,
                action = "CHECKOUT_TICKET",
                targetType = "ticket",
                targetId = ticket.id,
                targetLabel = "${ticket.ticketCode.ifBlank { ticket.id }} - ${ticket.hikerName}",
                reason = "Verifikasi QR check-out pendakian selesai",
                mountainId = ticket.mountainId,
                metadata = mapOf("bookingId" to ticket.bookingId)
            )
            emit(Resource.Success(updatedTicket))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal memproses check-out tiket.", e))
        }
    }

    suspend fun inspectUserDeletion(userId: String): Resource<UserDeleteImpact> {
        return try {
            requireActiveAdmin()
            val now = System.currentTimeMillis()
            val firestoreDb = db
            val bookings = if (firestoreDb != null) {
                val snap = firestoreDb.collection("bookings")
                    .whereEqualTo("userId", userId)
                    .get()
                    .await()
                snap.documents.mapNotNull { parseBookingDoc(it) }.filter { !it.isDeleted }
            } else {
                synchronized(BookingRepository.demoBookings) {
                    BookingRepository.demoBookings.filter { !it.isDeleted && it.userId == userId }
                }
            }

            var pending = 0
            var confirmed = 0
            var completed = 0
            var cancelledOrExpired = 0
            var quotaToRelease = 0

            bookings.forEach { b ->
                val eff = b.resolveEffectiveStatus(now)
                when {
                    b.bookingStatus == "pending_payment" && eff == "pending_payment" -> {
                        pending++
                        quotaToRelease += b.ticketQuantity
                    }
                    b.bookingStatus == "confirmed" -> {
                        confirmed++
                        quotaToRelease += b.ticketQuantity
                    }
                    b.bookingStatus == "completed" -> completed++
                    else -> cancelledOrExpired++
                }
            }

            Resource.Success(
                UserDeleteImpact(
                    userId = userId,
                    totalBookings = bookings.size,
                    activePendingCount = pending,
                    activeConfirmedCount = confirmed,
                    completedCount = completed,
                    cancelledOrExpiredCount = cancelledOrExpired,
                    totalQuotaToRelease = quotaToRelease
                )
            )
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Resource.Error(e.localizedMessage ?: "Gagal memeriksa dampak penghapusan akun.", e)
        }
    }

    /**
     * Safe user deletion:
     * - Prevents self-deletion by the active admin.
     * - Requires explicit confirmation to cancel active bookings (and atomically rolls back quota + cancels tickets).
     * - Preserves completed/historical booking records for operational & audit integrity.
     * - Converts the user profile to a soft-deleted tombstone & revokes active roles/PII so login & writes remain blocked.
     */
    fun deleteUserSafely(
        targetUser: UserProfile,
        cancelActiveBookings: Boolean,
        reason: String = "Dihapus oleh administrator"
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            if (targetUser.uid == actor.uid) {
                emit(Resource.Error("Anda tidak dapat menghapus akun Anda sendiri."))
                return@flow
            }
            if (targetUser.isAccountDeleted) {
                emit(Resource.Error("Akun ini sudah dihapus sebelumnya."))
                return@flow
            }

            val cleanReason = reason.trim().ifBlank { "Dihapus oleh administrator" }
            val now = System.currentTimeMillis()
            val firestoreDb = db

            val userBookings = if (firestoreDb != null) {
                firestoreDb.collection("bookings")
                    .whereEqualTo("userId", targetUser.uid)
                    .get()
                    .await()
                    .documents
                    .mapNotNull { parseBookingDoc(it) }
                    .filter { !it.isDeleted }
            } else {
                synchronized(BookingRepository.demoBookings) {
                    BookingRepository.demoBookings.filter { !it.isDeleted && it.userId == targetUser.uid }
                }
            }

            val activeBookings = userBookings.filter {
                it.bookingStatus == "pending_payment" || it.bookingStatus == "confirmed"
            }

            if (activeBookings.isNotEmpty() && !cancelActiveBookings) {
                emit(
                    Resource.Error(
                        "Pengguna masih memiliki ${activeBookings.size} booking aktif. Centang konfirmasi pembatalan booking aktif sebelum menghapus akun."
                    )
                )
                return@flow
            }

            val cancellationNote = "Akun pengguna dihapus oleh administrator: $cleanReason"
            var releasedQuota = 0
            for (activeBooking in activeBookings) {
                if (firestoreDb != null) {
                    firestoreDb.runTransaction { transaction ->
                        val bRef = firestoreDb.collection("bookings").document(activeBooking.id)
                        val bSnap = transaction.get(bRef)
                        if (!bSnap.exists()) return@runTransaction
                        val dbStatus = bSnap.getString("bookingStatus") ?: activeBooking.bookingStatus
                        if (dbStatus != "pending_payment" && dbStatus != "confirmed") return@runTransaction

                        val quantity = (bSnap.get("ticketQuantity") as? Number)?.toInt() ?: activeBooking.ticketQuantity
                        val schedId = bSnap.getString("scheduleId") ?: activeBooking.scheduleId
                        val tktRef = firestoreDb.collection("tickets").document("tkt_${activeBooking.id}")
                        val tktSnap = transaction.get(tktRef)
                        val sRef = if (schedId.isNotBlank()) firestoreDb.collection("schedules").document(schedId) else null
                        val sSnap = if (sRef != null) transaction.get(sRef) else null

                        if (sRef != null && sSnap != null && sSnap.exists() && quantity > 0) {
                            val reserved = (sSnap.get("reservedCount") as? Number)?.toInt() ?: 0
                            val confirmed = (sSnap.get("confirmedCount") as? Number)?.toInt() ?: 0
                            val capacity = (sSnap.get("capacity") as? Number)?.toInt() ?: 0
                            val newRes = if (dbStatus == "pending_payment") (reserved - quantity).coerceAtLeast(0) else reserved
                            val newConf = if (dbStatus == "confirmed") (confirmed - quantity).coerceAtLeast(0) else confirmed
                            val remaining = (capacity - newRes - newConf).coerceAtLeast(0)
                            val schedStatus = sSnap.getString("status") ?: "open"
                            val updates = mutableMapOf<String, Any>(
                                "reservedCount" to newRes,
                                "confirmedCount" to newConf,
                                "updatedAt" to now
                            )
                            if (schedStatus == "full" && remaining > 0) updates["status"] = "open"
                            transaction.update(sRef, updates)
                        }

                        transaction.update(
                            bRef,
                            mapOf(
                                "bookingStatus" to "cancelled",
                                "cancellationReason" to cancellationNote,
                                "cancelledAt" to now,
                                "updatedAt" to now
                            )
                        )
                        if (tktSnap.exists()) {
                            transaction.update(tktRef, mapOf("ticketStatus" to "cancelled", "updatedAt" to now))
                        }
                    }.await()

                    try {
                        val linkedTickets = firestoreDb.collection("tickets")
                            .whereEqualTo("bookingId", activeBooking.id)
                            .get()
                            .await()
                        for (doc in linkedTickets.documents) {
                            doc.reference.update(mapOf("ticketStatus" to "cancelled", "updatedAt" to now)).await()
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                    }
                } else {
                    synchronized(demoSchedules) {
                        val sIdx = demoSchedules.indexOfFirst { it.id == activeBooking.scheduleId }
                        if (sIdx != -1) {
                            val sched = demoSchedules[sIdx]
                            val newRes = if (activeBooking.bookingStatus == "pending_payment") {
                                (sched.reservedCount - activeBooking.ticketQuantity).coerceAtLeast(0)
                            } else sched.reservedCount
                            val newConf = if (activeBooking.bookingStatus == "confirmed") {
                                (sched.confirmedCount - activeBooking.ticketQuantity).coerceAtLeast(0)
                            } else sched.confirmedCount
                            val remaining = (sched.capacity - newRes - newConf).coerceAtLeast(0)
                            val newStatus = if (sched.status == "full" && remaining > 0) "open" else sched.status
                            demoSchedules[sIdx] = sched.copy(
                                reservedCount = newRes,
                                confirmedCount = newConf,
                                status = newStatus,
                                updatedAt = now
                            )
                        }
                    }
                }

                releasedQuota += activeBooking.ticketQuantity
                BookingRepository.updateBookingCancelled(activeBooking.id, cancellationNote)
                PaymentRepository.cancelTicketInMemory(activeBooking.id)
            }

            if (firestoreDb != null) {
                firestoreDb.collection("users").document(targetUser.uid).update(
                    mapOf(
                        "role" to "user",
                        "managedMountainIds" to emptyList<String>(),
                        "accountStatus" to "deleted",
                        "isBanned" to true,
                        "banReason" to "Akun telah dihapus: $cleanReason",
                        "isDeleted" to true,
                        "deletedAt" to now,
                        "deletedBy" to actor.uid,
                        "deletionReason" to cleanReason,
                        "phoneNumber" to "",
                        "bio" to "",
                        "instagramUrl" to "",
                        "tiktokUrl" to "",
                        "photoUrl" to "",
                        "bannerUrl" to "",
                        "savedHikers" to emptyList<HikerMember>(),
                        "updatedAt" to now
                    )
                ).await()
            }

            val deletedProfile = targetUser.copy(
                role = "user",
                managedMountainIds = emptyList(),
                accountStatus = "deleted",
                isBanned = true,
                banReason = "Akun telah dihapus: $cleanReason",
                isDeleted = true,
                deletedAt = now,
                deletedBy = actor.uid,
                deletionReason = cleanReason,
                phoneNumber = "",
                bio = "",
                instagramUrl = "",
                tiktokUrl = "",
                photoUrl = "",
                bannerUrl = "",
                savedHikers = emptyList(),
                updatedAt = now
            )
            AuthRepository.notifyDemoProfileChanged(deletedProfile)
            bumpBookingsRevision()
            bumpSchedulesRevision()

            recordAuditLog(
                actor = actor,
                action = "DELETE_USER",
                targetType = "user",
                targetId = targetUser.uid,
                targetLabel = "${targetUser.fullName.ifBlank { "Pendaki" }} (${targetUser.email})",
                reason = cleanReason,
                metadata = mapOf(
                    "cancelledActiveBookings" to activeBookings.size.toString(),
                    "preservedHistoryBookings" to (userBookings.size - activeBookings.size).toString(),
                    "releasedQuota" to releasedQuota.toString()
                )
            )
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal menghapus akun pengguna.", e))
        }
    }

    fun getAdminAuditLogs(limit: Int = 100): Flow<Resource<List<AdminAuditLog>>> = callbackFlow {
        trySend(Resource.Loading)
        try {
            requireActiveAdmin()
        } catch (e: SecurityException) {
            trySend(Resource.Error(e.message ?: "Akses ditolak.", e))
            close()
            return@callbackFlow
        }
        val firestoreDb = db
        if (firestoreDb == null) {
            auditRevision.collect {
                val logs = synchronized(demoAuditLogs) { demoAuditLogs.take(limit) }
                trySend(Resource.Success(logs))
            }
            return@callbackFlow
        }

        val listener = firestoreDb.collection("admin_audit_logs")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Gagal memuat audit log admin: ${error.localizedMessage}"))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    runCatching { doc.toObject(AdminAuditLog::class.java)?.copy(id = doc.id) }.getOrNull()
                }?.sortedByDescending { it.createdAt }?.take(limit) ?: emptyList()
                trySend(Resource.Success(list))
            }
        awaitClose { listener.remove() }
    }

    /**
     * Seed initial sample data into Firestore
     */
    fun seedDefaultData(): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        try {
            val actor = requireActiveAdmin()
            val sampleMountains = listOf(
                Mountain(
                    id = "sumbing",
                    name = "Gunung Sumbing",
                    slug = "gunung-sumbing",
                    location = "Wonosobo, Jawa Tengah",
                    province = "Jawa Tengah",
                    description = "Gunung Sumbing adalah gunung tertinggi kedua di Jawa Tengah dengan ketinggian 3.371 mdpl.",
                    elevationMeters = 3371,
                    difficulty = "Sedang",
                    images = listOf("https://images.unsplash.com/photo-1519681393784-d120267933ba?w=800"),
                    requirements = listOf("Surat Keterangan Sehat dari Dokter (wajib)", "Kartu Identitas Diri (KTP/SIM/Paspor)"),
                    safetyInformation = "Waspadai perubahan cuaca ekstrem di sekitar Puncak Rajawali.",
                    status = "active",
                    isRecommended = true,
                    isPopular = true
                ),
                Mountain(
                    id = "rinjani",
                    name = "Gunung Rinjani",
                    slug = "gunung-rinjani",
                    location = "Lombok, Nusa Tenggara Barat",
                    province = "Nusa Tenggara Barat",
                    description = "Gunung Rinjani adalah gunung berapi kedua tertinggi di Indonesia dengan ketinggian 3.726 mdpl.",
                    elevationMeters = 3726,
                    difficulty = "Sangat Sulit",
                    images = listOf("https://images.unsplash.com/photo-1589556264800-08ae9e129a8c?w=800"),
                    requirements = listOf("Surat Keterangan Sehat dari Dokter (wajib)", "Kartu Identitas Diri"),
                    safetyInformation = "Suhu puncak dapat mencapai 3°C - 7°C.",
                    status = "active",
                    isRecommended = true,
                    isPopular = true
                )
            )

            for (m in sampleMountains) {
                synchronized(demoMountains) {
                    demoMountains.removeAll { it.id == m.id }
                    demoMountains.add(m)
                }
                db?.collection("mountains")?.document(m.id)?.set(m)?.await()
            }

            val sampleSchedules = listOf(
                Schedule(
                    id = "sched_sumbing_1",
                    mountainId = "sumbing",
                    startDate = "15 Mei 2026",
                    endDate = "17 Mei 2026",
                    price = 150000.0,
                    capacity = 60,
                    reservedCount = 12,
                    confirmedCount = 20,
                    status = "open",
                    bookingDeadline = "13 Mei 2026"
                ),
                Schedule(
                    id = "sched_rinjani_1",
                    mountainId = "rinjani",
                    startDate = "01 Juni 2026",
                    endDate = "04 Juni 2026",
                    price = 350000.0,
                    capacity = 45,
                    reservedCount = 10,
                    confirmedCount = 25,
                    status = "open",
                    bookingDeadline = "28 Mei 2026"
                )
            )

            for (s in sampleSchedules) {
                synchronized(demoSchedules) {
                    demoSchedules.removeAll { it.id == s.id }
                    demoSchedules.add(s)
                }
                db?.collection("schedules")?.document(s.id)?.set(s)?.await()
            }

            bumpMountainsRevision()
            bumpSchedulesRevision()
            recordAuditLog(
                actor = actor,
                action = "SEED_DEFAULT_DATA",
                targetType = "system",
                targetId = "seed",
                targetLabel = "Sumbing & Rinjani",
                reason = "Inisialisasi data awal oleh admin"
            )
            emit(Resource.Success("Data awal berhasil disinkronisasi ke Firestore."))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.localizedMessage ?: "Gagal seeding data.", e))
        }
    }

    private fun parseScheduleDoc(doc: DocumentSnapshot): Schedule? {
        return try {
            val data = doc.data ?: return null
            val isDeletedFlag = (data["isDeleted"] as? Boolean) ?: (data["deleted"] as? Boolean) ?: false
            val obj = runCatching { doc.toObject(Schedule::class.java) }.getOrNull()
            (obj ?: Schedule()).copy(
                id = doc.id,
                isDeleted = obj?.isDeleted == true || isDeletedFlag,
                deletedAt = (data["deletedAt"] as? Number)?.toLong() ?: obj?.deletedAt ?: 0L,
                deletedBy = data["deletedBy"]?.toString() ?: obj?.deletedBy ?: "",
                deletionReason = data["deletionReason"]?.toString() ?: obj?.deletionReason ?: ""
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun parseMountainDoc(doc: DocumentSnapshot): Mountain? {
        try {
            val data = doc.data ?: return null
            val name = data["name"]?.toString() ?: return null
            if (name.isEmpty()) return null

            val location = data["location"]?.toString() ?: ""
            val province = data["province"]?.toString() ?: ""
            val description = data["description"]?.toString() ?: ""
            val difficulty = data["difficulty"]?.toString() ?: "Sedang"
            val status = data["status"]?.toString() ?: "active"
            val slug = data["slug"]?.toString() ?: ""

            val elevation = (data["elevationMeters"] as? Number)?.toInt()
                ?: (data["elevation"] as? Number)?.toInt()
                ?: (data["ketinggian"] as? Number)?.toInt()
                ?: 0

            val isRec = (data["isRecommended"] as? Boolean)
                ?: (data["is_recommended"] as? Boolean)
                ?: false

            val isPop = (data["isPopular"] as? Boolean)
                ?: (data["is_popular"] as? Boolean)
                ?: false

            val isDeletedFlag = (data["isDeleted"] as? Boolean)
                ?: (data["deleted"] as? Boolean)
                ?: false

            val imageList = when (val imgVal = data["images"] ?: data["image"] ?: data["foto"]) {
                is List<*> -> imgVal.mapNotNull { it?.toString() }
                is String -> if (imgVal.isNotEmpty()) listOf(imgVal) else emptyList()
                else -> emptyList()
            }

            val reqList = when (val reqVal = data["requirements"] ?: data["regulasi"]) {
                is List<*> -> reqVal.mapNotNull { it?.toString() }
                else -> emptyList()
            }

            val createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
            val updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: System.currentTimeMillis()

            return Mountain(
                id = doc.id,
                name = name,
                slug = slug,
                location = location,
                province = province,
                locationUrl = data["locationUrl"]?.toString() ?: data["location_url"]?.toString() ?: data["mapUrl"]?.toString() ?: "",
                basecampLatitude = (data["basecampLatitude"] as? Number)?.toDouble(),
                basecampLongitude = (data["basecampLongitude"] as? Number)?.toDouble(),
                basecampElevation = (data["basecampElevation"] as? Number)?.toDouble(),
                summitLatitude = (data["summitLatitude"] as? Number)?.toDouble(),
                summitLongitude = (data["summitLongitude"] as? Number)?.toDouble(),
                description = description,
                elevationMeters = elevation,
                difficulty = difficulty,
                images = imageList,
                requirements = reqList,
                safetyInformation = data["safetyInformation"]?.toString() ?: data["safety_information"]?.toString() ?: "",
                status = status,
                isRecommended = isRec,
                isPopular = isPop,
                isDeleted = isDeletedFlag,
                deletedAt = (data["deletedAt"] as? Number)?.toLong() ?: 0L,
                deletedBy = data["deletedBy"]?.toString() ?: "",
                deletionReason = data["deletionReason"]?.toString() ?: "",
                createdAt = createdAt,
                updatedAt = updatedAt
            )
        } catch (_: Exception) {
            return null
        }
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
                emergencyContactName = data["emergencyContactName"]?.toString() ?: "",
                emergencyContactPhone = data["emergencyContactPhone"]?.toString() ?: "",
                members = rawMembers,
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
                        isLeader = (item["isLeader"] as? Boolean) ?: (item["leader"] as? Boolean) ?: false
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
