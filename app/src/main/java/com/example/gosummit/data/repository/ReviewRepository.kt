package com.example.gosummit.data.repository

import com.example.gosummit.FirebaseManager
import com.example.gosummit.data.remote.CloudinaryUploader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.CommunityReview
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await

open class ReviewRepository(
    private val firestore: FirebaseFirestore? = null
) {
    private val db: FirebaseFirestore
        get() = firestore ?: FirebaseManager.db

    open fun getHomeReviews(): Flow<Resource<List<CommunityReview>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("reviews").whereEqualTo("isPinned", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error("Cerita pendaki belum dapat dimuat.", error))
                } else {
                    val reviews = snapshot?.documents?.mapNotNull { doc ->
                        runCatching { parseReviewDoc(doc) }.getOrNull()
                    }.orEmpty().filterNot { review -> sampleReviews.any { it.id == review.id } }
                        .distinctBy { it.bookingId.ifBlank { it.id } }
                        .sortedByDescending { it.pinnedAt }.take(5)
                    trySend(Resource.Success(reviews))
                }
            }
        awaitClose { listener.remove() }
    }

    companion object {
        val localSubmittedReviews = mutableListOf<CommunityReview>()

        val sampleReviews = listOf(
            CommunityReview(
                id = "rev_merbabu_1",
                bookingId = "BKG_MERBABU_01",
                userId = "user_fairuz",
                userName = "Fairuzeazy",
                mountainId = "merbabu",
                mountainName = "Gunung Merbabu",
                trailName = "Jalur Selo",
                rating = 5,
                storyText = "Sabana Merbabu sangat magis saat sunrise. Kuota pendakian tertib dan scan QR di basecamp Selo sangat cepat tanpa antre berkat tiket digital GoSummit!",
                climbingDate = "20 Oktober 2026",
                isPinned = true
            ),
            CommunityReview(
                id = "rev_prau_2",
                bookingId = "BKG_PRAU_02",
                userId = "user_sarah",
                userName = "Sarah Nabila",
                mountainId = "prau",
                mountainName = "Gunung Prau",
                trailName = "Jalur Patakbanteng",
                rating = 5,
                storyText = "Golden sunrise terbaik se-Jateng! Jalur Patakbanteng tertata rapi dan bersih. Sangat terbantu dengan fitur kuota live dan informasi di aplikasi GoSummit.",
                climbingDate = "14 Oktober 2026",
                isPinned = true
            ),
            CommunityReview(
                id = "rev_sindoro_3",
                bookingId = "BKG_SINDORO_03",
                userId = "user_dimas",
                userName = "Dimas Aditya",
                mountainId = "sindoro",
                mountainName = "Gunung Sindoro",
                trailName = "Jalur Kledung",
                rating = 5,
                storyText = "Jalur berbatu menantang, tapi pemandangan Gunung Sumbing dari puncak sangat memukau. Basecamp ramah dan alur pendaftaran digital sangat nyaman.",
                climbingDate = "02 Oktober 2026",
                isPinned = true
            )
        )
    }

open suspend fun uploadReviewPhotos(photosBytes: List<ByteArray>): List<String> = withContext(Dispatchers.IO) {
        val uploadedUrls = mutableListOf<String>()
        for (bytes in photosBytes) {
            try {
                val result = CloudinaryUploader.uploadImage(bytes, "review_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
                if (result.isSuccess) {
                    uploadedUrls.add(result.getOrThrow())
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        uploadedUrls
    }

    // Submit review
    fun submitReview(review: CommunityReview): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        AuthRepository().getAccountRestrictionError()?.let { restriction ->
            emit(Resource.Error(restriction))
            return@flow
        }
        val reviewId = review.id.ifBlank {
            if (review.bookingId.isNotBlank()) "rev_${review.bookingId}" else "rev_${System.currentTimeMillis()}"
        }
        val now = System.currentTimeMillis()
        val finalReview = review.copy(
            id = reviewId,
            createdAt = now
        )

        // Store in local session cache immediately so it shows up in UI right away
        synchronized(localSubmittedReviews) {
            localSubmittedReviews.removeAll { it.id == reviewId || (it.bookingId.isNotBlank() && it.bookingId == review.bookingId) }
            localSubmittedReviews.add(0, finalReview)
        }

        try {
            val reviewData = hashMapOf<String, Any>(
                "id" to reviewId,
                "bookingId" to review.bookingId,
                "userId" to review.userId,
                "userName" to review.userName,
                "userPhotoUrl" to review.userPhotoUrl,
                "mountainId" to review.mountainId,
                "mountainName" to review.mountainName,
                "trailName" to review.trailName,
                "rating" to review.rating,
                "storyText" to review.storyText,
                "photoUrls" to review.photoUrls,
                "climbingDate" to review.climbingDate,
                "isPinned" to review.isPinned,
                "pinned" to review.isPinned,
                "pinnedAt" to review.pinnedAt,
                "createdAt" to now
            )
            
            db.collection("reviews").document(reviewId).set(reviewData).await()

            // Remove from local uncommitted cache once successfully persisted in cloud
            // to prevent duplication when snapshot listener receives the cloud document
            synchronized(localSubmittedReviews) {
                localSubmittedReviews.removeAll { it.id == reviewId || (it.bookingId.isNotBlank() && it.bookingId == review.bookingId) }
            }

            // Update booking hasReviewed
            if (review.bookingId.isNotBlank()) {
                try {
                    db.collection("bookings").document(review.bookingId).update(
                        mapOf(
                            "hasReviewed" to true,
                            "updatedAt" to now
                        )
                    ).await()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            val errMsg = e.message ?: ""
            if (errMsg.contains("PERMISSION_DENIED", ignoreCase = true)) {
                // If cloud rules deny, the review is still in localSubmittedReviews for testing, but inform user
                emit(Resource.Error("Akses Ditolak (Firestore Rules): Aturan keamanan untuk koleksi 'reviews' belum di-publish di Firebase Console.", e))
            } else {
                emit(Resource.Error(e.message ?: "Gagal mengirim ulasan", e))
            }
        }
    }

    private fun parseReviewDoc(doc: DocumentSnapshot): CommunityReview {
        val ratingVal = (doc.get("rating") as? Number)?.toInt() ?: 5
        val isPinnedVal = doc.getBoolean("isPinned") ?: doc.getBoolean("pinned") ?: false
        val pinnedAtVal = (doc.get("pinnedAt") as? Number)?.toLong() ?: 0L
        val createdAtVal = (doc.get("createdAt") as? Number)?.toLong() ?: System.currentTimeMillis()

        val photoUrlsVal = (doc.get("photoUrls") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()

        return CommunityReview(
            id = doc.id,
            bookingId = doc.getString("bookingId") ?: "",
            userId = doc.getString("userId") ?: "",
            userName = doc.getString("userName") ?: doc.getString("hikerName") ?: "Pendaki",
            userPhotoUrl = doc.getString("userPhotoUrl") ?: "",
            mountainId = doc.getString("mountainId") ?: "",
            mountainName = doc.getString("mountainName") ?: "",
            trailName = doc.getString("trailName") ?: "",
            rating = ratingVal,
            storyText = doc.getString("storyText") ?: "",
            photoUrls = photoUrlsVal,
            climbingDate = doc.getString("climbingDate") ?: "",
            isPinned = isPinnedVal,
            pinnedAt = pinnedAtVal,
            createdAt = createdAtVal
        )
    }

    // Get reviews for a specific mountain
    fun getReviewsForMountain(mountainId: String): Flow<Resource<List<CommunityReview>>> = callbackFlow {
        trySend(Resource.Loading)
        val defaultForMountain = sampleReviews.filter { it.mountainId.equals(mountainId, ignoreCase = true) }

        val listener = db.collection("reviews")
            .whereEqualTo("mountainId", mountainId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    val fallback = synchronized(localSubmittedReviews) {
                        val localMatches = localSubmittedReviews.filter { it.mountainId.equals(mountainId, ignoreCase = true) }
                        (localMatches + defaultForMountain)
                            .distinctBy { if (it.bookingId.isNotBlank()) it.bookingId else it.id }
                    }
                    trySend(Resource.Success(fallback))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        parseReviewDoc(doc)
                    } catch (_: Exception) {
                        null
                    }
                } ?: emptyList()

                val uncommittedLocal = synchronized(localSubmittedReviews) {
                    localSubmittedReviews.filter { local ->
                        local.mountainId.equals(mountainId, ignoreCase = true) &&
                        list.none { it.id == local.id || (it.bookingId.isNotBlank() && it.bookingId == local.bookingId) }
                    }
                }

                val fallbackSamples = defaultForMountain.filter { sample ->
                    list.none { it.id == sample.id } && uncommittedLocal.none { it.id == sample.id }
                }

                val combined = (list + uncommittedLocal + fallbackSamples)
                    .distinctBy { if (it.bookingId.isNotBlank()) it.bookingId else it.id }
                    .sortedByDescending { it.createdAt }

                trySend(Resource.Success(combined))
            }

        awaitClose { listener.remove() }
    }

    // Get all reviews for explore & admin
    open fun getAllReviews(): Flow<Resource<List<CommunityReview>>> = getAllReviewsAdmin()

    // Get all reviews for admin
    open fun getAllReviewsAdmin(): Flow<Resource<List<CommunityReview>>> = callbackFlow {
        trySend(Resource.Loading)
        val isFirebaseReady = try {
            firestore != null || com.google.firebase.FirebaseApp.getApps(com.google.firebase.FirebaseApp.getInstance().applicationContext).isNotEmpty()
        } catch (_: Throwable) {
            false
        }
        if (!isFirebaseReady) {
            val fallback = synchronized(localSubmittedReviews) {
                (localSubmittedReviews + sampleReviews)
                    .distinctBy { if (it.bookingId.isNotBlank()) it.bookingId else it.id }
            }
            trySend(Resource.Success(fallback))
            close()
            return@callbackFlow
        }
        val listener = db.collection("reviews")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    val fallback = synchronized(localSubmittedReviews) {
                        (localSubmittedReviews + sampleReviews)
                            .distinctBy { if (it.bookingId.isNotBlank()) it.bookingId else it.id }
                    }
                    trySend(Resource.Success(fallback))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        parseReviewDoc(doc)
                    } catch (_: Exception) {
                        null
                    }
                } ?: emptyList()

                val uncommittedLocal = synchronized(localSubmittedReviews) {
                    localSubmittedReviews.filter { local ->
                        list.none { it.id == local.id || (it.bookingId.isNotBlank() && it.bookingId == local.bookingId) }
                    }
                }

                val fallbackSamples = sampleReviews.filter { sample ->
                    list.none { it.id == sample.id } && uncommittedLocal.none { it.id == sample.id }
                }

                val combined = (list + uncommittedLocal + fallbackSamples)
                    .distinctBy { if (it.bookingId.isNotBlank()) it.bookingId else it.id }
                    .sortedByDescending { it.createdAt }

                trySend(Resource.Success(combined))
            }

        awaitClose { listener.remove() }
    }

    // Toggle Pin Review
    fun togglePinReview(reviewId: String, isPinned: Boolean): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            val now = System.currentTimeMillis()
            val sample = sampleReviews.find { it.id == reviewId }
            val docRef = db.collection("reviews").document(reviewId)
            val docSnap = docRef.get().await()

            if (docSnap.exists()) {
                docRef.update(
                    mapOf(
                        "isPinned" to isPinned,
                        "pinned" to isPinned,
                        "pinnedAt" to if (isPinned) now else 0L
                    )
                ).await()
            } else if (sample != null) {
                val data = hashMapOf<String, Any>(
                    "id" to sample.id,
                    "bookingId" to sample.bookingId,
                    "userId" to sample.userId,
                    "userName" to sample.userName,
                    "userPhotoUrl" to sample.userPhotoUrl,
                    "mountainId" to sample.mountainId,
                    "mountainName" to sample.mountainName,
                    "trailName" to sample.trailName,
                    "rating" to sample.rating,
                    "storyText" to sample.storyText,
                    "climbingDate" to sample.climbingDate,
                    "isPinned" to isPinned,
                    "pinned" to isPinned,
                    "pinnedAt" to if (isPinned) now else 0L,
                    "createdAt" to sample.createdAt
                )
                docRef.set(data).await()
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            emit(Resource.Error(e.message ?: "Gagal memperbarui pin ulasan", e))
        }
    }
}

