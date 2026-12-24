package com.example.mst_kokokrunch

import android.transition.AutoTransition
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mst_kokokrunch.data.model.VarietasModel
import com.example.mst_kokokrunch.databinding.ItemVarietasBinding

class VarietasAdapter(
    private var items: List<VarietasModel> = emptyList()
) : RecyclerView.Adapter<VarietasAdapter.ViewHolder>() {

    private val expandedIds = mutableSetOf<Long>()

    fun submitList(newItems: List<VarietasModel>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun getDrawableForVarietas(namaVarietas: String): Int {
        val name = namaVarietas.lowercase()
        return when {
            name.contains("540 ng") -> R.drawable.bibit
            name.contains("540") -> R.drawable.bibit
            name.contains("239") -> R.drawable.bibit
            name.contains("simalungun") -> R.drawable.bibit
            name.contains("yangambi") -> R.drawable.bibit
            name.contains("langkat") -> R.drawable.bibit
            name.contains("dumpy") || name.contains("sungai pancur") -> R.drawable.bibit
            else -> R.drawable.bibit
        }
    }

    inner class ViewHolder(val binding: ItemVarietasBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemVarietasBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val isExpanded = expandedIds.contains(item.id)

        with(holder.binding) {
            tvNamaVarietas.text = item.namaVarietas
            tvDeskripsi.text = item.deskripsi
            imgVarietas.setImageResource(getDrawableForVarietas(item.namaVarietas))

            tvDeskripsi.visibility = if (isExpanded) View.VISIBLE else View.GONE
            tvSelengkapnya.text = if (isExpanded) "Tutup ↑" else "Selengkapnya →"

            val toggleAction = View.OnClickListener {
                val currentPos = holder.bindingAdapterPosition
                if (currentPos == RecyclerView.NO_POSITION) return@OnClickListener

                val currentItem = items[currentPos]
                val parentView = holder.itemView.parent as? ViewGroup
                if (parentView != null) {
                    TransitionManager.beginDelayedTransition(
                        parentView,
                        AutoTransition().setDuration(180)
                    )
                }

                if (expandedIds.contains(currentItem.id)) {
                    expandedIds.remove(currentItem.id)
                } else {
                    expandedIds.add(currentItem.id)
                }
                notifyItemChanged(currentPos)
            }

            tvSelengkapnya.setOnClickListener(toggleAction)
            cardVarietas.setOnClickListener(toggleAction)
        }
    }

    override fun getItemCount(): Int = items.size
}