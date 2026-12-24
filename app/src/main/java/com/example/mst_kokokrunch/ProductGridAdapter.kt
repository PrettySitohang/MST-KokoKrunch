package com.example.mst_kokokrunch

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.example.mst_kokokrunch.data.model.ProductModel
import com.example.mst_kokokrunch.data.model.formatRupiah
import com.example.mst_kokokrunch.data.model.resolveDrawableByName

class ProductGridAdapter(
    private val context: Context,
    private var items: List<ProductModel> = emptyList()
) : BaseAdapter() {

    fun submitList(newItems: List<ProductModel>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getCount(): Int = items.size
    override fun getItem(position: Int): ProductModel = items[position]
    override fun getItemId(position: Int): Long = items[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_product_grid, parent, false)
        val item = items[position]

        view.findViewById<ImageView>(R.id.imgProduct)
            .setImageResource(R.drawable.bibit)
        view.findViewById<TextView>(R.id.tvProductAge).text = item.category
        view.findViewById<TextView>(R.id.tvProductName).text = item.name
        view.findViewById<TextView>(R.id.tvProductPrice).text = formatRupiah(item.price)

        return view
    }
}