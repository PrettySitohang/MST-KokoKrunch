package com.example.mst_kokokrunch

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class AboutContactActivity : BasePageActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about_contact)

        findViewById<Button>(R.id.btnOpenWa).setOnClickListener {
            try {
                // Ganti nomor dummy dengan nomor WA demo
                val uri = Uri.parse("https://wa.me/6281261891871?text=Halo%20Berkah%20Palma")
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Exception) {
                Toast.makeText(this, "Aplikasi WhatsApp / browser tidak tersedia", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnOpenWeb).setOnClickListener {
            startActivity(Intent(this, WebViewActivity::class.java))
        }
    }
}