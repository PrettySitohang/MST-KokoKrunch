package com.example.mst_kokokrunch

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.UserModel
import com.example.mst_kokokrunch.databinding.ActivityRegisterBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Ambil email yang dikirim dari InputGmailActivity
        val gmailFromInput = intent.getStringExtra("EXTRA_GMAIL") ?: ""

        binding.etRegEmail.setText(gmailFromInput)
        binding.etRegEmail.isEnabled = false

        // 2. Tombol Selesaikan Registrasi
        binding.btnSubmitRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val password = binding.etRegPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                showError("Username dan Password wajib diisi!")
                return@setOnClickListener
            }

            registerUserToSupabase(username, gmailFromInput, password)
        }
    }

    private fun registerUserToSupabase(username: String, email: String, password: String) {
        binding.btnSubmitRegister.isEnabled = false

        lifecycleScope.launch {
            try {
                val newUser = UserModel(
                    username = username,
                    email = email,
                    password = password
                )
                val response = SupabaseClient.apiService.registerUser(newUser)

                if (response.isSuccessful) {
                    // Simpan juga ke SharedPreferences lokal untuk auto-fill di AuthActivity
                    getSharedPreferences("user_data", Context.MODE_PRIVATE).edit().apply {
                        putString("email", email)
                        putString("username", username)
                        putString("password", password)
                        apply()
                    }

                    Toast.makeText(
                        this@RegisterActivity,
                        "Registrasi berhasil! Data tersimpan di Supabase.",
                        Toast.LENGTH_SHORT
                    ).show()

                    // Kembali ke AuthActivity (Halaman Login)
                    val intent = Intent(this@RegisterActivity, AuthActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                } else {
                    showError("Gagal register (${response.code()}): ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                showError("Error koneksi: ${e.message}")
            } finally {
                binding.btnSubmitRegister.isEnabled = true
            }
        }
    }

    private fun showError(message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Registrasi Gagal")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}