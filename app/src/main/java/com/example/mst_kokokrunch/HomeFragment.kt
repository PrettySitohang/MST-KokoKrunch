package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var vpFeaturedProducts: ViewPager2? = null
    private lateinit var featuredAdapter: HomeFeaturedAdapter

    private val autoSlideHandler = Handler(Looper.getMainLooper())
    private val slideIntervalMs = 3500L // geser otomatis tiap 3,5 detik

    private val autoSlideRunnable = object : Runnable {
        override fun run() {
            val viewPager = vpFeaturedProducts ?: return
            val count = featuredAdapter.itemCount
            if (count > 1) {
                val nextIndex = (viewPager.currentItem + 1) % count
                viewPager.setCurrentItem(nextIndex, true)
            }
            autoSlideHandler.postDelayed(this, slideIntervalMs)
        }
    }

    private val pageChangeCallback = object : ViewPager2.OnPageChangeCallback() {
        override fun onPageSelected(position: Int) {
            restartAutoSlide()
        }

        override fun onPageScrollStateChanged(state: Int) {
            when (state) {
                ViewPager2.SCROLL_STATE_DRAGGING -> stopAutoSlide()
                ViewPager2.SCROLL_STATE_IDLE -> restartAutoSlide()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup ViewPager2 produk unggulan (auto-slide acak dari Supabase)
        vpFeaturedProducts = view.findViewById(R.id.vpFeaturedProducts)
        featuredAdapter = HomeFeaturedAdapter { product ->
            val ageLabel = if (product.age > 0) "${product.age} bulan" else "Kecambah"
            val detailFragment = DetailProductFragment.newInstance(
                productId = product.id.toString(),
                name = product.name,
                price = product.price.toDouble(),
                ageLabel = ageLabel,
                imageRes = R.drawable.bibit
            )
            openFragment(detailFragment, view)
        }

        vpFeaturedProducts?.apply {
            adapter = featuredAdapter
            registerOnPageChangeCallback(pageChangeCallback)
        }

        // Navigasi keempat kartu menu sesuai ID di fragment_home.xml
        view.findViewById<MaterialCardView>(R.id.menuKatalog).setOnClickListener {
            openFragment(CatalogFragment(), view)
        }

        view.findViewById<MaterialCardView>(R.id.menuVarietas).setOnClickListener {
            startActivity(Intent(requireContext(), VarietasActivity::class.java))
        }

        view.findViewById<MaterialCardView>(R.id.menuSertifikat).setOnClickListener {
            startActivity(Intent(requireContext(), CertificateActivity::class.java))
        }

        view.findViewById<MaterialCardView>(R.id.menuWebsite).setOnClickListener {
            startActivity(Intent(requireContext(), WebViewActivity::class.java))
        }

        loadRandomFeaturedProducts()
    }

    private fun loadRandomFeaturedProducts() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val allProducts = SupabaseClient.apiService.getProducts()
                // Jika ProductModel punya kolom stok (mis. stock: Int), aktifkan filter di bawah:
                // val randomProducts = allProducts.filter { it.stock > 0 }.shuffled().take(5)
                val randomProducts = allProducts.shuffled().take(5)
                featuredAdapter.submitList(randomProducts)
                if (randomProducts.size > 1) {
                    restartAutoSlide()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                context?.let { ctx ->
                    Toast.makeText(
                        ctx,
                        "Gagal memuat produk unggulan: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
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

    private fun restartAutoSlide() {
        autoSlideHandler.removeCallbacks(autoSlideRunnable)
        if (::featuredAdapter.isInitialized && featuredAdapter.itemCount > 1 && vpFeaturedProducts != null) {
            autoSlideHandler.postDelayed(autoSlideRunnable, slideIntervalMs)
        }
    }

    private fun stopAutoSlide() {
        autoSlideHandler.removeCallbacks(autoSlideRunnable)
    }

    override fun onResume() {
        super.onResume()
        restartAutoSlide()
    }

    override fun onPause() {
        super.onPause()
        stopAutoSlide()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stopAutoSlide()
        vpFeaturedProducts?.unregisterOnPageChangeCallback(pageChangeCallback)
        vpFeaturedProducts = null
    }
}