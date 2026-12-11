package com.example.mst_kokokrunch

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.example.mst_kokokrunch.data.model.CartModel
import com.example.mst_kokokrunch.databinding.FragmentBasketBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class BasketFragment : Fragment() {

    private var _binding: FragmentBasketBinding? = null
    private val binding get() = _binding!!

    private var cartList = mutableListOf<CartModel>()
    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBasketBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = CartAdapter(
            cartItems = cartList,
            onQuantityChange = { item, newQty -> updateItemQuantity(item, newQty) },
            onDeleteItem = { item -> deleteCartItem(item) }
        )

        binding.rvCartItems.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCartItems.adapter = adapter

        binding.btnCheckout.setOnClickListener {
            if (cartList.isEmpty()) {
                Toast.makeText(requireContext(), "Keranjang kamu masih kosong!", Toast.LENGTH_SHORT).show()
            } else {
                showCheckoutDialog()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadCartFromSupabase()
    }

    private fun loadCartFromSupabase() {
        lifecycleScope.launch {
            try {
                val items = SupabaseClient.apiService.getCartItems()
                adapter.updateData(items)
                updateUIState()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat keranjang: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateItemQuantity(item: CartModel, newQty: Int) {
        val itemId = item.id ?: return
        lifecycleScope.launch {
            try {
                SupabaseClient.apiService.updateCartQuantity(
                    idFilter = "eq.$itemId",
                    body = mapOf("quantity" to newQty)
                )
                loadCartFromSupabase()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal update jumlah", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteCartItem(item: CartModel) {
        val itemId = item.id ?: return
        lifecycleScope.launch {
            try {
                SupabaseClient.apiService.deleteCartItem(idFilter = "eq.$itemId")
                loadCartFromSupabase()
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal menghapus item", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUIState() {
        if (cartList.isEmpty()) {
            binding.tvEmptyCart.visibility = View.VISIBLE
            binding.rvCartItems.visibility = View.GONE
        } else {
            binding.tvEmptyCart.visibility = View.GONE
            binding.rvCartItems.visibility = View.VISIBLE
        }

        val total = cartList.sumOf { it.price * it.quantity }
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        binding.tvTotalPrice.text = formatRupiah.format(total)
        binding.btnCheckout.text = "Checkout (${cartList.sumOf { it.quantity }})"
    }

    private fun showCheckoutDialog() {
        val total = cartList.sumOf { it.price * it.quantity }
        val totalFormatted = NumberFormat.getCurrencyInstance(Locale("in", "ID")).format(total)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Konfirmasi Checkout")
            .setMessage("Total pembayaran kamu adalah $totalFormatted. Lanjutkan transaksi?")
            .setPositiveButton("Bayar Sekarang") { dialog, _ ->
                lifecycleScope.launch {
                    try {
                        SupabaseClient.apiService.clearAllCart()
                        loadCartFromSupabase()
                        Toast.makeText(requireContext(), "Transaksi Berhasil!", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Gagal checkout: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}