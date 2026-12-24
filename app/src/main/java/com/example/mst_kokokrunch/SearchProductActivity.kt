package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.GridView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.ProductCache
import com.example.mst_kokokrunch.data.model.ProductModel
import kotlinx.coroutines.launch

class SearchProductActivity : BasePageActivity() {
    private var allProducts: List<ProductModel> = emptyList()
    private lateinit var adapter: ProductGridAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_product)

        val etQuery = findViewById<EditText>(R.id.etSearchQuery)
        val gv = findViewById<GridView>(R.id.gvSearchResults)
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

        lifecycleScope.launch {
            allProducts = ProductCache.items.ifEmpty {
                try {
                    SupabaseClient.apiService.getProducts().also { ProductCache.items = it }
                } catch (_: Exception) {
                    emptyList()
                }
            }
            adapter.submitList(allProducts)
        }

        etQuery.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val q = s?.toString()?.trim()?.lowercase().orEmpty()
                val filtered = if (q.isEmpty()) allProducts else allProducts.filter {
                    it.name.lowercase().contains(q) ||
                            it.category.lowercase().contains(q) ||
                            it.code.lowercase().contains(q)
                }
                adapter.submitList(filtered)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}