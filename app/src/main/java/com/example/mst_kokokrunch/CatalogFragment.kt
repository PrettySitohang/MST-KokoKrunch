package com.example.mst_kokokrunch

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.ProductModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class CatalogFragment : Fragment() {

    private enum class AgeFilter {
        ALL, RANGE_3_5, RANGE_6_9, OVER_9
    }

    private lateinit var adapter: ProductGridAdapter
    private var allProducts: List<ProductModel> = emptyList()
    private var activeFilter: AgeFilter = AgeFilter.ALL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_catalog, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val gvProducts = view.findViewById<GridView>(R.id.gvProducts)
        val pbCatalog = view.findViewById<ProgressBar>(R.id.pbCatalog)
        val tvError = view.findViewById<TextView>(R.id.tvCatalogError)

        val btnFilterAll = view.findViewById<TextView>(R.id.btnFilterAll)
        val btnFilter35 = view.findViewById<TextView>(R.id.btnFilter35)
        val btnFilter69 = view.findViewById<TextView>(R.id.btnFilter69)
        val btnFilterOver9 = view.findViewById<TextView>(R.id.btnFilterOver9)
        val btnKunjungiWeb = view.findViewById<TextView>(R.id.btnKunjungiWeb)

        adapter = ProductGridAdapter(requireContext())
        gvProducts.adapter = adapter

        val filterButtons = listOf(
            btnFilterAll to AgeFilter.ALL,
            btnFilter35 to AgeFilter.RANGE_3_5,
            btnFilter69 to AgeFilter.RANGE_6_9,
            btnFilterOver9 to AgeFilter.OVER_9
        )

        fun updateFilterUI() {
            filterButtons.forEach { (button, filter) ->
                val isSelected = filter == activeFilter
                button.setBackgroundResource(
                    if (isSelected) R.drawable.bg_filter_active
                    else R.drawable.bg_filter_inactive
                )
                button.setTextColor(
                    Color.parseColor(if (isSelected) "#FFFFFF" else "#1F3B1F")
                )
            }
        }

        filterButtons.forEach { (button, filter) ->
            button.setOnClickListener {
                activeFilter = filter
                updateFilterUI()
                applyAgeFilter()
            }
        }

        updateFilterUI()

        gvProducts.setOnItemClickListener { _, _, position, _ ->
            val selectedProduct = adapter.getItem(position)
            val ageLabel = if (selectedProduct.age > 0) "${selectedProduct.age} bulan" else "Kecambah"
            val detailFragment = DetailProductFragment.newInstance(
                productId = selectedProduct.id.toString(),
                name = selectedProduct.name,
                price = selectedProduct.price.toDouble(),
                ageLabel = ageLabel,
                imageRes = R.drawable.bibit
            )
            openFragment(detailFragment, view)
        }

        btnKunjungiWeb.setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        loadProducts(pbCatalog, tvError)
    }

    private fun loadProducts(pbCatalog: ProgressBar, tvError: TextView) {
        pbCatalog.visibility = View.VISIBLE
        tvError.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Sesuaikan nama fungsi jika di SupabaseApiService berbeda
                allProducts = SupabaseClient.apiService.getProducts()
                applyAgeFilter()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                tvError.visibility = View.VISIBLE
                tvError.text = "Gagal memuat katalog: ${e.message}"
            } finally {
                pbCatalog.visibility = View.GONE
            }
        }
    }

    private fun applyAgeFilter() {
        val filtered = when (activeFilter) {
            AgeFilter.ALL -> allProducts
            AgeFilter.RANGE_3_5 -> allProducts.filter { it.age in 3..5 }
            AgeFilter.RANGE_6_9 -> allProducts.filter { it.age in 6..9 }
            AgeFilter.OVER_9 -> allProducts.filter { it.age > 9 }
        }
        adapter.submitList(filtered)
    }

    private fun openFragment(fragment: Fragment, rootView: View) {
        val containerId = (rootView.parent as? ViewGroup)?.id ?: View.NO_ID
        if (containerId != View.NO_ID) {
            parentFragmentManager.beginTransaction()
                .setReorderingAllowed(true)
                .replace(containerId, fragment)
                .addToBackStack(null)
                .commit()
        } else {
            Toast.makeText(
                requireContext(),
                "Container fragment tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}