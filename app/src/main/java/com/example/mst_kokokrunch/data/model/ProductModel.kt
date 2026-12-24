package com.example.mst_kokokrunch.data.model

import android.content.Context
import com.example.mst_kokokrunch.R
import com.google.gson.annotations.SerializedName
import java.text.NumberFormat
import java.util.Locale

data class ProductModel(
    val id: Long = 0,
    val code: String = "",
    val name: String = "",
    val category: String = "",
    val price: Double = 0.0,
    val stock: Int = 0,
    @SerializedName("age")
    val age: Int = 0,
    val description: String = "",
    @SerializedName("image_name")
    val imageName: String = "",
    @SerializedName("created_at")
    val createdAt: String? = null
)

object ProductCache {
    @Volatile
    var items: List<ProductModel> = emptyList()

    fun findByCodeOrName(query: String): ProductModel? {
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
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}