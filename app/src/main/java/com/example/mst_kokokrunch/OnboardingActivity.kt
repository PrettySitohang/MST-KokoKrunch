package com.example.mst_kokokrunch

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.mst_kokokrunch.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    private val pages = listOf(
        OnboardingPage(
            R.drawable.bibit,
            "Bibit Sawit Unggul",
            "Pilih varietas PPKS 540, DxP Topaz 3, dan Dura untuk hasil panen yang maksimal."
        ),
        OnboardingPage(
            R.drawable.logo_awal,
            "Bersertifikat & Terpercaya",
            "Bibit berasal dari produsen terakreditasi, dan sertifikatnya bisa kamu unduh langsung."
        ),
        OnboardingPage(
            R.drawable.bgsawit,
            "Belanja Lebih Mudah",
            "Lihat katalog, masukkan ke keranjang, lalu checkout dalam beberapa langkah."
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        binding.viewPager.adapter = OnboardingAdapter(pages)
        setupDots()
        updateDots(0)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                updateDots(position)
                val isLast = position == pages.lastIndex
                binding.btnNext.text = if (isLast) "Mulai" else "Lanjut"
                binding.btnSkip.visibility = if (isLast) View.INVISIBLE else View.VISIBLE
            }
        })

        binding.btnNext.setOnClickListener {
            val next = binding.viewPager.currentItem + 1
            if (next < pages.size) {
                binding.viewPager.currentItem = next
            } else {
                finishOnboarding()
            }
        }

        binding.btnSkip.setOnClickListener { finishOnboarding() }
    }

    private fun setupDots() {
        val density = resources.displayMetrics.density
        val size = (8 * density).toInt()
        val margin = (4 * density).toInt()

        repeat(pages.size) {
            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(size, size).apply {
                    setMargins(margin, 0, margin, 0)
                }
                background = GradientDrawable().apply { shape = GradientDrawable.OVAL }
            }
            binding.layoutDots.addView(dot)
        }
    }

    private fun updateDots(selected: Int) {
        for (i in 0 until binding.layoutDots.childCount) {
            val dot = binding.layoutDots.getChildAt(i).background as GradientDrawable
            dot.setColor(if (i == selected) Color.parseColor("#D4AF37") else Color.parseColor("#66FFFFFF"))
        }
    }

    private fun finishOnboarding() {
        getSharedPreferences("app_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("onboarding_done", true)
            .apply()

        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}