package com.example.mst_kokokrunch

import androidx.annotation.DrawableRes

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val age: String,
    @DrawableRes val imageRes: Int
)

object ProductData {
    val products = listOf(
        Product("ppks_540", "PPKS 540", 35000.0, "7 bulan", R.drawable.bibit),
        Product("dxp_ppks_540", "DxP PPKS 540", 45000.0, "7 bulan", R.drawable.bibit),
        Product("dxp_topaz_3", "DxP Topaz 3", 40000.0, "7 bulan", R.drawable.bibit),
        Product("dura", "Dura", 30000.0, "7 bulan", R.drawable.bibit)
    )

    fun findById(id: String): Product? = products.find { it.id == id }
}