package com.example.mst_kokokrunch

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class SupabaseCartRow(
    val id: Long,
    val name: String,
    val price: Double,
    val quantity: Int
)

object SupabaseApi {

    private fun encodeParam(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    private fun openRequest(path: String, method: String): HttpURLConnection {
        val url = URL("${SupabaseConfig.SUPABASE_URL}/rest/v1/$path")
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("apikey", SupabaseConfig.SUPABASE_ANON_KEY)
            setRequestProperty("Authorization", "Bearer ${SupabaseConfig.SUPABASE_ANON_KEY}")
            setRequestProperty("Accept-Profile", SupabaseConfig.SCHEMA)
            setRequestProperty("Content-Profile", SupabaseConfig.SCHEMA)
            setRequestProperty("Content-Type", "application/json")
            if (method == "POST" || method == "PATCH") {
                setRequestProperty("Prefer", "return=representation")
                doOutput = true
            }
        }
    }

    private fun readResponse(conn: HttpURLConnection): String {
        val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
        return BufferedReader(InputStreamReader(stream)).use { it.readText() }
    }

    private fun parseProduct(obj: JSONObject): ProductItem = ProductItem(
        id = obj.optLong("id"),
        code = obj.optString("code"),
        name = obj.optString("name"),
        category = obj.optString("category"),
        price = obj.optDouble("price", 0.0),
        stock = obj.optInt("stock", 0),
        ageInfo = obj.optString("age_info"),
        description = obj.optString("description"),
        imageName = obj.optString("image_name")
    )

    private fun parseOrder(obj: JSONObject): OrderItem = OrderItem(
        id = obj.optLong("id"),
        orderCode = obj.optString("order_code"),
        userEmail = obj.optString("user_email"),
        customerName = obj.optString("customer_name"),
        phone = obj.optString("phone"),
        address = obj.optString("address"),
        itemsSummary = obj.optString("items_summary"),
        totalPrice = obj.optDouble("total_price", 0.0),
        status = obj.optString("status", "Diproses"),
        createdAt = obj.optString("created_at")
    )

    fun fetchProducts(): List<ProductItem> {
        val conn = openRequest("products?select=*&order=id.asc", "GET")
        try {
            val body = readResponse(conn)
            if (conn.responseCode !in 200..299) {
                throw Exception("Gagal memuat produk (${conn.responseCode}): $body")
            }
            val arr = JSONArray(body)
            val list = mutableListOf<ProductItem>()
            for (i in 0 until arr.length()) list.add(parseProduct(arr.getJSONObject(i)))
            ProductCache.items = list
            return list
        } finally {
            conn.disconnect()
        }
    }

    fun fetchProductByCodeOrName(query: String): ProductItem? {
        val all = fetchProducts()
        return all.firstOrNull {
            it.code.equals(query.trim(), ignoreCase = true) ||
                    it.name.equals(query.trim(), ignoreCase = true)
        }
    }

    fun fetchCartRows(): List<SupabaseCartRow> {
        val conn = openRequest("cart?select=*&order=id.asc", "GET")
        try {
            val body = readResponse(conn)
            if (conn.responseCode !in 200..299) throw Exception("Gagal memuat keranjang: $body")
            val arr = JSONArray(body)
            val list = mutableListOf<SupabaseCartRow>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SupabaseCartRow(
                        id = obj.optLong("id"),
                        name = obj.optString("name"),
                        price = obj.optDouble("price", 0.0),
                        quantity = obj.optInt("quantity", 1)
                    )
                )
            }
            return list
        } finally {
            conn.disconnect()
        }
    }

    fun clearCart(): Boolean {
        val conn = openRequest("cart?id=gt.0", "DELETE")
        return try {
            conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }

    fun decreaseStockByName(productName: String, qtyBought: Int): Boolean {
        val latest = fetchProducts().firstOrNull { it.name.equals(productName, ignoreCase = true) }
            ?: return false
        val newStock = maxOf(0, latest.stock - qtyBought)
        val conn = openRequest("products?id=eq.${latest.id}", "PATCH")
        try {
            val payload = JSONObject().put("stock", newStock)
            OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }
            return conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }

    fun createOrder(
        orderCode: String,
        userEmail: String,
        customerName: String,
        phone: String,
        address: String,
        itemsSummary: String,
        totalPrice: Double
    ): OrderItem? {
        val conn = openRequest("orders", "POST")
        try {
            val payload = JSONObject()
                .put("order_code", orderCode)
                .put("user_email", userEmail)
                .put("customer_name", customerName)
                .put("phone", phone)
                .put("address", address)
                .put("items_summary", itemsSummary)
                .put("total_price", totalPrice)
                .put("status", "Diproses")
            OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }
            val body = readResponse(conn)
            if (conn.responseCode !in 200..299) return null
            val arr = JSONArray(body)
            return if (arr.length() > 0) parseOrder(arr.getJSONObject(0)) else null
        } finally {
            conn.disconnect()
        }
    }

    fun fetchOrdersByStatus(status: String): List<OrderItem> {
        val encoded = encodeParam(status)
        val conn = openRequest("orders?select=*&status=eq.$encoded&order=id.desc", "GET")
        try {
            val body = readResponse(conn)
            if (conn.responseCode !in 200..299) throw Exception("Gagal memuat pesanan: $body")
            val arr = JSONArray(body)
            val list = mutableListOf<OrderItem>()
            for (i in 0 until arr.length()) list.add(parseOrder(arr.getJSONObject(i)))
            return list
        } finally {
            conn.disconnect()
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: String): Boolean {
        val conn = openRequest("orders?id=eq.$orderId", "PATCH")
        try {
            val payload = JSONObject().put("status", newStatus)
            OutputStreamWriter(conn.outputStream).use { it.write(payload.toString()) }
            return conn.responseCode in 200..299
        } finally {
            conn.disconnect()
        }
    }
}