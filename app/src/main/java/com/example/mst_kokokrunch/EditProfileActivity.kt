package com.example.mst_kokokrunch

import android.content.Context
import android.os.Bundle
import android.util.Patterns
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText

class EditProfileActivity : BasePageActivity() {

    private var selectedAvatarIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val sharedPref = getSharedPreferences("user_data", Context.MODE_PRIVATE)
        val sessionPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)

        val imgAvatar = findViewById<ImageView>(R.id.imgEditAvatar)
        val btnChangeAvatar = findViewById<TextView>(R.id.btnChangeAvatar)
        val etName = findViewById<TextInputEditText>(R.id.etEditName)
        val etEmail = findViewById<TextInputEditText>(R.id.etEditEmail)
        val etPhone = findViewById<TextInputEditText>(R.id.etEditPhone)
        val etAddress = findViewById<TextInputEditText>(R.id.etEditAddress)
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveProfile)
        val btnCancel = findViewById<MaterialButton>(R.id.btnCancelEdit)

        // Muat data awal sesuai user yang sedang login
        val sessionUser = sessionPref.getString("logged_in_user", null)?.takeIf { it.isNotBlank() }
        val profileEmail = sharedPref.getString("email", null)?.takeIf { it.isNotBlank() }
        val savedName = sharedPref.getString("user_name", null)?.takeIf { it.isNotBlank() }
            ?: sharedPref.getString("username", null)?.takeIf { it.isNotBlank() }

        val initialName = savedName ?: sessionUser?.let { user ->
            user.substringBefore("@")
                .replace(".", " ")
                .replace("_", " ")
                .split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
        }.orEmpty()

        etName.setText(initialName)
        etEmail.setText(profileEmail ?: sessionUser.orEmpty())
        etPhone.setText(sharedPref.getString("phone", ""))
        etAddress.setText(sharedPref.getString("address", ""))

        selectedAvatarIndex = sharedPref.getInt("avatar_index", 0)
            .takeIf { it in ProfileFragment.AVATAR_LIST.indices } ?: 0
        imgAvatar.setImageResource(ProfileFragment.AVATAR_LIST[selectedAvatarIndex])

        // Klik foto avatar atau teks "Ganti Avatar"
        val openAvatarPicker = {
            MaterialAlertDialogBuilder(this)
                .setTitle("Pilih Foto Avatar")
                .setItems(ProfileFragment.AVATAR_NAMES) { _, which ->
                    selectedAvatarIndex = which
                    imgAvatar.setImageResource(ProfileFragment.AVATAR_LIST[which])
                }
                .show()
        }
        imgAvatar.setOnClickListener { openAvatarPicker() }
        btnChangeAvatar.setOnClickListener { openAvatarPicker() }

        btnSave.setOnClickListener {
            val name = etName.text?.toString()?.trim().orEmpty()
            val email = etEmail.text?.toString()?.trim().orEmpty()
            val phone = etPhone.text?.toString()?.trim().orEmpty()
            val address = etAddress.text?.toString()?.trim().orEmpty()

            if (name.isEmpty()) {
                etName.error = "Nama tidak boleh kosong"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                etEmail.error = "Email / Username tidak boleh kosong"
                return@setOnClickListener
            }
            // Validasi format email hanya jika input berupa email (mengandung "@")
            if (email.contains("@") && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Format email tidak valid"
                return@setOnClickListener
            }

            sharedPref.edit().apply {
                putString("user_name", name)
                putString("email", email)
                putString("phone", phone)
                putString("address", address)
                putInt("avatar_index", selectedAvatarIndex)
                apply()
            }

            Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnCancel.setOnClickListener {
            finish()
        }
    }
}