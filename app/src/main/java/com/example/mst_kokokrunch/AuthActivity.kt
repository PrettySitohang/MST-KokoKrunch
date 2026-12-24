package com.example.mst_kokokrunch

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.databinding.ActivityAuthBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. CEK AUTO-LOGIN
        val sessionPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        if (sessionPref.getBoolean("is_logged_in", false)) {
            val userDataPref = getSharedPreferences("user_data", Context.MODE_PRIVATE)
            val savedEmail = userDataPref.getString("email", "") ?: ""

            val intent = Intent(this, BaseActivity::class.java).apply {
                putExtra("EXTRA_EMAIL", savedEmail)
            }
            startActivity(intent)
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 2. Tombol Masuk (Cek ke Supabase)
        binding.btnMasuk.setOnClickListener {
            val usernameInput = binding.etEmail.text.toString().trim()
            val passwordInput = binding.etPassword.text.toString().trim()

            if (usernameInput.isEmpty() || passwordInput.isEmpty()) {
                showErrorDialog("Semua kolom (Username/Email dan Password) wajib diisi!")
                return@setOnClickListener
            }

            binding.btnMasuk.isEnabled = false
            lifecycleScope.launch {
                try {
                    val users = SupabaseClient.apiService.getUsers()
                    val matchedUser = users.find {
                        (it.email.equals(usernameInput, ignoreCase = true) ||
                                it.username.equals(usernameInput, ignoreCase = true)) &&
                                it.password == passwordInput
                    }

                    val isRuleUsernameEqualsPassword = (usernameInput == passwordInput)

                    if (matchedUser != null || isRuleUsernameEqualsPassword) {
                        val finalEmail = matchedUser?.email ?: usernameInput
                        val finalUsername = matchedUser?.username ?: usernameInput

                        val userDataPref = getSharedPreferences("user_data", Context.MODE_PRIVATE)
                        val previousEmail = userDataPref.getString("email", null)
                        val isSameAccount = previousEmail.equals(finalEmail, ignoreCase = true)

                        userDataPref.edit().apply {
                            putString("email", finalEmail)
                            putString("username", finalUsername)
                            if (!isSameAccount || userDataPref.getString("user_name", "").isNullOrBlank()) {
                                putString("user_name", finalUsername)
                            }
                            if (!isSameAccount) {
                                remove("phone")
                                remove("address")
                                remove("avatar_index")
                            }
                            apply()
                        }

                        sessionPref.edit().apply {
                            putBoolean("is_logged_in", true)
                            putString("logged_in_user", finalEmail)
                            apply()
                        }

                        val intent = Intent(this@AuthActivity, BaseActivity::class.java).apply {
                            putExtra("EXTRA_EMAIL", finalEmail)
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        showErrorDialog("Login Gagal! Username/Email atau Password tidak ditemukan di database.")
                    }
                } catch (e: Exception) {
                    showErrorDialog("Gagal terhubung ke Supabase: ${e.message}")
                } finally {
                    binding.btnMasuk.isEnabled = true
                }
            }
        }

        // 3. Tombol Register With Gmail
        binding.btnRegisterGmail.setOnClickListener {
            val intent = Intent(this, InputGmailActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val sharedPref = getSharedPreferences("user_data", Context.MODE_PRIVATE)
        val registeredEmail = sharedPref.getString("email", "") ?: ""
        val registeredUsername = sharedPref.getString("username", "") ?: ""

        val prefill = registeredEmail.ifEmpty { registeredUsername }
        if (prefill.isNotEmpty() && binding.etEmail.text.toString().isEmpty()) {
            binding.etEmail.setText(prefill)
        }
    }

    private fun showErrorDialog(message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Error Login")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}