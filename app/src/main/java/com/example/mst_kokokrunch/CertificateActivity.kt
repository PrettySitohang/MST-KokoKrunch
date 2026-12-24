package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CertificateActivity : BasePageActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_certificate)

        val rv = findViewById<RecyclerView>(R.id.rvCertificates)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = CertificateAdapter(CertificateData.items) { item ->
            val intent = Intent(this, CertificateDetailActivity::class.java).apply {
                putExtra("title", item.title.replace("\n", " "))
                putExtra("time_ago", item.timeAgo)
                putExtra("date_label", item.dateLabel)
                putExtra("organizer", item.organizer)
                putExtra("location", item.location)
                putExtra("summary", item.summary)
                putExtra("image_res", item.imageRes)
            }
            startActivity(intent)
        }
    }
}