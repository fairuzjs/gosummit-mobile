# GoSummit — dashboard admin revisi 2

[Mockup SVG](admin-dashboard-redesign.svg) menampilkan seluruh konten gulir pada lebar acuan 412 unit logis. Seluruh angka dalam SVG adalah simulasi, bukan hasil pembacaan database. Status tambahan dan kapasitas akhir pekan tidak dapat disimpulkan dari screenshot awal.

## Status implementasi — 5 November 2026

Desain telah diterapkan pada aplikasi Android. Dashboard menggunakan data Firestore untuk filter periode booking, seluruh rincian status, nilai terkonfirmasi, dan kapasitas akhir pekan. Filter diteruskan ke daftar booking/jadwal. Scan QR ditandai Belum tersedia dan membuka penjelasan; alur check-in belum dibangun. Refresh dashboard membatalkan listener sebelumnya dan kegagalan pembacaan ditampilkan per bagian.

Build APK debug berhasil dan enam unit test agregasi/tanggal lulus. Tampilan diperiksa di emulator pada lebar sekitar 411 dp serta 360 dp dengan font 1,3x; pengaturan emulator dikembalikan setelah pemeriksaan. Navigasi periode booking dan rentang jadwal akhir pekan juga diperiksa. Penulisan transaksi, seed, dan check-in tidak dijalankan saat verifikasi.

## Keputusan desain

- Logo menggantikan tombol kembali; Mode Pendaki ditempatkan di menu tambahan. Back sistem tetap mengikuti navigasi Android.
- Chip Hari Ini / Minggu Ini / Semua mengatur hero booking, dengan default Hari Ini. Total booking dan nilai terkonfirmasi menjadi dua kolom. Tiga status utama tampil menonjol; dibatalkan dan kedaluwarsa tetap tersedia agar jumlahnya cocok dengan total.
- Empat menu: Gunung, Jadwal & kuota, Scan QR / Check-in, Notifikasi. Akses Booking hanya berada pada hero. Ikon memiliki badge biru, emerald, atau amber. Titik hijau selalu disertai teks aktif.
- Kapasitas akhir pekan memakai rentang tanggal eksplisit dan tiga gunung terpadat. Kartu transaksi terpisah dihapus.
- Bottom navigation tidak ditambahkan pada revisi ini. Bar permanen mengambil tinggi layar dan membutuhkan konsistensi pada seluruh modul; perubahan logo memenuhi revisi header dalam lingkup halaman utama. Target sentuh minimal 48 dp serta seluruh kartu yang bisa ditekan membantu ergonomi.

## Mencoba prototipe

Buka SVG langsung sebagai dokumen di browser. Klik chip, atau gunakan Tab lalu tombol panah/Enter/Spasi. Hanya chip periode yang interaktif dengan data simulasi; navigasi, refresh, menu tambahan, utilitas, dan QR masih berupa rancangan visual. Preview gambar di IDE dapat menonaktifkan skrip sehingga hanya menampilkan kondisi awal.

## Definisi filter dan metrik

- Periode berdasarkan `Booking.createdAt`, bukan tanggal pendakian atau tanggal pembayaran. Zona Asia/Jakarta; Hari Ini dimulai 00.00, Minggu Ini dimulai Senin 00.00, batas akhir eksklusif hari/minggu berikutnya. Semua tidak membatasi tanggal. Perbarui rentang saat hari berganti dan layar kembali aktif.
- Status yang dihitung adalah status terkini dari booking yang dibuat pada periode tersebut. Ini bukan jumlah perubahan status atau kas masuk dalam periode itu.
- Total menghitung booking, bukan peserta. Lima status: pending_payment, confirmed, completed, cancelled, expired. Status tak dikenal masuk Lainnya agar rincian tetap cocok dengan total.
- Nilai terkonfirmasi menjumlahkan totalAmount dari booking confirmed dalam periode. Booking completed belum termasuk. Pertahankan penjelasan ini sampai perhitungan keuangan diperbaiki pada pekerjaan terpisah.
- Kelola booking membawa filter periode yang sama ke daftar. Filter hanya memengaruhi hero; status gunung bersifat terkini dan kapasitas akhir pekan memiliki periode sendiri.
- Perubahan filter memperbarui seluruh metrik sekaligus. Pertahankan pilihan selama sesi navigasi; tampilkan loading, gagal, dan data kosong secara berbeda. Jangan mengganti data yang belum dimuat dengan nol.

## Kapasitas akhir pekan

- Sabtu–Minggu terdekat. Senin–Jumat menunjuk akhir pekan mendatang; Sabtu/Minggu tetap menunjuk akhir pekan yang sedang berlangsung, termasuk seluruh jadwal kedua hari. Gunakan Asia/Jakarta dan batas Senin berikutnya pukul 00.00 eksklusif.
- Rentang 7–8 November 2026 pada mockup adalah contoh tetap; aplikasi harus menghitung rentang dinamis.
- Seleksi berdasarkan tanggal mulai pendakian. Sertakan gunung aktif dan jadwal open/full dalam rentang. Kecualikan jadwal closed dari kapasitas yang ditawarkan; tampilkan pemberitahuan penutupan relevan secara terpisah.
- Terisi = reservedCount + confirmedCount. Persentase total = jumlah terisi / jumlah kapasitas; sisa dijumlahkan per jadwal. Kapasitas nol ditampilkan sebagai Tidak ada kapasitas. Keterisian melebihi kapasitas harus ditandai, bukan disembunyikan.
- Kelompokkan menurut mountainId, urutkan rasio keterisian turun lalu jumlah terisi turun. Tampilkan maksimal tiga gunung dengan persentase dan sisa tempat; jangan menyebut semua gunung berisi tinggi sebagai keadaan darurat.
- Contoh: Merbabu 95/100, Prau 90/100, Sumbing 67/100. Total 252/300 = 84%, sisa 48. Seluruh contoh adalah simulasi.
- Lihat jadwal akhir pekan membuka daftar dengan rentang yang sama. Menekan baris gunung menambahkan filter mountainId.
- Ambang visual usulan: <80% normal, 80–<100% amber, >=100% penuh. Ini parameter desain, bukan aturan keselamatan pendakian. Gunakan teks selain warna.
- Tidak ada jadwal: pesan kosong dan aksi Buat jadwal. Kegagalan pembacaan memiliki pesan dan aksi coba lagi tersendiri.

## Scan QR / Check-in

Fitur baru ini belum memiliki route pada navigasi yang diperiksa. Jangan mengarahkannya ke daftar Booking. Pada peluncuran bertahap, sembunyikan atau beri label Belum tersedia sampai fiturnya siap.

Alur target: izin kamera → scan → validasi tiket/jadwal → detail peserta dan status kedatangan → konfirmasi check-in → hasil. Sediakan input kode manual, penanganan tiket tidak valid/dibatalkan/salah jadwal, dan hasil Sudah check-in saat pemindaian berulang. Check-in harus idempoten dan diverifikasi pada sumber data yang berwenang. Tetapkan apakah QR mewakili rombongan atau peserta sebelum implementasi.

## Responsivitas dan aksesibilitas

- Margin 20 dp, gap 12 dp, radius kartu 16 dp dan hero 20 dp. Ikon 22–24 dp dalam badge 36 dp; area sentuh seluruh kartu. Chip dan target tombol header minimal 48 dp.
- Hero dua kolom pada lebar normal. Tumpuk metrik pada layar sempit, font besar, atau nominal panjang; jangan potong nominal atau menyusutkan teks tanpa batas.
- Grid menjadi satu kolom bila label tidak muat. Tinggi kartu mengikuti pembungkusan teks. Gunakan warna bersama teks status, bukan warna saja.
- Penambahan rincian membuat hero lebih tinggi. Target realistis pada layar kecil adalah hero dan baris pertama grid terlihat; seluruh grid dapat memerlukan gulir singkat. Jangan memaksakan semuanya muat dengan font kecil.
- Header dirancang tetap di atas; isi halaman digulir. Utilitas tetap berada di bagian bawah dan bisa dilipat.

## Kebutuhan implementasi berikutnya

AdminDashboardUiState memerlukan selectedPeriod, agregat periode termasuk completedCount, weekendSummary, serta loading/error per bagian. Agregat global dan empat jadwal terbaru pada state sekarang tidak cukup untuk ringkasan akhir pekan. Perlu dukungan filter tanggal pada navigasi booking/jadwal dan normalisasi tanggal jadwal agar tidak bergantung pada pengurutan string tanggal.

Pemeriksaan implementasi nanti: lebar 360/412 dp, font 1x/1.3x/2x, nominal panjang, loading/kosong/gagal/parsial, TalkBack, pergantian hari, batas Senin, navigasi kembali, serta idempotensi check-in. Perbaikan rules dan transaksi produksi tetap pekerjaan terpisah.
