package com.example.mst_kokokrunch

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.mst_kokokrunch.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    companion object {
        // Dipakai bersama oleh ProfileFragment & EditProfileActivity
        val AVATAR_LIST = intArrayOf(
            R.drawable.logobpn, // Default
            android.R.drawable.ic_menu_camera,
            android.R.drawable.ic_menu_gallery,
            android.R.drawable.ic_menu_compass
        )

        val AVATAR_NAMES = arrayOf(
            "Default (Logo BPN)",
            "Kamera",
            "Galeri",
            "Kompas"
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadProfileData()

        // 1. Klik ikon pensil -> halaman Edit Profile
        binding.btnEditProfile.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        // 2. Klik About App -> halaman Tentang Kami / About App
        // Ganti AboutActivity jika nama file Kotlin halaman Tentang Kami kamu berbeda
        binding.btnAboutApp.setOnClickListener {
            startActivity(Intent(requireContext(), AboutContactActivity::class.java))
        }

        // 3. Klik Log out
        binding.btnLogOut.setOnClickListener {
            performLogout()
        }
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) {
            loadProfileData()
        }
    }

    private fun loadProfileData() {
        val sharedPref = requireContext().getSharedPreferences("user_data", Context.MODE_PRIVATE)
        val sessionPref = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)

        val sessionUser = sessionPref.getString("logged_in_user", null)?.takeIf { it.isNotBlank() }
        val profileEmail = sharedPref.getString("email", null)?.takeIf { it.isNotBlank() }
        val displayEmail = profileEmail ?: sessionUser ?: "pretty_sthg@gmail.com"

        val savedName = sharedPref.getString("user_name", null)?.takeIf { it.isNotBlank() }
            ?: sharedPref.getString("username", null)?.takeIf { it.isNotBlank() }
        val displayName = savedName ?: sessionUser?.let { user ->
            user.substringBefore("@")
                .replace(".", " ")
                .replace("_", " ")
                .split(" ")
                .filter { it.isNotBlank() }
                .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
                .takeIf { it.isNotBlank() }
        } ?: "Pretty Sitohang"

        val savedAvatarIndex = sharedPref.getInt("avatar_index", 0)

        binding.tvDevName.text = displayName
        binding.tvEmail.text = displayEmail

        if (savedAvatarIndex in AVATAR_LIST.indices) {
            binding.imgProfile.setImageResource(AVATAR_LIST[savedAvatarIndex])
        }
    }

    private fun performLogout() {
        val sessionPref = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)
        sessionPref.edit().clear().apply()

        val userDataPref = requireContext().getSharedPreferences("user_data", Context.MODE_PRIVATE)
        userDataPref.edit().clear().apply()

        Toast.makeText(requireContext(), "Berhasil Logout!", Toast.LENGTH_SHORT).show()

        val intent = Intent(requireContext(), AuthActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}