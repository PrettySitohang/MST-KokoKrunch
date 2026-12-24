package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.mst_kokokrunch.databinding.ActivityBaseBinding

open class BasePageActivity : AppCompatActivity() {

    private lateinit var baseBinding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }

    // Mendukung setContentView(R.layout.xxx)
    override fun setContentView(layoutResID: Int) {
        val binding = setupShell()
        layoutInflater.inflate(layoutResID, binding.fragmentContainer, true)
    }

    // Mendukung ViewBinding: setContentView(binding.root)
    override fun setContentView(view: View?) {
        if (view == null) return
        val binding = setupShell()
        binding.fragmentContainer.removeAllViews()
        binding.fragmentContainer.addView(
            view,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )
    }

    private fun setupShell(): ActivityBaseBinding {
        baseBinding = ActivityBaseBinding.inflate(layoutInflater)
        super.setContentView(baseBinding.root)

        ViewCompat.setOnApplyWindowInsetsListener(baseBinding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Header: tombol Back selalu tampil di halaman turunan
        baseBinding.btnBack.visibility = View.VISIBLE
        baseBinding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        baseBinding.btnMenu.setOnClickListener { anchor ->
            showHeaderMenu(anchor)
        }

        // Bottom Nav: kosongkan highlight default supaya tidak terlihat seolah di tab Home
        val menu = baseBinding.bottomNavView.menu
        menu.setGroupCheckable(0, true, false)
        for (i in 0 until menu.size()) {
            menu.getItem(i).isChecked = false
        }
        menu.setGroupCheckable(0, true, true)

        baseBinding.bottomNavView.setOnItemSelectedListener { item ->
            handleBottomNav(item.itemId)
            false
        }
        baseBinding.bottomNavView.setOnItemReselectedListener { item ->
            handleBottomNav(item.itemId)
        }

        return baseBinding
    }

    private fun handleBottomNav(itemId: Int) {
        when (itemId) {
            R.id.home -> goToMainTab("home")
            R.id.nav_favorit -> openPage(WishlistActivity::class.java)
            R.id.nav_scan -> openPage(ScanQrActivity::class.java)
            R.id.basket -> goToMainTab("basket")
            R.id.profile -> goToMainTab("profile")
        }
    }

    private fun goToMainTab(tab: String) {
        val intent = Intent(this, BaseActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_tab", tab)
        }
        startActivity(intent)
        finish()
    }

    private fun showHeaderMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menuInflater.inflate(R.menu.header_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_search -> { openPage(SearchProductActivity::class.java); true }
                R.id.menu_wishlist -> { openPage(WishlistActivity::class.java); true }
                R.id.menu_orders -> { goToMainTab("orders"); true }
                R.id.menu_varietas -> { openPage(VarietasActivity::class.java); true }
                R.id.menu_certificate -> { openPage(CertificateActivity::class.java); true }
                R.id.menu_about -> { openPage(AboutContactActivity::class.java); true }
                R.id.menu_scan -> { openPage(ScanQrActivity::class.java); true }
                R.id.menu_faq -> { openPage(FaqActivity::class.java); true }
                else -> false
            }
        }
        popup.show()
    }

    // Mencegah membuka halaman yang sama dua kali bertumpuk
    private fun openPage(target: Class<*>) {
        if (this::class.java == target) return
        startActivity(Intent(this, target))
    }
}