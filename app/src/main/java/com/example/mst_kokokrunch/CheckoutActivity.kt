package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.CartModel
import com.example.mst_kokokrunch.data.model.OrderModel
import com.example.mst_kokokrunch.data.model.ProductCache
import com.example.mst_kokokrunch.data.model.formatRupiah
import com.example.mst_kokokrunch.utils.LocalPrefsHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {
    private var cartRows: List<CartModel> = emptyList()
    private var totalPrice: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val prefs = LocalPrefsHelper(this)
        val btnBack = findViewById<ImageView>(R.id.btnBackCheckout)
        val tvSummary = findViewById<TextView>(R.id.tvCheckoutSummary)
        val llItems = findViewById<LinearLayout>(R.id.llCheckoutItems)
        val tvSubtotalQty = findViewById<TextView>(R.id.tvSubtotalQty)
        val tvSubtotal = findViewById<TextView>(R.id.tvCheckoutSubtotal)
        val tvTotalDetail = findViewById<TextView>(R.id.tvCheckoutTotalDetail)
        val tvTotal = findViewById<TextView>(R.id.tvCheckoutTotal)
        val etName = findViewById<EditText>(R.id.etBuyerName)
        val etPhone = findViewById<EditText>(R.id.etBuyerPhone)
        val etAddress = findViewById<EditText>(R.id.etBuyerAddress)
        val btnSubmit = findViewById<Button>(R.id.btnSubmitOrder)

        btnBack.setOnClickListener { finish() }

        etName.setText(prefs.getName())
        etPhone.setText(prefs.getPhone())
        etAddress.setText(prefs.getAddress())

        btnSubmit.isEnabled = false

        lifecycleScope.launch {
            try {
                cartRows = SupabaseClient.apiService.getCartItems()
                val totalQty = cartRows.sumOf { it.quantity }
                totalPrice = cartRows.sumOf { it.price.toDouble() * it.quantity }
                val formattedTotal = formatRupiah(totalPrice)

                if (cartRows.isEmpty()) {
                    tvSummary.visibility = View.VISIBLE
                    tvSummary.text = "Keranjang kosong."
                    llItems.removeAllViews()
                } else {
                    tvSummary.visibility = View.GONE
                    renderCheckoutItems(llItems, cartRows)
                }

                tvSubtotalQty.text = "Subtotal Produk ($totalQty item)"
                tvSubtotal.text = formattedTotal
                tvTotalDetail.text = formattedTotal
                tvTotal.text = formattedTotal
                btnSubmit.isEnabled = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                tvSummary.visibility = View.VISIBLE
                tvSummary.text = "Gagal memuat keranjang: ${e.message}"
                btnSubmit.isEnabled = true
            }
        }

        btnSubmit.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val address = etAddress.text.toString().trim()
            if (cartRows.isEmpty()) {
                Toast.makeText(this, "Keranjang masih kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Lengkapi nama, HP, dan alamat", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            btnSubmit.isEnabled = false
            val orderCode = "ORD-${SimpleDateFormat("yyMMddHHmmss", Locale.US).format(Date())}"
            val itemsSummary = cartRows.joinToString(", ") { "${it.name} x${it.quantity}" }

            lifecycleScope.launch {
                try {
                    val order = OrderModel(
                        orderCode = orderCode,
                        userEmail = prefs.getEmail(),
                        customerName = name,
                        phone = phone,
                        address = address,
                        itemsSummary = itemsSummary,
                        totalPrice = totalPrice,
                        status = "Diproses"
                    )
                    val res = SupabaseClient.apiService.createOrder(order)
                    if (!res.isSuccessful) {
                        val errMsg = withContext(Dispatchers.IO) {
                            res.errorBody()?.string()?.take(120)
                        }
                        btnSubmit.isEnabled = true
                        Toast.makeText(
                            this@CheckoutActivity,
                            "Gagal menyimpan pesanan (${res.code()}): ${errMsg.orEmpty()}",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }

                    val warnings = mutableListOf<String>()
                    try {
                        val latestProducts = SupabaseClient.apiService.getProducts()
                        cartRows.forEach { cartItem ->
                            val match = latestProducts.firstOrNull {
                                it.name.equals(cartItem.name, ignoreCase = true)
                            }
                            if (match != null) {
                                val newStock = maxOf(0, match.stock - cartItem.quantity)
                                SupabaseClient.apiService.updateProductStock(
                                    "eq.${match.id}",
                                    mapOf("stock" to newStock)
                                )
                            }
                        }
                        ProductCache.items = SupabaseClient.apiService.getProducts()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        warnings.add("stok")
                    }

                    try {
                        SupabaseClient.apiService.clearAllCart()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        warnings.add("keranjang")
                    }

                    if (warnings.isNotEmpty()) {
                        Toast.makeText(
                            this@CheckoutActivity,
                            "Pesanan berhasil, tetapi ${warnings.joinToString(" & ")} belum ter-update otomatis.",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    val intent = Intent(this@CheckoutActivity, OrderSuccessActivity::class.java).apply {
                        putExtra("order_code", orderCode)
                        putExtra("total_price", totalPrice)
                        putExtra("items_summary", itemsSummary)
                    }
                    startActivity(intent)
                    finish()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    btnSubmit.isEnabled = true
                    Toast.makeText(this@CheckoutActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun renderCheckoutItems(container: LinearLayout, items: List<CartModel>) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)
        items.forEachIndexed { index, item ->
            val row = inflater.inflate(R.layout.item_checkout_product, container, false)
            // Memakai gambar lokal bibit; jika CartModel/ProductModel punya URL gambar, muat pakai Glide/Coil di sini
            row.findViewById<ImageView>(R.id.imgCheckoutProduct).setImageResource(R.drawable.bibit)
            row.findViewById<TextView>(R.id.tvCheckoutItemName).text = item.name
            row.findViewById<TextView>(R.id.tvCheckoutItemPrice).text =
                formatRupiah(item.price.toDouble())
            row.findViewById<TextView>(R.id.tvCheckoutItemQty).text = "x${item.quantity}"
            row.findViewById<TextView>(R.id.tvCheckoutItemSubtotal).text =
                formatRupiah(item.price.toDouble() * item.quantity)

            val divider = row.findViewById<View>(R.id.viewItemDivider)
            divider.visibility = if (index == items.lastIndex) View.GONE else View.VISIBLE

            container.addView(row)
        }
    }
}