package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppRoleInfo(
    val code: String,
    val title: String,
    val summary: String
)

enum class AppApiCategory(val label: String) {
    REST_API("REST API"),
    CLOUD_SDK("Cloud SDK"),
    ON_DEVICE_SDK("On-Device SDK"),
    ANDROID_API("Android API")
}

@Immutable
data class AppApiServiceInfo(
    val name: String,
    val category: AppApiCategory,
    val sourceOrEndpoint: String,
    val purpose: String,
    val offlineSupport: String
)

enum class AppMathGroup(val title: String, val badge: String) {
    SCIENTIFIC_AND_CALCULATOR(
        title = "Kalkulator & Pemodelan Ilmiah",
        badge = "8 Fitur"
    ),
    OPERATIONAL_AND_ANALYTICS(
        title = "Perhitungan Operasional & Analitik",
        badge = "4 Fitur"
    )
}

@Immutable
data class AppMathFeatureInfo(
    val number: Int,
    val title: String,
    val locationLabel: String,
    val formulaSummary: String,
    val group: AppMathGroup
)

@Immutable
data class DeveloperMemberInfo(
    val name: String,
    val role: String
) {
    val initials: String
        get() {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.isEmpty() -> "GS"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }
}

@Immutable
data class DataAttributionInfo(
    val provider: String,
    val detail: String
)

/**
 * Single source of truth for the "Tentang Aplikasi" (App Information) popup in GoSummit.
 */
object AppInfoContent {
    const val APP_NAME = "GoSummit"
    const val APP_TAGLINE = "Platform Reservasi Pendakian, Keselamatan Gunung & Kalkulasi Lapangan"
    const val VERSION_LABEL = "v1.0"
    const val ANDROID_COMPAT_LABEL = "Android 8.0+ (API 26–36)"
    const val RELEASE_YEAR = "2026"
    const val COPYRIGHT_LABEL = "© 2026 GoSummit"

    const val OVERVIEW_DESCRIPTION =
        "GoSummit adalah aplikasi pendakian gunung Indonesia yang memadukan pemesanan tiket resmi (SIMAKSI), " +
            "verifikasi E-Ticket QR Code secara real-time, pemantauan cuaca dan gempa bumi, serta rangkaian alat " +
            "hitung matematis untuk perencanaan pendakian yang aman dan terukur."

    const val SAFETY_DISCLAIMER =
        "Seluruh estimasi suhu puncak, waktu tempuh, kebutuhan logistik, cuaca, dan jarak gempa disediakan " +
            "sebagai alat bantu perencanaan. Keputusan keselamatan di lapangan wajib mengacu pada kondisi aktual " +
            "serta arahan resmi pengelola basecamp atau balai taman nasional."

    val ROLES: List<AppRoleInfo> = listOf(
        AppRoleInfo(
            code = "user",
            title = "Pendaki",
            summary = "Eksplorasi gunung, booking tiket & manifest rombongan, E-Ticket QR Code, widget hitung mundur, ulasan komunitas, serta utilitas cuaca, gempa & kalkulator."
        ),
        AppRoleInfo(
            code = "basecamp_manager",
            title = "Pengelola Basecamp",
            summary = "Kelola booking, kuota, dan harga jadwal khusus gunung yang ditugaskan serta pemindaian QR Check-in & Check-out pendaki secara real-time."
        ),
        AppRoleInfo(
            code = "admin",
            title = "Admin",
            summary = "Manajemen global katalog gunung, jadwal & kuota seluruh jalur, pengaturan role akun, verifikasi booking, dan dashboard analitik operasional."
        )
    )

    val IMPORTANT_APIS: List<AppApiServiceInfo> = listOf(
        AppApiServiceInfo(
            name = "Math.js Web Service API v4",
            category = AppApiCategory.REST_API,
            sourceOrEndpoint = "POST https://api.mathjs.org/v4/",
            purpose = "Evaluasi deret rumus multi-baris, variabel berantai, fungsi ilmiah (sqrt, atan, log, pow), dan konversi satuan di Kalkulator mode Formula & Seri.",
            offlineSupport = "Fallback evaluator lokal Kotlin otomatis"
        ),
        AppApiServiceInfo(
            name = "Open-Meteo Weather & Geocoding API",
            category = AppApiCategory.REST_API,
            sourceOrEndpoint = "api.open-meteo.com & geocoding-api.open-meteo.com",
            purpose = "Prakiraan cuaca terkini, per jam (24 jam), dan 7 hari (suhu, hujan, angin, UV, tekanan, titik embun, terbit/terbenam) serta pencarian wilayah Indonesia.",
            offlineSupport = "Cache JSON lokal per koordinat"
        ),
        AppApiServiceInfo(
            name = "BMKG TEWS Open Data API",
            category = AppApiCategory.REST_API,
            sourceOrEndpoint = "data.bmkg.go.id & cdn.bmkg.go.id",
            purpose = "Data gempa bumi Indonesia real-time (terbaru, M 5.0+, dirasakan/MMI) lengkap dengan peta guncangan (Shakemap).",
            offlineSupport = "Cache lokal respons BMKG"
        ),
        AppApiServiceInfo(
            name = "Firebase Authentication & Cloud Firestore",
            category = AppApiCategory.CLOUD_SDK,
            sourceOrEndpoint = "Firebase BoM 35.0.2",
            purpose = "Autentikasi akun, sinkronisasi real-time katalog gunung, jadwal, kuota transaksional, booking, E-Ticket, ulasan komunitas, notifikasi, dan RBAC.",
            offlineSupport = "Sinkronisasi real-time & Firestore Rules"
        ),
        AppApiServiceInfo(
            name = "Cloudinary Upload API v1.1",
            category = AppApiCategory.REST_API,
            sourceOrEndpoint = "api.cloudinary.com/v1_1/.../image/upload",
            purpose = "Unggah dan hosting gambar profil, banner pendaki, serta media aplikasi melalui unsigned upload preset.",
            offlineSupport = "Membutuhkan koneksi saat unggah"
        ),
        AppApiServiceInfo(
            name = "Google ML Kit Barcode Scanning + CameraX",
            category = AppApiCategory.ON_DEVICE_SDK,
            sourceOrEndpoint = "ML Kit 17.3.0 & CameraX 1.4.2",
            purpose = "Pemindaian QR Code E-Ticket langsung via kamera untuk proses Check-in & Check-out pendaki oleh Pengelola Basecamp dan Admin.",
            offlineSupport = "Deteksi QR berjalan penuh di perangkat"
        ),
        AppApiServiceInfo(
            name = "ZXing Core QR Engine",
            category = AppApiCategory.ON_DEVICE_SDK,
            sourceOrEndpoint = "com.google.zxing:core:3.5.4",
            purpose = "Pembuatan gambar QR Code E-Ticket terverifikasi dari token tiket (qrTokenHash / kode tiket).",
            offlineSupport = "Berjalan 100% offline"
        ),
        AppApiServiceInfo(
            name = "Android WorkManager & AppWidget",
            category = AppApiCategory.ANDROID_API,
            sourceOrEndpoint = "androidx.work & AppWidgetProvider",
            purpose = "Sinkronisasi latar belakang notifikasi perangkat serta pembaruan berkala widget hitung mundur jadwal pendakian di layar utama.",
            offlineSupport = "Terjadwal otomatis oleh sistem Android"
        )
    )

    val MATH_FEATURES: List<AppMathFeatureInfo> = listOf(
        // Bagian 1: Kalkulator & Pemodelan Ilmiah (8 Fitur)
        AppMathFeatureInfo(
            number = 1,
            title = "Kalkulator Standar",
            locationLabel = "Menu Kalkulator · Tab Standar",
            formulaSummary = "Aritmetika dasar (+, −, ×, ÷, %, ±), proteksi pembagian nol, dan format angka Indonesia.",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        AppMathFeatureInfo(
            number = 2,
            title = "Kalkulator Formula & Seri (Math.js API v4)",
            locationLabel = "Menu Kalkulator · Tab Formula & Seri",
            formulaSummary = "Evaluasi ekspresi multi-baris berbasis variabel, fungsi ilmiah (sqrt, sin, cos, atan, log, pow), dan konversi satuan (m→ft, km→mile, kg→lb, °C→°F).",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        AppMathFeatureInfo(
            number = 3,
            title = "Estimasi Biaya & Iuran Patungan",
            locationLabel = "Menu Biaya & Logistik · Tab Biaya",
            formulaSummary = "Total tiket (harga × pendaki), transportasi, konsumsi (harian × hari × pendaki), sewa alat/gas, grand total, dan iuran per orang.",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        AppMathFeatureInfo(
            number = 4,
            title = "Logistik Air, Kalori (MET) & Gas",
            locationLabel = "Menu Biaya & Logistik · Tab Air, Kalori & Gas",
            formulaSummary = "Kalori MET berbasis beban tas (6,0 + 0,15 × beban) + faktor elevasi ≥ 2.500 mdpl (× 1,12), rasio makro 55/25/20, volume air + margin 15%, dan tabung gas (ceil).",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        AppMathFeatureInfo(
            number = 5,
            title = "Estimasi Waktu Tempuh (Naismith & Tobler)",
            locationLabel = "Menu Waktu Tempuh",
            formulaSummary = "Kemiringan atan(elevasi/jarak), Naismith-Langmuir, fungsi eksponensial Tobler v = 6·exp(−3,5·|s+0,05|), penjadwalan modulo 1.440 menit, dan batas putar balik.",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        AppMathFeatureInfo(
            number = 6,
            title = "Suhu Puncak, Wind Chill & Hipotermia",
            locationLabel = "Menu Suhu Puncak",
            formulaSummary = "Environmental Lapse Rate (0,55–0,65°C/100 m), rumus NWS Wind Chill (13,12 + 0,6215T − 11,37V^0,16 + 0,3965TV^0,16), profil 3 elevasi, dan rating sleeping bag.",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        AppMathFeatureInfo(
            number = 7,
            title = "Jarak Episentrum Gempa ke Gunung (Haversine)",
            locationLabel = "Menu Info Gempa BMKG",
            formulaSummary = "Rumus trigonometri bola Haversine (R = 6.371 km) untuk menghitung jarak episentrum gempa terhadap koordinat gunung-gunung Indonesia terdekat.",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        AppMathFeatureInfo(
            number = 8,
            title = "Kalkulasi Cuaca, Grafik 24 Jam & Kurva Matahari",
            locationLabel = "Menu Prakiraan Cuaca",
            formulaSummary = "Konversi azimuth angin ke 8 mata angin, konversi jarak pandang (m→km), normalisasi titik grafik 24 jam, dan posisi matahari kurva sinus sin(fraction·π).",
            group = AppMathGroup.SCIENTIFIC_AND_CALCULATOR
        ),
        // Bagian 2: Perhitungan Operasional & Analitik (4 Fitur)
        AppMathFeatureInfo(
            number = 9,
            title = "Pemesanan Tiket & Sisa Kuota Jadwal",
            locationLabel = "Form Pemesanan & Jadwal",
            formulaSummary = "Sisa kuota real-time (kapasitas − reserved − confirmed) dan total pembayaran (harga × jumlah tiket).",
            group = AppMathGroup.OPERATIONAL_AND_ANALYTICS
        ),
        AppMathFeatureInfo(
            number = 10,
            title = "Dashboard Analitik Admin & Basecamp",
            locationLabel = "Panel Admin & Pengelola Basecamp",
            formulaSummary = "Agregasi omzet terkonfirmasi, rasio okupansi kuota akhir pekan (terisi / kapasitas), pendaki aktif di jalur, dan pengecekan konsistensi kuota.",
            group = AppMathGroup.OPERATIONAL_AND_ANALYTICS
        ),
        AppMathFeatureInfo(
            number = 11,
            title = "Rating & Persentase Kepuasan Komunitas",
            locationLabel = "Halaman Detail Gunung",
            formulaSummary = "Perhitungan rata-rata bintang ulasan (average) dan persentase kepuasan pendaki (rating ≥ 4).",
            group = AppMathGroup.OPERATIONAL_AND_ANALYTICS
        ),
        AppMathFeatureInfo(
            number = 12,
            title = "Statistik Profil & Widget Hitung Mundur",
            locationLabel = "Halaman Profil & Homescreen Widget",
            formulaSummary = "Agregasi total pendakian, tiket, rekor puncak tertinggi (max), serta konversi selisih waktu menuju jadwal ke hari, jam, dan menit.",
            group = AppMathGroup.OPERATIONAL_AND_ANALYTICS
        )
    )

    val DEVELOPER_TEAM: List<DeveloperMemberInfo> = listOf(
        DeveloperMemberInfo(
            name = "Danendra Fairuz",
            role = "Project Lead & Android Frontend"
        ),
        DeveloperMemberInfo(
            name = "Tubagus Daffa",
            role = "UI/UX Designer"
        ),
        DeveloperMemberInfo(
            name = "Maulana Ramadhan",
            role = "Backend, Firebase & API Integration"
        ),
        DeveloperMemberInfo(
            name = "Gaza Syahid",
            role = "QR Generator & Role Access Developer"
        )
    )

    val TECH_STACK: List<String> = listOf(
        "Kotlin",
        "Jetpack Compose",
        "Material Design 3",
        "Haze Liquid Glass",
        "MVVM & StateFlow",
        "Coroutines",
        "Navigation Compose",
        "Coil",
        "Firebase BoM 35",
        "CameraX & ML Kit",
        "ZXing Core",
        "WorkManager"
    )

    val DATA_ATTRIBUTIONS: List<DataAttributionInfo> = listOf(
        DataAttributionInfo(
            provider = "BMKG Indonesia",
            detail = "Data gempa bumi & Shakemap resmi (bmkg.go.id)"
        ),
        DataAttributionInfo(
            provider = "Open-Meteo & GeoNames",
            detail = "Prakiraan cuaca & geocoding wilayah Indonesia (CC BY 4.0)"
        ),
        DataAttributionInfo(
            provider = "Math.js API v4",
            detail = "Layanan evaluasi ekspresi matematika daring (api.mathjs.org)"
        )
    )
}
