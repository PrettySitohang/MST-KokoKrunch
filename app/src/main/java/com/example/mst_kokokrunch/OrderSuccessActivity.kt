package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.mst_kokokrunch.data.model.formatRupiah
import com.example.mst_kokokrunch.utils.QrUtils

class OrderSuccessActivity : BasePageActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_success)

        val code = intent.getStringExtra("order_code") ?: "ORD-000"
        val total = intent.getDoubleExtra("total_price", 0.0)
        val summary = intent.getStringExtra("items_summary") ?: ""

        findViewById<TextView>(R.id.tvSuccessOrderCode).text = code
        findViewById<TextView>(R.id.tvSuccessInfo).text =
            "$summary\nTotal: ${formatRupiah(total)}\nTunjukkan QR ini saat pengambilan bibit."
        findViewById<ImageView>(R.id.ivOrderQr).setImageBitmap(QrUtils.createQR(code, 600))

        findViewById<Button>(R.id.btnBackHome).setOnClickListener {
            // Pastikan BaseActivity memang terdaftar sebagai Activity utama di AndroidManifest.xml
            // (jika halaman Home ada di MainActivity, ganti BaseActivity::class.java ke MainActivity::class.java)
            val intent = Intent(this, BaseActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }
}