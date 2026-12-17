package com.example.mst_kokokrunch

import android.os.Bundle
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mst_kokokrunch.databinding.ActivityVarietasBinding

class VarietasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVarietasBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityVarietasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.btnBack.setOnClickListener { finish() }

        val data = listOf<Map<String, Any>>(
            mapOf("nama" to "PPKS 540", "umur" to "7 bulan", "keterangan" to "Varietas DxP unggul", "gambar" to R.drawable.bibit),
            mapOf("nama" to "DxP PPKS 540", "umur" to "7 bulan", "keterangan" to "Varietas DxP unggul", "gambar" to R.drawable.bibit),
            mapOf("nama" to "DxP Topaz 3", "umur" to "7 bulan", "keterangan" to "Varietas DxP terdaftar", "gambar" to R.drawable.bibit),
            mapOf("nama" to "Dura", "umur" to "7 bulan", "keterangan" to "Varietas Dura", "gambar" to R.drawable.bibit)
        )

        val adapter = SimpleAdapter(
            this,
            data,
            R.layout.item_varietas,
            arrayOf("gambar", "umur", "nama", "keterangan"),
            intArrayOf(
                R.id.imgVarietas,
                R.id.tvUmurVarietas,
                R.id.tvNamaVarietas,
                R.id.tvKeteranganVarietas
            )
        )
        binding.gvVarietas.adapter = adapter

        binding.gvVarietas.setOnItemClickListener { _, _, position, _ ->
            Toast.makeText(this, data[position]["nama"].toString(), Toast.LENGTH_SHORT).show()
        }
    }
}