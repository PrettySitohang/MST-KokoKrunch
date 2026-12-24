package com.example.mst_kokokrunch

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.databinding.ActivityVarietasBinding
import kotlinx.coroutines.launch

class VarietasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVarietasBinding
    private lateinit var varietasAdapter: VarietasAdapter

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

        varietasAdapter = VarietasAdapter()
        binding.rvVarietas.apply {
            layoutManager = LinearLayoutManager(this@VarietasActivity)
            adapter = varietasAdapter
        }

        loadVarietas()
    }

    private fun loadVarietas() {
        binding.progressVarietas.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                // Sesuaikan "apiService" jika nama properti di SupabaseClient berbeda (misal: api / instance)
                val listVarietas = SupabaseClient.apiService.getVarietas()
                varietasAdapter.submitList(listVarietas)
            } catch (e: Exception) {
                Toast.makeText(
                    this@VarietasActivity,
                    "Gagal memuat varietas: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                binding.progressVarietas.visibility = View.GONE
            }
        }
    }
}