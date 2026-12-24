package com.example.mst_kokokrunch

data class CertificateItem(
    val id: Int,
    val title: String,
    val timeAgo: String,
    val dateLabel: String,
    val organizer: String,
    val location: String,
    val summary: String,
    val imageRes: Int = R.drawable.sertifikasi
)

object CertificateData {
    val items = listOf(
        CertificateItem(
            id = 1,
            title = "SERTIFIKASI PENYEDIA BIBIT\nSAWIT TERPERCAYA",
            timeAgo = "4 hari lalu",
            dateLabel = "20 Desember 2026",
            organizer = "Asosiasi Penangkar Benih Sawit",
            location = "Pekanbaru, Riau",
            summary = "Berkah Palma menerima penghargaan dan pembaruan sertifikasi sebagai penyedia bibit kelapa sawit terpercaya atas konsistensi mutu serta pelayanan distribusi kepada petani.\n\nPenilaian mencakup keterlacakan asal kecambah, standar perawatan bibit di area pembibitan, hingga ketepatan pengiriman bibit siap tanam."
        ),
        CertificateItem(
            id = 2,
            title = "AUDIT MUTU & SELEKSI\nBENIH UNGGUL DxP",
            timeAgo = "2 minggu lalu",
            dateLabel = "10 Desember 2026",
            organizer = "Tim Pengawas Mutu Benih",
            location = "Siak, Riau",
            summary = "Pelaksanaan audit mutu rutin pada blok pembibitan varietas DxP Topaz dan PPKS untuk memastikan bibit yang dipasarkan bebas hama serta memenuhi standar pertumbuhan.\n\nHasil pengecekan menyatakan seluruh batch bibit umur 10–12 bulan layak salur dengan tingkat seleksi ketat pada batang dan daun."
        ),
        CertificateItem(
            id = 3,
            title = "PELATIHAN STANDAR\nPEMBIBITAN PRE-NURSERY",
            timeAgo = "1 bulan lalu",
            dateLabel = "18 November 2026",
            organizer = "Balai Pelatihan Perkebunan",
            location = "Kampar, Riau",
            summary = "Tim lapangan Berkah Palma mengikuti pelatihan intensif mengenai pengelolaan tahap pre-nursery, mulai dari media tanam, intensitas penyiraman, hingga pencegahan penyakit dini.\n\nPenerapan standar ini bertujuan menjaga daya tumbuh benih kecambah tetap optimal sebelum dipindahkan ke tahap main-nursery."
        ),
        CertificateItem(
            id = 4,
            title = "VERIFIKASI ASAL BENIH\nBINAAN PPKS & TOPAZ",
            timeAgo = "3 bulan lalu",
            dateLabel = "22 September 2026",
            organizer = "Lembaga Verifikasi Benih Perkebunan",
            location = "Pekanbaru, Riau",
            summary = "Kegiatan verifikasi dokumen asal benih dan pencocokan label batch untuk memastikan keaslian seluruh varietas bibit sawit yang tersedia di katalog Berkah Palma.\n\nSetiap bibit yang masuk ke area penangkaran dicatat sumber produsennya agar pembeli mendapatkan jaminan bibit unggul dan bukan bibit palsu."
        ),
        CertificateItem(
            id = 5,
            title = "PENINJAUAN LAPANGAN\nINSTANSI PERTANIAN DAERAH",
            timeAgo = "5 bulan lalu",
            dateLabel = "15 Juli 2026",
            organizer = "Dinas Perkebunan Setempat",
            location = "Siak, Riau",
            summary = "Kunjungan pengawasan lapangan untuk meninjau sanitasi lahan pembibitan, sistem irigasi, serta jadwal pemupukan berkala yang dijalankan di kebun penangkaran.\n\nSelain pemeriksaan teknis, tim juga melakukan diskusi terkait pendampingan edukasi tanam bagi petani sawit swadaya di sekitar wilayah Riau."
        ),
        CertificateItem(
            id = 6,
            title = "PERPANJANGAN IZIN\nPENANGKARAN & DISTRIBUSI",
            timeAgo = "7 bulan lalu",
            dateLabel = "12 Mei 2026",
            organizer = "Instansi Perizinan Perkebunan",
            location = "Pekanbaru, Riau",
            summary = "Proses perpanjangan legalitas izin penangkaran dan distribusi benih kelapa sawit unggul telah diselesaikan sebagai bentuk kepatuhan terhadap regulasi peredaran benih.\n\nDengan izin aktif ini, Berkah Palma dapat terus melayani pemesanan skala kecil maupun besar ke berbagai daerah secara resmi."
        ),
        CertificateItem(
            id = 7,
            title = "WORKSHOP KUALITAS &\nKARANTINA BIBIT SAWIT",
            timeAgo = "10 bulan lalu",
            dateLabel = "14 Februari 2026",
            organizer = "Forum Praktisi Sawit Riau",
            location = "Dumai, Riau",
            summary = "Workshop bersama para pelaku pembibitan membahas teknik karantina benih, pengemasan aman saat pengiriman jarak jauh, serta deteksi dini gejala stres tanaman.\n\nMateri ini langsung diterapkan dalam standar pengemasan pengiriman agar kondisi bibit tetap segar saat diterima pembeli."
        ),
        CertificateItem(
            id = 8,
            title = "SERTIFIKASI PENYEDIA BIBIT\nUNGGUL DAN RESMI",
            timeAgo = "1 tahun lalu",
            dateLabel = "28 November 2025",
            organizer = "Komite Sertifikasi Benih",
            location = "Pekanbaru, Riau",
            summary = "Penyerahan sertifikasi resmi sebagai penyedia bibit kelapa sawit unggul setelah melalui rangkaian verifikasi administrasi dan inspeksi teknis di lokasi pembibitan.\n\nTonggak ini menjadi komitmen Berkah Palma dalam menyediakan benih berkualitas tinggi untuk mendukung produktivitas kebun sawit jangka panjang."
        )
    )
}