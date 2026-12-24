package com.example.mst_kokokrunch

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.mst_kokokrunch.data.model.ProductModel
import java.text.NumberFormat
import java.util.Locale

class HomeFeaturedAdapter(
    private val onProductClick: (ProductModel) -> Unit
) : RecyclerView.Adapter<HomeFeaturedAdapter.FeaturedViewHolder>() {

    private var items: List<ProductModel> = emptyList()

    private val rupiahFormat: NumberFormat = NumberFormat
        .getCurrencyInstance(Locale.forLanguageTag("id-ID"))
        .apply { maximumFractionDigits = 0 }

    fun submitList(newItems: List<ProductModel>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeaturedViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_home_featured_product, parent, false)
        return FeaturedViewHolder(view)
    }

    override fun onBindViewHolder(holder: FeaturedViewHolder, position: Int) {
        val product = items[position]
        holder.tvName.text = product.name
        holder.tvPrice.text = rupiahFormat.format(product.price.toDouble())
        holder.tvAge.text = if (product.age > 0) "${product.age} bulan" else "Kecambah"
        holder.imgProduct.setImageResource(R.drawable.bibit)

        holder.itemView.setOnClickListener {
            onProductClick(product)
        }
    }

    override fun getItemCount(): Int = items.size

    class FeaturedViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.imgHomeProduct)
        val tvAge: TextView = view.findViewById(R.id.tvHomeProductAge)
        val tvName: TextView = view.findViewById(R.id.tvHomeProductName)
        val tvPrice: TextView = view.findViewById(R.id.tvHomeProductPrice)
    }
}