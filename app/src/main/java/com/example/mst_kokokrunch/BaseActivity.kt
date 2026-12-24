package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.mst_kokokrunch.databinding.ActivityBaseBinding

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupHeader()
        setupBottomNav()

        supportFragmentManager.addOnBackStackChangedListener {
            syncBackButton()
        }

        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
            handleIncomingIntent(intent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return

        val openTab = intent.getStringExtra("open_tab")
        if (!openTab.isNullOrBlank()) {
            when (openTab) {
                "home" -> if (binding.bottomNavView.selectedItemId != R.id.home) {
                    binding.bottomNavView.selectedItemId = R.id.home
                }
                "katalog" -> openOverlayFragment(CatalogFragment())
                "basket" -> if (binding.bottomNavView.selectedItemId != R.id.basket) {
                    binding.bottomNavView.selectedItemId = R.id.basket
                }
                "profile" -> if (binding.bottomNavView.selectedItemId != R.id.profile) {
                    binding.bottomNavView.selectedItemId = R.id.profile
                }
                "orders" -> openOverlayFragment(OrderListFragment())
                "favorit" -> startActivity(Intent(this, WishlistActivity::class.java))
            }
            intent.removeExtra("open_tab")
        }

        val detailCode = intent.getStringExtra("open_detail_code")
        if (!detailCode.isNullOrBlank()) {
            // Jika ProductCache merah, tekan Alt+Enter untuk import sesuai package aslinya
            val product = ProductCache.items.find { it.code == detailCode }
            val bundle = Bundle().apply {
                putString("product_code", detailCode)
                if (product != null) {
                    putString("name", product.name)
                    putDouble("price", product.price)
                    putInt("stock", product.stock)
                    putString("description", product.description)
                    putString("image_name", product.imageName)
                }
            }
            val frag = DetailProductFragment().apply { arguments = bundle }
            openOverlayFragment(frag)
            intent.removeExtra("open_detail_code")
        }
    }

    private fun setupHeader() {
        binding.btnBack.setOnClickListener {
            when {
                supportFragmentManager.backStackEntryCount > 0 -> {
                    supportFragmentManager.popBackStack()
                }
                binding.bottomNavView.selectedItemId != R.id.home -> {
                    binding.bottomNavView.selectedItemId = R.id.home
                }
                else -> {
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        }

        binding.btnMenu.setOnClickListener { anchor ->
            showHeaderMenu(anchor)
        }
    }

    private fun showHeaderMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menuInflater.inflate(R.menu.header_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_search -> {
                    startActivity(Intent(this, SearchProductActivity::class.java))
                    true
                }
                R.id.menu_wishlist -> {
                    startActivity(Intent(this, WishlistActivity::class.java))
                    true
                }
                R.id.menu_orders -> {
                    openOverlayFragment(OrderListFragment())
                    true
                }
                R.id.menu_varietas -> {
                    startActivity(Intent(this, VarietasActivity::class.java))
                    true
                }
                R.id.menu_certificate -> {
                    startActivity(Intent(this, CertificateActivity::class.java))
                    true
                }
                R.id.menu_about -> {
                    startActivity(Intent(this, AboutContactActivity::class.java))
                    true
                }
                R.id.menu_scan -> {
                    startActivity(Intent(this, ScanQrActivity::class.java))
                    true
                }
                R.id.menu_faq -> {
                    startActivity(Intent(this, FaqActivity::class.java))
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun setupBottomNav() {
        binding.bottomNavView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    replaceFragment(HomeFragment())
                    true
                }
                R.id.nav_favorit -> {
                    startActivity(Intent(this, WishlistActivity::class.java))
                    false
                }
                R.id.nav_scan -> {
                    startActivity(Intent(this, ScanQrActivity::class.java))
                    false
                }
                R.id.basket -> {
                    replaceFragment(BasketFragment())
                    true
                }
                R.id.profile -> {
                    replaceFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .commit()
    }

    private fun openOverlayFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(binding.fragmentContainer.id, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun syncBackButton() {
        val current = supportFragmentManager.findFragmentById(binding.fragmentContainer.id)
        val isHomeRoot = supportFragmentManager.backStackEntryCount == 0 && current is HomeFragment
        binding.btnBack.visibility = if (isHomeRoot) View.INVISIBLE else View.VISIBLE
    }
}