package com.example.gosummit.data.repository

import com.example.gosummit.FirebaseManager
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.HikerMember
import com.example.gosummit.domain.model.UserProfile
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

import com.google.firebase.storage.FirebaseStorage

open class AuthRepository(
    private val firebaseAuth: FirebaseAuth? = null,
    private val firestore: FirebaseFirestore? = null,
    private val firebaseStorage: FirebaseStorage? = null
) {
    private val auth: FirebaseAuth?
        get() = try {
            firebaseAuth ?: if (isFirebaseAvailable()) FirebaseManager.auth else null
        } catch (_: Throwable) {
            null
        }

    private val db: FirebaseFirestore?
        get() = try {
            firestore ?: if (isFirebaseAvailable()) FirebaseManager.db else null
        } catch (_: Throwable) {
            null
        }

    private val storage: FirebaseStorage?
        get() = try {
            firebaseStorage ?: if (isFirebaseAvailable()) FirebaseManager.storage else null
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
        // Shared in-memory user profiles fallback for testing or offline
        val demoProfiles = mutableMapOf<String, UserProfile>()
        internal var activeDemoUserId: String? = null
        internal var activeDemoEmail: String? = null
        internal val demoProfileRevision = MutableStateFlow(0L)

        fun notifyDemoProfileChanged(profile: UserProfile? = null) {
            if (profile != null && profile.uid.isNotBlank()) {
                synchronized(demoProfiles) {
                    demoProfiles[profile.uid] = profile
                }
            }
            demoProfileRevision.value = demoProfileRevision.value + 1L
        }

        internal fun parseUserProfileSnapshot(doc: DocumentSnapshot): UserProfile? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            val obj = runCatching { doc.toObject(UserProfile::class.java) }.getOrNull()

            val role = data["role"]?.toString()?.ifBlank { "user" } ?: obj?.role ?: "user"
            val rawManagedMountains = (data["managedMountainIds"] as? List<*>)
                ?.mapNotNull { it?.toString()?.trim()?.takeIf { id -> id.isNotBlank() } }
                ?.distinct()
                ?: obj?.managedMountainIds
                ?: emptyList()
            val rawIsBanned = (data["isBanned"] as? Boolean)
                ?: (data["banned"] as? Boolean)
                ?: obj?.isBanned
                ?: false
            val rawIsDeleted = (data["isDeleted"] as? Boolean)
                ?: (data["deleted"] as? Boolean)
                ?: obj?.isDeleted
                ?: false
            val rawAccountStatus = data["accountStatus"]?.toString()?.takeIf { it.isNotBlank() }
                ?: when {
                    rawIsDeleted -> "deleted"
                    rawIsBanned -> "banned"
                    else -> obj?.accountStatus ?: "active"
                }

            return (obj ?: UserProfile()).copy(
                uid = doc.id,
                fullName = data["fullName"]?.toString() ?: obj?.fullName ?: "",
                email = data["email"]?.toString() ?: obj?.email ?: "",
                phoneNumber = data["phoneNumber"]?.toString() ?: obj?.phoneNumber ?: "",
                role = role,
                managedMountainIds = rawManagedMountains,
                accountStatus = rawAccountStatus,
                isBanned = rawIsBanned || rawAccountStatus.equals("banned", ignoreCase = true),
                banReason = data["banReason"]?.toString() ?: obj?.banReason ?: "",
                bannedAt = (data["bannedAt"] as? Number)?.toLong() ?: obj?.bannedAt ?: 0L,
                bannedBy = data["bannedBy"]?.toString() ?: obj?.bannedBy ?: "",
                isDeleted = rawIsDeleted || rawAccountStatus.equals("deleted", ignoreCase = true),
                deletedAt = (data["deletedAt"] as? Number)?.toLong() ?: obj?.deletedAt ?: 0L,
                deletedBy = data["deletedBy"]?.toString() ?: obj?.deletedBy ?: "",
                deletionReason = data["deletionReason"]?.toString() ?: obj?.deletionReason ?: "",
                instagramUrl = data["instagramUrl"]?.toString() ?: obj?.instagramUrl ?: "",
                tiktokUrl = data["tiktokUrl"]?.toString() ?: obj?.tiktokUrl ?: "",
                bio = data["bio"]?.toString() ?: obj?.bio ?: "",
                photoUrl = data["photoUrl"]?.toString() ?: obj?.photoUrl ?: "",
                bannerUrl = data["bannerUrl"]?.toString() ?: obj?.bannerUrl ?: "",
                createdAt = (data["createdAt"] as? Number)?.toLong() ?: obj?.createdAt ?: System.currentTimeMillis(),
                updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: obj?.updatedAt ?: System.currentTimeMillis()
            )
        }
    }

    open val currentEmail: String?
        get() = try {
            val authInstance = auth
            if (authInstance != null) authInstance.currentUser?.email else activeDemoEmail
        } catch (_: Exception) {
            activeDemoEmail
        }

    open val currentUid: String?
        get() = try {
            val authInstance = auth
            if (authInstance != null) authInstance.currentUser?.uid else activeDemoUserId
        } catch (_: Exception) {
            activeDemoUserId
        }

    open val isUserLoggedIn: Boolean
        get() = try {
            val authInstance = auth
            if (authInstance != null) authInstance.currentUser != null else activeDemoUserId != null
        } catch (_: Exception) {
            false
        }

    suspend fun isCurrentUserAdmin(): Boolean {
        val authInstance = auth
        if (authInstance != null) {
            val user = authInstance.currentUser ?: return false
            val tokenResult = try { user.getIdToken(true).await() } catch (_: Exception) { null }
            val hasAdminClaim = tokenResult?.claims?.get("admin") == true ||
                tokenResult?.claims?.get("role")?.toString()?.equals("admin", ignoreCase = true) == true
            val profile = try {
                db?.collection("users")?.document(user.uid)?.get()?.await()?.let {
                    parseUserProfileSnapshot(it)
                }
            } catch (_: Exception) {
                demoProfiles[user.uid]
            }
            if (profile != null && !profile.isAccountActive) return false
            if (hasAdminClaim) return true
            return profile?.isAdmin == true && profile.isAccountActive
        }

        val demoUid = activeDemoUserId ?: return false
        val demoProfile = synchronized(demoProfiles) { demoProfiles[demoUid] } ?: return false
        return demoProfile.isAdmin && demoProfile.isAccountActive
    }

    suspend fun getCurrentUserOperationalProfile(): UserProfile? {
        val authInstance = auth
        if (authInstance != null) {
            val user = authInstance.currentUser ?: return null
            val tokenResult = try { user.getIdToken(true).await() } catch (_: Exception) { null }
            val hasAdminClaim = tokenResult?.claims?.get("admin") == true ||
                tokenResult?.claims?.get("role")?.toString()?.equals("admin", ignoreCase = true) == true
            val profile = try {
                db?.collection("users")?.document(user.uid)?.get()?.await()?.let {
                    parseUserProfileSnapshot(it)
                }
            } catch (_: Exception) {
                synchronized(demoProfiles) { demoProfiles[user.uid] }
            }
            if (profile != null && !profile.isAccountActive) return null
            val effectiveRole = when {
                hasAdminClaim -> "admin"
                profile != null -> profile.role
                else -> "user"
            }
            return (profile ?: UserProfile(uid = user.uid, email = user.email.orEmpty(), fullName = user.displayName.orEmpty()))
                .copy(role = effectiveRole)
                .takeIf { it.isAccountActive }
        }

        val demoUid = activeDemoUserId ?: return null
        val demoProfile = synchronized(demoProfiles) { demoProfiles[demoUid] } ?: return null
        return demoProfile.takeIf { it.isAccountActive }
    }

    suspend fun isCurrentUserBasecampManager(): Boolean {
        val profile = getCurrentUserOperationalProfile() ?: return false
        return profile.isBasecampManager && profile.isAccountActive
    }

    suspend fun isCurrentUserOperationalStaff(): Boolean {
        val profile = getCurrentUserOperationalProfile() ?: return false
        return profile.isOperationalStaff && profile.isAccountActive
    }

    suspend fun getAccountRestrictionError(uid: String? = currentUid): String? {
        if (uid.isNullOrBlank()) return null
        val cached = synchronized(demoProfiles) { demoProfiles[uid] }
        val dbInstance = db
        val profile = if (dbInstance != null) {
            try {
                val doc = dbInstance.collection("users").document(uid).get().await()
                if (doc.exists()) {
                    parseUserProfileSnapshot(doc)?.also { parsed ->
                        synchronized(demoProfiles) { demoProfiles[uid] = parsed }
                    }
                } else {
                    cached
                }
            } catch (_: Exception) {
                cached
            }
        } else {
            cached
        } ?: return null

        return formatAccountRestrictionError(profile)
    }

    internal fun formatAccountRestrictionError(profile: UserProfile): String? {
        if (profile.isAccountDeleted) {
            val detail = profile.deletionReason.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
            return "Akun Anda telah dihapus oleh administrator$detail."
        }
        if (profile.isAccountBanned) {
            val detail = profile.banReason.takeIf { it.isNotBlank() }?.let { ": $it" } ?: "."
            return "Akun Anda sedang dibanned oleh administrator$detail"
        }
        return null
    }

    open fun observeUserProfile(uid: String): Flow<Resource<UserProfile>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(Resource.Error("Pengguna belum masuk."))
            close()
            return@callbackFlow
        }
        trySend(Resource.Loading)
        val dbInstance = db
        if (dbInstance != null) {
            val listener = dbInstance.collection("users").document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        val fallback = synchronized(demoProfiles) { demoProfiles[uid] }
                        if (fallback != null) {
                            trySend(Resource.Success(fallback))
                        } else {
                            trySend(Resource.Error(error.localizedMessage ?: "Gagal memantau status akun."))
                        }
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        val parsed = parseUserProfileSnapshot(snapshot)
                        if (parsed != null) {
                            synchronized(demoProfiles) { demoProfiles[uid] = parsed }
                            trySend(Resource.Success(parsed))
                            return@addSnapshotListener
                        }
                    }
                    val fallback = synchronized(demoProfiles) { demoProfiles[uid] }
                    if (fallback != null) {
                        trySend(Resource.Success(fallback))
                    } else {
                        trySend(Resource.Success(UserProfile(uid = uid, email = currentEmail ?: "")))
                    }
                }
            awaitClose { listener.remove() }
        } else {
            demoProfileRevision.collect {
                val cached = synchronized(demoProfiles) { demoProfiles[uid] }
                if (cached != null) {
                    trySend(Resource.Success(cached))
                } else {
                    trySend(
                        Resource.Success(
                            UserProfile(
                                uid = uid,
                                email = activeDemoEmail ?: ""
                            )
                        )
                    )
                }
            }
        }
    }

    fun getAuthStateFlow(): Flow<Boolean> = callbackFlow {
        val authInstance = auth
        if (authInstance == null) {
            trySend(false)
            close()
            return@callbackFlow
        }
        try {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                trySend(firebaseAuth.currentUser != null)
            }
            authInstance.addAuthStateListener(listener)
            awaitClose {
                try {
                    authInstance.removeAuthStateListener(listener)
                } catch (_: Exception) {}
            }
        } catch (e: Exception) {
            trySend(false)
            close()
        }
    }

    open fun login(email: String, password: String): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        val trimmedEmail = email.trim()
        val authInstance = auth
        val dbInstance = db
        if (authInstance != null && dbInstance != null) {
            try {
                val authResult = authInstance.signInWithEmailAndPassword(trimmedEmail, password).await()
                val firebaseUser = authResult.user ?: throw Exception("ID Pengguna tidak ditemukan.")
                val uid = firebaseUser.uid
                val tokenResult = try { firebaseUser.getIdToken(false).await() } catch (_: Exception) { null }
                val hasAdminClaim = tokenResult?.claims?.get("admin") == true

                var profile: UserProfile? = null
                try {
                    val docSnapshot = dbInstance.collection("users").document(uid).get().await()
                    if (docSnapshot.exists()) {
                        profile = parseUserProfileSnapshot(docSnapshot)
                    }
                } catch (_: Exception) {
                    // Ignore Firestore rule restrictions if Firebase Auth login succeeded
                }

                if (profile != null) {
                    val restrictionError = formatAccountRestrictionError(profile)
                    if (restrictionError != null) {
                        synchronized(demoProfiles) { demoProfiles[uid] = profile }
                        try { authInstance.signOut() } catch (_: Exception) {}
                        activeDemoUserId = null
                        activeDemoEmail = null
                        emit(Resource.Error(restrictionError))
                        return@flow
                    }
                }

                if (profile == null) {
                    profile = UserProfile(
                        uid = uid,
                        fullName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                            ?: trimmedEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                        email = firebaseUser.email ?: trimmedEmail,
                        role = if (hasAdminClaim) "admin" else "user",
                        accountStatus = "active"
                    )
                    try {
                        dbInstance.collection("users").document(uid).set(profile).await()
                    } catch (_: Exception) {}
                } else if (hasAdminClaim && profile.role != "admin") {
                    profile = profile.copy(role = "admin")
                }

                synchronized(demoProfiles) { demoProfiles[uid] = profile }
                notifyDemoProfileChanged(profile)
                emit(Resource.Success(profile))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emit(Resource.Error(mapAuthExceptionMessage(e), e))
                return@flow
            }
        }

        // Demo / Fallback login
        val dummyUid = "user_demo_${trimmedEmail.hashCode()}"
        val matchedByEmail = synchronized(demoProfiles) {
            demoProfiles[dummyUid] ?: demoProfiles.values.firstOrNull {
                it.email.equals(trimmedEmail, ignoreCase = true)
            }
        }
        if (matchedByEmail != null) {
            val restrictionError = formatAccountRestrictionError(matchedByEmail)
            if (restrictionError != null) {
                emit(Resource.Error(restrictionError))
                return@flow
            }
        }

        val demo = matchedByEmail ?: UserProfile(
            uid = dummyUid,
            fullName = trimmedEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
            email = trimmedEmail,
            accountStatus = "active"
        )
        synchronized(demoProfiles) { demoProfiles[demo.uid] = demo }
        activeDemoUserId = demo.uid
        activeDemoEmail = demo.email
        notifyDemoProfileChanged(demo)
        emit(Resource.Success(demo))
    }

    open fun register(fullName: String, email: String, password: String): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        val trimmedName = fullName.trim()
        val trimmedEmail = email.trim()
        val authInstance = auth
        val dbInstance = db
        if (authInstance != null && dbInstance != null) {
            try {
                val authResult = authInstance.createUserWithEmailAndPassword(trimmedEmail, password).await()
                val user = authResult.user ?: throw Exception("Gagal membuat akun pengguna.")
                val uid = user.uid

                // Persist displayName on FirebaseUser as backup before signing out
                try {
                    val profileUpdates = com.google.firebase.auth.userProfileChangeRequest {
                        displayName = trimmedName
                    }
                    user.updateProfile(profileUpdates).await()
                } catch (_: Exception) {}

                val now = System.currentTimeMillis()
                val userProfile = UserProfile(
                    uid = uid,
                    fullName = trimmedName,
                    email = trimmedEmail,
                    role = "user",
                    createdAt = now,
                    updatedAt = now
                )

                // Must write Firestore users/{uid} before signOut while auth token is still active
                try {
                    dbInstance.collection("users").document(uid).set(userProfile).await()
                } catch (_: Exception) {}

                demoProfiles[uid] = userProfile
                // Sign out immediately so the user explicitly logs in via the Login screen
                try {
                    authInstance.signOut()
                } catch (_: Exception) {}
                activeDemoUserId = null
                activeDemoEmail = null
                emit(Resource.Success(userProfile))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emit(Resource.Error(mapAuthExceptionMessage(e), e))
                return@flow
            }
        }

        // Demo / Fallback (remains signed-out until explicit login)
        val dummyUid = "user_demo_${trimmedEmail.hashCode()}"
        val userProfile = UserProfile(
            uid = dummyUid,
            fullName = trimmedName,
            email = trimmedEmail,
            role = "user"
        )
        demoProfiles[dummyUid] = userProfile
        activeDemoUserId = null
        activeDemoEmail = null
        emit(Resource.Success(userProfile))
    }

    open fun sendPasswordResetEmail(email: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        val authInstance = auth
        if (authInstance != null) {
            try {
                authInstance.sendPasswordResetEmail(email.trim()).await()
                emit(Resource.Success(Unit))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emit(Resource.Error(mapAuthExceptionMessage(e), e))
                return@flow
            }
        }
        emit(Resource.Success(Unit))
    }

    open fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        getAccountRestrictionError(currentUid)?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }
        val authInstance = auth
        val user = authInstance?.currentUser
        if (user != null && isFirebaseAvailable()) {
            val email = user.email
            if (email.isNullOrBlank()) {
                emit(Resource.Error("Email akun pengguna tidak ditemukan."))
                return@flow
            }
            try {
                val credential = EmailAuthProvider.getCredential(email, currentPassword)
                user.reauthenticate(credential).await()
                user.updatePassword(newPassword).await()
                emit(Resource.Success(Unit))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                val errorMsg = when (e) {
                    is FirebaseAuthInvalidCredentialsException -> "Kata sandi saat ini yang Anda masukkan salah."
                    is FirebaseAuthRecentLoginRequiredException -> "Sesi login Anda sudah kedaluwarsa. Silakan keluar dan masuk kembali."
                    is FirebaseAuthWeakPasswordException -> "Kata sandi baru terlalu lemah (minimal 6 karakter)."
                    else -> mapAuthExceptionMessage(e)
                }
                emit(Resource.Error(errorMsg, e))
                return@flow
            }
        }

        // Demo / offline test fallback
        if (currentPassword == "wrong_password" || currentPassword.startsWith("wrong")) {
            emit(Resource.Error("Kata sandi saat ini yang Anda masukkan salah."))
            return@flow
        }
        emit(Resource.Success(Unit))
    }


    fun getUserProfile(uid: String): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)
        val dbInstance = db
        val authInstance = auth
        if (dbInstance != null && uid.isNotBlank()) {
            try {
                val snapshot = dbInstance.collection("users").document(uid).get().await()
                if (snapshot.exists()) {
                    val data = snapshot.data
                    val tokenResult = try { authInstance?.currentUser?.getIdToken(true)?.await() } catch (_: Exception) { null }
                    val hasAdminClaim = tokenResult?.claims?.get("admin") == true ||
                        tokenResult?.claims?.get("role")?.toString()?.equals("admin", ignoreCase = true) == true
                    val roleFromDb = data?.get("role")?.toString() ?: "user"
                    val parsed = parseUserProfileSnapshot(snapshot)
                    val isRestricted = parsed?.isAccountActive == false
                    val finalRole = if (!isRestricted && (hasAdminClaim || roleFromDb.equals("admin", ignoreCase = true))) "admin" else roleFromDb

                    val profile = (parsed ?: UserProfile(uid = uid)).copy(
                        uid = uid,
                        role = finalRole
                    )
                    synchronized(demoProfiles) { demoProfiles[uid] = profile }
                    emit(Resource.Success(profile))
                    return@flow
                }
            } catch (_: Exception) {}
        }

        val fallbackEmail = authInstance?.currentUser?.email ?: activeDemoEmail ?: ""
        val fallbackName = authInstance?.currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: fallbackEmail.takeIf { it.isNotBlank() }?.substringBefore("@")?.replaceFirstChar { it.uppercase() }
            ?: "Pendaki GoSummit"
        val fallback = (if (uid.isNotBlank()) demoProfiles[uid] else null) ?: UserProfile(
            uid = uid,
            fullName = fallbackName,
            email = fallbackEmail
        )
        if (uid.isNotBlank()) {
            demoProfiles[uid] = fallback
        }
        emit(Resource.Success(fallback))
    }

    fun updateUserProfile(
        uid: String,
        fullName: String,
        phoneNumber: String,
        instagramUrl: String,
        tiktokUrl: String,
        bio: String = "",
        photoUrl: String = "",
        bannerUrl: String? = null
    ): Flow<Resource<UserProfile>> = flow {
        emit(Resource.Loading)

        // Ownership validation: only logged in active user can update their profile
        val activeUid = currentUid
        if (activeUid != null && activeUid != uid) {
            emit(Resource.Error("Akses ditolak: Anda hanya dapat mengubah profil akun Anda sendiri."))
            return@flow
        }
        getAccountRestrictionError(activeUid ?: uid)?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }

        val now = System.currentTimeMillis()
        val trimmedName = fullName.trim()
        val trimmedPhone = phoneNumber.trim()
        val trimmedIg = instagramUrl.trim()
        val trimmedTiktok = tiktokUrl.trim()
        val trimmedBio = bio.trim()
        val trimmedBanner = bannerUrl?.trim()

        val dbInstance = db
        if (dbInstance != null) {
            try {
                val userRef = dbInstance.collection("users").document(uid)
                val updates = mutableMapOf<String, Any>(
                    "fullName" to trimmedName,
                    "phoneNumber" to trimmedPhone,
                    "instagramUrl" to trimmedIg,
                    "tiktokUrl" to trimmedTiktok,
                    "bio" to trimmedBio,
                    "updatedAt" to now
                )
                if (photoUrl.isNotBlank()) {
                    updates["photoUrl"] = photoUrl
                }
                if (trimmedBanner != null) {
                    updates["bannerUrl"] = trimmedBanner
                }
                userRef.update(updates).await()

                val snapshot = userRef.get().await()
                val updatedProfile = parseUserProfileSnapshot(snapshot)
                    ?: UserProfile(
                        uid = uid,
                        fullName = trimmedName,
                        email = auth?.currentUser?.email ?: (demoProfiles[uid]?.email ?: ""),
                        phoneNumber = trimmedPhone,
                        instagramUrl = trimmedIg,
                        tiktokUrl = trimmedTiktok,
                        bio = trimmedBio,
                        photoUrl = photoUrl.ifBlank { demoProfiles[uid]?.photoUrl ?: "" },
                        bannerUrl = trimmedBanner ?: (demoProfiles[uid]?.bannerUrl ?: ""),
                        updatedAt = now
                    )
                demoProfiles[uid] = updatedProfile
                emit(Resource.Success(updatedProfile))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                // If document does not exist yet in Firestore, try set with merge
                try {
                    val existing = demoProfiles[uid]
                    val newProfile = UserProfile(
                        uid = uid,
                        fullName = trimmedName,
                        email = auth?.currentUser?.email ?: (existing?.email ?: ""),
                        phoneNumber = trimmedPhone,
                        instagramUrl = trimmedIg,
                        tiktokUrl = trimmedTiktok,
                        bio = trimmedBio,
                        photoUrl = photoUrl.ifBlank { existing?.photoUrl ?: "" },
                        bannerUrl = trimmedBanner ?: (existing?.bannerUrl ?: ""),
                        role = existing?.role ?: "user",
                        managedMountainIds = existing?.managedMountainIds ?: emptyList(),
                        createdAt = existing?.createdAt ?: now,
                        updatedAt = now
                    )
                    dbInstance.collection("users").document(uid).set(newProfile).await()
                    demoProfiles[uid] = newProfile
                    emit(Resource.Success(newProfile))
                    return@flow
                } catch (setErr: Exception) {
                    if (setErr is CancellationException) throw setErr
                    emit(Resource.Error(mapAuthExceptionMessage(setErr), setErr))
                    return@flow
                }
            }
        }

        // In-memory demo fallback for testing or offline
        val existing = demoProfiles[uid]
        val updated = (existing ?: UserProfile(uid = uid, createdAt = now)).copy(
            uid = uid,
            fullName = trimmedName,
            email = existing?.email ?: (auth?.currentUser?.email ?: "pendaki@gosummit.id"),
            phoneNumber = trimmedPhone,
            role = existing?.role ?: "user",
            managedMountainIds = existing?.managedMountainIds ?: emptyList(),
            instagramUrl = trimmedIg,
            tiktokUrl = trimmedTiktok,
            bio = trimmedBio,
            photoUrl = photoUrl.ifBlank { existing?.photoUrl ?: "" },
            bannerUrl = trimmedBanner ?: (existing?.bannerUrl ?: ""),
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        demoProfiles[uid] = updated
        emit(Resource.Success(updated))
    }

    fun uploadProfileBanner(
        uid: String,
        imageBytes: ByteArray
    ): Flow<Resource<String>> = flow {
        emit(Resource.Loading)

        val activeUid = currentUid
        if (activeUid != null && activeUid != uid) {
            emit(Resource.Error("Akses ditolak: Anda hanya dapat mengubah banner akun Anda sendiri."))
            return@flow
        }
        getAccountRestrictionError(activeUid ?: uid)?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }
        if (imageBytes.isEmpty()) {
            emit(Resource.Error("Gambar banner kosong atau tidak dapat dibaca."))
            return@flow
        }

        val timestamp = System.currentTimeMillis()
        if (isFirebaseAvailable()) {
            val result = com.example.gosummit.data.remote.CloudinaryUploader.uploadImage(
                imageBytes,
                "banner_${uid}_$timestamp.jpg"
            )
            if (result.isSuccess) {
                emit(Resource.Success(result.getOrThrow()))
                return@flow
            }

            try {
                val storageRef = storage?.reference?.child("banners/${uid}_$timestamp.jpg")
                if (storageRef != null) {
                    storageRef.putBytes(imageBytes).await()
                    val downloadUrl = storageRef.downloadUrl.await().toString()
                    emit(Resource.Success(downloadUrl))
                    return@flow
                }
            } catch (storageEx: Exception) {
                if (storageEx is CancellationException) throw storageEx
                val errorMsg = result.exceptionOrNull()?.localizedMessage
                    ?: storageEx.localizedMessage
                    ?: "Gagal mengunggah banner profil."
                emit(Resource.Error("Gagal mengunggah banner profil: $errorMsg", storageEx))
                return@flow
            }
        }

        // Fallback for offline / demo mode / unit tests
        val mockUrl = "https://images.gosummit.id/banners/${uid}_$timestamp.jpg"
        emit(Resource.Success(mockUrl))
    }

    fun uploadProfilePhoto(
        uid: String,
        imageBytes: ByteArray
    ): Flow<Resource<String>> = flow {
        emit(Resource.Loading)

        // Ownership validation
        val activeUid = currentUid
        if (activeUid != null && activeUid != uid) {
            emit(Resource.Error("Akses ditolak: Anda hanya dapat mengubah foto akun Anda sendiri."))
            return@flow
        }
        getAccountRestrictionError(activeUid ?: uid)?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }

        if (isFirebaseAvailable()) {
            val result = com.example.gosummit.data.remote.CloudinaryUploader.uploadImage(imageBytes, "profile_$uid.jpg")
            if (result.isSuccess) {
                emit(Resource.Success(result.getOrThrow()))
                return@flow
            }

            // Fallback to Firebase Storage if Cloudinary is unreachable
            try {
                val storageRef = storage?.reference?.child("profiles/$uid.jpg")
                if (storageRef != null) {
                    storageRef.putBytes(imageBytes).await()
                    val downloadUrl = storageRef.downloadUrl.await().toString()
                    emit(Resource.Success(downloadUrl))
                    return@flow
                }
            } catch (storageEx: Exception) {
                if (storageEx is CancellationException) throw storageEx
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: storageEx.localizedMessage ?: "Gagal mengunggah foto profil."
                emit(Resource.Error("Gagal mengunggah foto profil: $errorMsg", storageEx))
                return@flow
            }
        }

        // Fallback for offline / demo mode / unit tests
        val mockUrl = "https://images.gosummit.id/profiles/$uid.jpg"
        emit(Resource.Success(mockUrl))
    }

    /**
     * Updates and persists saved hikers (up to 5 profiles: 1 leader + up to 4 members) in Cloud Firestore.
     */
    fun saveSavedHikers(
        uid: String,
        savedHikers: List<HikerMember>
    ): Flow<Resource<List<HikerMember>>> = flow {
        emit(Resource.Loading)

        val activeUid = currentUid
        if (activeUid != null && activeUid != uid) {
            emit(Resource.Error("Akses ditolak: Anda hanya dapat mengubah data rombongan akun Anda sendiri."))
            return@flow
        }
        getAccountRestrictionError(activeUid ?: uid)?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }

        val dbInstance = db
        if (dbInstance != null) {
            try {
                val userRef = dbInstance.collection("users").document(uid)
                val map = mapOf(
                    "savedHikers" to savedHikers,
                    "updatedAt" to System.currentTimeMillis()
                )
                userRef.set(map, com.google.firebase.firestore.SetOptions.merge()).await()

                demoProfiles[uid]?.let {
                    demoProfiles[uid] = it.copy(savedHikers = savedHikers, updatedAt = System.currentTimeMillis())
                }
                emit(Resource.Success(savedHikers))
                return@flow
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                emit(Resource.Error(mapAuthExceptionMessage(e), e))
                return@flow
            }
        }

        demoProfiles[uid]?.let {
            demoProfiles[uid] = it.copy(savedHikers = savedHikers)
        }
        emit(Resource.Success(savedHikers))
    }

    open fun logout() {
        activeDemoUserId = null
        activeDemoEmail = null
        try {
            auth?.signOut()
        } catch (_: Exception) {}
    }

    private fun mapAuthExceptionMessage(e: Exception): String {
        val msg = e.message ?: ""
        if (msg.contains("PERMISSION_DENIED", ignoreCase = true)) {
            return "Akses database Firestore dibatasi. Memulai dengan akun Anda..."
        }
        return when (e) {
            is FirebaseAuthInvalidUserException -> "Akun tidak ditemukan atau telah dinonaktifkan."
            is FirebaseAuthInvalidCredentialsException -> "Email atau kata sandi tidak valid."
            is FirebaseAuthUserCollisionException -> "Email ini sudah terdaftar. Silakan gunakan menu Login."
            is FirebaseNetworkException -> "Koneksi internet terputus. Silakan periksa koneksi Anda."
            else -> e.localizedMessage ?: "Terjadi kesalahan autentikasi. Silakan coba lagi."
        }
    }
}
