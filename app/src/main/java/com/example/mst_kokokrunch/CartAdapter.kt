package com.example.mst_kokokrunch

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mst_kokokrunch.data.model.CartModel
import com.example.mst_kokokrunch.databinding.ItemCartBinding
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private var cartItems: MutableList<CartModel>,
    private val onQuantityChange: (item: CartModel, newQty: Int) -> Unit,
    private val onDeleteItem: (item: CartModel) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    inner class CartViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        val binding = holder.binding

        binding.tvTitleItem.text = item.name
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        binding.tvPriceItem.text = formatRupiah.format(item.price)
        binding.tvQtyItem.text = item.quantity.toString()

        if (item.image_res != 0) {
            binding.imgProduct.setImageResource(item.image_res)
        }

        binding.btnPlus.setOnClickListener {
            onQuantityChange(item, item.quantity + 1)
        }

        binding.btnMinus.setOnClickListener {
            if (item.quantity > 1) {
                onQuantityChange(item, item.quantity - 1)
            } else {
                onDeleteItem(item)
            }
        }
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateData(newList: List<CartModel>) {
        cartItems.clear()
        cartItems.addAll(newList)
        notifyDataSetChanged()
    }
}