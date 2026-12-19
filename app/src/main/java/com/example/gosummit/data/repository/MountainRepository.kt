package com.example.gosummit.data.repository

import com.example.gosummit.FirebaseManager
import com.example.gosummit.core.common.Resource
import com.example.gosummit.domain.model.Mountain
import com.example.gosummit.domain.model.Schedule
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

open class MountainRepository {
    private val db: FirebaseFirestore
        get() = FirebaseManager.db

    private fun isFirebaseAvailable(): Boolean {
        return try {
            com.google.firebase.FirebaseApp.getInstance()
            true
        } catch (_: Throwable) {
            false
        }
    }

    open fun getStaticMountainsFallback(): List<Mountain> = getStaticSampleMountains()

    // Home displays only stored data; an empty database is not a demo recommendation.
    open fun getHomeMountains(): Flow<Resource<List<Mountain>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("mountains").addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error("Rekomendasi belum dapat dimuat. Periksa koneksi lalu coba lagi.", error))
            } else {
                val mountains = snapshot?.documents?.mapNotNull { parseMountainDoc(it) }
                    ?.filter { !it.isDeleted && it.status == "active" } ?: emptyList()
                trySend(Resource.Success(mountains))
            }
        }
        awaitClose { listener.remove() }
    }

    open fun getRecommendedMountains(): Flow<Resource<List<Mountain>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("mountains")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Success(getStaticSampleMountains().filter { it.isRecommended }))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { parseMountainDoc(it) }
                    ?.filter { !it.isDeleted } ?: emptyList()
                val recommended = list.filter { it.isRecommended }

                if (recommended.isNotEmpty()) {
                    trySend(Resource.Success(recommended))
                } else if (list.isNotEmpty()) {
                    trySend(Resource.Success(list))
                } else {
                    trySend(Resource.Success(getStaticSampleMountains().filter { it.isRecommended }))
                }
            }

        awaitClose { listener.remove() }
    }

    open fun getPopularMountains(): Flow<Resource<List<Mountain>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("mountains")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Success(getStaticSampleMountains().filter { it.isPopular }))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { parseMountainDoc(it) }
                    ?.filter { !it.isDeleted } ?: emptyList()
                val popular = list.filter { it.isPopular }

                if (popular.isNotEmpty()) {
                    trySend(Resource.Success(popular))
                } else if (list.isNotEmpty()) {
                    trySend(Resource.Success(list))
                } else {
                    trySend(Resource.Success(getStaticSampleMountains().filter { it.isPopular }))
                }
            }

        awaitClose { listener.remove() }
    }

    open fun getMountains(
        searchQuery: String = "",
        provinceFilter: String = "Semua",
        difficultyFilter: String = "Semua"
    ): Flow<Resource<List<Mountain>>> = callbackFlow {
        trySend(Resource.Loading)
        if (!isFirebaseAvailable()) {
            val fallback = filterMountainsList(getStaticSampleMountains(), searchQuery, provinceFilter, difficultyFilter)
            trySend(Resource.Success(fallback))
            close()
            return@callbackFlow
        }
        val listener = db.collection("mountains")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    val fallback = filterMountainsList(getStaticSampleMountains(), searchQuery, provinceFilter, difficultyFilter)
                    trySend(Resource.Success(fallback))
                    return@addSnapshotListener
                }

                var list = snapshot?.documents?.mapNotNull { parseMountainDoc(it) }
                    ?.filter { !it.isDeleted } ?: emptyList()

                if (list.isEmpty()) {
                    list = getStaticSampleMountains()
                }

                val filtered = filterMountainsList(list, searchQuery, provinceFilter, difficultyFilter)
                trySend(Resource.Success(filtered))
            }

        awaitClose { listener.remove() }
    }

    open fun getMountainById(mountainId: String): Flow<Resource<Mountain>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("mountains").document(mountainId)
            .addSnapshotListener { doc, error ->
                if (error != null || doc == null || !doc.exists()) {
                    val staticM = getStaticSampleMountains().find { it.id == mountainId }
                    if (staticM != null) {
                        trySend(Resource.Success(staticM))
                    } else {
                        trySend(Resource.Error("Data gunung tidak ditemukan."))
                    }
                    return@addSnapshotListener
                }

                val mountain = parseMountainDoc(doc)
                if (mountain != null && !mountain.isDeleted) {
                    trySend(Resource.Success(mountain))
                } else if (mountain?.isDeleted == true) {
                    trySend(Resource.Error("Data gunung ini telah dihapus."))
                } else {
                    val staticM = getStaticSampleMountains().find { it.id == mountainId }
                    if (staticM != null) trySend(Resource.Success(staticM)) else trySend(Resource.Error("Format data gunung tidak valid."))
                }
            }

        awaitClose { listener.remove() }
    }

    open fun getSchedulesForMountain(mountainId: String): Flow<Resource<List<Schedule>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("schedules")
            .whereEqualTo("mountainId", mountainId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Success(getStaticSampleSchedules(mountainId)))
                    return@addSnapshotListener
                }

                val rawList = snapshot?.documents?.mapNotNull { doc ->
                    val deletedFlag = doc.getBoolean("isDeleted") ?: doc.getBoolean("deleted") ?: false
                    doc.toObject(Schedule::class.java)?.copy(id = doc.id, isDeleted = deletedFlag)
                } ?: emptyList()
                val list = rawList.filter { !it.isDeleted }

                if (list.isNotEmpty() || snapshot?.isEmpty == false) {
                    trySend(Resource.Success(list))
                } else {
                    trySend(Resource.Success(getStaticSampleSchedules(mountainId)))
                }
            }

        awaitClose { listener.remove() }
    }

    open fun getAllSchedules(): Flow<Resource<List<Schedule>>> = callbackFlow {
        trySend(Resource.Loading)
        val listener = db.collection("schedules")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Success(emptyList()))
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    val deletedFlag = doc.getBoolean("isDeleted") ?: doc.getBoolean("deleted") ?: false
                    doc.toObject(Schedule::class.java)?.copy(id = doc.id, isDeleted = deletedFlag)
                }?.filter { !it.isDeleted } ?: emptyList()

                trySend(Resource.Success(list))
            }

        awaitClose { listener.remove() }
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

            val elevation = (data["elevationMeters"] as? Number)?.toInt()
                ?: (data["elevation"] as? Number)?.toInt()
                ?: (data["ketinggian"] as? Number)?.toInt()
                ?: 0

            val isRec = (data["isRecommended"] as? Boolean)
                ?: (data["is_recommended"] as? Boolean)
                ?: (data["rekomendasi"] as? Boolean)
                ?: true

            val isPop = (data["isPopular"] as? Boolean)
                ?: (data["is_popular"] as? Boolean)
                ?: true

            val imageList = when (val imgVal = data["images"] ?: data["image"] ?: data["foto"]) {
                is List<*> -> imgVal.mapNotNull { it?.toString() }
                is String -> if (imgVal.isNotEmpty()) listOf(imgVal) else emptyList()
                else -> emptyList()
            }

            val reqList = when (val reqVal = data["requirements"] ?: data["regulasi"]) {
                is List<*> -> reqVal.mapNotNull { it?.toString() }
                else -> emptyList()
            }

            return Mountain(
                id = doc.id,
                name = name,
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
                isDeleted = (data["isDeleted"] as? Boolean) ?: (data["deleted"] as? Boolean) ?: false,
                deletedAt = (data["deletedAt"] as? Number)?.toLong() ?: 0L,
                deletedBy = data["deletedBy"]?.toString() ?: "",
                deletionReason = data["deletionReason"]?.toString() ?: ""
            )
        } catch (_: Exception) {
            return null
        }
    }

    private fun filterMountainsList(
        input: List<Mountain>,
        searchQuery: String,
        provinceFilter: String,
        difficultyFilter: String
    ): List<Mountain> {
        var list = input
        if (searchQuery.isNotEmpty()) {
            val q = searchQuery.trim().lowercase()
            list = list.filter { m ->
                m.name.lowercase().contains(q) ||
                m.location.lowercase().contains(q) ||
                m.province.lowercase().contains(q)
            }
        }

        if (provinceFilter != "Semua") {
            list = list.filter { m -> m.province.equals(provinceFilter, ignoreCase = true) }
        }

        if (difficultyFilter != "Semua") {
            val targetDiff = difficultyFilter.replace("Tingkat:", "").trim()
            list = list.filter { m ->
                m.difficulty.equals(targetDiff, ignoreCase = true) ||
                m.difficulty.contains(targetDiff, ignoreCase = true) ||
                targetDiff.contains(m.difficulty, ignoreCase = true)
            }
        }
        return list
    }

    private fun getStaticSampleSchedules(mountainId: String): List<Schedule> {
        return listOf(
            Schedule(
                id = "${mountainId}_sched_1",
                mountainId = mountainId,
                startDate = "15 Mei 2026",
                endDate = "17 Mei 2026",
                price = 250000.0,
                capacity = 50,
                reservedCount = 10,
                confirmedCount = 20,
                status = "open",
                bookingDeadline = "13 Mei 2026"
            ),
            Schedule(
                id = "${mountainId}_sched_2",
                mountainId = mountainId,
                startDate = "22 Mei 2026",
                endDate = "24 Mei 2026",
                price = 250000.0,
                capacity = 40,
                reservedCount = 5,
                confirmedCount = 15,
                status = "open",
                bookingDeadline = "20 Mei 2026"
            )
        )
    }

    private fun getStaticSampleMountains(): List<Mountain> {
        return listOf(
            Mountain(
                id = "sumbing",
                name = "Gunung Sumbing",
                slug = "gunung-sumbing",
                location = "Wonosobo, Jawa Tengah",
                province = "Jawa Tengah",
                description = "Gunung Sumbing adalah gunung tertinggi kedua di Jawa Tengah dengan ketinggian 3.371 mdpl. Terkenal dengan pemandangan Puncak Rajawali dan lautan awan.",
                elevationMeters = 3371,
                difficulty = "Sedang",
                images = listOf(
                    "https://images.unsplash.com/photo-1519681393784-d120267933ba?w=800"
                ),
                requirements = listOf(
                    "Surat Keterangan Sehat dari Dokter",
                    "Kartu Identitas Diri (KTP/SIM)",
                    "Peralatan standar pendakian outdoor"
                ),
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
                description = "Gunung Rinjani adalah gunung berapi kedua tertinggi di Indonesia dengan ketinggian 3.726 mdpl. Terkenal dengan pesona Danau Segara Anak dan Puncak Rinjani yang megah.",
                elevationMeters = 3726,
                difficulty = "Sangat Sulit",
                images = listOf(
                    "https://images.unsplash.com/photo-1589556264800-08ae9e129a8c?w=800",
                    "https://images.unsplash.com/photo-1544735716-392fe2489ffa?w=800"
                ),
                requirements = listOf(
                    "Surat Keterangan Sehat dari Dokter (wajib)",
                    "Kartu Identitas Diri (KTP/SIM/Paspor)",
                    "Peralatan standar pendakian (Tenda, Sleeping Bag, Jaket Thermal, Matras)",
                    "Persetujuan Aturan Sampah Zero Waste Rinjani"
                ),
                safetyInformation = "Suhu puncak dapat mencapai 3°C - 7°C. Angin kencang sering terjadi di area letter S menuju puncak.",
                status = "active",
                isRecommended = true,
                isPopular = true
            ),
            Mountain(
                id = "semeru",
                name = "Gunung Semeru",
                slug = "gunung-semeru",
                location = "Lumajang, Jawa Timur",
                province = "Jawa Timur",
                description = "Atap Pulau Jawa dengan Puncak Mahameru 3.676 mdpl. Menyajikan keindahan Ranu Kumbolo dan Oro-Oro Ombo yang mempesona para pendaki.",
                elevationMeters = 3676,
                difficulty = "Sangat Sulit",
                images = listOf(
                    "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800"
                ),
                requirements = listOf(
                    "Surat Keterangan Sehat asli",
                    "Fotokopi KTP/Kartu Pelajar",
                    "Peralatan pendakian lengkap & obat pribadi"
                ),
                safetyInformation = "Batas aman pendakian ditentukan hingga Kalimati. Hindari kawah Mahameru saat aktivitas vulkanik meningkat.",
                status = "active",
                isRecommended = true,
                isPopular = true
            ),
            Mountain(
                id = "gede",
                name = "Gunung Gede",
                slug = "gunung-gede",
                location = "Cianjur, Jawa Barat",
                province = "Jawa Barat",
                description = "Taman Nasional Gunung Gede Pangrango terkenal dengan Alun-Alun Surya Kencana yang dipenuhi bunga Edelweiss dan Jalur Cibodas yang asri.",
                elevationMeters = 2958,
                difficulty = "Sedang",
                images = listOf(
                    "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=800"
                ),
                requirements = listOf(
                    "Surat Sehat bebas Hamil/Asma berat",
                    "Pendaftaran booking online resmi",
                    "Membawa kantong sampah pribadi"
                ),
                safetyInformation = "Suhu malam hari di Alun-Alun Surya Kencana berkisar 5°C - 10°C.",
                status = "active",
                isRecommended = false,
                isPopular = true
            ),
            Mountain(
                id = "merbabu",
                name = "Gunung Merbabu",
                slug = "gunung-merbabu",
                location = "Boyolali, Jawa Tengah",
                province = "Jawa Tengah",
                description = "Gunung Merbabu menawarkan sabana hijau membentang luas dengan pemandangan Gunung Merapi yang gagah dari kejauhan.",
                elevationMeters = 3145,
                difficulty = "Sedang",
                images = listOf(
                    "https://images.unsplash.com/photo-1519681393784-d120267933ba?w=800"
                ),
                requirements = listOf(
                    "Identitas Diri Resmi (KTP/SIM)",
                    "Surat Keterangan Sehat",
                    "Perlengkapan standar pendakian"
                ),
                safetyInformation = "Jalur Selo memiliki sabana terbuka tanpa perlindungan pepohonan dari angin malam.",
                status = "active",
                isRecommended = true,
                isPopular = false
            ),
            Mountain(
                id = "prau",
                name = "Gunung Prau",
                slug = "gunung-prau",
                location = "Wonosobo, Jawa Tengah",
                province = "Jawa Tengah",
                description = "Terkenal dengan julukan Golden Sunrise terbaik se-Asia Tenggara dan bukit Teletubbies di kawasan dataran tinggi Dieng.",
                elevationMeters = 2565,
                difficulty = "Mudah",
                images = listOf(
                    "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=800"
                ),
                requirements = listOf(
                    "Identitas Diri",
                    "Surat Bebas Narkoba/Sehat",
                    "Sepatu outdoor berprofil anti-selip"
                ),
                safetyInformation = "Embun es sering muncul pada bulan Juni - Agustus di kawasan Puncak Prau.",
                status = "active",
                isRecommended = true,
                isPopular = true
            )
        )
    }
}
