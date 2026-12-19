# GoSummit Mobile

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-Firebase%20(Auth%20%7C%20Firestore)-FFCA28?logo=firebase&logoColor=black)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-0F9D58)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-0F9D58)

**GoSummit** adalah aplikasi Android modern berbasis **Kotlin** dan **Jetpack Compose** untuk ekosistem pendakian gunung. Aplikasi ini menggabungkan layanan **pemesanan tiket pendakian (SIMAKSI/booking)**, **e-ticket berbasis QR Code**, **utilitas keselamatan & perencanaan pendakian real-time** (cuaca gunung, gempa BMKG, estimasi waktu, biaya, hingga keselamatan termal), serta **panel operasional** untuk **Admin** dan **Pengelola Basecamp**.

---

## Daftar Isi

- [Fitur Utama](#fitur-utama)
- [Tech Stack & Dependensi](#tech-stack--dependensi)
- [Integrasi Layanan & API Eksternal](#integrasi-layanan--api-eksternal)
- [Arsitektur & Struktur Proyek](#arsitektur--struktur-proyek)
- [Skema Koleksi & Keamanan Firestore](#skema-koleksi--keamanan-firestore)
- [Prasyarat & Cara Menjalankan](#prasyarat--cara-menjalankan)
- [Menjalankan Pengujian (Testing)](#menjalankan-pengujian-testing)
- [Dokumentasi Desain](#dokumentasi-desain)

---

## Fitur Utama

### 1. Untuk Pendaki (`user`)
- **Autentikasi Lengkap**: Login, registrasi akun, dan reset kata sandi melalui Firebase Authentication, dilengkapi validasi status akun aktif/diblokir.
- **Beranda & Eksplorasi Gunung**: Telusuri daftar gunung, pencarian & filter, detail informasi jalur/elevasi/harga, jadwal kuota tersedia, serta ulasan & rating komunitas pendaki.
- **Alur Pemesanan & Pembayaran**: Formulir data pendaki & kontak darurat, ringkasan biaya transparan, pembayaran terintegrasi (`MockPaymentProvider` untuk simulasi transaksi), hingga penerbitan e-ticket otomatis.
- **E-Ticket & QR Code**: Tiket digital lengkap dengan QR Code (ZXing) untuk verifikasi *check-in* dan *check-out* di pos basecamp.
- **Home Screen Widget**: Widget tiket pendakian (`SummitTicketWidgetProvider`) yang menampilkan hitung mundur jadwal pendakian langsung di layar utama Android dan diperbarui berkala menggunakan WorkManager.
- **Notifikasi Perangkat**: Sinkronisasi notifikasi siaran admin dan pembaruan tiket secara berkala di latar belakang (`NotificationSyncWorker`).
- **Profil & Deep Link**: Edit profil, unggah & potong foto profil, preferensi tema (Terang/Gelap) dengan gaya antarmuka *Liquid Glass* (Haze), serta dukungan deep link `gosummit://profile` dan `https://gosummit.app/profile`.
- **Berita & Kontak Basecamp**: Informasi berita gunung terbaru dan direktori kontak darurat/basecamp.

### 2. Utilitas & Keselamatan Pendaki
- **Prakiraan Cuaca Gunung (`weather`)**: Data cuaca saat ini, per jam, dan prakiraan 7 hari berbasis elevasi gunung (suhu, *apparent temperature*, angin, hembusan angin, kelembapan, curah hujan, indeks UV, visibilitas, titik embun) melalui **Open-Meteo API** lengkap dengan pencarian lokasi dan cache offline.
- **Info Gempa Real-Time (`earthquake`)**: Pemantauan gempa terbaru, gempa M ≥ 5.0, dan gempa dirasakan beserta peta guncangan (*shakemap*) langsung dari **BMKG TEWS API** dengan cache lokal.
- **Estimasi Biaya & Logistik (`hiking_cost`)**: Perhitungan estimasi anggaran dan kebutuhan logistik rombongan pendakian.
- **Estimasi Waktu Pendakian (`hiking_time`)**: Kalkulasi perkiraan durasi perjalanan pendakian berdasarkan parameter jalur/elevasi.
- **Keselamatan Termal (`thermal_safety`)**: Evaluasi risiko dingin/hipotermia berdasarkan ketinggian, suhu, dan kecepatan angin.
- **Kalkulator Ilmiah (`calculator`)**: Evaluasi ekspresi matematika dan konversi satuan menggunakan **Math.js API v4** dengan *fallback* evaluator lokal saat offline (`LocalMathExpressionEvaluator`).

### 3. Untuk Pengelola Basecamp (`basecamp_manager`)
- **Dashboard Basecamp**: Ringkasan operasional khusus gunung yang berada dalam wewenang pengelola (`managedMountainIds`).
- **Manajemen Jadwal Gunung Terkelola**: Membuat dan memperbarui jadwal serta kuota pendakian untuk gunung yang ditugaskan.
- **QR Scanner Check-in / Check-out**: Pemindai QR tiket pendaki berbasis **CameraX** dan **Google ML Kit Barcode Scanning** untuk verifikasi jumlah peserta (*pax*), *check-in*, dan *check-out* di lapangan.

### 4. Untuk Administrator (`admin`)
- **Dashboard Admin**: Ringkasan metrik operasional gunung, pemesanan, pendapatan, dan aktivitas pengguna.
- **Manajemen Gunung**: Tambah, ubah, dan hapus data gunung beserta foto.
- **Manajemen Jadwal & Kuota**: Pengaturan jadwal pendakian per gunung dan pemantauan kuota akhir pekan.
- **Manajemen Pemesanan & Tiket**: Pemantauan seluruh transaksi booking lintas periode.
- **Manajemen Pengguna**: Pengelolaan peran (`user`, `basecamp_manager`, `admin`), penetapan gunung kelolaan, serta tindakan moderasi (ban/unban/hapus akun).
- **Siaran Notifikasi**: Pengiriman pengumuman kepada seluruh pendaki atau target tertentu.
- **Audit Log**: Pencatatan log operasional admin dan basecamp yang bersifat *immutable* (`admin_audit_logs`).

---

## Tech Stack & Dependensi

| Kategori | Teknologi / Library | Versi |
| :--- | :--- | :--- |
| **Bahasa** | Kotlin | `2.4.21` |
| **Build Tool** | Android Gradle Plugin (AGP) / Gradle | `9.2.1` / `9.4.1` |
| **SDK** | Compile SDK `37` • Target SDK `36` • Min SDK `26` | Java `11` |
| **UI Framework** | Jetpack Compose (Compose BOM) & Material 3 | `2026.02.01` |
| **Navigasi** | Navigation Compose | `2.10.2` |
| **Efek Visual** | Haze (`haze`, `haze-blur`, `haze-glass`) | `2.3.0` |
| **Pemuatan Gambar** | Coil Compose (dengan shared memory & 64 MB disk cache) | `2.7.0` |
| **Backend & Auth** | Firebase BoM (Auth, Cloud Firestore, Storage) | `35.0.2` |
| **Background Task** | AndroidX WorkManager (`work-runtime-ktx`) | `2.10.0` |
| **Kamera & QR** | CameraX (`1.4.2`), ML Kit Barcode Scanning (`17.3.0`), ZXing Core (`3.5.4`) | — |
| **Splash Screen** | AndroidX Core SplashScreen | `1.0.1` |
| **Pengujian** | JUnit 4 (`4.13.2`), Coroutines Test (`1.9.0`), Compose UI Test, Espresso (`3.7.0`) | — |

---

## Integrasi Layanan & API Eksternal

| Layanan | Kegunaan | Endpoint / Catatan |
| :--- | :--- | :--- |
| **Firebase** | Autentikasi, database real-time Firestore, aturan keamanan RBAC | Membutuhkan `app/google-services.json` |
| **Open-Meteo API** | Prakiraan cuaca gunung 7 hari & pencarian geocoding | `api.open-meteo.com/v1/forecast` & `geocoding-api.open-meteo.com/v1/search` (tanpa API key) |
| **BMKG TEWS API** | Info gempa terbaru, M ≥ 5.0, gempa dirasakan, dan shakemap | `data.bmkg.go.id/DataMKG/TEWS/*.json` (tanpa API key) |
| **Math.js Web Service** | Evaluasi batch ekspresi ilmiah & konversi satuan | `api.mathjs.org/v4/` (tanpa API key + fallback offline) |
| **Cloudinary** | Unggah foto profil / media (*unsigned upload preset*) | Dikonfigurasi di `CloudinaryUploader.kt` |

---

## Arsitektur & Struktur Proyek

Proyek ini menerapkan pendekatan **MVVM (Model–View–ViewModel)** dengan pemisahan lapisan **feature-based** (`core`, `data`, `domain`, `feature`, `ui`):

```text
GoSummit/
├── app/
│   ├── build.gradle.kts
│   ├── google-services.json
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/fonts/           # JetBrains Mono & Plus Jakarta Sans
│       │   ├── res/                    # Resources, XML widget, legal raw text
│       │   └── java/com/example/gosummit/
│       │       ├── GoSummitApplication.kt   # Konfigurasi global Coil ImageLoader
│       │       ├── MainActivity.kt          # Entry point & penanganan deep link
│       │       ├── FirebaseManager.kt
│       │       ├── core/
│       │       │   ├── common/         # Komponen UI reusable, formatter, animasi, QR generator
│       │       │   ├── navigation/     # NavRoutes, GoSummitNavHost, bottom bar, shared hero
│       │       │   ├── notification/   # DeviceNotificationHelper & WorkManager sync
│       │       │   ├── util/           # ImageUtils
│       │       │   └── widget/         # SummitTicketWidgetProvider & TicketWidgetUpdateWorker
│       │       ├── data/
│       │       │   ├── payment/        # MockPaymentProvider
│       │       │   ├── remote/         # CloudinaryUploader, MathJsApiClient
│       │       │   └── repository/     # Auth, Mountain, Booking, Payment, Weather, Earthquake, Admin, dll.
│       │       ├── domain/
│       │       │   ├── math/           # LocalMathExpressionEvaluator (offline fallback)
│       │       │   ├── model/          # Data classes domain (Mountain, Booking, Ticket, Weather, dll.)
│       │       │   └── payment/        # Kontrak pembayaran
│       │       ├── feature/            # Modul fitur (ui + viewmodel per fitur)
│       │       │   ├── admin/
│       │       │   ├── auth/
│       │       │   ├── basecamp/
│       │       │   ├── booking/
│       │       │   ├── calculator/
│       │       │   ├── contact/
│       │       │   ├── earthquake/
│       │       │   ├── explore/
│       │       │   ├── hiking_cost/
│       │       │   ├── hiking_time/
│       │       │   ├── home/
│       │       │   ├── mountain_detail/
│       │       │   ├── news/
│       │       │   ├── payment/
│       │       │   ├── profile/
│       │       │   ├── splash/
│       │       │   ├── thermal_safety/
│       │       │   ├── tickets/
│       │       │   └── weather/
│       │       └── ui/theme/           # Material 3 Theme, warna, tipografi, Liquid Glass
│       ├── test/                       # 39 Unit Test
│       └── androidTest/                # 10 Instrumented / Compose UI Test
├── docs/                               # Dokumentasi desain & spesifikasi UI
├── gradle/libs.versions.toml           # Version catalog dependensi
├── firestore.rules                     # Aturan keamanan Firestore (RBAC)
├── build.gradle.kts
└── settings.gradle.kts
```

---

## Skema Koleksi & Keamanan Firestore

Keamanan data diatur secara ketat pada berkas [`firestore.rules`](firestore.rules) dengan prinsip **Least Privilege** (*default deny*) dan **Role-Based Access Control (RBAC)** untuk 3 peran (`user`, `basecamp_manager`, `admin`):

| Koleksi | Deskripsi | Hak Akses Utama |
| :--- | :--- | :--- |
| `mountains` | Data profil gunung & jalur pendakian | Read publik; Write hanya `admin` |
| `schedules` | Jadwal & kuota pendakian | Read publik; Create/Update oleh `admin` & `basecamp_manager` (gunung terkait) |
| `bookings` | Data pemesanan tiket pendaki | Read/Create pemilik, `admin`, atau `basecamp_manager` terkait |
| `tickets` | E-ticket & status check-in/check-out | Read pemilik, `admin`, & `basecamp_manager`; verifikasi lapangan oleh staf |
| `payments` | Catatan transaksi pembayaran | Read/Create pemilik & `admin`; Update/Delete hanya `admin` |
| `users` | Profil pengguna, peran, & status akun | Pengguna dilarang mengubah `role`, `managedMountainIds`, atau status ban sendiri |
| `reviews` | Ulasan & rating komunitas pendaki | Read publik; Create pengguna aktif; moderasi oleh `admin` |
| `notifications` | Siaran pengumuman & notifikasi tiket | Read publik; Create oleh `admin` & notifikasi tiket oleh `basecamp_manager` |
| `settings` | Konfigurasi otomatisasi notifikasi | Read publik; Write hanya `admin` |
| `admin_audit_logs` | Log audit operasional staf | Read `admin`; Create `admin`/`basecamp_manager`; tidak dapat diubah/dihapus |

---

## Prasyarat & Cara Menjalankan

### Prasyarat
- **Android Studio** versi terbaru yang mendukung **AGP 9.2.1** dan **Kotlin 2.4.21**
- **JDK 11** atau lebih baru
- **Android SDK** (Compile SDK 37, Target SDK 36, Min SDK 26)
- Akun **Firebase** (jika ingin menggunakan project Firebase sendiri)

### Langkah Instalasi

1. **Clone repository**
   ```bash
   git clone https://github.com/fairuzjs/gosummit-mobile.git
   cd gosummit-mobile
   ```

2. **Buka di Android Studio**
   - Buka folder `gosummit-mobile` melalui **File → Open**.
   - Android Studio akan otomatis membuat berkas `local.properties` (menunjuk ke lokasi Android SDK lokal) dan melakukan **Gradle Sync**.

3. **Konfigurasi Firebase (Opsional jika mengganti project Firebase)**
   - Ganti berkas `app/google-services.json` dengan konfigurasi dari Firebase Console milik Anda (`applicationId`: `com.example.gosummit`).
   - Aktifkan layanan **Firebase Authentication** (Email/Password) dan **Cloud Firestore**.
   - Deploy aturan keamanan Firestore menggunakan Firebase CLI:
     ```bash
     firebase deploy --only firestore:rules
     ```

4. **Jalankan Aplikasi**
   - Pilih emulator atau perangkat Android fisik (Android 8.0 / API 26 ke atas), lalu klik **Run** (`Shift + F10`) atau melalui terminal:
     ```bash
     ./gradlew installDebug
     ```

---

## Menjalankan Pengujian (Testing)

Proyek ini dilengkapi dengan **39 unit test** (`app/src/test`) dan **10 instrumented/UI test** (`app/src/androidTest`) yang mencakup logika autentikasi, booking, kuota jadwal, kalkulator, cuaca, gempa, notifikasi, tema, keamanan admin, hingga widget tiket.

- **Menjalankan Unit Test (JVM)**
  ```bash
  ./gradlew testDebugUnitTest
  ```

- **Menjalankan Instrumented / Compose UI Test** (memerlukan emulator atau perangkat Android terhubung)
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

- **Build APK Debug**
  ```bash
  ./gradlew assembleDebug
  ```

---

## Dokumentasi Desain

Beberapa dokumen spesifikasi desain dan referensi antarmuka tersedia di direktori `docs/`:
- [`docs/design/admin-dashboard-redesign.md`](docs/design/admin-dashboard-redesign.md) — Spesifikasi desain ulang Dashboard Admin (beserta diagram SVG)
- [`docs/design/weather-open-meteo.md`](docs/design/weather-open-meteo.md) — Dokumentasi integrasi cuaca Open-Meteo
- [`docs/feedback-redesign.md`](docs/feedback-redesign.md) — Desain sistem komponen umpan balik & notifikasi UI
- [`docs/design/booking-flow/`](docs/design/booking-flow/) — Cuplikan antarmuka alur pemesanan & pembayaran
