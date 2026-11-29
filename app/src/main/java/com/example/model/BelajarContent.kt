package com.example.model

sealed class BelajarBlock {
    data class Paragraph(val text: String) : BelajarBlock()
    data class BulletList(val items: List<String>) : BelajarBlock()
    data class ArabicExample(val arabic: String, val caption: String) : BelajarBlock()
    data class Note(val text: String) : BelajarBlock()
    data class Dalil(val text: String) : BelajarBlock()
    data object MakharijImage : BelajarBlock()
}

data class BelajarSection(
    val title: String,
    val blocks: List<BelajarBlock>
)

val TAJWID_SECTIONS = listOf(
    BelajarSection(
        title = "Makharijul Huruf (tempat keluar huruf)",
        blocks = listOf(
            BelajarBlock.Paragraph("Ada 5 tempat utama dan 17 makhraj untuk 28 huruf hijaiyah."),
            BelajarBlock.MakharijImage,
            BelajarBlock.BulletList(
                listOf(
                    "Al-Jauf (rongga mulut), 1 makhraj: huruf mad ا و ي",
                    "Al-Halq (tenggorokan), 3 makhraj: pangkal ء ه; tengah ع ح; ujung غ خ",
                    "Al-Lisan (lidah), 10 makhraj: ق | ك | ج ش ي | ض | ل | ن | ر | ط د ت | ظ ذ ث | ص س ز",
                    "Asy-Syafatain (dua bibir), 2 makhraj: ف (bibir bawah dengan ujung gigi seri atas); ب م و (kedua bibir)",
                    "Al-Khaisyum (rongga hidung), 1 makhraj: tempat keluarnya ghunnah (dengung)"
                )
            )
        )
    ),
    BelajarSection(
        title = "Sifat Huruf",
        blocks = listOf(
            BelajarBlock.Paragraph("Sifat yang berlawanan (5 pasang):"),
            BelajarBlock.BulletList(
                listOf(
                    "Hams (nafas mengalir): فَحَثَّهُ شَخْصٌ سَكَتَ | lawannya Jahr (selain huruf hams)",
                    "Syiddah (suara tertahan): أَجِدُ قَطٍ بَكَتْ | Rakhawah (suara mengalir): selain syiddah dan tawassuth | Tawassuth (sedang): لِنْ عُمَر",
                    "Isti'la (pangkal lidah naik, tebal): خُصَّ ضَغْطٍ قِظْ | lawannya Istifal (tipis, selainnya)",
                    "Ithbaq (lidah menempel langit-langit): ص ض ط ظ | lawannya Infitah",
                    "Idzlaq (ringan di ujung lidah/bibir): فَرَّ مِنْ لُبِّ | lawannya Ishmat"
                )
            ),
            BelajarBlock.Paragraph("Sifat tanpa lawan (7):"),
            BelajarBlock.BulletList(
                listOf(
                    "Shafir (desis): ص س ز",
                    "Qalqalah (pantulan saat sukun): قُطْبُ جَدٍّ",
                    "Lin (lunak): و ي sukun setelah fathah",
                    "Inhiraf (condong): ل ر | Takrir (bergetar): ر (tidak boleh diulang-ulang)",
                    "Tafasysyi (menyebar): ش | Istithalah (memanjang): ض"
                )
            ),
            BelajarBlock.ArabicExample("أَنْ يَضْرِبَ", "Qalqalah: huruf ق ط ب ج د mati"),
            BelajarBlock.ArabicExample("الْفَلَقِ", "Qalqalah kubra (waqaf)")
        )
    ),
    BelajarSection(
        title = "Hukum Nun Sukun dan Tanwin",
        blocks = listOf(
            BelajarBlock.Paragraph("Bertemu huruf hijaiyah, ada 4 hukum:"),
            BelajarBlock.BulletList(listOf("Izhhar halqi (jelas, tanpa dengung) bila bertemu ء ه ع ح غ خ")),
            BelajarBlock.ArabicExample("مَنْ آمَنَ", "nun sukun + ء"),
            BelajarBlock.ArabicExample("مِنْ هَادٍ", "nun sukun + ه"),
            BelajarBlock.ArabicExample("عَلِيمٌ حَكِيمٌ", "tanwin + ح"),
            BelajarBlock.BulletList(listOf("Idgham bighunnah (lebur dengan dengung) bila bertemu ي ن م و (yanmu)")),
            BelajarBlock.ArabicExample("مَنْ يَقُولُ", "nun sukun + ي"),
            BelajarBlock.ArabicExample("مِنْ وَالٍ", "nun sukun + و"),
            BelajarBlock.ArabicExample("وُجُوهٌ يَوْمَئِذٍ نَاعِمَةٌ", "tanwin + ن"),
            BelajarBlock.BulletList(listOf("Idgham bilaghunnah (lebur tanpa dengung) bila bertemu ل ر")),
            BelajarBlock.ArabicExample("مِنْ رَبِّهِمْ", "nun sukun + ر"),
            BelajarBlock.ArabicExample("غَفُورٌ رَحِيمٌ", "tanwin + ر"),
            BelajarBlock.BulletList(listOf("Iqlab (diganti mim, dengung) bila bertemu ب")),
            BelajarBlock.ArabicExample("مِنْ بَعْدِ", "nun sukun + ب"),
            BelajarBlock.ArabicExample("سَمِيعٌ بَصِيرٌ", "tanwin + ب"),
            BelajarBlock.BulletList(listOf("Ikhfa' haqiqi (samar, dengung) bila bertemu 15 huruf sisanya: ت ث ج د ذ ز س ش ص ض ط ظ ف ق ك")),
            BelajarBlock.ArabicExample("مِنْ قَبْلُ", "nun sukun + ق"),
            BelajarBlock.ArabicExample("أَنْتُمْ", "nun sukun + ت"),
            BelajarBlock.ArabicExample("قَوْلًا سَدِيدًا", "tanwin + س"),
            BelajarBlock.Note("Pengecualian: bila nun sukun dan huruf idgham (ي ن م و) berada dalam satu kata, dibaca jelas (izhhar mutlaq): دُنْيَا، صِنْوَانٌ، قِنْوَانٌ، بُنْيَانٌ.")
        )
    ),
    BelajarSection(
        title = "Hukum Mim Sukun",
        blocks = listOf(
            BelajarBlock.Paragraph("Ada 3 hukum:"),
            BelajarBlock.BulletList(listOf("Ikhfa' syafawi: mim sukun bertemu ب, dibaca samar dengan dengung 2 harakat")),
            BelajarBlock.ArabicExample("تَرْمِيهِمْ بِحِجَارَةٍ", "mim sukun + ب"),
            BelajarBlock.BulletList(listOf("Idgham mimi (mitslain shaghir): mim sukun bertemu م, lebur dengan dengung")),
            BelajarBlock.ArabicExample("كَمْ مِنْ فِئَةٍ", "mim sukun + م"),
            BelajarBlock.BulletList(listOf("Izhhar syafawi: mim sukun bertemu huruf selain م dan ب, dibaca jelas (lebih hati-hati pada و dan ف)")),
            BelajarBlock.ArabicExample("أَنْعَمْتَ عَلَيْهِمْ", "mim sukun + ع"),
            BelajarBlock.ArabicExample("هُمْ فِيهَا", "mim sukun + ف"),
            BelajarBlock.Note("Ghunnah musyaddadah: nun dan mim bertasydid wajib berdengung 2 harakat, contoh إِنَّ، ثُمَّ.")
        )
    ),
    BelajarSection(
        title = "Seluruh Mad",
        blocks = listOf(
            BelajarBlock.Paragraph("Mad = memanjangkan bacaan. Ukuran harakat mengikuti riwayat Hafs dari 'Ashim (1 harakat = sekejap jari)."),
            BelajarBlock.BulletList(listOf("Mad Thabi'i (asli), 2 harakat: tidak bertemu hamzah atau sukun.")),
            BelajarBlock.ArabicExample("قَالَ، يَقُولُ، قِيلَ", "huruf mad ا و ي"),
            BelajarBlock.BulletList(listOf("Mad Badal, 2 harakat: hamzah mendahului huruf mad.")),
            BelajarBlock.ArabicExample("آمَنُوا، إِيمَانًا", "hamzah + mad"),
            BelajarBlock.BulletList(
                listOf(
                    "Mad 'Iwadh, 2 harakat: waqaf pada tanwin fathah, dibaca عَلِيمَا.",
                    "Mad Shilah Qashirah, 2 harakat: ha dhamir di antara dua huruf hidup bukan hamzah."
                )
            ),
            BelajarBlock.ArabicExample("لَهُ مَا فِي السَّمَاوَاتِ", "ha dhamir + selain hamzah"),
            BelajarBlock.BulletList(listOf("Mad Wajib Muttashil, 4–5 harakat: huruf mad bertemu hamzah dalam satu kata.")),
            BelajarBlock.ArabicExample("جَاءَ، السَّمَاءِ", "muttashil"),
            BelajarBlock.BulletList(
                listOf(
                    "Mad Jaiz Munfashil, 2/4/5 harakat: huruf mad bertemu hamzah di kata berikutnya.",
                    "Mad Shilah Thawilah, 4–5 harakat: ha dhamir bertemu hamzah."
                )
            ),
            BelajarBlock.ArabicExample("يَا أَيُّهَا، بِمَا أُنْزِلَ", "munfashil"),
            BelajarBlock.ArabicExample("مَالَهُ أَخْلَدَهُ", "shilah thawilah"),
            BelajarBlock.BulletList(
                listOf(
                    "Mad 'Aridh lis-Sukun, 2/4/6 harakat: huruf mad sebelum huruf terakhir yang diwaqafkan.",
                    "Mad Layyin, 2/4/6 harakat: wau/ya sukun setelah fathah saat waqaf."
                )
            ),
            BelajarBlock.ArabicExample("الرَّحِيمْ، نَسْتَعِينْ", "'aridh lis-sukun"),
            BelajarBlock.ArabicExample("خَوْفْ، قُرَيْشْ", "layyin"),
            BelajarBlock.BulletList(
                listOf("Mad Lazim, 6 harakat: huruf mad bertemu sukun asli/tasydid. Kilmi (dalam kata) dan Harfi (pada huruf awal surah), masing-masing mutsaqqal (bertasydid) dan mukhaffaf.")
            ),
            BelajarBlock.ArabicExample("الضَّالِّينَ", "kilmi mutsaqqal"),
            BelajarBlock.ArabicExample("آلْآنَ", "kilmi mukhaffaf"),
            BelajarBlock.ArabicExample("الٓمٓ", "harfi mutsaqqal"),
            BelajarBlock.ArabicExample("قٓ، نٓ", "harfi mukhaffaf")
        )
    )
)

val FIQIH_SECTIONS = listOf(
    BelajarSection(
        title = "Kedudukan & Dalil Shalat",
        blocks = listOf(
            BelajarBlock.BulletList(
                listOf(
                    "Shalat lima waktu adalah rukun Islam kedua dan kewajiban atas setiap muslim yang baligh dan berakal (HR. Bukhari no. 8, Muslim no. 16).",
                    "QS. An-Nisa: 103: shalat adalah kewajiban yang waktunya telah ditentukan.",
                    "\"Shalatlah kalian sebagaimana kalian melihat aku shalat.\" (HR. Bukhari no. 631)",
                    "Anak diajarkan shalat sejak usia 7 tahun dan dibimbing tegas pada usia 10 tahun (HR. Abu Dawud no. 495, dishahihkan Al-Albani)."
                )
            )
        )
    ),
    BelajarSection(
        title = "Syarat Sah Shalat",
        blocks = listOf(
            BelajarBlock.BulletList(
                listOf(
                    "Islam, berakal, dan tamyiz",
                    "Suci dari hadats kecil dan besar (QS. Al-Maidah: 6)",
                    "Suci badan, pakaian, dan tempat dari najis",
                    "Menutup aurat",
                    "Masuk waktu shalat",
                    "Menghadap kiblat (QS. Al-Baqarah: 144)"
                )
            )
        )
    ),
    BelajarSection(
        title = "Waktu Shalat Lima Waktu",
        blocks = listOf(
            BelajarBlock.BulletList(
                listOf(
                    "Subuh: terbit fajar shadiq sampai terbit matahari",
                    "Zhuhur: matahari tergelincir sampai bayangan benda sama dengan panjangnya",
                    "Ashar: berakhirnya waktu zhuhur sampai matahari terbenam (makruh menunda hingga menguning)",
                    "Maghrib: matahari terbenam sampai hilang mega merah",
                    "Isya: hilang mega merah sampai pertengahan malam"
                )
            ),
            BelajarBlock.Dalil("Dalil: HR. Muslim no. 612 tentang penjelasan waktu-waktu shalat.")
        )
    ),
    BelajarSection(
        title = "Wudhu",
        blocks = listOf(
            BelajarBlock.Paragraph("Fardhu wudhu (QS. Al-Maidah: 6):"),
            BelajarBlock.BulletList(
                listOf(
                    "Niat dalam hati",
                    "Membasuh wajah",
                    "Membasuh kedua tangan sampai siku",
                    "Mengusap kepala",
                    "Membasuh kedua kaki sampai mata kaki",
                    "Berurutan (tertib)"
                )
            ),
            BelajarBlock.Paragraph("Sunnah: membaca basmalah, bersiwak, mencuci telapak tangan, berkumur dan istinsyaq, mengulang basuhan tiga kali, menyela jari, dan berdoa sesudahnya."),
            BelajarBlock.Paragraph("Pembatal wudhu: keluar sesuatu dari dua jalan (buang air, kentut), tidur lelap, hilang akal (pingsan/gila/mabuk)."),
            BelajarBlock.Dalil("Dalil: tata cara wudhu Nabi dari Utsman bin Affan (HR. Bukhari no. 159, Muslim no. 226)."),
            BelajarBlock.Note("Sebagian ulama berbeda pendapat pada niat, tertib, dan masalah bersentuhan kulit atau menyentuh kemaluan. Ikuti penjelasan ustadz.")
        )
    ),
    BelajarSection(
        title = "Rukun Shalat (menurut mayoritas ulama)",
        blocks = listOf(
            BelajarBlock.BulletList(
                listOf(
                    "Berdiri bagi yang mampu",
                    "Takbiratul ihram",
                    "Membaca Al-Fatihah di setiap rakaat",
                    "Ruku' dengan thuma'ninah",
                    "I'tidal dengan thuma'ninah",
                    "Sujud dengan thuma'ninah (tujuh anggota: dahi dan hidung, dua telapak tangan, dua lutut, ujung dua kaki)",
                    "Duduk di antara dua sujud dengan thuma'ninah",
                    "Duduk dan membaca tasyahud akhir",
                    "Shalawat kepada Nabi dalam tasyahud akhir (menurut Syafi'i dan Hanbali)",
                    "Salam pertama",
                    "Tertib"
                )
            ),
            BelajarBlock.Dalil("Dalil: \"Tidak sah shalat orang yang tidak membaca Fatihatul Kitab\" (HR. Bukhari no. 756, Muslim no. 394); hadits orang yang salah shalatnya agar thuma'ninah (HR. Bukhari no. 757, Muslim no. 397).")
        )
    ),
    BelajarSection(
        title = "Tata Cara Shalat Berurutan",
        blocks = listOf(
            BelajarBlock.BulletList(
                listOf(
                    "Berdiri menghadap kiblat, niat dalam hati",
                    "Takbiratul ihram sambil mengangkat tangan sejajar bahu (HR. Bukhari no. 735)",
                    "Bersedekap, tangan kanan di atas tangan kiri (HR. Bukhari no. 740)",
                    "Doa iftitah, ta'awudz, basmalah, Al-Fatihah, \"Amin\", lalu surat atau ayat Al-Qur'an",
                    "Takbir lalu ruku': سُبْحَانَ رَبِّيَ الْعَظِيمِ",
                    "Bangkit i'tidal: سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ lalu رَبَّنَا وَلَكَ الْحَمْدُ (HR. Bukhari no. 689)",
                    "Takbir lalu sujud: سُبْحَانَ رَبِّيَ الْأَعْلَى (HR. Muslim no. 772)",
                    "Duduk antara dua sujud: رَبِّ اغْفِرْ لِي, lalu sujud kedua",
                    "Tasyahud awal pada shalat 3 atau 4 rakaat, lalu berdiri",
                    "Tasyahud akhir, shalawat, dan salam ke kanan lalu ke kiri"
                )
            ),
            BelajarBlock.ArabicExample(
                "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنْ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
                "Bacaan Tasyahud"
            ),
            BelajarBlock.Dalil("Tasyahud: HR. Bukhari no. 831, Muslim no. 402. Shalawat Ibrahimiyyah: HR. Bukhari no. 3370.")
        )
    ),
    BelajarSection(
        title = "Pembatal Shalat",
        blocks = listOf(
            BelajarBlock.BulletList(
                listOf(
                    "Berbicara dengan sengaja (HR. Muslim no. 537)",
                    "Makan dan minum",
                    "Berhadats",
                    "Terbuka aurat dan tidak segera ditutup",
                    "Banyak bergerak berturut-turut tanpa keperluan",
                    "Meninggalkan rukun atau syarat dengan sengaja",
                    "Berpaling dari kiblat dengan seluruh badan"
                )
            )
        )
    ),
    BelajarSection(
        title = "Shalat Sunnah Rawatib",
        blocks = listOf(
            BelajarBlock.Paragraph("\"Barangsiapa shalat dua belas rakaat sehari semalam secara sukarela, Allah bangunkan baginya rumah di surga.\" (HR. Muslim no. 728)"),
            BelajarBlock.BulletList(
                listOf(
                    "2 rakaat sebelum Subuh",
                    "4 rakaat sebelum Zhuhur dan 2 rakaat sesudahnya",
                    "2 rakaat sesudah Maghrib",
                    "2 rakaat sesudah Isya"
                )
            )
        )
    ),
    BelajarSection(
        title = "Shalat bagi yang Berhalangan",
        blocks = listOf(
            BelajarBlock.BulletList(
                listOf(
                    "Sakit: berdiri, jika tidak mampu duduk, jika tidak mampu berbaring miring (HR. Bukhari no. 1117)",
                    "Musafir: boleh mengqashar shalat 4 rakaat menjadi 2 rakaat (QS. An-Nisa: 101; HR. Muslim no. 686), dan menjamak sesuai kebutuhan."
                )
            )
        )
    )
)

data class PanduanSection(val title: String, val bullets: List<String>)

val PANDUAN_USTADZ = listOf(
    PanduanSection(
        "Alur kerja harian ustadz",
        listOf(
            "Input Pembelajaran: isi pencapaian tiap santri; santri otomatis berstatus Hadir.",
            "Presensi: tandai izin/sakit; yang tidak ada input otomatis Alfa. Tekan Simpan Presensi.",
            "Pengingat Mengaji: atur jam, jenis (ziyadah/tilawah/murajaah), dan hari notifikasi.",
            "Laporan WhatsApp: pilih santri dan periode, cek isi pesan, lalu kirim ke wali.",
            "Kalender Kehadiran: pantau hadir (hijau) dan alfa (merah) per santri; wali melihat kalender anaknya sendiri."
        )
    )
)

val PANDUAN_WALI = listOf(
    PanduanSection(
        "Memulai & melihat pencapaian ananda",
        listOf(
            "Masuk dengan akun wali, lalu buka Dashboard Ananda.",
            "Kartu utama menampilkan hafalan saat ini, jadwal mengaji, dan peringkat ananda.",
            "Riwayat mengaji tiap sesi ada di bagian Lihat Riwayat Mengaji."
        )
    ),
    PanduanSection(
        "Pengingat mengaji di rumah",
        listOf(
            "Buka menu Pengingat Mengaji, lalu aktifkan izin notifikasi di perangkat ini.",
            "Anak mengaji tatap muka hanya Senin–Rabu; di hari lain, pengingat mengajak mengaji ziyadah, tilawah, dan murajaah di rumah."
        )
    ),
    PanduanSection(
        "Administrasi & SPP",
        listOf("Menu Administrasi & Bukti untuk melihat tagihan dan mengunggah bukti transfer.")
    )
)

val PANDUAN_BACA = listOf(
    PanduanSection(
        "Cara membaca laporan pencapaian",
        listOf(
            "Cincin persentase: rata-rata progres tahsin, murajaah, ziyadah, tilawah, dan materi.",
            "Ziyadah = hafalan baru; Murajaah = mengulang hafalan lama; Tahsin/Tilawah = perbaikan dan bacaan Al-Qur'an; Materi = tajwid/fiqih (Rabu).",
            "Nilai 1–5 (bintang) menilai kelancaran setiap kegiatan; makin tinggi makin baik. Catatan ustadz ada di bawah kegiatan.",
            "Target harian/pekanan/bulanan: Tercapai ✅ bila jumlah ayat/baris sudah memenuhi target, Proses bila belum."
        )
    ),
    PanduanSection(
        "Cara membaca kehadiran",
        listOf(
            "Hijau = hadir, merah = tidak hadir (alfa), kuning = izin, biru = sakit, abu-abu = bukan hari jadwal.",
            "Pada hari jadwal yang sudah lewat tanpa input pencapaian dan tanpa keterangan izin/sakit, santri otomatis tercatat Alfa.",
            "Alfa dihitung sejak sesi pertama santri tercatat. Ustadz dapat mengubah status menjadi izin/sakit lewat menu Presensi.",
            "Persentase kehadiran = hadir ÷ (hadir + izin + sakit + alfa)."
        )
    )
)
