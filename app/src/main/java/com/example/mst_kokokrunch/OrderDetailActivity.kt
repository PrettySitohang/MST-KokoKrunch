package com.example.mst_kokokrunch

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.formatRupiah
import com.example.mst_kokokrunch.utils.QrUtils
import kotlinx.coroutines.launch

class OrderDetailActivity : BasePageActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_detail)

        val orderId = intent.getLongExtra("order_id", 0L)
        val orderCode = intent.getStringExtra("order_code") ?: ""
        val name = intent.getStringExtra("customer_name") ?: ""
        val phone = intent.getStringExtra("phone") ?: ""
        val address = intent.getStringExtra("address") ?: ""
        val items = intent.getStringExtra("items_summary") ?: ""
        val total = intent.getDoubleExtra("total_price", 0.0)
        val status = intent.getStringExtra("status") ?: "Diproses"

        findViewById<TextView>(R.id.tvDetailOrderCode).text = orderCode
        findViewById<TextView>(R.id.tvDetailOrderBody).text =
            "Status: $status\nPenerima: $name\nHP: $phone\nAlamat: $address\n\nItem:\n$items\n\nTotal: ${
                formatRupiah(
                    total
                )
            }"

        findViewById<Button>(R.id.btnShowOrderQr).setOnClickListener {
            val iv = ImageView(this).apply {
                setImageBitmap(QrUtils.createQR(orderCode, 600))
                setPadding(40, 40, 40, 40)
            }
            AlertDialog.Builder(this)
                .setTitle("QR $orderCode")
                .setView(iv)
                .setPositiveButton("Tutup", null)
                .show()
        }

        val btnDone = findViewById<Button>(R.id.btnMarkDone)
        if (status == "Selesai") {
            btnDone.visibility = View.GONE
        } else {
            btnDone.setOnClickListener {
                lifecycleScope.launch {
                    try {
                        val res = SupabaseClient.apiService.updateOrderStatus(
                            "eq.$orderId",
                            mapOf("status" to "Selesai")
                        )
                        if (res.isSuccessful) {
                            Toast.makeText(this@OrderDetailActivity, "Pesanan dipindah ke Selesai", Toast.LENGTH_SHORT).show()
                            finish()
                        } else {
                            Toast.makeText(this@OrderDetailActivity, "Gagal memperbarui status", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@OrderDetailActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}