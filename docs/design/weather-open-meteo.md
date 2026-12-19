# Cuaca Gunung — Open-Meteo

## Menggunakan API

Untuk prototipe dan penggunaan nonkomersial, endpoint publik tidak memerlukan akun atau API key.

1. Buka https://open-meteo.com/en/docs.
2. Pilih latitude/longitude, variabel current/hourly/daily, dan timezone `auto`.
3. Salin URL yang dihasilkan. Aplikasi ini sudah menyusun URL dari lokasi pilihan pengguna.

Contoh sederhana (koordinat hanya contoh permintaan, bukan titik basecamp terverifikasi):

```text
https://api.open-meteo.com/v1/forecast?latitude=-7.45&longitude=110.44&current=temperature_2m,relative_humidity_2m,weather_code&timezone=auto
```

Pencarian lokasi menggunakan `https://geocoding-api.open-meteo.com/v1/search` dengan `name`, `count=10`, `language=id`, dan `format=json`.

Endpoint gratis ditujukan untuk penggunaan nonkomersial dan tidak menjamin uptime. Batas publik yang didokumentasikan saat implementasi: 600 panggilan/menit, 5.000/jam, 10.000/hari, 300.000/bulan. Jumlah variabel/rentang data dapat memengaruhi perhitungan pemakaian. Untuk penggunaan komersial, pilih paket di https://open-meteo.com/en/pricing dan gunakan endpoint pelanggan sesuai paket. Simpan key berbayar di backend/proxy, bukan di APK.

## Mengaktifkan cuaca gunung

- Buka admin → edit gunung → **Titik cuaca (opsional)**.
- Isi latitude dan longitude basecamp dan/atau puncak yang sudah diverifikasi. Gunakan titik desimal.
- Elevasi basecamp opsional; jika kosong, Open-Meteo menggunakan estimasi elevasi. Puncak memakai ketinggian puncak dari data gunung.
- Simpan, lalu buka beranda → **Cuaca Gunung** → **Pilih gunung**.
- Data lama tetap kompatibel. Gunung tanpa koordinat menampilkan pesan bahwa lokasi cuaca belum tersedia. Pencarian daerah bisa langsung digunakan tanpa mengubah data gunung.
- Nama kota/desa dapat memiliki banyak hasil serupa. Periksa wilayah dan koordinat lokasi yang dipilih. Pencarian daerah tidak otomatis dianggap sebagai lokasi puncak.

## Perilaku

- Kondisi terkini: suhu, suhu terasa, kelembapan, angin/arah/hembusan, tekanan permukaan, tutupan awan.
- Prakiraan per jam: peluang dan jumlah presipitasi, jarak pandang, UV, titik embun; grafik suhu/hujan/angin dan pilihan jam.
- Pemilihan jam mengubah ilustrasi, suhu, dan kartu detail. Tombol kembali ke sekarang mengembalikan data current.
- Prakiraan 7 hari dapat dibuka untuk melihat rincian; kartu matahari menggunakan hari yang dipilih.
- Waktu menggunakan timestamp Unix dan zona lokasi yang dikembalikan API; WIB/WITA/WIT tidak mengikuti zona perangkat.
- Jumlah presipitasi per jam adalah akumulasi satu jam sebelum timestamp. Data kosong tetap kosong, bukan nol.
- Animasi Canvas mengikuti kode WMO, siang/malam, dan kecepatan angin. Dapat dijeda dan berhenti saat layar tidak aktif; pengaturan animasi sistem dihormati.
- Refresh manual lewat tombol atau tarik halaman. Refresh otomatis paling cepat setiap 15 menit ketika halaman aktif. Mengambil ulang data tidak menjamin model penyedia sudah berubah.
- Cache disk menyimpan maksimal 12 lokasi; lokasi terakhir disimpan terpisah. Cache dapat dibersihkan Android. Jika gagal memperbarui, data tersimpan tetap terlihat beserta waktu aslinya dan pesan kegagalan.
- Data berasal dari model, bukan sensor realtime jalur atau peringatan resmi. Tidak ada penilaian otomatis bahwa jalur aman.

## Struktur

- `domain/model/Weather.kt`: lokasi, kondisi, prakiraan, kode cuaca, koordinat dan waktu.
- `data/repository/WeatherRepository.kt`: HTTPS, parser JSON, geocoding, cache.
- `feature/weather/viewmodel/WeatherViewModel.kt`: pemilihan lokasi/jam, debounce pencarian, pemuatan dan pemulihan error.
- `feature/weather/ui/WeatherScreen.kt`: halaman, grafik, rincian dan interaksi.
- `feature/weather/ui/WeatherScene.kt`: ilustrasi Canvas dengan lifecycle.
- `WeatherTest.kt`: parser, null/zero, koordinat, cache lokasi, zona waktu, rentang jam.
- `WeatherLiveSmokeTest.kt`: tes emulator opsional dengan jaringan, pemilihan jam, grafik hujan, dan dialog detail. Jalankan dengan argumen instrumentation `weatherLive=true`; tanpa argumen ini tes dilewati.

Tidak diperlukan dependensi jaringan tambahan pada runtime. Izin INTERNET sudah tersedia. Tidak ada izin GPS tambahan karena lokasi dipilih dari pencarian atau titik gunung.

## Pemeriksaan manual

1. Cari daerah, pilih hasil, periksa data dan zona waktu.
2. Ganti lokasi saat pemuatan/pencarian berlangsung; hasil sebelumnya tidak boleh menimpa pilihan baru.
3. Pilih jam malam/hujan, lihat ilustrasi dan rincian berubah; kembali ke sekarang.
4. Pilih grafik Hujan/Angin, sentuh grafik, buka penjelasan kartu dan rincian hari.
5. Putuskan jaringan setelah satu lokasi berhasil dimuat; refresh harus mempertahankan data dan waktu terakhir.
6. Buka kembali aplikasi saat offline; cache lokasi terakhir harus tetap tersedia jika belum dibersihkan sistem.
7. Uji gunung tanpa koordinat, basecamp saja, dan basecamp+puncak.
8. Periksa ukuran font besar, jeda animasi, dan kembali dari background.

Sumber: https://open-meteo.com/en/docs, https://open-meteo.com/en/docs/geocoding-api, https://open-meteo.com/en/pricing.

## Hasil verifikasi implementasi

- `:app:testDebugUnitTest`: 88 tes lulus, termasuk 8 tes cuaca.
- `:app:assembleDebug` dan `:app:assembleDebugAndroidTest`: berhasil.
- Endpoint forecast aktual: 168 jam, 7 hari, unit dan zona waktu sesuai permintaan; endpoint geocoding juga merespons.
- `WeatherLiveSmokeTest` pada emulator Android 14: `OK (1 test)`, termasuk pemilihan jam, grafik hujan, dialog penjelasan, dan prakiraan harian. Hasil terakhir tersimpan di `build/weather-instrumentation.txt`. Untuk tangkapan layar stabil, nonaktifkan animasi emulator selama tes dan aktifkan kembali sesudahnya.
- Pratinjau emulator: `build/weather-current.png`, `build/weather-hourly.png`, `build/weather-details.png`, dan `build/weather-daily.png`.
- Alur offline, font besar, serta koordinat gunung produksi tetap tersedia dalam daftar pemeriksaan manual di atas; belum semuanya diuji di perangkat fisik.
