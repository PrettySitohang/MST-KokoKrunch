package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mst_kokokrunch.data.api.SupabaseClient
import kotlinx.coroutines.launch

class OrderListFragment : Fragment() {
    private lateinit var adapter: OrderAdapter
    private var statusFilter: String = "Diproses"

    companion object {
        fun newInstance(status: String) = OrderListFragment().apply {
            arguments = Bundle().apply { putString("status", status) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val rv = RecyclerView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setPadding(32, 24, 32, 24)
            clipToPadding = false
            layoutManager = LinearLayoutManager(requireContext())
        }
        statusFilter = arguments?.getString("status") ?: "Diproses"
        adapter = OrderAdapter { order ->
            val intent = Intent(requireContext(), OrderDetailActivity::class.java).apply {
                putExtra("order_id", order.id ?: 0L)
                putExtra("order_code", order.orderCode)
                putExtra("customer_name", order.customerName)
                putExtra("phone", order.phone)
                putExtra("address", order.address)
                putExtra("items_summary", order.itemsSummary)
                putExtra("total_price", order.totalPrice)
                putExtra("status", order.status)
            }
            startActivity(intent)
        }
        rv.adapter = adapter
        return rv
    }

    override fun onResume() {
        super.onResume()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val list = SupabaseClient.apiService.getOrdersByStatus("eq.$statusFilter")
                adapter.submitList(list)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                context?.let { ctx ->
                    android.widget.Toast.makeText(
                        ctx,
                        "Gagal memuat pesanan ($statusFilter): ${e.message}",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}