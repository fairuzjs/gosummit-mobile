package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class BasecampContact(
    val id: String,
    val basecampName: String,
    val mountainName: String,
    val trailName: String,
    val location: String,
    val province: String,
    val phoneNumber: String,
    val whatsappNumber: String,
    val imageUrl: String,
    val operationalHours: String,
    val status: String = "Buka",
    val description: String = "",
    val elevationMeters: Int = 0
)

val STATIC_BASECAMP_CONTACTS = listOf(
    // === 1. GUNUNG SUMBING (2 Basecamp) ===
    BasecampContact(
        id = "sumbing-garung",
        basecampName = "Basecamp Garung",
        mountainName = "Gunung Sumbing",
        trailName = "Jalur Garung (Klasik)",
        location = "Dusun Garung, Butuh, Kalikajar, Wonosobo",
        province = "Jawa Tengah",
        phoneNumber = "+6281228519404",
        whatsappNumber = "6281228519404",
        imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=400",
        operationalHours = "24 Jam",
        status = "Buka",
        description = "Pintu masuk paling populer Gunung Sumbing dengan fasilitas ojek lereng, warung logistik lengkap, dan pos evakuasi terpadu.",
        elevationMeters = 1400
    ),
    BasecampContact(
        id = "sumbing-bowongso",
        basecampName = "Basecamp Bowongso",
        mountainName = "Gunung Sumbing",
        trailName = "Jalur Bowongso",
        location = "Bowongso, Kalikajar, Wonosobo",
        province = "Jawa Tengah",
        phoneNumber = "+6285228190345",
        whatsappNumber = "6285228190345",
        imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=400",
        operationalHours = "06.00 – 22.00",
        status = "Buka",
        description = "Jalur ramah lingkungan dengan regulasi bebas rokok dan pengelolaan sampah terpadu yang sangat ketat.",
        elevationMeters = 1600
    ),

    // === 2. GUNUNG MERBABU (3 Basecamp) ===
    BasecampContact(
        id = "merbabu-selo",
        basecampName = "Basecamp Selo Baru",
        mountainName = "Gunung Merbabu",
        trailName = "Jalur Selo (Favorit)",
        location = "Genting, Tarubatang, Selo, Boyolali",
        province = "Jawa Tengah",
        phoneNumber = "+6285741029831",
        whatsappNumber = "6285741029831",
        imageUrl = "https://images.unsplash.com/photo-1519681393784-d120267933ba?w=400",
        operationalHours = "06.00 – 21.00",
        status = "Buka",
        description = "Resort resmi Balai Taman Nasional Gunung Merbabu via Selo dengan sabana luas dan pemandangan Gunung Merapi.",
        elevationMeters = 1800
    ),
    BasecampContact(
        id = "merbabu-suwanting",
        basecampName = "Basecamp Suwanting",
        mountainName = "Gunung Merbabu",
        trailName = "Jalur Suwanting",
        location = "Suwanting, Banyuroto, Sawangan, Magelang",
        province = "Jawa Tengah",
        phoneNumber = "+6281328904512",
        whatsappNumber = "6281328904512",
        imageUrl = "https://images.unsplash.com/photo-1544198365-f5d60b6d8190?w=400",
        operationalHours = "07.00 – 20.00",
        status = "Buka",
        description = "Jalur dengan tantangan medan menanjak dan panorama hutan pinus lebat serta pos mata air alami di pos 3.",
        elevationMeters = 1250
    ),
    BasecampContact(
        id = "merbabu-thekelan",
        basecampName = "Basecamp Thekelan",
        mountainName = "Gunung Merbabu",
        trailName = "Jalur Thekelan (Legendaris)",
        location = "Thekelan, Batur, Getasan, Semarang",
        province = "Jawa Tengah",
        phoneNumber = "+6285640192837",
        whatsappNumber = "6285640192837",
        imageUrl = "https://images.unsplash.com/photo-1426604966848-d7adac402bff?w=400",
        operationalHours = "24 Jam",
        status = "Buka",
        description = "Jalur tertua Merbabu yang melewati pos kawah belerang dan tebing Watu Gubug sebelum menuju puncak pemancar.",
        elevationMeters = 1620
    ),

    // === 3. GUNUNG RINJANI (2 Basecamp) ===
    BasecampContact(
        id = "rinjani-sembalun",
        basecampName = "Basecamp Sembalun",
        mountainName = "Gunung Rinjani",
        trailName = "Jalur Sembalun",
        location = "Sembalun Lawang, Sembalun, Lombok Timur",
        province = "Nusa Tenggara Barat",
        phoneNumber = "+6281907865421",
        whatsappNumber = "6281907865421",
        imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=400",
        operationalHours = "07.00 – 20.00",
        status = "Buka",
        description = "Pintu gerbang jalur sabana terpopuler menuju Plawangan Sembalun dan puncak Dewi Anjani 3.726 mdpl.",
        elevationMeters = 1156
    ),
    BasecampContact(
        id = "rinjani-senaru",
        basecampName = "Basecamp Senaru",
        mountainName = "Gunung Rinjani",
        trailName = "Jalur Senaru (Hutan Hujan)",
        location = "Senaru, Bayan, Lombok Utara",
        province = "Nusa Tenggara Barat",
        phoneNumber = "+6287865123908",
        whatsappNumber = "6287865123908",
        imageUrl = "https://images.unsplash.com/photo-1510312305653-8ed496efae75?w=400",
        operationalHours = "07.00 – 19.00",
        status = "Buka",
        description = "Jalur rindang hutan tropis lembap yang menjadi rute tercepat dan ternyaman menuju Danau Segara Anak.",
        elevationMeters = 601
    ),

    // === 4. GUNUNG SEMERU (2 Basecamp) ===
    BasecampContact(
        id = "semeru-ranupani",
        basecampName = "Resort Ranupani",
        mountainName = "Gunung Semeru",
        trailName = "Jalur Ranupani",
        location = "Desa Ranupani, Senduro, Lumajang",
        province = "Jawa Timur",
        phoneNumber = "+6281233876543",
        whatsappNumber = "6281233876543",
        imageUrl = "https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=400",
        operationalHours = "24 Jam",
        status = "Siaga",
        description = "Kantor Resort Ranupani Balai Besar TNBTS. Posko pusat registrasi simaksi dan informasi status vulkanik Mahameru.",
        elevationMeters = 2200
    ),
    BasecampContact(
        id = "semeru-senduro",
        basecampName = "Posko Informasi Senduro",
        mountainName = "Gunung Semeru",
        trailName = "Pos Aju Transit & Logistik",
        location = "Jl. Raya Senduro No. 12, Lumajang",
        province = "Jawa Timur",
        phoneNumber = "+6281336712901",
        whatsappNumber = "6281336712901",
        imageUrl = "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=400",
        operationalHours = "06.00 – 22.00",
        status = "Buka",
        description = "Posko transit kendaraan jip 4x4, pemeriksaan kesehatan dokter resmi, dan koordinasi porter lokal.",
        elevationMeters = 650
    ),

    // === 5. GUNUNG GEDE PANGRANGO (3 Basecamp) ===
    BasecampContact(
        id = "gede-cibodas",
        basecampName = "Resort Cibodas (TNGGP)",
        mountainName = "Gunung Gede Pangrango",
        trailName = "Jalur Cibodas",
        location = "Cimacan, Cipanas, Cianjur",
        province = "Jawa Barat",
        phoneNumber = "+6287820129845",
        whatsappNumber = "6287820129845",
        imageUrl = "https://images.unsplash.com/photo-1519681393784-d120267933ba?w=400",
        operationalHours = "06.30 – 20.00",
        status = "Buka",
        description = "Pintu pendakian berbatu teratur dengan fasilitas pos air terjun Cibeureum, pos air panas, dan Kandang Badak.",
        elevationMeters = 1400
    ),
    BasecampContact(
        id = "gede-gunungputri",
        basecampName = "Basecamp Gunung Putri",
        mountainName = "Gunung Gede Pangrango",
        trailName = "Jalur Gunung Putri",
        location = "Sukatani, Pacet, Cianjur",
        province = "Jawa Barat",
        phoneNumber = "+6281912034981",
        whatsappNumber = "6281912034981",
        imageUrl = "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=400",
        operationalHours = "06.00 – 21.00",
        status = "Buka",
        description = "Jalur favorit tercepat menuju Alun-Alun Surya Kencana dengan tanjakan legendaris Tanah Merah.",
        elevationMeters = 1450
    ),
    BasecampContact(
        id = "gede-selabintana",
        basecampName = "Basecamp Selabintana",
        mountainName = "Gunung Gede Pangrango",
        trailName = "Jalur Selabintana (Liar)",
        location = "Warnasari, Sukabumi",
        province = "Jawa Barat",
        phoneNumber = "+6285860192834",
        whatsappNumber = "6285860192834",
        imageUrl = "https://images.unsplash.com/photo-1544198365-f5d60b6d8190?w=400",
        operationalHours = "07.00 – 18.00",
        status = "Buka",
        description = "Rute terpanjang dan terliar di selatan Gunung Gede dengan keanekaragaman flora dan fauna rimba tropis.",
        elevationMeters = 960
    ),

    // === 6. GUNUNG PRAU (3 Basecamp) ===
    BasecampContact(
        id = "prau-patakbanteng",
        basecampName = "Basecamp Patak Banteng",
        mountainName = "Gunung Prau",
        trailName = "Jalur Patak Banteng",
        location = "Patakbanteng, Kejajar, Wonosobo",
        province = "Jawa Tengah",
        phoneNumber = "+6282243567890",
        whatsappNumber = "6282243567890",
        imageUrl = "https://images.unsplash.com/photo-1426604966848-d7adac402bff?w=400",
        operationalHours = "24 Jam",
        status = "Buka",
        description = "Rute paling ramai dan cepat menuju Bukit Teletubbies Prau, dilengkapi ojek pos 1 dan toilet basecamp luas.",
        elevationMeters = 2090
    ),
    BasecampContact(
        id = "prau-dieng",
        basecampName = "Basecamp Dieng Kulon",
        mountainName = "Gunung Prau",
        trailName = "Jalur Dieng (Landai)",
        location = "Dieng Kulon, Batur, Banjarnegara",
        province = "Jawa Tengah",
        phoneNumber = "+6281391204856",
        whatsappNumber = "6281391204856",
        imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=400",
        operationalHours = "06.00 – 22.00",
        status = "Buka",
        description = "Jalur landai dan ramah keluarga yang dimulai dari kawasan wisata Candi Arjuna dan menara pandang Dieng.",
        elevationMeters = 2060
    ),
    BasecampContact(
        id = "prau-kalilembu",
        basecampName = "Basecamp Kalilembu",
        mountainName = "Gunung Prau",
        trailName = "Jalur Kalilembu",
        location = "Kalilembu, Kejajar, Wonosobo",
        province = "Jawa Tengah",
        phoneNumber = "+6285290184723",
        whatsappNumber = "6285290184723",
        imageUrl = "https://images.unsplash.com/photo-1510312305653-8ed496efae75?w=400",
        operationalHours = "24 Jam",
        status = "Buka",
        description = "Alternatif jalur nyaman dan tidak terlalu padat dengan jalur tanah berundak dan pemandangan Gunung Sindoro.",
        elevationMeters = 2075
    )
)
