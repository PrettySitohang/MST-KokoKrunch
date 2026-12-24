package com.example.mst_kokokrunch

import android.content.Context
import java.text.NumberFormat
import java.util.Locale

data class ProductItem(
    val id: Long,
    val code: String,
    val name: String,
    val category: String,
    val price: Double,
    val stock: Int,
    val ageInfo: String,
    val description: String,
    val imageName: String
)

object ProductCache {
    @Volatile
    var items: List<ProductItem> = emptyList()

    fun findByCodeOrName(query: String): ProductItem? {
        val clean = query.trim()
        return items.firstOrNull {
            it.code.equals(clean, ignoreCase = true) ||
                    it.name.equals(clean, ignoreCase = true)
        }
    }
}

fun resolveDrawableByName(context: Context, imageName: String): Int {
    if (imageName.isBlank()) return R.drawable.ic_launcher_foreground
    val resId = context.resources.getIdentifier(imageName, "drawable", context.packageName)
    return if (resId != 0) resId else R.drawable.ic_launcher_foreground
}

fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}