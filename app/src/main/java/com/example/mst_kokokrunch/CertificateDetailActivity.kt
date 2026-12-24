package com.example.mst_kokokrunch

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.button.MaterialButton

class CertificateDetailActivity : BasePageActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_certificate_detail)

        val imgDetail = findViewById<ImageView>(R.id.imgDetailCert)
        val tvTime = findViewById<TextView>(R.id.tvDetailCertTime)
        val tvTitle = findViewById<TextView>(R.id.tvDetailCertTitle)
        val tvDate = findViewById<TextView>(R.id.tvDetailCertDate)
        val tvOrganizer = findViewById<TextView>(R.id.tvDetailCertOrganizer)
        val tvLocation = findViewById<TextView>(R.id.tvDetailCertLocation)
        val tvSummary = findViewById<TextView>(R.id.tvDetailCertSummary)
        val btnBack = findViewById<MaterialButton>(R.id.btnBackToCertList)

        imgDetail.setImageResource(intent.getIntExtra("image_res", R.drawable.sertifikasi))
        tvTime.text = intent.getStringExtra("time_ago").orEmpty()
        tvTitle.text = intent.getStringExtra("title").orEmpty()
        tvDate.text = "Tanggal: ${intent.getStringExtra("date_label").orEmpty()}"
        tvOrganizer.text = "Penyelenggara: ${intent.getStringExtra("organizer").orEmpty()}"
        tvLocation.text = "Lokasi: ${intent.getStringExtra("location").orEmpty()}"
        tvSummary.text = intent.getStringExtra("summary").orEmpty()

        btnBack.setOnClickListener {
            finish()
        }
    }
}