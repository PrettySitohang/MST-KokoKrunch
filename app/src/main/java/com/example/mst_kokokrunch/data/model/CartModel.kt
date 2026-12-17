package com.example.mst_kokokrunch.data.model

data class CartModel(
    val id: Int? = null,
    val name: String,
    val price: Double,
    var quantity: Int,
    val image_res: Int = 0
)