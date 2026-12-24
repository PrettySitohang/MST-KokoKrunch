package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.GridView
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.ProductCache
import com.example.mst_kokokrunch.utils.LocalPrefsHelper
import kotlinx.coroutines.launch

class WishlistActivity : BasePageActivity() {

    private lateinit var prefs: LocalPrefsHelper
    private lateinit var tvEmpty: TextView
    private lateinit var adapter: ProductGridAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wishlist)

        prefs = LocalPrefsHelper(this)
        val gv = findViewById<GridView>(R.id.gvWishlist)
        tvEmpty = findViewById(R.id.tvWishlistEmpty)
        adapter = ProductGridAdapter(this)
        gv.adapter = adapter

        gv.setOnItemClickListener { _, _, position, _ ->
            val p = adapter.getItem(position)
            val intent = Intent(this, BaseActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra("open_detail_code", p.code)
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadWishlist()
    }

    private fun loadWishlist() {
        lifecycleScope.launch {
            val all = ProductCache.items.ifEmpty {
                try {
                    SupabaseClient.apiService.getProducts().also { ProductCache.items = it }
                } catch (_: Exception) {
                    emptyList()
                }
            }
            val savedCodes = prefs.getWishlistCodes()
            val favs = all.filter { savedCodes.contains(it.code) || savedCodes.contains(it.name) }
            tvEmpty.visibility = if (favs.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(favs)
        }
    }
}