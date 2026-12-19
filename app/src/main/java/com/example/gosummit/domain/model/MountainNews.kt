package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class MountainNews(
    val id: String,
    val title: String,
    val mountainName: String,
    val category: String,
    val categoryIcon: String,
    val readTimeMinutes: Int,
    val releaseTime: String,
    val releaseDate: String,
    val verifiedSource: String,
    val imageUrl: String,
    val isHeadline: Boolean = false,
    val keyTakeaways: List<String>,
    val content: String,
    val relatedBasecampName: String,
    val relatedBasecampLocation: String,
    val relatedBasecampPhone: String,
    val relatedBasecampWa: String
)

val STATIC_MOUNTAIN_NEWS = listOf(
    // 1. SOROTAN UTAMA (HEADLINE)
    MountainNews(
        id = "news-merbabu-kuota",
        title = "Kuota Booking Online Gunung Merbabu via Selo Ditambah Mulai Pekan Depan",
        mountainName = "Gunung Merbabu",
        category = "Regulasi",
        categoryIcon = "📋",
        readTimeMinutes = 3,
        releaseTime = "2 jam lalu",
        releaseDate = "07 Nov 2026, 14:30 WIB",
        verifiedSource = "Balai TN Gunung Merbabu",
        imageUrl = "https://images.unsplash.com/photo-1519681393784-d120267933ba?w=800",
        isHeadline = true,
        keyTakeaways = listOf(
            "Kuota pendakian jalur Selo resmi ditingkatkan dari 400 menjadi 600 pendaki per hari mulai Senin depan.",
            "Registrasi simaksi wajib dilakukan secara online melalui portal resmi BTNGMb H-30 hingga H-1.",
            "Sistem kuota baru tetap mewajibkan pemeriksaan perlengkapan wajib di Pos 1 sebelum pendakian dimulai."
        ),
        content = """
            Balai Taman Nasional Gunung Merbabu (BTNGMb) resmi mengumumkan penambahan kuota harian pendaki untuk jalur Selo, Boyolali. Kebijakan ini diambil menyusul selesainya pemulihan vegetasi sabana serta optimalisasi fasilitas posko pemeriksaan mandiri.
            
            Kepala BTNGMb menyampaikan bahwa penambahan kuota ini bertujuan untuk mengakomodasi tingginya antusiasme pendaki menjelang musim akhir tahun, sembari tetap menjaga daya dukung ekosistem pegunungan.
            
            Seluruh calon pendaki diimbau untuk memastikan pendaftaran telah terverifikasi sebelum tiba di posko basecamp. Pemeriksaan ketat terkait perlengkapan logistik, kantong sampah pribadi, serta perlengkapan darurat tetap diberlakukan tanpa toleransi demi keselamatan bersama.
        """.trimIndent(),
        relatedBasecampName = "Basecamp Selo Baru",
        relatedBasecampLocation = "Selo, Boyolali, Jawa Tengah",
        relatedBasecampPhone = "+6285741029831",
        relatedBasecampWa = "6285741029831"
    ),

    // 2. COMPACT 1 (INFO JALUR)
    MountainNews(
        id = "news-sumbing-jembatan",
        title = "Pemeliharaan Jembatan Pos 1 Jalur Garung Selesai, Pendakian Normal 24 Jam",
        mountainName = "Gunung Sumbing",
        category = "Info Jalur",
        categoryIcon = "🚧",
        readTimeMinutes = 2,
        releaseTime = "4 jam lalu",
        releaseDate = "07 Nov 2026, 12:15 WIB",
        verifiedSource = "Basecamp Garung Resmi",
        imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=600",
        isHeadline = false,
        keyTakeaways = listOf(
            "Jembatan perlintasan Pos 1 Kalikajar telah selesai diperbaiki dan kini kokoh dilewati pejalan kaki.",
            "Layanan ojek lereng beroperasi normal kembali dengan tarif resmi paguyuban.",
            "Pendaki diimbau tetap berhati-hati saat hujan karena jalur tanah merah cenderung licin."
        ),
        content = """
            Pengelola Basecamp Garung Gunung Sumbing mengumumkan bahwa proses perbaikan jembatan penghubung antara Basecamp dan Pos 1 telah selesai sepenuhnya hari ini.
            
            Sebelumnya, jalur sempat mengalami pengalihan sementara akibat luapan aliran air saat hujan deras pekan lalu. Kini lintasan telah diperkuat dengan pondasi baja dan kayu ulin yang aman dilalui para pendaki.
            
            Pelayanan pendaftaran simaksi, penitipan kendaraan, serta armada ojek lereng kembali beroperasi penuh 24 jam seperti sedia kala.
        """.trimIndent(),
        relatedBasecampName = "Basecamp Garung",
        relatedBasecampLocation = "Kalikajar, Wonosobo, Jawa Tengah",
        relatedBasecampPhone = "+6281228519404",
        relatedBasecampWa = "6281228519404"
    ),

    // 3. COMPACT 2 (CUACA)
    MountainNews(
        id = "news-bmkg-suhu-dingin",
        title = "Prakiraan BMKG: Suhu Puncak Jawa Tengah Turun Hingga 5°C pada Dini Hari",
        mountainName = "Sumbing & Sindoro",
        category = "Cuaca",
        categoryIcon = "🌧️",
        readTimeMinutes = 3,
        releaseTime = "6 jam lalu",
        releaseDate = "07 Nov 2026, 10:00 WIB",
        verifiedSource = "BMKG Stasiun Klimatologi",
        imageUrl = "https://images.unsplash.com/photo-1544198365-f5d60b6d8190?w=600",
        isHeadline = false,
        keyTakeaways = listOf(
            "Suhu malam hingga dini hari di puncak diperkirakan mencapai 5°C hingga 7°C.",
            "Wajib membawa sleeping bag bertoleransi dingin tinggi, jaket windproof, dan thermal blanket.",
            "Waspadai potensi kabut tebal yang dapat membatasi jarak pandang di bawah 10 meter."
        ),
        content = """
            Stasiun Klimatologi BMKG Jawa Tengah mengeluarkan peringatan penurunan suhu udara signifikan di kawasan pegunungan Wonosobo, Temanggung, dan Magelang untuk 3 hari ke depan.
            
            Fenomena angin monsun timur yang kering memicu pelepasan panas bumi secara cepat di malam hari, sehingga suhu puncak Gunung Sumbing, Sindoro, dan Prau dapat anjlok hingga 5°C menjelang waktu fajar.
            
            Para pendaki sangat disarankan untuk mengatur ritme summit attack, tidak memisahkan diri dari rombongan, serta memastikan asupan kalori dan cairan hangat terjaga guna menghindari bahaya hipotermia.
        """.trimIndent(),
        relatedBasecampName = "Basecamp Bowongso",
        relatedBasecampLocation = "Kalikajar, Wonosobo, Jawa Tengah",
        relatedBasecampPhone = "+6285228190345",
        relatedBasecampWa = "6285228190345"
    ),

    // 4. COMPACT 3 (REGULASI)
    MountainNews(
        id = "news-semeru-plastik",
        title = "Balai Besar TNBTS Perketat Aturan Bawa Tisu Basah & Kantong Plastik Sekali Pakai",
        mountainName = "Gunung Semeru",
        category = "Regulasi",
        categoryIcon = "📋",
        readTimeMinutes = 4,
        releaseTime = "1 hari lalu",
        releaseDate = "06 Nov 2026, 16:45 WIB",
        verifiedSource = "Balai Besar TNBTS",
        imageUrl = "https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=600",
        isHeadline = false,
        keyTakeaways = listOf(
            "Larangan mutlak membawa tisu basah berbahan sintetis ke kawasan konservasi TNBTS.",
            "Pemeriksaan packing di Pos Ranupani ditingkatkan dengan sistem barcode sampah bawaan.",
            "Pelanggaran pembuangan sampah sembarangan dikenakan sanksi blacklist nasional."
        ),
        content = """
            Balai Besar Taman Nasional Bromo Tengger Semeru (TNBTS) mempertegas komitmen bebas sampah di seluruh pos jalur pendakian. Regulasi terbaru melarang keras penggunaan tisu basah plastik sekali pakai yang sulit terurai secara hayati.
            
            Setiap pendaki yang melakukan registrasi di Pos Ranupani akan diberikan trashbag khusus berlabel identitas rombongan. Jumlah logistik berbungkus plastik yang dibawa naik wajib dihitung kembali saat turun.
            
            Pengelola mengajak seluruh komunitas pencinta alam untuk menjadi pelopor gerakan Zero Waste Hiking demi kelestarian alam Mahameru.
        """.trimIndent(),
        relatedBasecampName = "Resort Ranupani",
        relatedBasecampLocation = "Senduro, Lumajang, Jawa Timur",
        relatedBasecampPhone = "+6281233876543",
        relatedBasecampWa = "6281233876543"
    ),

    // 5. COMPACT 4 (INFO JALUR)
    MountainNews(
        id = "news-rinjani-air",
        title = "Debit Mata Air Pos 2 Jalur Sembalun Melimpah Usai Hujan Awal Musim",
        mountainName = "Gunung Rinjani",
        category = "Info Jalur",
        categoryIcon = "🚧",
        readTimeMinutes = 2,
        releaseTime = "1 hari lalu",
        releaseDate = "06 Nov 2026, 09:30 WITA",
        verifiedSource = "Pengelola TNGR Rinjani",
        imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=600",
        isHeadline = false,
        keyTakeaways = listOf(
            "Sumber mata air Pos 2 Sembalun mengalir deras dan jernih untuk kebutuhan minum pendaki.",
            "Kran penampungan air bersih di shelter Pos 2 telah difungsikan kembali.",
            "Tetap disarankan menggunakan tablet pemurni air atau merebus air sebelum dikonsumsi."
        ),
        content = """
            Kabar gembira bagi para pendaki Gunung Rinjani yang melintasi jalur Sembalun. Berdasarkan pengecekan tim ranger TNGR pagi ini, debit air di sumber mata air Pos 2 dilaporkan melimpah dan mengalir stabil.
            
            Kondisi ini sangat meringankan beban logistik pendaki yang sebelumnya harus membawa persediaan air ekstra sejak pintu rimba.
            
            Meskipun demikian, para pendaki tetap diimbau untuk menjaga kebersihan area sekitar mata air dan tidak mencuci peralatan makan secara langsung di bak penampungan utama.
        """.trimIndent(),
        relatedBasecampName = "Basecamp Sembalun",
        relatedBasecampLocation = "Sembalun, Lombok Timur, NTB",
        relatedBasecampPhone = "+6281907865421",
        relatedBasecampWa = "6281907865421"
    ),

    // 6. COMPACT 5 (TIPS & GEAR)
    MountainNews(
        id = "news-prau-tenda",
        title = "Panduan Memilih Tenda 4-Season Tahan Angin Puncak Prau Saat Musim Pancaroba",
        mountainName = "Gunung Prau",
        category = "Tips & Gear",
        categoryIcon = "⛺",
        readTimeMinutes = 5,
        releaseTime = "2 hari lalu",
        releaseDate = "05 Nov 2026, 11:00 WIB",
        verifiedSource = "Tim SAR Prau Basecamp",
        imageUrl = "https://images.unsplash.com/photo-1426604966848-d7adac402bff?w=600",
        isHeadline = false,
        keyTakeaways = listOf(
            "Pilih tenda model geodetic atau semi-geodetic dengan frame aluminium alloy minimal 8.5mm.",
            "Pasang guyline dan pasak sudut minimal 20cm dengan penindih batu di Bukit Teletubbies.",
            "Pastikan ventilasi silang terbuka sedikit untuk mencegah kondensasi uap napas menjadi es."
        ),
        content = """
            Kawasan puncak Gunung Prau dikenal memiliki hamparan camp ground terbuka yang rentan terhadap tiupan angin kencang saat peralihan musim.
            
            Tim SAR Basecamp Patak Banteng merilis rekomendasi teknis mendirikan tenda yang aman bagi pendaki. Penggunaan tenda berbahan ripstop nylon dengan rating waterproof minimal 3.000 mm sangat disarankan agar terhindar dari rembesan air hujan badai.
            
            Selain itu, pemasangan pasak harus diperkuat dengan menaruh batu penopang pada tali pengencang (*guyline*) agar struktur tenda kokoh menahan hembusan angin malam.
        """.trimIndent(),
        relatedBasecampName = "Basecamp Patak Banteng",
        relatedBasecampLocation = "Kejajar, Wonosobo, Jawa Tengah",
        relatedBasecampPhone = "+6282243567890",
        relatedBasecampWa = "6282243567890"
    ),

    // 7. COMPACT 6 (CUACA)
    MountainNews(
        id = "news-gede-kabut",
        title = "Waspada Kabut Tebal di Jalur Gunung Putri Gede Pangrango Menjelang Petang",
        mountainName = "Gunung Gede Pangrango",
        category = "Cuaca",
        categoryIcon = "🌧️",
        readTimeMinutes = 3,
        releaseTime = "2 hari lalu",
        releaseDate = "05 Nov 2026, 17:20 WIB",
        verifiedSource = "Balai Besar TNGGP",
        imageUrl = "https://images.unsplash.com/photo-1510312305653-8ed496efae75?w=600",
        isHeadline = false,
        keyTakeaways = listOf(
            "Jarak pandang menurun di bawah 5 meter mulai pukul 16.30 WIB di atas Pos 3.",
            "Dilarang keras memotong jalur setapak (*shortcut*) yang berisiko keluar dari trek resmi.",
            "Pastikan headlamp dengan baterai cadangan terisi penuh dan peluit darurat mudah dijangkau."
        ),
        content = """
            Balai Besar Taman Nasional Gunung Gede Pangrango (TNGGP) mengingatkan seluruh rombongan pendaki via jalur Gunung Putri mengenai potensi turunnya kabut tebal yang kerap terjadi menjelang senja.
            
            Kondisi kelembapan tinggi di punggungan hutan rapat dapat mengaburkan tanda jalur pendakian. Rombongan diwajibkan untuk berjalan beriringan dan tidak membiarkan anggota tim tertinggal di belakang.
            
            Apabila terjadi disorientasi rute akibat kabut pekat, pendaki diminta untuk berhenti di titik shelter terdekat dan segera menghubungi kontak call center darurat TNGGP.
        """.trimIndent(),
        relatedBasecampName = "Basecamp Gunung Putri",
        relatedBasecampLocation = "Pacet, Cianjur, Jawa Barat",
        relatedBasecampPhone = "+6281912034981",
        relatedBasecampWa = "6281912034981"
    )
)

