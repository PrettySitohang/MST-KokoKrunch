package com.example.mst_kokokrunch

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class FaqActivity : BasePageActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faq)

        val faqList = listOf(
            "Bagaimana cara memesan bibit?" to "Pilih bibit di Katalog, masukkan ke Basket, lalu tekan Checkout dan isi alamat pengiriman.",
            "Apakah bibit bersertifikat resmi?" to "Ya, seluruh varietas di Berkah Palma dilengkapi dokumen sertifikasi resmi. Cek di halaman Sertifikat & Legalitas.",
            "Apa fungsi menu Scan QR?" to "Gunakan untuk memindai kode QR pada label produk bibit agar langsung tampil ringkasan harga dan stok terbaru.",
            "Bagaimana cara mengetahui sisa stok?" to "Stok ditampilkan langsung dari database Supabase di halaman Katalog dan berkurang otomatis setelah Checkout.",
            "Berapa lama pengiriman bibit?" to "Pengiriman area Riau memakan waktu 1–2 hari kerja tergantung jumlah polybag dan lokasi kebun.",
            "Apakah bisa mengambil langsung di kebun?" to "Bisa. Tunjukkan QR Bukti Pesanan dari halaman Pesanan Saya kepada petugas pembibitan."
        )

        val lvFaq = findViewById<ListView>(R.id.lvFaq)
        val questions = faqList.map { it.first }
        lvFaq.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, questions)

        lvFaq.setOnItemClickListener { _, _, position, _ ->
            AlertDialog.Builder(this)
                .setTitle(faqList[position].first)
                .setMessage(faqList[position].second)
                .setPositiveButton("Mengerti", null)
                .show()
        }
    }
}