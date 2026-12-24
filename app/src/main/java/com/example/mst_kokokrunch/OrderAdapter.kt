package com.example.mst_kokokrunch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mst_kokokrunch.data.model.OrderModel
import com.example.mst_kokokrunch.data.model.formatRupiah

class OrderAdapter(
    private var items: List<OrderModel> = emptyList(),
    private val onClick: (OrderModel) -> Unit
) : RecyclerView.Adapter<OrderAdapter.VH>() {

    fun submitList(newItems: List<OrderModel>) {
        items = newItems
        notifyDataSetChanged()
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvCode: TextView = view.findViewById(R.id.tvOrderCode)
        val tvItems: TextView = view.findViewById(R.id.tvOrderItems)
        val tvTotal: TextView = view.findViewById(R.id.tvOrderTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_order, parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.tvCode.text = "${item.orderCode} • ${item.status}"
        holder.tvItems.text = item.itemsSummary
        holder.tvTotal.text = formatRupiah(item.totalPrice)
        holder.itemView.setOnClickListener { onClick(item) }
    }
}