package com.example.mst_kokokrunch.utils

import android.content.Context

class LocalPrefsHelper(context: Context) {
    private val prefs = context.getSharedPreferences("berkah_palma_prefs", Context.MODE_PRIVATE)

    fun saveEmail(email: String) = prefs.edit().putString("user_email", email).apply()
    fun getEmail(): String = prefs.getString("user_email", "pretty@gmail.com") ?: "pretty@gmail.com"

    fun saveProfile(name: String, phone: String, address: String) {
        prefs.edit()
            .putString("profile_name", name)
            .putString("profile_phone", phone)
            .putString("profile_address", address)
            .apply()
    }

    fun getName(): String = prefs.getString("profile_name", "Pretti") ?: "Pretti"
    fun getPhone(): String = prefs.getString("profile_phone", "081234567890") ?: "081234567890"
    fun getAddress(): String = prefs.getString("profile_address", "Riau, Indonesia") ?: "Riau, Indonesia"

    fun getWishlistCodes(): MutableSet<String> {
        return prefs.getStringSet("wishlist_codes", emptySet())?.toMutableSet() ?: mutableSetOf()
    }

    fun isWishlisted(productCode: String): Boolean = getWishlistCodes().contains(productCode)

    fun toggleWishlist(productCode: String): Boolean {
        val current = getWishlistCodes()
        val added = if (current.contains(productCode)) {
            current.remove(productCode)
            false
        } else {
            current.add(productCode)
            true
        }
        prefs.edit().putStringSet("wishlist_codes", current).apply()
        return added
    }
}