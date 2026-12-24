package com.example.mst_kokokrunch

data class OrderItem(
    val id: Long,
    val orderCode: String,
    val userEmail: String,
    val customerName: String,
    val phone: String,
    val address: String,
    val itemsSummary: String,
    val totalPrice: Double,
    val status: String,
    val createdAt: String
)