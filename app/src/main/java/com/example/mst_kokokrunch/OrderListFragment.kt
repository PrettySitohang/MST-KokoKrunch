package com.example.mst_kokokrunch

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mst_kokokrunch.data.api.SupabaseClient
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class OrderListFragment : Fragment() {

    private lateinit var adapter: OrderAdapter
    private var statusFilter: String = STATUS_DIPROSES

    private var tabLayoutOrder: TabLayout? = null
    private var rvOrders: RecyclerView? = null
    private var tvEmptyOrders: TextView? = null
    private var progressBarOrders: ProgressBar? = null
    private var loadJob: Job? = null

    companion object {
        private const val ARG_STATUS = "status"
        private const val STATUS_ALL = "Semua"
        private const val STATUS_DIPROSES = "Diproses"
        private const val STATUS_SELESAI = "Selesai"

        fun newInstance(status: String) = OrderListFragment().apply {
            arguments = Bundle().apply { putString(ARG_STATUS, status) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusFilter = savedInstanceState?.getString(ARG_STATUS)
            ?: arguments?.getString(ARG_STATUS)
                    ?: STATUS_DIPROSES
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_order_list, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tabLayoutOrder = view.findViewById(R.id.tabLayoutOrder)
        rvOrders = view.findViewById(R.id.rvOrders)
        tvEmptyOrders = view.findViewById(R.id.tvEmptyOrders)
        progressBarOrders = view.findViewById(R.id.progressBarOrders)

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

        rvOrders?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@OrderListFragment.adapter
        }

        val initialTabIndex = when {
            statusFilter.equals(STATUS_ALL, ignoreCase = true) -> 0
            statusFilter.equals(STATUS_DIPROSES, ignoreCase = true) -> 1
            statusFilter.equals(STATUS_SELESAI, ignoreCase = true) -> 2
            else -> 0
        }
        // Pilih tab awal sebelum memasang listener supaya tidak memicu request ganda
        tabLayoutOrder?.getTabAt(initialTabIndex)?.select()

        tabLayoutOrder?.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                statusFilter = when (tab.position) {
                    0 -> STATUS_ALL
                    1 -> STATUS_DIPROSES
                    2 -> STATUS_SELESAI
                    else -> STATUS_DIPROSES
                }
                adapter.submitList(emptyList())
                loadOrders(showLoading = true)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {
                loadOrders(showLoading = true)
            }
        })
    }

    override fun onResume() {
        super.onResume()
        loadOrders(showLoading = adapter.itemCount == 0)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ARG_STATUS, statusFilter)
    }

    override fun onDestroyView() {
        loadJob?.cancel()
        loadJob = null
        tabLayoutOrder = null
        rvOrders = null
        tvEmptyOrders = null
        progressBarOrders = null
        super.onDestroyView()
    }

    private fun loadOrders(showLoading: Boolean) {
        loadJob?.cancel()
        if (showLoading) {
            progressBarOrders?.visibility = View.VISIBLE
            tvEmptyOrders?.visibility = View.GONE
        }

        val currentFilter = statusFilter
        loadJob = viewLifecycleOwner.lifecycleScope.launch {
            try {
                val list = if (currentFilter.equals(STATUS_ALL, ignoreCase = true)) {
                    val diproses = SupabaseClient.apiService.getOrdersByStatus("eq.$STATUS_DIPROSES")
                    val selesai = SupabaseClient.apiService.getOrdersByStatus("eq.$STATUS_SELESAI")
                    diproses + selesai
                } else {
                    SupabaseClient.apiService.getOrdersByStatus("eq.$currentFilter")
                }

                adapter.submitList(list)
                progressBarOrders?.visibility = View.GONE
                tvEmptyOrders?.apply {
                    text = if (currentFilter.equals(STATUS_ALL, ignoreCase = true)) {
                        "Belum ada pesanan"
                    } else {
                        "Belum ada pesanan ($currentFilter)"
                    }
                    visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                progressBarOrders?.visibility = View.GONE
                if (adapter.itemCount == 0) {
                    tvEmptyOrders?.apply {
                        text = "Gagal memuat pesanan"
                        visibility = View.VISIBLE
                    }
                }
                context?.let { ctx ->
                    Toast.makeText(
                        ctx,
                        "Gagal memuat pesanan ($currentFilter): ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}