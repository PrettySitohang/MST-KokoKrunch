package com.example.mst_kokokrunch.data.model

import com.google.gson.annotations.SerializedName

data class OrderModel(
    val id: Long? = null,
    @SerializedName("order_code")
    val orderCode: String = "",
    @SerializedName("user_email")
    val userEmail: String = "",
    @SerializedName("customer_name")
    val customerName: String = "",
    val phone: String = "",
    val address: String = "",
    @SerializedName("items_summary")
    val itemsSummary: String = "",
    @SerializedName("total_price")
    val totalPrice: Double = 0.0,
    val status: String = "Diproses",
    @SerializedName("created_at")
    val createdAt: String? = null
)